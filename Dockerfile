# ---------- build stage: compile the WAR with Maven ----------
FROM maven:3.9-eclipse-temurin-21-alpine AS build

WORKDIR /build

COPY pom.xml ./
RUN mvn -B -q -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -B -q package

# ---------- runtime stage: Apache Tomcat on Alpine ----------
FROM eclipse-temurin:21-jre-alpine

ENV TOMCAT_VERSION=10.1.62 \
    CATALINA_HOME=/opt/tomcat \
    CATALINA_BASE=/opt/tomcat \
    PORT=8080 \
    LANG=C.UTF-8

RUN echo "os-refresh 2026-12-03" \
 && apk upgrade --no-cache \
 && apk add --no-cache curl tar \
 && mkdir -p /opt/tomcat \
 && curl -fsSL "https://archive.apache.org/dist/tomcat/tomcat-10/v${TOMCAT_VERSION}/bin/apache-tomcat-${TOMCAT_VERSION}.tar.gz" -o /tmp/tomcat.tgz \
 && tar -xzf /tmp/tomcat.tgz -C /opt/tomcat --strip-components=1 \
 && rm -f /tmp/tomcat.tgz \
 && rm -rf /opt/tomcat/webapps/* /opt/tomcat/webapps/docs /opt/tomcat/webapps/examples \
           /opt/tomcat/webapps/host-manager /opt/tomcat/webapps/manager \
 && adduser -D -H -u 10001 nova \
 && chown -R nova:nova /opt/tomcat

COPY docker/server.xml /opt/tomcat/conf/server.xml
COPY --from=build --chown=nova:nova /build/target/ROOT.war /opt/tomcat/webapps/ROOT.war

USER nova
WORKDIR /opt/tomcat

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=25s --retries=3 \
  CMD curl -fsS "http://127.0.0.1:${PORT}/api/health" || exit 1

CMD ["sh", "-c", "exec java -Dfile.encoding=UTF-8 -XX:MaxRAMPercentage=70 -XX:+ExitOnOutOfMemoryError -Dport.http=${PORT} -cp /opt/tomcat/bin/bootstrap.jar:/opt/tomcat/bin/tomcat-juli.jar org.apache.catalina.startup.Bootstrap start"]
