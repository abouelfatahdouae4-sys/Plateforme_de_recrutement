"""Données de démonstration : 3 associations validées, 6 offres, 4 collaborateurs.

Usage (la plateforme doit tourner) :  python scripts/seed.py
Mot de passe de tous les comptes créés : test123
Relançable : un compte qui existe déjà est ignoré (avec ses offres).
"""
import json, sys, urllib.request, urllib.error

sys.stdout.reconfigure(encoding="utf-8")

G = "http://localhost:8888/api"
MDP = "test123"


def call(method, path, body=None, token=None):
    req = urllib.request.Request(G + path, method=method,
                                 data=json.dumps(body).encode() if body is not None else None)
    req.add_header("Content-Type", "application/json")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req) as r:
            txt = r.read().decode()
            return json.loads(txt) if txt else None
    except urllib.error.HTTPError as e:
        raise RuntimeError(f"{method} {path} -> {e.code} {e.read().decode()}") from None


def inscrire(donnees):
    """Inscrit un compte ; renvoie None s'il existe déjà."""
    try:
        return call("POST", "/auth/register", donnees)["utilisateur"]
    except RuntimeError as e:
        print(f"déjà présent, ignoré : {donnees['email']}" if "409" in str(e) else f"erreur : {e}")
        return None


def login(email, mdp=MDP):
    return call("POST", "/auth/login", {"email": email, "motDePasse": mdp})["token"]


admin = login("admin@plateforme.ma", "admin123")

associations = [
    {"nom": "Salma Idrissi", "email": "contact@enfance-espoir.ma", "nomAssociation": "Enfance & Espoir",
     "domaine": "Éducation", "ville": "Casablanca", "telephone": "0600000001",
     "description": "Soutien scolaire et accompagnement des enfants en situation de précarité.",
     "offres": [
         {"titre": "Animateur de soutien scolaire", "type": "BENEVOLE", "domaine": "Éducation", "dureeMois": 6,
          "description": "Aider des élèves du primaire en mathématiques et en français, deux après-midi par semaine.",
          "competencesRequises": "Soutien scolaire, Pédagogie, Français, Arabe, Communication"},
         {"titre": "Coordinateur pédagogique", "type": "CONTRAT", "domaine": "Éducation", "dureeMois": 12,
          "description": "Organiser les ateliers, suivre les bénévoles et préparer les bilans trimestriels.",
          "competencesRequises": "Gestion de projet, Pédagogie, Excel, Communication, Travail en équipe"},
     ]},
    {"nom": "Youssef Benali", "email": "contact@terre-verte.ma", "nomAssociation": "Terre Verte",
     "domaine": "Environnement", "ville": "Marrakech", "telephone": "0600000002",
     "description": "Reboisement, sensibilisation au tri et jardins partagés.",
     "offres": [
         {"titre": "Bénévole campagne de reboisement", "type": "BENEVOLE", "domaine": "Environnement", "dureeMois": 3,
          "description": "Participer aux journées de plantation et animer les stands de sensibilisation.",
          "competencesRequises": "Travail en équipe, Communication, Animation, Environnement"},
         {"titre": "Chargé de communication digitale", "type": "CONTRAT", "domaine": "Communication", "dureeMois": 9,
          "description": "Gérer les réseaux sociaux, créer des visuels et rédiger la newsletter mensuelle.",
          "competencesRequises": "Marketing digital, Réseaux sociaux, Photoshop, Rédaction, Anglais"},
     ]},
    {"nom": "Nadia Tazi", "email": "contact@sante-pour-tous.ma", "nomAssociation": "Santé Pour Tous",
     "domaine": "Santé", "ville": "Rabat", "telephone": "0600000003",
     "description": "Caravanes médicales et prévention dans les zones rurales.",
     "offres": [
         {"titre": "Infirmier(ère) bénévole caravane médicale", "type": "BENEVOLE", "domaine": "Santé", "dureeMois": 2,
          "description": "Accueil et premiers soins lors des caravanes médicales du week-end.",
          "competencesRequises": "Soins infirmiers, Premiers secours, Arabe, Communication"},
         {"titre": "Développeur application de suivi des patients", "type": "CONTRAT", "domaine": "Informatique",
          "dureeMois": 6,
          "description": "Développer une application web pour enregistrer les consultations des caravanes.",
          "competencesRequises": "Java, Spring Boot, React, SQL, Docker, Git"},
     ]},
]

