"""Dictionnaire de compétences reconnues dans les CV et les offres.

Chaque entrée associe le nom affiché à ses variantes d'écriture (en minuscules,
sans accents). Le dictionnaire est volontairement simple : il peut être enrichi
sans toucher au reste du code.
"""

COMPETENCES = {
    # Informatique
    "Java": ["java"],
    "Spring Boot": ["spring boot", "springboot", "spring"],
    "Python": ["python"],
    "JavaScript": ["javascript", "js"],
    "React": ["react", "reactjs"],
    "Angular": ["angular"],
    "HTML/CSS": ["html", "css"],
    "SQL": ["sql", "mysql", "postgresql", "oracle"],
    "PHP": ["php", "laravel"],
    "Docker": ["docker", "kubernetes"],
    "Machine Learning": ["machine learning", "apprentissage automatique", "deep learning", "intelligence artificielle"],
    "Analyse de données": ["analyse de donnees", "data analysis", "power bi", "excel", "tableau"],
    "Développement web": ["developpement web", "web development", "site web", "wordpress"],
    "Réseaux": ["reseau", "reseaux", "network", "cisco"],
    # Communication / marketing
    "Communication": ["communication"],
    "Réseaux sociaux": ["reseaux sociaux", "social media", "community manager", "instagram", "facebook"],
    "Marketing": ["marketing"],
    "Rédaction": ["redaction", "writing", "copywriting", "redacteur"],
    "Graphisme": ["graphisme", "design graphique", "photoshop", "illustrator", "canva", "graphic design"],
    "Photographie / vidéo": ["photographie", "photo", "video", "montage"],
    "Événementiel": ["evenementiel", "organisation d'evenements", "event planning", "evenements"],
    # Gestion
    "Gestion de projet": ["gestion de projet", "project management", "chef de projet", "scrum", "agile"],
    "Comptabilité": ["comptabilite", "accounting", "comptable"],
    "Finance": ["finance", "financier", "budget"],
    "Ressources humaines": ["ressources humaines", "human resources", "recrutement", "rh"],
    "Collecte de fonds": ["collecte de fonds", "fundraising", "levee de fonds", "mecenat"],
    "Logistique": ["logistique", "logistics", "supply chain", "stock"],
    "Vente": ["vente", "sales", "commercial"],
    "Juridique": ["juridique", "droit", "legal", "avocat"],
    # Social / éducation / santé
    "Enseignement": ["enseignement", "teaching", "enseignant", "professeur", "teacher", "formateur"],
    "Soutien scolaire": ["soutien scolaire", "tutorat", "tutoring", "cours particuliers"],
    "Animation": ["animation", "animateur", "colonie", "encadrement d'enfants"],
    "Travail social": ["travail social", "social work", "assistante sociale", "accompagnement social"],
    "Santé": ["sante", "healthcare", "infirmier", "infirmiere", "medical", "soins", "nurse"],
    "Premiers secours": ["premiers secours", "first aid", "secourisme"],
    "Psychologie": ["psychologie", "psychology", "ecoute"],
    "Environnement": ["environnement", "environment", "ecologie", "developpement durable", "recyclage"],
    "Agriculture": ["agriculture", "agricole", "jardinage"],
    "Cuisine": ["cuisine", "chef", "restauration", "cooking"],
    "Sport": ["sport", "fitness", "coach sportif", "entraineur"],
    # Langues
    "Arabe": ["arabe", "arabic"],
    "Français": ["francais", "french"],
    "Anglais": ["anglais", "english"],
    "Espagnol": ["espagnol", "spanish"],
    "Amazigh": ["amazigh", "tamazight"],
    # Savoir-être
    "Travail en équipe": ["travail en equipe", "teamwork", "esprit d'equipe"],
    "Leadership": ["leadership", "leader", "encadrement"],
}

# Domaine associatif déduit des compétences, quand aucun modèle n'est entraîné
DOMAINES_PAR_COMPETENCE = {
    "Informatique": ["Java", "Spring Boot", "Python", "JavaScript", "React", "Angular", "HTML/CSS", "SQL",
                     "PHP", "Docker", "Machine Learning", "Analyse de données", "Développement web", "Réseaux"],
    "Communication & marketing": ["Communication", "Réseaux sociaux", "Marketing", "Rédaction", "Graphisme",
                                  "Photographie / vidéo", "Événementiel"],
    "Gestion & finance": ["Gestion de projet", "Comptabilité", "Finance", "Ressources humaines",
                          "Collecte de fonds", "Logistique", "Vente", "Juridique"],
    "Éducation": ["Enseignement", "Soutien scolaire", "Animation"],
    "Social & santé": ["Travail social", "Santé", "Premiers secours", "Psychologie"],
    "Environnement": ["Environnement", "Agriculture"],
    "Sport & loisirs": ["Sport", "Cuisine"],
}

# Correspondance entre les 24 catégories du dataset Kaggle « Resume Dataset »
# et les domaines utiles aux associations (adaptation du dataset, section 5.2)
CATEGORIE_KAGGLE_VERS_DOMAINE = {
    "INFORMATION-TECHNOLOGY": "Informatique",
    "ENGINEERING": "Informatique",
    "DESIGNER": "Communication & marketing",
    "DIGITAL-MEDIA": "Communication & marketing",
    "PUBLIC-RELATIONS": "Communication & marketing",
    "ARTS": "Communication & marketing",
    "HR": "Gestion & finance",
    "BUSINESS-DEVELOPMENT": "Gestion & finance",
    "FINANCE": "Gestion & finance",
    "ACCOUNTANT": "Gestion & finance",
    "BANKING": "Gestion & finance",
    "CONSULTANT": "Gestion & finance",
    "SALES": "Gestion & finance",
    "BPO": "Gestion & finance",
    "ADVOCATE": "Gestion & finance",
    "TEACHER": "Éducation",
    "HEALTHCARE": "Social & santé",
    "FITNESS": "Sport & loisirs",
    "CHEF": "Sport & loisirs",
    "AGRICULTURE": "Environnement",
    "CONSTRUCTION": "Logistique & technique",
    "AUTOMOBILE": "Logistique & technique",
    "AVIATION": "Logistique & technique",
    "APPAREL": "Logistique & technique",
}
