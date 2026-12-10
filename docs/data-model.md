# Modèle de données

## Principes

- **Une base par service** : aucun service ne lit la base d'un autre.
- **Pas de clé étrangère entre services** : `user_id` est stocké sans contrainte vers `users`, sa validité est garantie par le JWT.
- **Identifiants UUID** pour toutes les tables.
- **Montants en `DECIMAL(12,3)`** : le dinar tunisien a 3 décimales (millimes). Jamais de `float`.
- **Suppression logique** : `deleted_at` renseigné au lieu de supprimer la ligne.
- Toutes les tables ont `created_at`, `updated_at`, `deleted_at`, en UTC.

## auth-service — base `auth_db`

```mermaid
erDiagram
    USERS {
        uuid id PK
        string email UK
        string password_hash
        string display_name
        timestamp created_at
        timestamp updated_at
        timestamp deleted_at
    }
```

## expense-service — base `expense_db`

```mermaid
erDiagram
    CATEGORIES ||--o{ EXPENSES : classe
    CATEGORIES ||--o{ BUDGETS : limite
    CATEGORIES ||--o{ CATEGORIES : contient
    CATEGORIES {
        uuid id PK
        uuid user_id
        uuid parent_id FK
        string name
        string color
    }
    EXPENSES {
        uuid id PK
        uuid user_id
        uuid category_id FK
        decimal amount
        string currency
        date expense_date
        string description
        string merchant
        string payment_method
        boolean is_recurring
        string recurrence
    }
    INCOMES {
        uuid id PK
        uuid user_id
        decimal amount
        string currency
        date income_date
        string source
        string description
    }
    BUDGETS {
        uuid id PK
        uuid user_id
        uuid category_id FK
        date month
        decimal amount
    }
    SAVINGS_GOALS {
        uuid id PK
        uuid user_id
        date month
        decimal target_amount
    }
```

Contraintes :
- `categories` : deux niveaux maximum ; `parent_id` vide pour une catégorie principale, rempli pour une sous-catégorie ; nom unique (sans tenir compte des majuscules) pour un même utilisateur et un même parent ; supprimer une catégorie supprime ses sous-catégories ; aucune catégorie par défaut
- `budgets` : unique (`user_id`, `category_id`, `month`) ; `month` = 1er jour du mois
- `expenses.currency` et `incomes.currency` : `TND` par défaut
- `expenses.payment_method` : `cash`, `card`, `transfer`, `other`
- `expenses.recurrence` : `monthly`, `yearly` ou vide

## notification-service — base `notification_db`

```mermaid
erDiagram
    USER_CONTACTS {
        uuid user_id PK
        string email
    }
    SENT_ALERTS {
        uuid id PK
        uuid user_id
        uuid category_id
        date month
        int threshold
        timestamp sent_at
    }
```

Contraintes :
- `user_contacts` : copie locale alimentée par l'événement `user.registered`
- `sent_alerts` : unique (`user_id`, `category_id`, `month`, `threshold`) pour ne jamais envoyer deux fois la même alerte ; `threshold` vaut 80 ou 100
