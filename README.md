# POC — Architecture hexagonale avec Quarkus

Même projet que [la version Symfony](../poc-hexa-symfony) (elle-même portée depuis une
[version Laravel](https://github.com/xPiston/poc-hexa-laravel)), mais côté Java/Quarkus. L'intérêt de
l'exercice : le domaine et les use cases (`domain` et `application`) portent exactement les mêmes
règles métier que les versions PHP — machine à états, disponibilité, liste d'attente, pénalité
d'annulation — traduites en Java sans qu'aucune ligne n'emprunte au framework. Seuls les adapters
diffèrent : Hibernate/JPA à la place de Doctrine, ressources JAX-RS et commandes Picocli côté
adapters entrants, et une composition root CDI (`CompositionRoot`) pour brancher les ports sur
leurs implémentations.

Autrement dit, le métier ne sait pas quel framework l'entoure : c'est le but de l'architecture
hexagonale, et le fait de le faire tourner à l'identique sous trois piles techniques (Laravel,
Symfony, Quarkus) le montre bien.

## Stack

Quarkus 3.39, Java 21, Hibernate ORM (JPA) + Flyway, PostgreSQL, Picocli, React + Vite + Tailwind
(même frontend que les versions PHP), JUnit 5 + AssertJ + REST Assured, Docker.

## Lancer

```bash
docker compose up --build
```

- API : http://localhost:8090
- Front : http://localhost:5175
- Mails (Mailpit) : http://localhost:8027

Comptes de démo (mot de passe `password`) : `alice@booking.test`, `bob@booking.test`,
`carol@booking.test`.

Les ports sont décalés par rapport aux versions Laravel/Symfony pour pouvoir lancer plusieurs
implémentations en même temps. Ils se règlent dans `docker-compose.yml`.

Pas d'`entrypoint.sh` ici : les migrations (Flyway) et le seed de démo (`DemoDataSeeder`, exécuté
uniquement si `booking.bootstrap-db=true` — désactivé sur le conteneur `scheduler`) tournent
automatiquement au démarrage de l'application.

## Développement local (sans Docker)

```bash
./mvnw quarkus:dev
```

Quarkus provisionne automatiquement un PostgreSQL éphémère (Dev Services / Testcontainers) tant
qu'aucune URL de datasource n'est configurée en profil `dev` — inutile de lancer une base à la main.
Il faut en revanche Docker (ou un daemon compatible) disponible sur la machine.

## Tests

```bash
./mvnw test
```

Une seule commande fait tourner les quatre niveaux (Dev Services provisionne PostgreSQL pour les
tests d'intégration/API) :

- `domain/**` et `application/**` — domaine pur et use cases, adapters en mémoire, aucun framework
  démarré (équivalent de `test:domain` / `test:application` côté Symfony) ;
- `infrastructure/persistence/jpa/JpaBookingRepositoryTest` — repository JPA sur un vrai
  PostgreSQL (`@QuarkusTest` + `@TestTransaction`, rollback automatique entre tests) ;
- `ui/http/BookingApiTest` — contrat de l'API REST de bout en bout (`@QuarkusTest` + REST Assured).

## Organisation

```
src/main/java/fr/dllv/booking/
  domain/          métier pur (repris des versions Laravel/Symfony)
  application/     use cases (repris des versions Laravel/Symfony)
  infrastructure/  adapters sortants (JPA, mailer, horloge, sécurité) + composition root
  ui/              adapters entrants (ressources JAX-RS, commandes Picocli)
```

Le seul fichier qui relie les ports (interfaces du domaine) à leurs implémentations est
`infrastructure/config/CompositionRoot.java` — l'équivalent du `config/services.yaml` côté
Symfony / `DomainServiceProvider` côté Laravel. Le domaine, les use cases et les services de
domaine restent de simples classes Java sans la moindre annotation framework ; seuls les adapters
d'infrastructure et les points d'entrée (ressources JAX-RS, commandes CLI) portent des annotations
CDI/Quarkus, car ce sont eux les endroits légitimes où l'infrastructure a le droit de se montrer.

Deux adapters entrants exposent les mêmes use cases : l'API HTTP (`ui/http`) et la CLI Picocli
(`ui/console`), toutes deux servies par le même jar (`fr.dllv.booking.Main`) — sans argument il
démarre le serveur HTTP, avec un argument (`booking:create`, `booking:expire-pending`) il exécute
la commande puis quitte, exactement comme le même exécutable PHP sert `php-fpm` et le scheduler
dans le docker-compose Symfony.
