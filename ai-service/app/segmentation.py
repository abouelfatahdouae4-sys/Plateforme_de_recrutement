"""Segmentation des collaborateurs par K-Means.

Chaque profil devient un vecteur : compétences (multi-hot) + années d'expérience
normalisées. Le nombre de clusters est choisi par le score de silhouette.
"""
import numpy as np
from sklearn.cluster import KMeans
from sklearn.metrics import silhouette_score

from .nlp import extraire_competences
from .skills import COMPETENCES, DOMAINES_PAR_COMPETENCE

NOMS = list(COMPETENCES.keys())


def vectoriser(profil: dict) -> np.ndarray:
    comp = set(extraire_competences(profil.get("competences") or ""))
    v = np.array([1.0 if n in comp else 0.0 for n in NOMS])
    exp = min(float(profil.get("experienceAns") or 0), 20) / 20
    return np.append(v, 2 * exp)


def _decrire(centre: np.ndarray) -> str:
    """Nom lisible d'un cluster : domaine dominant + niveau d'expérience."""
    poids = dict(zip(NOMS, centre[:-1]))
    scores = {d: sum(poids.get(c, 0) for c in liste) for d, liste in DOMAINES_PAR_COMPETENCE.items()}
    domaine = max(scores, key=scores.get) if max(scores.values()) > 0 else "Profils variés"
    exp = centre[-1] / 2 * 20
    niveau = "débutants" if exp < 2 else "intermédiaires" if exp < 5 else "expérimentés"
    return f"{domaine} — {niveau}"


def segmenter(profils: list[dict]) -> dict:
    if len(profils) < 3:
        return {"k": 1, "silhouette": None,
                "segments": [{"id": p["id"], "segment": 0} for p in profils],
                "descriptions": {"0": "Tous les profils"}}
    X = np.vstack([vectoriser(p) for p in profils])
    meilleur = None
    for k in range(2, min(6, len(profils))):
        km = KMeans(n_clusters=k, n_init=10, random_state=42).fit(X)
        if len(set(km.labels_)) < 2:
            continue
        s = silhouette_score(X, km.labels_)
        if meilleur is None or s > meilleur[0]:
            meilleur = (s, km)
    if meilleur is None:
        return {"k": 1, "silhouette": None,
                "segments": [{"id": p["id"], "segment": 0} for p in profils],
                "descriptions": {"0": "Tous les profils"}}
    s, km = meilleur
    return {
        "k": int(km.n_clusters),
        "silhouette": round(float(s), 3),
        "segments": [{"id": p["id"], "segment": int(l)} for p, l in zip(profils, km.labels_)],
        "descriptions": {str(i): _decrire(c) for i, c in enumerate(km.cluster_centers_)},
    }
