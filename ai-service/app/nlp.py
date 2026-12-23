"""Fonctions de traitement de texte communes aux modèles."""
import io
import re
import unicodedata

from .skills import COMPETENCES


def sans_accents(texte: str) -> str:
    texte = unicodedata.normalize("NFD", texte)
    return "".join(c for c in texte if unicodedata.category(c) != "Mn")


def normaliser(texte: str) -> str:
    """Minuscules, sans accents, ponctuation remplacée par des espaces."""
    texte = sans_accents((texte or "").lower())
    texte = re.sub(r"[^a-z0-9+#'/ ]+", " ", texte)
    return re.sub(r"\s+", " ", texte).strip()


def extraire_texte_pdf(contenu: bytes) -> str:
    """Extrait le texte de toutes les pages d'un PDF."""
    import pdfplumber

    pages = []
    with pdfplumber.open(io.BytesIO(contenu)) as pdf:
        for page in pdf.pages:
            pages.append(page.extract_text() or "")
    return "\n".join(pages).strip()


def extraire_competences(texte: str) -> list[str]:
    """Repère les compétences du dictionnaire présentes dans le texte."""
    norm = f" {normaliser(texte)} "
    trouvees = []
    for nom, variantes in COMPETENCES.items():
        for v in variantes:
            if re.search(rf"(?<![a-z0-9]){re.escape(v)}(?![a-z0-9])", norm):
                trouvees.append(nom)
                break
    return trouvees


def extraire_experience(texte: str) -> int | None:
    """Cherche un nombre d'années d'expérience (« 3 ans d'expérience », « 5 years of experience »)."""
    norm = normaliser(texte)
    motifs = [
        r"(\d{1,2})\s*\+?\s*(?:ans|an|annees)\s*(?:d'|de\s*)?experience",
        r"(\d{1,2})\s*\+?\s*years?\s*(?:of\s*)?experience",
        r"experience\s*(?:de|of)?\s*(\d{1,2})\s*(?:ans|an|years?)",
    ]
    valeurs = [int(m) for motif in motifs for m in re.findall(motif, norm)]
    valeurs = [v for v in valeurs if 0 < v < 50]
    return max(valeurs) if valeurs else None
