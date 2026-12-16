# WireMock читает mappings и __files из src/test/resources относительно рабочей директории.
FROM maven:3.10.2-eclipse-temurin-17

WORKDIR /tests

COPY pom.xml .
RUN mvn -B -ntp dependency:resolve -DincludeScope=test dependency:resolve-plugins

COPY src ./src

ENTRYPOINT ["mvn", "-B", "-ntp"]
CMD ["test"]
