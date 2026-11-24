Créer un compte bancaire
========================
POST http://localhost:8080/api/accounts
{
"name": "Compte principal",
"type": "BANK",
"currency": "BRL",
"initialBalance": 19.99
}
201 ok
[
{
"id": "7f6add47-beac-4799-a044-807e25664715",
"name": "Compte principal",
"type": "BANK",
"currency": "BRL",
"initialBalance": 19.99,
"currentBalance": 19.99,
"status": "ACTIVE",
"createdAt": "2026-11-23T18:03:30.2165003"
}
]

Tenant : Mon entreprise
├── Compte bancaire
├── Espèces
└── Épargne

Lister les comptes
==================
http://localhost:8080/api/accounts
200 ok
[
[
{
"id": "7f6add47-beac-4799-a044-807e25664715",
"name": "Compte principal",
"type": "BANK",
"currency": "BRL",
"initialBalance": 19.99,
"currentBalance": 19.99,
"status": "ACTIVE",
"createdAt": "2026-11-23T18:03:30"
}
]
]