# Événements RabbitMQ

Les services communiquent de façon asynchrone via RabbitMQ.
Un producteur publie un événement sans savoir qui le consomme : on peut ajouter un consommateur (ex. le futur insights-service) sans modifier le producteur.

## Enveloppe commune

Tous les messages ont la même structure :

```json
{
  "event_id": "b3f1c2e4-5a6d-4e7f-8a9b-0c1d2e3f4a5b",
  "event_type": "expense.created",
  "version": 1,
  "occurred_at": "2026-12-03T14:30:00Z",
  "producer": "expense-service",
  "data": { }
}
```

| Champ | Rôle |
|---|---|
| `event_id` | UUID unique : permet d'ignorer un message reçu deux fois |
| `event_type` | type d'événement, au format `entité.action` |
| `version` | version du format de `data` : on l'incrémente si le format change |
| `occurred_at` | date de l'événement, en UTC |
| `producer` | service qui a publié l'événement |
| `data` | contenu **complet** de l'objet concerné |

## Liste des événements

| Événement | Producteur | Consommateur(s) | Utilité |
|---|---|---|---|
| `user.registered` | auth-service | notification-service | garder une copie locale de l'email |
| `expense.created` / `expense.updated` / `expense.deleted` | expense-service | futur insights-service | historique pour statistiques et IA |
| `income.created` / `income.updated` / `income.deleted` | expense-service | futur insights-service | calcul de l'épargne |
| `budget.threshold_reached` | expense-service | notification-service | envoi d'une alerte à 80 % ou 100 % du budget |

## Exemples de `data`

### `user.registered`

```json
{ "user_id": "uuid", "email": "user@example.com", "display_name": "Sami" }
```

### `expense.created`

```json
{
  "id": "uuid",
  "user_id": "uuid",
  "category_id": "uuid",
  "amount": "12.500",
  "currency": "TND",
  "expense_date": "2026-12-03",
  "description": "Café",
  "merchant": "Café du coin",
  "payment_method": "cash",
  "is_recurring": false,
  "recurrence": null
}
```

Les montants sont envoyés en **chaîne de caractères** pour ne perdre aucune décimale.

### `budget.threshold_reached`

```json
{
  "user_id": "uuid",
  "category_id": "uuid",
  "category_name": "Cafés",
  "month": "2026-12-01",
  "threshold": 80,
  "spent": "80.000",
  "budget": "100.000"
}
```

## Responsabilités

C'est l'**expense-service** qui détecte un dépassement de budget, car il possède les dépenses et les budgets.
Le notification-service se contente d'envoyer l'alerte et d'éviter les doublons (table `sent_alerts`).
