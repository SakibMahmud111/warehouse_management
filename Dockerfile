FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -Dmaven.test.skip=true clean package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

ENV ML_PYTHON_ENABLED=false
ENV SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE=4
ENV SPRING_DATASOURCE_HIKARI_MINIMUM_IDLE=0
ENV SERVER_SERVLET_SESSION_COOKIE_SECURE=true
ENV SERVER_TOMCAT_USE_RELATIVE_REDIRECTS=true

EXPOSE 10000

CMD ["sh", "-c", "exec java -Xmx240m -XX:ActiveProcessorCount=2 -jar app.jar --server.port=${PORT:-10000}"]
