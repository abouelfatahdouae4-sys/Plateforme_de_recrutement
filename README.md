# RecrutAsso — Plateforme intelligente de recrutement

Projet de Fin d'Année (PFA) — EMSI.

La plateforme met en relation des **associations** et des **collaborateurs** (bénévoles ou sous contrat).
L'intelligence artificielle analyse les CV, classe les profils, calcule un score de compatibilité avec
chaque offre, segmente les collaborateurs et classe les associations à partir des avis.

## Architecture

| Composant | Technologie | Port |
|---|---|---|
| `frontend` | React 18 + Vite, servi par Nginx | 3000 (Docker) / 5173 (dev) |
| `gateway-service` | Spring Cloud Gateway + vérification JWT | 8888 |
| `discovery-service` | Eureka Server | 8761 |
| `config-service` | Spring Cloud Config (dossier `config-repo`) | 9999 |
| `user-service` | Comptes, rôles, profils, émission des JWT | 8081 |
| `offre-service` | Offres bénévoles et sous contrat | 8082 |
| `candidature-service` | Candidatures (formulaire ou CV PDF), demandes spontanées | 8083 |
| `review-service` | Avis, modération, classement des associations | 8084 |
| `ai-service` | Python FastAPI + scikit-learn | 8000 |
| `mysql` | MySQL 8 (une base par service) | 3307 |

Le front-end n'appelle que la gateway. La gateway vérifie le jeton JWT puis transmet l'identité
de l'utilisateur aux microservices dans les en-têtes `X-User-Id`, `X-User-Role`, etc.
Les services communiquent entre eux avec OpenFeign (via Eureka) ; les appels au service IA sont
faits en arrière-plan (`@Async`) et protégés par un circuit breaker Resilience4j : si l'IA est
en panne, les candidatures et les avis sont quand même enregistrés.

## Lancer le projet

### Option 1 — Docker (recommandé)

Prérequis : Docker Desktop.

```bash
docker compose up --build
```

Le premier lancement prend plusieurs minutes (téléchargement des dépendances Maven et npm).

- Application : http://localhost:3000
- Eureka : http://localhost:8761
- Documentation de l'API IA : http://localhost:8000/docs

### Option 2 — En local (développement)

Prérequis : Java 21, Maven 3.9, Python 3.11+, Node.js 20.
Sans variable `DB_URL`, chaque service utilise une base H2 en mémoire : MySQL n'est pas nécessaire.

Lancez dans cet ordre, chacun dans un terminal :

```bash
cd discovery-service   && mvn spring-boot:run
cd config-service      && mvn spring-boot:run
cd user-service        && mvn spring-boot:run
cd offre-service       && mvn spring-boot:run
cd candidature-service && mvn spring-boot:run
cd review-service      && mvn spring-boot:run
cd gateway-service     && mvn spring-boot:run

cd ai-service && pip install -r requirements.txt && uvicorn app.main:app --port 8000

cd frontend && npm install && npm run dev      # http://localhost:5173
```

## Comptes et premier scénario de test

Un administrateur est créé au premier démarrage :

- e-mail : `admin@plateforme.ma`
- mot de passe : `admin123`

### Données de démonstration

Une fois la plateforme lancée : `python scripts/seed.py`. Le script crée 3 associations validées
(Enfance & Espoir, Terre Verte, Santé Pour Tous), 6 offres et 4 collaborateurs, tous avec le mot de
passe `test123` (ex. `contact@terre-verte.ma`, `amine.elfassi@test.ma`). Il peut être relancé sans risque.

Scénario complet :

1. Inscrivez une **association** (onglet « Je représente une association »).
2. Connectez-vous en **admin** → Administration → Associations → **Valider**.
3. Reconnectez-vous avec l'association (le jeton doit être renouvelé après la validation) → Espace association → **Publier une offre** avec des compétences recherchées.
4. Inscrivez un **collaborateur**, ouvrez l'offre et postulez en déposant un CV PDF (exemple : `ai-service/data/cv_exemple.pdf`).
5. Quelques secondes plus tard, la candidature affiche le domaine détecté par l'IA et le score de compatibilité.
6. Côté association : **Accepter** la candidature.
7. Côté collaborateur : page de l'association → **Donner mon avis**. Le sentiment est analysé et le classement est mis à jour.
8. Côté admin : **Segmentation IA** → Lancer la segmentation → Enregistrer les segments.

