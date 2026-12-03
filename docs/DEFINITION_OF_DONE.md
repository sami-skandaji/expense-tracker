# Definition of Done

Une user story est « Terminée » quand :

## Code
- [ ] Les critères d'acceptation de la story sont tous remplis
- [ ] Le code est sur une branche dédiée et fusionné dans `main` via une pull request
- [ ] La pull request a été relue (relecture personnelle + checklist)
- [ ] Aucun secret (mot de passe, clé) n'est présent dans le code

## Tests
- [ ] Des tests unitaires couvrent la nouvelle logique
- [ ] Tous les tests passent en local et dans la CI

## Ops
- [ ] Le Dockerfile du service est à jour et l'image se construit
- [ ] Le service démarre avec `docker compose up`
- [ ] Le pipeline CI est vert
- [ ] Un endpoint `/health` répond (pour les services backend)

## Documentation
- [ ] Le README ou la doc d'API est à jour si le comportement a changé
- [ ] Les nouvelles variables d'environnement sont ajoutées à `.env.example`
