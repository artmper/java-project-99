FROM gradle:9.8.2-jdk21

WORKDIR /java-project-99

COPY . .

RUN --mount=type=secret,id=SENTRY_AUTH_TOKEN,uid=1000,required=true \
    SENTRY_AUTH_TOKEN="$(cat /run/secrets/SENTRY_AUTH_TOKEN)" \
    ./gradlew assemble --no-daemon

CMD ["java", "-jar", "build/libs/app-0.0.1-SNAPSHOT.jar"]