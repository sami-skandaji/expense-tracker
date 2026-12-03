#!/bin/bash
# Crée une base de données par microservice au premier démarrage de PostgreSQL.
set -e

for db in "$AUTH_DB_NAME" "$EXPENSE_DB_NAME" "$NOTIFICATION_DB_NAME"; do
  echo "Création de la base : $db"
  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres \
    -c "CREATE DATABASE \"$db\";"
done
