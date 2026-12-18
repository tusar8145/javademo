# Ei file app er Docker image banay. Duita dhap (multi-stage):
#  1) build: Maven + JDK diye jar banai
#  2) run:   shudhu JRE + jar (image choto hoy, Maven/source code thake na)

# ---------- 1) Build ----------
FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /app

COPY pom.xml .
COPY src src

# --mount=type=cache: Maven er download (.m2) mone rakhe, porer build e abar download kore na
# -DskipTests: test asol database chay, image banate test chalai na
RUN --mount=type=cache,target=/root/.m2 mvn -q package -DskipTests

# ---------- 2) Run ----------
FROM eclipse-temurin:27-jre
WORKDIR /app

COPY --from=build /app/target/demo-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
