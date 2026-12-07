# Sprint 1 — auth-service

**Dates :** 4 au 7 décembre 2026
**Objectif :** un utilisateur peut créer un compte et se connecter ; le service tourne dans Docker et la CI le teste et publie son image.

## Sprint Review

| Story | Points | Statut | Livrable |
|---|---|---|---|
| US-13 Endpoint de santé | 1 | ✅ | `/actuator/health` avec état de la base, probes liveness/readiness |
| US-08 Inscription | 3 | ✅ | `POST /api/v1/auth/register`, bcrypt, email unique, erreurs Problem Details |
| US-09 Connexion et JWT | 3 | ✅ | `POST /api/v1/auth/login` (JWT HS256, 1 h), `GET /api/v1/auth/me` |
| US-11 Dockerfile multi-stage | 2 | ✅ | Image JRE alpine, utilisateur non-root, healthcheck, service ajouté au docker-compose |
| US-12 CI tests et image | 3 | ✅ | Tests Testcontainers dans la CI, image publiée sur GHCR (`latest` + `sha-xxxxxxx`) |
| US-10 Vérification du JWT par les autres services | 2 | ↪️ | Reportée au Sprint 2 : nécessite l'expense-service |

**Vélocité : 12 points sur 14 prévus.**

**Démo :** `docker compose up -d --build` démarre PostgreSQL, RabbitMQ et l'auth-service ; inscription, connexion et appel de `/me` avec le JWT fonctionnent de bout en bout. Après chaque fusion sur `main`, l'image testée est publiée automatiquement : `docker pull ghcr.io/sami-skandaji/expense-tracker-auth-service:latest`.

**Qualité :** 11 tests d'intégration (inscription, connexion, JWT, santé), exécutés sur une vraie base PostgreSQL 17 via Testcontainers.

## Rétrospective

### Ce qui a bien marché
- Les tests automatiques ont détecté une incohérence de message d'erreur avant qu'elle n'arrive dans `main`.
- Les bonnes pratiques de sécurité dès le départ : mots de passe hachés, message identique pour email inconnu ou mauvais mot de passe, protection contre les attaques temporelles, conteneur non-root, secrets en variables d'environnement.
- La lecture des logs (« Caused by ») a permis de diagnostiquer rapidement les erreurs.
- La chaîne complète est automatisée : du commit à l'image publiée, sans intervention manuelle.

### Ce qui a été difficile
- La configuration d'IntelliJ avec un projet dans WSL (Maven, JDK) a pris plus de temps que prévu.
- La taille de l'image (≈ 280 Mo) dépasse l'objectif de 250 Mo, fixé avant toute mesure.
- US-10 dépendait d'un service qui n'existait pas encore : la dépendance n'avait pas été repérée lors de la planification.

### Actions pour le prochain sprint
- Mesurer avant de fixer un critère chiffré, ou le formuler comme une cible à confirmer.
- Lors du Sprint Planning, identifier les dépendances entre services pour chaque story.
- Garder `./mvnw` comme référence pour compiler et tester, comme la CI.

## Améliorations ajoutées au backlog
- US-54 : JRE sur mesure avec jlink pour réduire la taille des images (Sprint 8).