collaborateurs = [
    {"nom": "Amine El Fassi", "email": "amine.elfassi@test.ma", "ville": "Rabat", "experienceAns": 3,
     "niveauEtude": "Bac+5", "typeSouhaite": "CONTRAT", "competences": "Java, Spring Boot, React, SQL, Docker, Git"},
    {"nom": "Khadija Ouazzani", "email": "khadija.ouazzani@test.ma", "ville": "Casablanca", "experienceAns": 2,
     "niveauEtude": "Bac+3", "typeSouhaite": "BENEVOLE",
     "competences": "Soutien scolaire, Pédagogie, Français, Arabe, Communication"},
    {"nom": "Omar Chraibi", "email": "omar.chraibi@test.ma", "ville": "Marrakech", "experienceAns": 4,
     "niveauEtude": "Bac+4", "typeSouhaite": "CONTRAT",
     "competences": "Marketing digital, Réseaux sociaux, Photoshop, Rédaction, Anglais"},
    {"nom": "Imane Berrada", "email": "imane.berrada@test.ma", "ville": "Rabat", "experienceAns": 5,
     "niveauEtude": "Bac+3", "typeSouhaite": "BENEVOLE",
     "competences": "Soins infirmiers, Premiers secours, Arabe, Communication, Travail en équipe"},
]

for a in associations:
    offres = a.pop("offres")
    u = inscrire({**a, "motDePasse": MDP, "role": "ASSOCIATION"})
    if u is None:
        continue
    call("PUT", f"/users/associations/{u['id']}/valider", token=admin)
    tok = login(a["email"])  # nouveau jeton après validation
    for o in offres:
        r = call("POST", "/offres", {**o, "ville": a["ville"]}, token=tok)
        print(f"offre #{r['id']}: {r['titre']} ({a['nomAssociation']})")
    print(f"association: {a['email']}")

collaborateurs += [
    {"nom": "Yassine Amrani", "email": "yassine.amrani@test.ma", "ville": "Marrakech", "experienceAns": 1,
     "niveauEtude": "Bac+2", "typeSouhaite": "BENEVOLE", "competences": "Animation, Travail en équipe, Environnement"},
    {"nom": "Salma Bennani", "email": "salma.bennani@test.ma", "ville": "Casablanca", "experienceAns": 6,
     "niveauEtude": "Bac+5", "typeSouhaite": "CONTRAT",
     "competences": "Gestion de projet, Excel, Pédagogie, Communication"},
]

for c in collaborateurs:
    if inscrire({**c, "motDePasse": MDP, "role": "COLLABORATEUR"}):
        print(f"collaborateur: {c['email']}")


# ---------------------------------------------------------------------------
# Scénario : candidatures, décisions des associations et avis
# ---------------------------------------------------------------------------
import os, time, uuid

CV_EXEMPLE = os.path.join(os.path.dirname(__file__), "..", "ai-service", "data", "cv_exemple.pdf")


def envoyer_cv(token, offre_id, message):
    """POST multipart /candidatures/cv avec le CV d'exemple."""
    limite = uuid.uuid4().hex
    with open(CV_EXEMPLE, "rb") as f:
        pdf = f.read()
    parties = [
        f'--{limite}\r\nContent-Disposition: form-data; name="offreId"\r\n\r\n{offre_id}\r\n'.encode(),
        f'--{limite}\r\nContent-Disposition: form-data; name="message"\r\n\r\n{message}\r\n'.encode(),
        (f'--{limite}\r\nContent-Disposition: form-data; name="file"; filename="cv_amine_elfassi.pdf"\r\n'
         'Content-Type: application/pdf\r\n\r\n').encode() + pdf + b"\r\n",
        f"--{limite}--\r\n".encode(),
    ]
    req = urllib.request.Request(G + "/candidatures/cv", method="POST", data=b"".join(parties))
    req.add_header("Content-Type", f"multipart/form-data; boundary={limite}")
    req.add_header("Authorization", "Bearer " + token)
    with urllib.request.urlopen(req) as r:
        return json.loads(r.read().decode())


def essayer(libelle, fonction):
    try:
        fonction()
        print(libelle)
    except RuntimeError as e:
        print(f"déjà fait, ignoré : {libelle}" if "409" in str(e) else f"erreur ({libelle}) : {e}")
    except urllib.error.HTTPError as e:
        print(f"déjà fait, ignoré : {libelle}" if e.code == 409 else f"erreur ({libelle}) : {e.code}")


offres_par_titre = {o["titre"]: o for o in call("GET", "/offres")}

