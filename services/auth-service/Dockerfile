# syntax=docker/dockerfile:1

# ============================================================
# Étape 1 : build — JDK complet, compile l'application
# ============================================================
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace

# 1. On copie d'abord uniquement ce qui décrit les dépendances...
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# ...et on les télécharge. Tant que pom.xml ne change pas, Docker réutilise
# cette couche en cache : les builds suivants sont beaucoup plus rapides.
RUN --mount=type=cache,target=/root/.m2 ./mvnw dependency:go-offline -B

# 2. Puis le code source, et on construit le .jar.
#    Les tests ne sont pas lancés ici : c'est le rôle de la CI.
COPY src/ src/
RUN --mount=type=cache,target=/root/.m2 ./mvnw package -DskipTests -B \
    && cp target/auth-service-*.jar app.jar

# ============================================================
# Étape 2 : runtime — JRE seul, image finale légère
# ============================================================
FROM eclipse-temurin:21-jre-alpine

# Un utilisateur sans privilèges : jamais d'application en root
RUN addgroup -S app && adduser -S app -G app

WORKDIR /app
COPY --from=build /workspace/app.jar app.jar
USER app

# Java s'adapte à la mémoire allouée au conteneur
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0"

EXPOSE 8081

# Docker vérifie régulièrement que le service répond
HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
    CMD wget -qO- http://localhost:8081/actuator/health/liveness || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]