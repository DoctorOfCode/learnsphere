# Stage 1: Build WAR artifact with Maven and Java 17
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# Stage 2: Hardened non-root Apache Tomcat 10.1 runtime
FROM tomcat:10.1-jdk17-temurin

RUN rm -rf /usr/local/tomcat/webapps/* \
    && groupadd -r -g 10001 learnsphere \
    && useradd -r -u 10001 -g learnsphere learnsphere \
    && sed -i 's/<\/Host>/<Valve className="org.apache.catalina.valves.ErrorReportValve" showReport="false" showServerInfo="false" \/><\/Host>/' /usr/local/tomcat/conf/server.xml \
    && chown -R learnsphere:learnsphere /usr/local/tomcat/webapps /usr/local/tomcat/logs /usr/local/tomcat/temp /usr/local/tomcat/work /usr/local/tomcat/conf

COPY --from=build --chown=learnsphere:learnsphere /workspace/target/learnsphere.war /usr/local/tomcat/webapps/ROOT.war

USER learnsphere
EXPOSE 8080
CMD ["catalina.sh", "run"]
