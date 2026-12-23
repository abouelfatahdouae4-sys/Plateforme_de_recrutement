"""Tests du service IA : python -m pytest tests -q"""
from pathlib import Path

from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)
DATA = Path(__file__).resolve().parent.parent / "data"


def test_health():
    r = client.get("/health")
    assert r.status_code == 200 and r.json()["status"] == "UP"


def test_analyse_cv_pdf():
    with open(DATA / "cv_exemple.pdf", "rb") as f:
        r = client.post("/cv/analyze", files={"file": ("cv.pdf", f, "application/pdf")})
    assert r.status_code == 200
    body = r.json()
    assert "Java" in body["competences"] and "React" in body["competences"]
    assert body["experienceAns"] == 3
    assert body["categorie"] == "Informatique"


def test_fichier_non_pdf_refuse():
    r = client.post("/cv/analyze", files={"file": ("cv.pdf", b"bonjour", "application/pdf")})
    assert r.status_code == 400


def test_analyse_texte():
    r = client.post("/cv/analyze-text", json={"texte": "Animatrice, soutien scolaire et enseignement, 2 ans d'expérience"})
    body = r.json()
    assert body["categorie"] == "Éducation"
    assert body["experienceAns"] == 2


def test_matching_profil_compatible_superieur():
    offre = "Développeur React et Java bénévole pour refaire le site web de l'association"
    bon = "Développeuse Java, Spring Boot, React, 3 ans d'expérience en développement web"
    mauvais = "Animateur pour enfants, sport et cuisine"
    s_bon = client.post("/match", json={"offre": offre, "profil": bon}).json()
    s_mauvais = client.post("/match", json={"offre": offre, "profil": mauvais}).json()
    assert s_bon["score"] > s_mauvais["score"]
    assert "React" in s_bon["competencesCommunes"]


def test_sentiment():
    pos = client.post("/sentiment", json={"texte": "Équipe très accueillante et bien organisée", "note": 5}).json()
    neg = client.post("/sentiment", json={"texte": "Très mal organisé, expérience décevante", "note": 1}).json()
    neg2 = client.post("/sentiment", json={"texte": "Ce n'était pas bien du tout", "note": 2}).json()
    assert pos["sentiment"] == "positif"
    assert neg["sentiment"] == "negatif"
    assert neg2["sentiment"] == "negatif"


def test_note_invalide():
    assert client.post("/sentiment", json={"texte": "ok", "note": 9}).status_code == 422


def test_segmentation():
    profils = [
        {"id": 1, "competences": "Java, React, SQL", "experienceAns": 5},
        {"id": 2, "competences": "Python, Docker, SQL", "experienceAns": 4},
        {"id": 3, "competences": "Java, Spring Boot", "experienceAns": 6},
        {"id": 4, "competences": "Animation, soutien scolaire", "experienceAns": 0},
        {"id": 5, "competences": "Enseignement, animation", "experienceAns": 1},
        {"id": 6, "competences": "Soutien scolaire, enseignement", "experienceAns": 0},
    ]
    body = client.post("/segment", json={"profils": profils}).json()
    seg = {s["id"]: s["segment"] for s in body["segments"]}
    assert body["k"] >= 2
    assert seg[1] == seg[3] and seg[4] == seg[6] and seg[1] != seg[4]
