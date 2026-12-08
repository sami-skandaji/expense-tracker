# Expense Tracker - projet DevOps microservices
![CI](https://github.com/sami-skandaji/expense-tracker/actions/workflows/ci.yml/badge.svg)

## Lancer l'environnement local

Prérequis : Docker et Docker Compose.

```bash
cp .env.example .env        # puis remplacer les valeurs "change_me"
docker compose up -d        # démarre PostgreSQL et RabbitMQ
docker compose ps           # vérifie que les services sont "healthy"
```

La commande `docker compose up -d --build` construit et démarre aussi l'auth-service. Le fichier `.env` doit contenir un `JWT_SECRET` d'au moins 32 caractères (`openssl rand -base64 48`).
| Service | Adresse |
|---|---|
| PostgreSQL | `localhost:5432` (bases `auth_db`, `expense_db`, `notification_db`) |
| RabbitMQ (AMQP) | `localhost:5672` |
| RabbitMQ (interface web) | http://localhost:15672 |
| Auth service | http://localhost:8081 (santé : `/actuator/health`) |
| Expense service | http://localhost:8082 (santé : `/actuator/health`) |

Arrêter l'environnement : `docker compose down` (ajouter `-v` pour supprimer aussi les données).
