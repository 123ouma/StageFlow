# Etape 1 : compilation du projet
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Les dependances sont mises en cache tant que pom.xml ne change pas
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
# Les tests ont besoin de PostgreSQL : ils sont lances avant, avec mvnw test
RUN mvn -B clean package -DskipTests

# Etape 2 : image d'execution (JRE uniquement, sans Maven ni code source)
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN useradd --system stageflow
USER stageflow

COPY --from=build /app/target/stageflow-*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
