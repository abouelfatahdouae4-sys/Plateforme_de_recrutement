"""Classification du profil dans un domaine métier.

Si le modèle entraîné (train/train_cv_classifier.py) est présent dans models/,
on utilise TF-IDF + régression logistique. Sinon, on déduit le domaine des
compétences repérées (méthode à base de règles), pour que le service
fonctionne dès le premier démarrage.
"""
from pathlib import Path

import joblib

from .nlp import extraire_competences, normaliser
from .skills import CATEGORIE_KAGGLE_VERS_DOMAINE, DOMAINES_PAR_COMPETENCE

MODELE = Path(__file__).resolve().parent.parent / "models" / "cv_classifier.joblib"
_modele = None


def _charger():
    global _modele
    if _modele is None and MODELE.exists():
        _modele = joblib.load(MODELE)
    return _modele


def modele_disponible() -> bool:
    return _charger() is not None


def classer(texte: str) -> tuple[str, float]:
    """Retourne (domaine, confiance entre 0 et 1)."""
    modele = _charger()
    if modele is not None and len(texte.split()) >= 20:
        probas = modele.predict_proba([normaliser(texte)])[0]
        i = probas.argmax()
        categorie = str(modele.classes_[i])
        domaine = CATEGORIE_KAGGLE_VERS_DOMAINE.get(categorie.upper(), categorie)
        return domaine, round(float(probas[i]), 3)

    # Méthode de repli : le domaine qui regroupe le plus de compétences trouvées
    competences = set(extraire_competences(texte))
    comptes = {d: len(competences & set(liste)) for d, liste in DOMAINES_PAR_COMPETENCE.items()}
    domaine, n = max(comptes.items(), key=lambda kv: kv[1])
    if n == 0:
        return "Non déterminé", 0.0
    return domaine, round(n / max(1, sum(comptes.values())), 3)
