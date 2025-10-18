FROM openjdk:17-jdk-slim as builder

WORKDIR /app

COPY gradlew gradlew.bat ./
COPY gradle gradle
COPY build.gradle settings.gradle ./

RUN chmod +x gradlew

COPY src src
COPY logos src/main/resources/logos

RUN ./gradlew build -x test --no-daemon

FROM openjdk:17-jre-slim

WORKDIR /app

RUN groupadd -r payroll && useradd -r -g payroll payroll

RUN mkdir -p /tmp/payroll-pdfs && chown payroll:payroll /tmp/payroll-pdfs

COPY --from=builder /app/build/libs/*.jar app.jar

RUN chown payroll:payroll app.jar

USER payroll

EXPOSE 3000

HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD curl -f http://localhost:3000/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]