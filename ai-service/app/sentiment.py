"""Analyse de sentiment des avis.

Si un modèle entraîné existe (train/train_sentiment.py), il est utilisé.
Sinon : lexique français / anglais / darija latin, combiné à la note donnée
par l'auteur de l'avis.
"""
import re
from pathlib import Path

import joblib

from .nlp import normaliser

MODELE = Path(__file__).resolve().parent.parent / "models" / "sentiment.joblib"
_modele = None

POSITIFS = {
    "bien", "bon", "bonne", "excellent", "excellente", "super", "genial", "geniale", "top", "parfait",
    "parfaite", "merci", "accueillant", "accueillante", "agreable", "serieux", "serieuse", "professionnel",
    "professionnelle", "enrichissant", "enrichissante", "formidable", "recommande", "satisfait", "satisfaite",
    "sympathique", "motivant", "organise", "organisee", "bienveillant", "bienveillante", "utile", "content",
    "contente", "ravi", "ravie", "great", "good", "excellent", "amazing", "helpful", "friendly", "recommend",
    "zwin", "zwina", "mzyan", "mzyana", "nadi", "nadia", "wa3er", "wa3ra", "hmdlh",
}
NEGATIFS = {
    "mauvais", "mauvaise", "nul", "nulle", "horrible", "decevant", "decevante", "decu", "decue", "retard",
    "desorganise", "desorganisee", "probleme", "problemes", "difficile", "impoli", "impolie", "jamais",
    "arnaque", "ennuyeux", "inutile", "mal", "pire", "lent", "lente", "irrespectueux", "abus", "fatigant",
    "bad", "terrible", "awful", "poor", "worst", "disappointing", "rude",
    "khayb", "khayba", "machi", "ma3jbni", "khasr",
}
NEGATIONS = {"pas", "jamais", "plus", "not", "no", "machi", "ma"}


def _charger():
    global _modele
    if _modele is None and MODELE.exists():
        _modele = joblib.load(MODELE)
    return _modele


def _score_lexique(texte: str) -> float | None:
    """Probabilité « positif » d'après le lexique, None si aucun mot reconnu."""
    mots = re.findall(r"[a-z0-9']+", normaliser(texte))
    pos = neg = 0
    for i, mot in enumerate(mots):
        inverse = any(m in NEGATIONS for m in mots[max(0, i - 2):i])
        if mot in POSITIFS:
            neg, pos = (neg + 1, pos) if inverse else (neg, pos + 1)
        elif mot in NEGATIFS:
            pos, neg = (pos + 1, neg) if inverse else (pos, neg + 1)
    if pos + neg == 0:
        return None
    return pos / (pos + neg)


def analyser(texte: str, note: int | None = None) -> dict:
    texte = texte or ""
    modele = _charger()
    if modele is not None and texte.strip():
        p_texte = float(modele.predict_proba([normaliser(texte)])[0][list(modele.classes_).index(1)])
        methode = "modele"
    else:
        p_texte = _score_lexique(texte)
        methode = "lexique"

    p_note = None if note is None else (int(note) - 1) / 4  # 1 → 0, 5 → 1
    if p_texte is None and p_note is None:
        p = 0.5
    elif p_texte is None:
        p = p_note
    elif p_note is None:
        p = p_texte
    else:
        p = 0.6 * p_texte + 0.4 * p_note

    sentiment = "positif" if p >= 0.6 else "negatif" if p <= 0.4 else "neutre"
    return {"sentiment": sentiment, "score": round(p, 3), "methode": methode}
