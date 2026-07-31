# Kanban ESGI — architecture microservices

Application de gestion de tâches en kanban, générée avec JHipster 9.0.0 puis retouchée à la main.
Quatre applications Spring Boot et un registre de services :

| Application          | Rôle                                              | Port | Base PostgreSQL |
| -------------------- | ------------------------------------------------- | ---- | --------------- |
| `myApp`              | passerelle : front React, routage, comptes        | 8080 | 5432            |
| `tacheservice`       | Tache, TypeTache, Colonne — clients OpenFeign     | 8081 | 5433            |
| `developpeurservice` | Developpeur                                       | 8082 | 5434            |
| `projetservice`      | Projet                                            | 8083 | 5435            |
| `jhipster-registry`  | Eureka + Spring Cloud Config (conteneur Docker)   | 8761 | —               |

La découverte de services passe par **Netflix Eureka** (image `jhipster/jhipster-registry:v7.5.0`), le routage par
Spring Cloud Gateway, les appels inter-services par **OpenFeign** : à la création d'une tâche, `tacheservice`
vérifie auprès de `developpeurservice` et de `projetservice` que le développeur et le projet référencés
existent — le jeton JWT de l'appelant est relayé à chaque saut. Le secret JWT est partagé par les quatre
applications et servi par le registre (Spring Cloud Config).

Le détail de l'architecture est dans `ARCHITECTURE.docx` à la racine.

---

## Démarrage rapide

Prérequis : Java 21, Node 24, Docker en marche.

```bash
make install
make start
```

`make install` installe les dépendances npm de la passerelle (une seule fois). `make start` démarre le
registre Eureka puis les quatre applications ; chacune lance sa base PostgreSQL par Docker Compose au
démarrage. Compter une à deux minutes ; le message **`TOUT EST PRET`** s'affiche quand les quatre répondent.

> Le `Makefile` est écrit et vérifié **sous Windows** (recettes cmd/PowerShell). Sous Linux ou macOS,
> lancer directement : le registre avec `docker compose -f myApp/src/main/docker/services.yml up -d --wait`,
> puis `./mvnw spring-boot:run` dans chacun des quatre répertoires d'application.

| Adresse               | Quoi                                       |
| --------------------- | ------------------------------------------ |
| http://localhost:8080 | l'application complète (front + API)       |
| http://localhost:8761 | console Eureka (`admin`/`admin`)           |
| http://localhost:8081 | API tacheservice                           |
| http://localhost:8082 | API developpeurservice                     |
| http://localhost:8083 | API projetservice                          |

Comptes de démonstration **en développement** : `admin`/`admin` et `user`/`user`. Ils sont supprimés sous
contexte `prod` par un changelog Liquibase dédié — un déploiement réel doit provisionner son premier
administrateur autrement.

`make` seul affiche l'aide ; `make stop` libère tout (JVM, registre, bases) ; `make test` exécute les
quatre suites de tests (Docker requis, Testcontainers).

## Pièges connus

1. **Node 24 casse BrowserSync** (`make front`, mode watch uniquement). Le front échoue sur un laconique
   `AggregateError` : depuis Node 20, `autoSelectFamily` — actif par défaut — tente `::1` **et** `127.0.0.1` et emballe l'échec
   dans une erreur sans champ `.code`, que `portscanner` ne reconnaît pas. Neutralisé par
   `NODE_OPTIONS=--no-network-family-autoselection`, exporté par le Makefile.

2. **Les quatre bases PostgreSQL sont lancées par les applications elles-mêmes** (`spring-boot-docker-compose`).
   Si Docker ne tourne pas, chaque application échoue au démarrage avant même son enregistrement Eureka.

| Piège d'invocation sous Windows         | Symptôme                                    | Contournement                              |
| --------------------------------------- | ------------------------------------------- | ------------------------------------------ |
| les scripts npm appellent `./mvnw`      | `'.' n'est pas reconnu`                     | appeler `.\mvnw.cmd` directement           |
| PowerShell découpe les `-D` non quotés  | `Unknown lifecycle phase ".installnodenpm"` | quoter : `'-Dskip.npm'`                    |
| Git Bash + chemin contenant un espace   | `'C:\...\java\tp' n'est pas reconnu`        | passer par PowerShell                      |
| fichiers convertis en CRLF au clone     | des milliers d'erreurs prettier `Delete ␍`  | corrigé par `eol=lf` dans `.gitattributes` |

## Structure du dépôt

```
jhipster-jdl.jdl        le modèle : 4 applications, 5 entités, répartition par service
myApp/                  passerelle (React, Spring Cloud Gateway, comptes utilisateurs)
tacheservice/           microservice des tâches, types et colonnes + clients Feign
developpeurservice/     microservice des développeurs
projetservice/          microservice des projets
Makefile                démarrage, arrêt, tests, builds — cibles commentées
ARCHITECTURE.docx       rapport d'architecture : vues, annotations, sécurité, tests, exploitation
```

Chaque application garde son README JHipster généré (`myApp/README.md`, …) pour les commandes propres à
JHipster. Les cinq entités sont déclarées dans `jhipster-jdl.jdl` avec leur service propriétaire
(`microservice ... with ...`) : toute régénération (`jhipster jdl jhipster-jdl.jdl`) reproduit la même
répartition.
