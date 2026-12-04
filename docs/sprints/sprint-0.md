# Sprint 0 — Cadrage et socle DevOps

**Dates :** 3 au 4 décembre 2026
**Objectif :** poser les fondations du projet avant d'écrire le code des microservices.

## Sprint Review

| Story | Points | Statut | Livrable |
|---|---|---|---|
| US-01 Monorepo structuré | 1 | ✅ | Repo public, `main` protégée par un ruleset |
| US-02 Tableau GitHub Projects | 1 | ✅ | Board avec champ Sprint, issues liées |
| US-03 Definition of Done | 1 | ✅ | `docs/DEFINITION_OF_DONE.md` |
| US-04 Modèle de données et événements | 2 | ✅ | `docs/data-model.md`, `docs/events.md` |
| US-05 Contrats d'API OpenAPI | 3 | ✅ | `docs/api/` (OpenAPI 3.1, 24 routes) |
| US-06 docker-compose | 2 | ✅ | PostgreSQL (3 bases) + RabbitMQ en une commande |
| US-07 Pipeline CI | 3 | ✅ | GitHub Actions : lint, validation OpenAPI, test d'infrastructure |

**Vélocité : 13 points sur 13 prévus.**

**Démo :** `docker compose up -d` démarre l'environnement complet ; chaque pull request est validée automatiquement par la CI et ne peut pas être fusionnée si elle est rouge.

## Rétrospective

### Ce qui a bien marché
- Concevoir avant de coder (architecture, modèle de données, contrats d'API) : les décisions sont claires et documentées.
- Le cycle complet issue → branche → PR → CI → merge est en place dès le premier sprint.
- Le test d'infrastructure dans la CI vérifie automatiquement que l'environnement démarre.

### Ce qui a été difficile
- Commandes Linux tapées dans l'invite Windows (cmd) : passage à WSL2 / Ubuntu.
- Longs blocs collés dans le terminal qui se sont interrompus et ont corrompu un fichier (`docker-compose.yml`).
- Fautes de frappe dans les chemins, et difficulté à retrouver les fichiers du projet depuis Windows.
- Un fichier copié depuis le disque Windows est arrivé avec des permissions d'exécution.

### Actions pour le prochain sprint
- Travailler uniquement dans le terminal Ubuntu (WSL2).
- Créer et modifier les fichiers longs dans VS Code plutôt que de les coller dans le terminal ; utiliser la touche Tab pour compléter les chemins.
- Relire `git status` avant chaque commit (fichiers inattendus, permissions, `.env`).
- Lancer en local les mêmes vérifications que la CI avant de pousser.

## Objectif du Sprint 1

Développer l'**auth-service** en Spring Boot : inscription, connexion avec JWT, Dockerfile multi-stage, tests et image publiée par la CI.