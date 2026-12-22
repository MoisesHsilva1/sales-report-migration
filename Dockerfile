FROM azul-zulu:25.38-25.0.5.1-jdk-headless-debian13 AS build

WORKDIR /workspace

RUN apt-get update \
    && apt-get install --no-install-recommends -y curl unzip \
    && rm -rf /var/lib/apt/lists/*

COPY pom.xml .
COPY .mvn .mvn
COPY mvnw mvnw.cmd ./

RUN chmod +x mvnw
RUN ./mvnw -B dependency:go-offline

COPY src src

RUN ./mvnw -B clean package

FROM azul-zulu:25.38-25.0.5.1-jre-headless-debian13

WORKDIR /app

RUN useradd --system --create-home --uid 1001 appuser

COPY --from=build /workspace/target/*.jar app.jar

USER appuser

EXPOSE 8080
\
HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
    CMD ["/bin/sh", "-c", "kill -0 1"]

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
