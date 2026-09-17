# Image JVM du meme coeur hexagonal + adapters Quarkus. Pendant Quarkus du
# docker/php/Dockerfile Symfony : pas d'entrypoint.sh ici, Flyway (migrations)
# et le seed de demo (DemoDataSeeder) tournent automatiquement au demarrage.
#
# Construire (depuis la racine du projet, apres `mvn package`) :
#   docker build -f docker/quarkus/Dockerfile -t poc-hexa-quarkus .
#
# Lancer :
#   docker run -i --rm -p 8080:8080 poc-hexa-quarkus
#
# Adapter entrant CLI (meme jar, memes ports entrants) :
#   docker run -i --rm poc-hexa-quarkus booking:expire-pending

FROM registry.access.redhat.com/ubi9/openjdk-21-runtime:1.24

ENV LANGUAGE='en_US:en'

# Quatre couches distinctes : les libs (peu changeantes) restent en cache
# meme quand seul le code applicatif change.
COPY --chown=185 target/quarkus-app/lib/ /deployments/lib/
COPY --chown=185 target/quarkus-app/*.jar /deployments/
COPY --chown=185 target/quarkus-app/app/ /deployments/app/
COPY --chown=185 target/quarkus-app/quarkus/ /deployments/quarkus/

EXPOSE 8080
USER 185
ENV JAVA_OPTS_APPEND="-Dquarkus.http.host=0.0.0.0 -Djava.util.logging.manager=org.jboss.logmanager.LogManager"
ENV JAVA_APP_JAR="/deployments/quarkus-run.jar"

ENTRYPOINT [ "/opt/jboss/container/java/run/run-java.sh" ]