# (collaborateur, titre de l'offre, mode, compétences, expérience, message)
candidatures = [
    ("amine.elfassi@test.ma", "Développeur application de suivi des patients", "cv", None, None,
     "Développeur Java depuis 3 ans, je souhaite mettre mes compétences au service de la santé."),
    ("amine.elfassi@test.ma", "Chargé de communication digitale", "formulaire", "Java, React, SQL", 3,
     "Je souhaite découvrir la communication digitale."),
    ("khadija.ouazzani@test.ma", "Animateur de soutien scolaire", "formulaire",
     "Soutien scolaire, Pédagogie, Français, Arabe, Communication", 2, "J'aide déjà des élèves de mon quartier."),
    ("salma.bennani@test.ma", "Coordinateur pédagogique", "formulaire",
     "Gestion de projet, Excel, Pédagogie, Communication", 6, "Six ans de coordination de projets éducatifs."),
    ("omar.chraibi@test.ma", "Chargé de communication digitale", "formulaire",
     "Marketing digital, Réseaux sociaux, Photoshop, Rédaction, Anglais", 4, "Community manager depuis 4 ans."),
    ("yassine.amrani@test.ma", "Bénévole campagne de reboisement", "formulaire",
     "Animation, Travail en équipe, Environnement", 1, "Passionné par la nature."),
    ("imane.berrada@test.ma", "Infirmier(ère) bénévole caravane médicale", "formulaire",
     "Soins infirmiers, Premiers secours, Arabe, Communication", 5, "Infirmière diplômée, disponible le week-end."),
]
for email, titre, mode, comp, exp, msg in candidatures:
    tok, o = login(email), offres_par_titre.get(titre)
    if o is None:
        continue
    if mode == "cv":
        essayer(f"candidature CV : {email} → {titre}", lambda: envoyer_cv(tok, o["id"], msg))
    else:
        essayer(f"candidature : {email} → {titre}", lambda: call("POST", "/candidatures/formulaire", {
            "offreId": o["id"], "competences": comp, "experienceAns": exp, "message": msg}, token=tok))

# Demande spontanée (sans offre)
enfance = next(a for a in call("GET", "/users/associations") if a["nomAssociation"] == "Enfance & Espoir")
tok_omar = login("omar.chraibi@test.ma")
deja = any(c.get("spontanee") for c in call("GET", "/candidatures/mes-candidatures", token=tok_omar))
if not deja:
    call("POST", "/candidatures/formulaire", {"associationId": enfance["id"], "competences": "Rédaction, Réseaux sociaux",
                                              "experienceAns": 4, "message": "Je peux animer vos réseaux sociaux."},
         token=tok_omar)
    print("demande spontanée : omar.chraibi → Enfance & Espoir")

time.sleep(5)  # laisse l'IA analyser les candidatures

# Décisions des associations : (association, collaborateur, offre, statut)
decisions = [
    ("contact@sante-pour-tous.ma", "amine.elfassi@test.ma", "Développeur application de suivi des patients", "ACCEPTEE"),
    ("contact@sante-pour-tous.ma", "imane.berrada@test.ma", "Infirmier(ère) bénévole caravane médicale", "ACCEPTEE"),
    ("contact@enfance-espoir.ma", "khadija.ouazzani@test.ma", "Animateur de soutien scolaire", "ACCEPTEE"),
    ("contact@enfance-espoir.ma", "salma.bennani@test.ma", "Coordinateur pédagogique", "ACCEPTEE"),
    ("contact@terre-verte.ma", "omar.chraibi@test.ma", "Chargé de communication digitale", "ACCEPTEE"),
    ("contact@terre-verte.ma", "yassine.amrani@test.ma", "Bénévole campagne de reboisement", "ACCEPTEE"),
    ("contact@terre-verte.ma", "amine.elfassi@test.ma", "Chargé de communication digitale", "REFUSEE"),
]
for asso, collab, titre, statut in decisions:
    tok = login(asso)
    for c in call("GET", "/candidatures/recues", token=tok):
        if c["collaborateurEmail"] == collab and c["offreTitre"] == titre and c["statut"] != statut:
            call("PUT", f"/candidatures/{c['id']}/statut?statut={statut}", token=tok)
            print(f"{statut} : {collab} ({titre})")

# Avis des collaborateurs acceptés : (collaborateur, association, note, commentaire)
noms = {a["nomAssociation"]: a["id"] for a in call("GET", "/users/associations")}
avis = [
    ("khadija.ouazzani@test.ma", "Enfance & Espoir", 5,
     "Équipe très accueillante et bien organisée, les enfants progressent vraiment."),
    ("salma.bennani@test.ma", "Enfance & Espoir", 4, "Bonne expérience, un peu de retard dans les plannings au début."),
    ("amine.elfassi@test.ma", "Santé Pour Tous", 5, "Projet utile et équipe sérieuse, je recommande."),
    ("imane.berrada@test.ma", "Santé Pour Tous", 5, "Super expérience humaine, organisation parfaite des caravanes."),
    ("omar.chraibi@test.ma", "Terre Verte", 4, "Mission enrichissante et équipe sympathique."),
    ("yassine.amrani@test.ma", "Terre Verte", 3, "Mission utile mais manque de matériel."),
]
for collab, asso, note, texte in avis:
    tok = login(collab)
    essayer(f"avis : {collab} → {asso}", lambda: call("POST", "/reviews", {
        "associationId": noms[asso], "note": note, "commentaire": texte}, token=tok))

# Un avis signalé, pour la modération par l'administrateur
time.sleep(3)
for r in call("GET", f"/reviews/association/{noms['Terre Verte']}"):
    if r["collaborateurNom"] == "Yassine Amrani" and not r["signale"]:
        call("PUT", f"/reviews/{r['id']}/signaler", token=login("omar.chraibi@test.ma"))
        print("avis signalé : Yassine Amrani → Terre Verte")
