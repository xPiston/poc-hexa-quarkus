<div align="center">

# POC — Architecture hexagonale avec Quarkus

*Le même domaine métier, en Java, sans qu'une seule de ses classes porte une annotation*

![Quarkus](https://img.shields.io/badge/Quarkus-3.39-4695eb?style=flat-square&logo=quarkus&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-ed8b00?style=flat-square&logo=openjdk&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169e1?style=flat-square&logo=postgresql&logoColor=white)
![React](https://img.shields.io/badge/React-18-61dafb?style=flat-square&logo=react&logoColor=black)
![Flyway](https://img.shields.io/badge/Flyway-migrations-cc0200?style=flat-square&logo=flyway&logoColor=white)

[Pourquoi ce POC](#pourquoi-ce-poc) • [Stack](#stack) • [Lancer la démo](#lancer-la-démo) • [Tests](#tests) • [Organisation](#organisation)

</div>

Même projet que [la version Symfony](https://github.com/xPiston/poc-hexa-symfony) (elle-même portée
depuis une [version Laravel](https://github.com/xPiston/poc-hexa-laravel)), mais côté Java/Quarkus.
L'intérêt de l'exercice : le domaine et les use cases (`domain` et `application`) portent exactement
les mêmes règles métier que les versions PHP — machine à états, disponibilité, liste d'attente,
pénalité d'annulation — traduites en Java sans qu'aucune ligne n'emprunte au framework. Seuls les
adapters diffèrent : Hibernate/JPA à la place de Doctrine, ressources JAX-RS et commandes Picocli
côté adapters entrants, et une composition root CDI (`CompositionRoot`) pour brancher les ports sur
leurs implémentations.

## Pourquoi ce POC

**Le métier ne sait pas quel framework l'entoure.** C'est le but de l'architecture hexagonale, et le
fait de le faire tourner à l'identique sous trois piles techniques (Laravel, Symfony, Quarkus) le
montre bien. Le domaine, les use cases et les services de domaine restent de simples classes Java
sans la moindre annotation framework ; seuls les adapters d'infrastructure et les points d'entrée
(ressources JAX-RS, commandes CLI) portent des annotations CDI/Quarkus, car ce sont eux les endroits
légitimes où l'infrastructure a le droit de se montrer.

**Le branchement tient dans un seul fichier.** `infrastructure/config/CompositionRoot.java` est le
seul endroit qui sait quelle implémentation se cache derrière quel port — l'équivalent du
`config/services.yaml` côté Symfony.

**Un seul jar, deux adapters entrants.** Sans argument, `fr.dllv.booking.Main` démarre le serveur
HTTP ; avec un argument (`booking:create`, `booking:expire-pending`), il exécute la commande puis
quitte. Exactement comme le même exécutable PHP sert `php-fpm` et le scheduler dans le
docker-compose Symfony.

> [!TIP]
> Le test qui résume le POC : le domaine et les use cases se testent sans base, sans serveur et sans
> conteneur Quarkus démarré. C'est le bénéfice le plus concret de l'architecture, et il se mesure à
> chaque exécution.

## Stack

| Composant | Version / choix |
| --- | --- |
| Langage | Java 21 |
| Framework | [Quarkus](https://quarkus.io) 3.39 |
| Base | PostgreSQL |
| ORM | Hibernate ORM (JPA) + Flyway |
| Console | Picocli |
| Front | React 18 + Vite + Tailwind (même frontend que les versions PHP) |
| Tests | JUnit 5 + AssertJ + REST Assured |
| Déploiement | Docker Compose |

## Lancer la démo

```bash
docker compose up --build
```

| Service | URL |
| --- | --- |
| API | http://localhost:8090 |
| Front | http://localhost:5175 |
| Mails (Mailpit) | http://localhost:8027 |

Comptes de démo (mot de passe `password`) : `alice@booking.test`, `bob@booking.test`,
`carol@booking.test`.

Pas d'`entrypoint.sh` ici : les migrations (Flyway) et le seed de démo (`DemoDataSeeder`, exécuté
uniquement si `booking.bootstrap-db=true` — désactivé sur le conteneur `scheduler`) tournent
automatiquement au démarrage de l'application.

> [!TIP]
> Les ports sont décalés par rapport aux versions Laravel/Symfony pour pouvoir lancer plusieurs
> implémentations en même temps. Ils se règlent dans `docker-compose.yml`.

### Ce qu'il faut regarder dans la démo

1. Connectez-vous avec Alice et ouvrez le planning de la **Salle Everest** : demain, de 11 h à 12 h,
   est occupé.
2. Cliquez dessus. La ressource est complète, donc l'application propose la **liste d'attente** au
   lieu d'afficher une erreur.
3. Bob est déjà en liste d'attente sur ce créneau (c'est le jeu de données de démonstration).
4. Annulez la réservation d'Alice de 11 h : elle est à moins de 24 h, donc **annulée avec pénalité**,
   et Bob est **promu et notifié** dans la même opération. Le mail est visible dans Mailpit.

## Développement local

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

| Niveau | Où | Ce qu'il touche |
| --- | --- | --- |
| Domaine | `domain/**` | Rien : aucun framework démarré. |
| Use cases | `application/**` | Des adapters en mémoire. |
| Intégration | `infrastructure/persistence/jpa/JpaBookingRepositoryTest` | Un vrai PostgreSQL (`@QuarkusTest` + `@TestTransaction`, rollback automatique entre tests). |
| API | `ui/http/BookingApiTest` | Le contrat REST de bout en bout (`@QuarkusTest` + REST Assured). |

Les deux premiers niveaux sont l'équivalent de `test:domain` / `test:application` côté Symfony.

## Organisation

```text
src/main/java/fr/dllv/booking/
  domain/          métier pur (repris des versions Laravel/Symfony)
  application/     use cases (repris des versions Laravel/Symfony)
  infrastructure/  adapters sortants (JPA, mailer, horloge, sécurité) + composition root
  ui/              adapters entrants (ressources JAX-RS, commandes Picocli)
```

Le seul fichier qui relie les ports (interfaces du domaine) à leurs implémentations est
`infrastructure/config/CompositionRoot.java` — l'équivalent du `config/services.yaml` côté
Symfony / `DomainServiceProvider` côté Laravel.

Deux adapters entrants exposent les mêmes use cases : l'API HTTP (`ui/http`) et la CLI Picocli
(`ui/console`), toutes deux servies par le même jar.

## Les autres versions

Le même projet, porté sur d'autres piles techniques. Le domaine et les use cases sont les mêmes
partout ; seuls les adapters changent.

| Version | Dépôt |
| --- | --- |
| Laravel | [poc-hexa-laravel](https://github.com/xPiston/poc-hexa-laravel) |
| Symfony | [poc-hexa-symfony](https://github.com/xPiston/poc-hexa-symfony) |
| Go | [poc-hexa-go](https://github.com/xPiston/poc-hexa-go) |
| AdonisJS | [poc-hexa-adonis](https://github.com/xPiston/poc-hexa-adonis) |
| Laravel for Rust | [poc-hexa-laravel-rust](https://github.com/xPiston/poc-hexa-laravel-rust) |

Et une variante qui change l'architecture au lieu du langage :
[poc-tomato-quarkus](https://github.com/xPiston/poc-tomato-quarkus) — mêmes règles métier, même
stack, mais rangées selon la [tomato architecture](https://tomato-architecture.github.io/). C'est la
comparaison la plus directe avec ce dépôt.
