"""Entraîne le modèle de sentiment (TF-IDF + Naive Bayes) sur des avis annotés.

Le CSV doit contenir une colonne « texte » et une colonne « label » (1 = positif,
0 = négatif). Le fichier data/avis_exemple.csv (70 avis) montre seulement le
format attendu : il est trop petit pour donner un bon modèle (environ 40 %
d'accuracy en test). Tant qu'aucun modèle n'est entraîné, le service utilise le
lexique + la note, qui fonctionne mieux sur peu de données. Pour entraîner un
vrai modèle, utilisez un dataset d'avis plus large (par exemple des avis d'employés de type Glassdoor, colonnes
renommées « entreprise » → « association », complété par vos propres avis).

Usage :
    python -m train.train_sentiment --csv data/avis_exemple.csv
"""
import argparse
from pathlib import Path

import joblib
import pandas as pd
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics import accuracy_score, classification_report, confusion_matrix
from sklearn.model_selection import train_test_split
from sklearn.naive_bayes import MultinomialNB
from sklearn.pipeline import Pipeline

from app.nlp import normaliser

RACINE = Path(__file__).resolve().parent.parent


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--csv", default=str(RACINE / "data" / "avis_exemple.csv"))
    parser.add_argument("--sortie", default=str(RACINE / "models" / "sentiment.joblib"))
    args = parser.parse_args()

    df = pd.read_csv(args.csv).dropna(subset=["texte", "label"])
    X = df["texte"].astype(str).map(normaliser)
    y = df["label"].astype(int)
    print(f"{len(df)} avis ({int(y.sum())} positifs, {int((1 - y).sum())} négatifs)")

    X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.25, random_state=42, stratify=y)
    modele = Pipeline([
        ("tfidf", TfidfVectorizer(ngram_range=(1, 2), sublinear_tf=True)),
        ("clf", MultinomialNB(alpha=0.5)),
    ])
    modele.fit(X_train, y_train)
    pred = modele.predict(X_test)
    print(f"Accuracy : {accuracy_score(y_test, pred):.3f}")
    print("Matrice de confusion :\n", confusion_matrix(y_test, pred))
    print(classification_report(y_test, pred, target_names=["négatif", "positif"], zero_division=0))

    Path(args.sortie).parent.mkdir(exist_ok=True)
    joblib.dump(modele, args.sortie)
    print(f"Modèle enregistré : {args.sortie}")


if __name__ == "__main__":
    main()
