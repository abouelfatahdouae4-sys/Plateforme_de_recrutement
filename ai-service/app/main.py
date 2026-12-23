"""Service IA de la plateforme de recrutement (FastAPI).

Points d'accès :
  POST /cv/analyze        CV en PDF  → texte, compétences, domaine, expérience
  POST /cv/analyze-text   texte libre → même résultat
  POST /match             offre + profil → score de compatibilité (0-100)
  POST /sentiment         avis (+ note) → positif / neutre / négatif
  POST /segment           liste de profils → segments K-Means
  GET  /health            état du service et des modèles
"""
from fastapi import FastAPI, File, HTTPException, UploadFile
from pydantic import BaseModel, Field

from . import classifier, sentiment
from .matching import score_matching
from .nlp import extraire_competences, extraire_experience, extraire_texte_pdf
from .segmentation import segmenter

app = FastAPI(title="Service IA — Plateforme intelligente de recrutement", version="1.0.0")

TAILLE_MAX = 5 * 1024 * 1024


class TexteIn(BaseModel):
    texte: str = Field(..., min_length=1)


class MatchIn(BaseModel):
    offre: str
    profil: str


class SentimentIn(BaseModel):
    texte: str = ""
    note: int | None = Field(default=None, ge=1, le=5)


class ProfilIn(BaseModel):
    id: int
    competences: str | None = ""
    experienceAns: int | None = 0


class SegmentIn(BaseModel):
    profils: list[ProfilIn]


def _analyser(texte: str) -> dict:
    domaine, confiance = classifier.classer(texte)
    return {
        "texte": texte,
        "competences": extraire_competences(texte),
        "categorie": domaine,
        "confiance": confiance,
        "experienceAns": extraire_experience(texte),
    }


@app.get("/health")
def health():
    return {"status": "UP", "modeleCV": classifier.modele_disponible(),
            "modeleSentiment": sentiment.MODELE.exists()}


@app.post("/cv/analyze")
async def analyser_cv(file: UploadFile = File(...)):
    contenu = await file.read()
    if len(contenu) > TAILLE_MAX:
        raise HTTPException(413, "Fichier trop volumineux (5 Mo maximum)")
    if not contenu.startswith(b"%PDF"):
        raise HTTPException(400, "Le fichier n'est pas un PDF")
    try:
        texte = extraire_texte_pdf(contenu)
    except Exception as e:  # PDF corrompu
        raise HTTPException(400, f"PDF illisible : {e}")
    if not texte:
        raise HTTPException(422, "Aucun texte trouvé (PDF scanné ?)")
    return _analyser(texte)


@app.post("/cv/analyze-text")
def analyser_texte(body: TexteIn):
    return _analyser(body.texte)


@app.post("/match")
def match(body: MatchIn):
    return score_matching(body.offre, body.profil)


@app.post("/sentiment")
def analyser_sentiment(body: SentimentIn):
    return sentiment.analyser(body.texte, body.note)


@app.post("/segment")
def segment(body: SegmentIn):
    return segmenter([p.model_dump() for p in body.profils])
