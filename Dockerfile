FROM harbor.storage.com/obp/base/openjdk:8-jre-slim-buster

EXPOSE 8080

ARG JAR_FILE=target/stuff-exam-1.0.0-SHAPSHOT.jar
ARG INFO_VERSION=undefined

ENV INFO_VERSION=$INFO_VERSION

ADD ${JAR_FILE} stuff-exam.jar

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=80.0", "-jar","/stuff-exam.jar"]