## Points d'accès principaux (via la gateway)

| Méthode | Chemin | Rôle |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | public |
| GET / PUT | `/api/users/me` | connecté |
| GET | `/api/users/associations` | public |
| PUT | `/api/users/associations/{id}/valider` | ADMIN |
| GET | `/api/offres?type=&ville=&domaine=&q=` | public |
| POST / PUT | `/api/offres`, `/api/offres/{id}`, `/api/offres/{id}/cloturer` | ASSOCIATION |
| POST | `/api/candidatures/formulaire`, `/api/candidatures/cv` | COLLABORATEUR |
| GET | `/api/candidatures/mes-candidatures` | COLLABORATEUR |
| GET / PUT | `/api/candidatures/recues`, `/api/candidatures/{id}/statut` | ASSOCIATION |
| POST | `/api/reviews` | COLLABORATEUR (candidature acceptée) |
| GET | `/api/reviews/classement`, `/api/reviews/association/{id}` | public |
| GET / PUT | `/api/reviews/signales`, `/api/reviews/{id}/moderer` | ADMIN |
| POST | `/api/ai/segment` | ADMIN |

## Service IA

| Endpoint | Rôle | Méthode |
|---|---|---|
| `POST /cv/analyze` | extraction du texte d'un CV PDF, compétences, expérience, domaine | pdfplumber + dictionnaire de compétences + classifieur |
| `POST /cv/analyze-text` | même analyse sur un texte | idem |
| `POST /match` | score offre ↔ profil (0-100) | 60 % recouvrement des compétences + 40 % similarité cosinus TF-IDF |
| `POST /sentiment` | positif / neutre / négatif | lexique FR/EN/darija + note (ou modèle entraîné) |
| `POST /segment` | segments de collaborateurs | K-Means, k choisi par le score de silhouette |

Tests : `cd ai-service && python -m pytest tests -q`

### Entraîner les modèles

Classification des CV, avec le dataset Kaggle « Resume Dataset » (snehaanbhawal/resume-dataset) :

```bash
cd ai-service
# placer Resume.csv dans data/
python -m train.train_cv_classifier --csv data/Resume.csv
```

Le modèle `models/cv_classifier.joblib` est chargé automatiquement au redémarrage du service.
Sans modèle, le domaine est déduit des compétences trouvées dans le CV.

Sentiment : `python -m train.train_sentiment --csv <votre_fichier.csv>` (colonnes `texte`, `label`).
Le fichier `data/avis_exemple.csv` montre seulement le format : il est trop petit pour un bon modèle.

### Formule de classement des associations

```
Note bayésienne      = (C × m + somme des notes) / (C + n)
Sentiment bayésien   = (C × s + somme des sentiments) / (C + n)
Score                = 100 × (0,7 × Note bayésienne / 5 + 0,3 × Sentiment bayésien)
```

n = nombre d'avis de l'association, m et s = note et sentiment moyens de la plateforme
(sentiment d'un avis entre 0 et 1), C = 10. La correction bayésienne est appliquée aux deux
critères : une association avec un seul avis 5/5 ne passe pas devant une association
qui a 12 très bons avis.
Les paramètres sont modifiables dans `config-repo/application.yml`.

## Choix d'implémentation par rapport au cahier des charges

- **Authentification** : JWT émis par `user-service` et vérifié par la gateway (option « Spring Security + JWT » du cahier des charges), au lieu de Keycloak.
- **Traitement asynchrone** : `@Async` + circuit breaker Resilience4j au lieu de Kafka. Le comportement attendu est le même (l'utilisateur n'attend pas l'IA, et une panne de l'IA ne bloque rien). Kafka reste une évolution prévue.
- **Stockage des CV** : volume Docker `cv-data` au lieu de MinIO.
- **Déploiement** : Docker Compose ; les mêmes images peuvent être déployées sur Kubernetes.
