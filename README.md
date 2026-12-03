# Documentation & Tests de l'API GraphQL — `banque-service`

Ce document présente les requêtes et mutations GraphQL disponibles dans le service **banque-service**, accompagnées de leurs explications, exemples de réponses et captures d'exécution dans GraphiQL.

---

## Requête 1 : Récupérer tous les comptes

Cette requête permet de récupérer la liste de tous les comptes enregistrés dans la base de données.

```graphql
query {
    allComptes {
        id
        solde
        dateCreation
        type
    }
}
```

![Exécution de la requête allComptes](images/1_1.png)

### Explication

- Le mot-clé `query` est utilisé pour exécuter une requête GraphQL.
- Le champ `allComptes` correspond à la méthode `allComptes()` définie dans le contrôleur GraphQL (`CompteControllerGraphQL`).
- Les champs `id`, `solde`, `dateCreation` et `type` sont les données demandées pour chaque compte.

### Exemple de réponse

```json
{
    "data": {
        "allComptes": [
            {
                "id": 1,
                "solde": 1500.0,
                "dateCreation": "2024-11-18",
                "type": "COURANT"
            },
            {
                "id": 2,
                "solde": 3000.0,
                "dateCreation": "2024-11-17",
                "type": "EPARGNE"
            }
        ]
    }
}
```

---

## Requête 2 : Récupérer un compte par identifiant (`id`)

Cette requête permet de récupérer un compte spécifique en utilisant son `id`.

```graphql
query {
    compteById(id: 1) {
        id
        solde
        dateCreation
        type
    }
}
```

![Exécution de la requête compteById](images/2_2.png)

### Explication

- Le champ `compteById` prend un argument `id`.
- Cet argument est utilisé pour rechercher un compte spécifique dans la base de données.
- Les champs demandés (`id`, `solde`, `dateCreation`, `type`) sont retournés pour le compte correspondant.

### Exemple de réponse

```json
{
    "data": {
        "compteById": {
            "id": 1,
            "solde": 1500.0,
            "dateCreation": "2024-11-18",
            "type": "COURANT"
        }
    }
}
```

### En cas d'erreur

Si l'identifiant ne correspond à aucun compte, le gestionnaire d'exceptions (`GraphQLExceptionHandler`) renvoie une erreur GraphQL structurée :

```json
{
    "errors": [
        {
            "message": "Compte 42 not found",
            "locations": [
                {
                    "line": 2,
                    "column": 5
                }
            ],
            "path": ["compteById"],
            "extensions": {
                "classification": "NOT_FOUND"
            }
        }
    ],
    "data": {
        "compteById": null
    }
}
```

---

## Requête avec paramètre

Une requête GraphQL peut inclure des paramètres dynamiques (variables) pour faciliter la recherche ou le filtrage des données.

```graphql
query($id: ID) {
    compteById(id: $id) {
        id
        type
    }
}
```

- `$id` est une variable passée comme paramètre à la requête.
- `compteById` est le champ correspondant à la méthode définie dans le contrôleur GraphQL.
- Les champs demandés (`id`, `type`) sont ceux à retourner pour le compte identifié.

### Exemple d'exécution avec GraphiQL

Dans l'interface GraphiQL, saisir la requête suivante :

```graphql
query($id: ID) {
    compteById(id: $id) {
        id
        type
    }
}
```

Passer la variable `$id` dans l'onglet **Variables** sous forme d'objet JSON :

```json
{
    "id": 1
}
```

### Exemple de réponse pour `id = 1`

```json
{
    "data": {
        "compteById": {
            "id": 1,
            "type": "COURANT"
        }
    }
}
```

![Exécution de la requête compteById avec variable](images/3_3.png)

> **Remarque sur la capture :** si la variable `$id` n'est pas renseignée dans l'onglet **Variables** (elle vaut alors `null`), `compteRepository.findById(null)` lève une erreur (`"The given id must not be null"`), interceptée par `GraphQLExceptionHandler`.

### Explication des étapes

- La requête utilise une variable (`$id`) pour rendre l'appel plus flexible.
- Dans GraphiQL, les variables sont définies sous forme de JSON dans l'onglet dédié **Variables** sous l'éditeur de requête.
- Lors de l'exécution, la valeur de `$id` est injectée dans la requête pour rechercher le compte correspondant.

### Avantages de l'utilisation des paramètres

- Permet de rendre les requêtes réutilisables sans modifier le code source.
- Simplifie les tests en passant différents paramètres sans changer la structure de la requête.
- Améliore la lisibilité et la modularité du code GraphQL.

---

## Mutation 1 : Ajouter un nouveau compte

Cette mutation permet de créer un nouveau compte dans la base de données.

```graphql
mutation {
    saveCompte(compte: {
        solde: 1500.0,
        dateCreation: "2024/11/18",
        type: COURANT
    }) {
        id
        solde
        type
    }
}
```

![Exécution de la mutation saveCompte](images/4_4.png)

### Explication

- Le mot-clé `mutation` est utilisé pour indiquer que cette opération modifie les données.
- Le champ `saveCompte` prend un objet de type `CompteRequest`.
- Les champs définis dans l'objet (`solde`, `dateCreation`, `type`) sont utilisés pour créer le compte.
- Les champs retournés (`id`, `solde`, `type`) permettent de vérifier que l'opération a réussi.

### Exemple de réponse

```json
{
    "data": {
        "saveCompte": {
            "id": 3,
            "solde": 1500.0,
            "type": "COURANT"
        }
    }
}
```

---

## Requête 3 : Calculer des statistiques sur les comptes

Cette requête permet d'obtenir des statistiques globales sur les soldes des comptes.

```graphql
query {
    totalSolde {
        count
        sum
        average
    }
}
```

### Explication

- Le champ `totalSolde` retourne un objet `SoldeStats` contenant des statistiques calculées sur tous les comptes.
- Les champs demandés incluent :
  - `count` : le nombre total de comptes.
  - `sum` : la somme totale des soldes.
  - `average` : la moyenne des soldes.

### Exemple de réponse

```json
{
    "data": {
        "totalSolde": {
            "count": 3,
            "sum": 6000.0,
            "average": 2000.0
        }
    }
}
```

---

## Résumé des tests

- La requête `allComptes` vérifie que tous les comptes sont correctement enregistrés et récupérables.
- La requête `compteById` permet de s'assurer qu'un compte spécifique peut être retrouvé à partir de son `id` (et qu'une erreur claire est retournée s'il est introuvable).
- La mutation `saveCompte` valide l'ajout ou la mise à jour des comptes.
- La requête `totalSolde` calcule des statistiques précises sur les soldes des comptes.

> **Remarque :** Ces tests permettent de valider le bon fonctionnement de l'API GraphQL et de garantir que les données sont correctement persistées, interrogées et exposées avec une gestion adaptée des erreurs.
