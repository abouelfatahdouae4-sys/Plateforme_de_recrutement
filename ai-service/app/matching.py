"""Score de compatibilité entre une offre et un profil (0 à 100)."""
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity

from .nlp import extraire_competences, normaliser

# Mots vides français et anglais les plus fréquents
MOTS_VIDES = (
    "le la les un une des de du d l et ou a au aux en dans pour par sur avec sans ce cette ces "
    "est sont etre avoir nous vous ils elles je tu il elle on qui que quoi dont ou the and or of to in "
    "for with on at by an is are be this that as from your our their"
).split()


def similarite_textuelle(offre: str, profil: str) -> float:
    textes = [normaliser(offre), normaliser(profil)]
    if not all(textes):
        return 0.0
    vect = TfidfVectorizer(stop_words=MOTS_VIDES, ngram_range=(1, 2), sublinear_tf=True)
    try:
        matrice = vect.fit_transform(textes)
    except ValueError:  # vocabulaire vide
        return 0.0
    return float(cosine_similarity(matrice[0], matrice[1])[0, 0])


def score_matching(offre: str, profil: str) -> dict:
    """60 % recouvrement des compétences demandées + 40 % similarité TF-IDF des textes."""
    comp_offre = set(extraire_competences(offre))
    comp_profil = set(extraire_competences(profil))
    communes = sorted(comp_offre & comp_profil)
    recouvrement = len(communes) / len(comp_offre) if comp_offre else 0.0
    sim = similarite_textuelle(offre, profil)
    if comp_offre:
        score = 0.6 * recouvrement + 0.4 * sim
    else:
        score = sim
    return {
        "score": round(100 * min(1.0, score), 1),
        "competencesCommunes": communes,
        "recouvrement": round(recouvrement, 3),
        "similarite": round(sim, 3),
    }
