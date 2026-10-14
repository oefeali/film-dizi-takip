# syntax=docker/dockerfile:1.7
# Seans — çok aşamalı imaj: derleme (JDK) → çalışma (JRE, root olmayan kullanıcı).
#
#   docker build -t seans:2.0.0 .
#   docker run -d --name seans -p 127.0.0.1:8080:8080 -v seans-data:/data seans:2.0.0
#
# Not: konteyner içinde uygulama 0.0.0.0'da dinlemek zorundadır; ağa açıklığı "-p 127.0.0.1:8080:8080"
# ile yalnızca bu bilgisayara sınırlayın (bkz. docs/05-dagitim-ve-isletim.md).

FROM eclipse-temurin:25-jdk-jammy AS build
WORKDIR /src
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -ntp dependency:go-offline
COPY src/ src/
# Testler CI'da ayrı adımda koşar; imaj derlemesi yalnızca paketler.
RUN ./mvnw -B -ntp -DskipTests package && cp target/film-dizi-takip-*.jar /src/app.jar

FROM eclipse-temurin:25-jre-jammy
RUN groupadd --system seans && useradd --system --gid seans --home-dir /app --shell /usr/sbin/nologin seans \
    && mkdir -p /app /data && chown -R seans:seans /app /data
WORKDIR /app
COPY --from=build --chown=seans:seans /src/app.jar app.jar
USER seans

ENV SEANS_ADDRESS=0.0.0.0 \
    SEANS_DATA_DIR=/data \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -Dfile.encoding=UTF-8 -Duser.timezone=Europe/Istanbul"
VOLUME ["/data"]
EXPOSE 8080
# Sağlık denetimi: /actuator/health/liveness ve /actuator/health/readiness (orkestratör yapılandırmasında)
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
