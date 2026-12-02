# ---- Build ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# Baixa as dependências antes de copiar o código para aproveitar o cache.
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

COPY src src
RUN ./mvnw -B -q package -DskipTests

# ---- Runtime ----
FROM eclipse-temurin:21-jre
WORKDIR /app

ENV TZ=America/Sao_Paulo \
    SPRING_PROFILES_ACTIVE=prod

RUN groupadd --system app && useradd --system --gid app app
USER app

COPY --from=build /workspace/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
