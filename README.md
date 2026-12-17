# TP 18 : Service gRPC avec Spring Boot

Service gRPC de gestion de comptes bancaires (Spring Boot 3.2, gRPC 1.53, JPA + H2).

## Structure

```
src/main/proto/CompteService.proto                 Contrat gRPC (étape 2)
src/main/java/ma/projet/grpc/
  GrpcCompteApplication.java                       Point d'entrée
  controllers/CompteServiceImpl.java               Service gRPC (@GrpcService)
  services/CompteService.java                      Couche Service
  repositories/CompteRepository.java               Couche Repository (Spring Data JPA)
  entities/Compte.java                             Entité JPA
src/main/resources/application.properties          Port gRPC 9090 + H2
src/test/java/.../CompteServiceGrpcTest.java       Test de bout en bout avec un client gRPC
```

Les classes du package `ma.projet.grpc.stubs` sont générées par Maven dans `target/generated-sources/protobuf`.

## Lancer

JDK 20 ou plus requis (`JAVA_HOME` doit pointer dessus) :

```bash
mvn spring-boot:run      # démarre le serveur gRPC sur localhost:9090
mvn test                 # lance le test de bout en bout
```

Console H2 : http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:testdb`, utilisateur `sa`).

## Tester avec BloomRPC

1. **File > Import Protobuf** : choisir `src/main/proto/CompteService.proto`.
2. Adresse du serveur : `localhost:9090`.
3. Exemples de requêtes :

**SaveCompte**
```json
{ "compte": { "solde": 1500.5, "dateCreation": "2026-12-17", "type": "EPARGNE" } }
```

**AllComptes** et **TotalSolde**
```json
{}
```

**CompteById** (id renvoyé par SaveCompte)
```json
{ "id": "colle-ici-l-id-du-compte" }
```

Un id inconnu renvoie une erreur gRPC `NOT_FOUND`.
