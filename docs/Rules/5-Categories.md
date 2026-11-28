./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

tester GET /api/categories
==========================
GET http://localhost:8080/api/categories
{
"email": "owner.dev@example.com",
"password": "OwnerDev123!"
}
Résultat attendu : 200 ok
[
[
{
"id": "223dc4eb-c262-42fb-99e4-4cf349f66990",
"name": "Transport",
"type": "EXPENSE",
"active": true,
"system": true,
"createdAt": "2026-11-23T18:27:28"
},
{
"id": "2794f7dc-527d-4a6d-ad12-a96b179e282f",
"name": "Santé",
"type": "EXPENSE",
"active": true,
"system": true,
"createdAt": "2026-11-23T18:27:28"
},
{
"id": "31890b89-b6e8-459d-8608-d887c0e1e35a",
"name": "Autres dépenses",
"type": "EXPENSE",
"active": true,
"system": true,
"createdAt": "2026-11-23T18:27:28"
},
{
"id": "33cd1e5c-4bbd-49ce-a363-7eb3072a269e",
"name": "Salaire",
"type": "INCOME",
"active": true,
"system": true,
"createdAt": "2026-11-23T18:27:28"
},
{
"id": "4484ec3f-10c0-4630-98c1-2d3b1f6e7bcf",
"name": "Factures",
"type": "EXPENSE",
"active": true,
"system": true,
"createdAt": "2026-11-23T18:27:28"
},
{
"id": "6f858ac7-dbc2-4ed5-a13f-602dd30e3fd2",
"name": "Commerce",
"type": "INCOME",
"active": true,
"system": true,
"createdAt": "2026-11-23T18:27:28"
},
{
"id": "ac16b588-5ee7-4ac3-b4e7-314defa870f3",
"name": "Loisirs",
"type": "EXPENSE",
"active": true,
"system": true,
"createdAt": "2026-11-23T18:27:28"
},
{
"id": "b0654907-4611-4a68-b100-e228b4642926",
"name": "Autres revenus",
"type": "INCOME",
"active": true,
"system": true,
"createdAt": "2026-11-23T18:27:28"
},
{
"id": "b683b6b2-c849-4522-b3be-2d461dc232de",
"name": "Investissement",
"type": "INCOME",
"active": true,
"system": true,
"createdAt": "2026-11-23T18:27:28"
},
{
"id": "c4d841e9-0c95-4192-b2e2-84392f111441",
"name": "Éducation",
"type": "EXPENSE",
"active": true,
"system": true,
"createdAt": "2026-11-23T18:27:28"
},
{
"id": "d6c378d3-0465-442b-ae88-ea9af961be0b",
"name": "Alimentation",
"type": "EXPENSE",
"active": true,
"system": true,
"createdAt": "2026-11-23T18:27:28"
},
{
"id": "de53339c-757f-4cf1-bd5e-9e1927fb664f",
"name": "Logement",
"type": "EXPENSE",
"active": true,
"system": true,
"createdAt": "2026-11-23T18:27:28"
}
]
]

crée une catégorie personnalisée
================================
POST http://localhost:8080/api/categories
{
"name": "Restaurants",
"type": "EXPENSE"
}
Résultat attendu : 201 ok
[
{
"id": "4e88b864-6da2-4213-818f-93bf67913611",
"name": "Restaurants",
"type": "EXPENSE",
"active": true,
"system": false,
"createdAt": "2026-11-23T18:36:33.947141"
}
]