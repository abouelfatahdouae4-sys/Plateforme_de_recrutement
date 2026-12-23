"""Entraîne le classifieur de CV (TF-IDF + régression logistique).

Dataset : « Resume Dataset » de Kaggle (snehaanbhawal/resume-dataset),
fichier Resume.csv avec les colonnes Resume_str et Category (24 catégories).

Usage :
    python -m train.train_cv_classifier --csv data/Resume.csv
Le modèle est enregistré dans models/cv_classifier.joblib et chargé
automatiquement par le service au démarrage suivant.
"""
import argparse
from pathlib import Path

import joblib
import pandas as pd
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import accuracy_score, classification_report, f1_score
from sklearn.model_selection import train_test_split
from sklearn.pipeline import Pipeline

from app.nlp import normaliser

RACINE = Path(__file__).resolve().parent.parent


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--csv", default=str(RACINE / "data" / "Resume.csv"))
    parser.add_argument("--texte", default="Resume_str")
    parser.add_argument("--label", default="Category")
    args = parser.parse_args()

    df = pd.read_csv(args.csv).dropna(subset=[args.texte, args.label])
    X = df[args.texte].astype(str).map(normaliser)
    y = df[args.label].astype(str).str.upper()
    print(f"{len(df)} CV, {y.nunique()} catégories")

    X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42, stratify=y)
    modele = Pipeline([
        ("tfidf", TfidfVectorizer(ngram_range=(1, 2), min_df=2, max_features=50000, sublinear_tf=True)),
        ("clf", LogisticRegression(max_iter=2000, C=5, class_weight="balanced")),
    ])
    modele.fit(X_train, y_train)
    pred = modele.predict(X_test)
    print(f"Accuracy : {accuracy_score(y_test, pred):.3f}")
    print(f"F1 macro : {f1_score(y_test, pred, average='macro'):.3f}")
    print(classification_report(y_test, pred, zero_division=0))

    sortie = RACINE / "models" / "cv_classifier.joblib"
    sortie.parent.mkdir(exist_ok=True)
    joblib.dump(modele, sortie)
    print(f"Modèle enregistré : {sortie}")


if __name__ == "__main__":
    main()
