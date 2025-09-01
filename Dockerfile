FROM ubuntu:22.04

RUN apt update && apt upgrade -y

RUN DEBIAN_FRONTEND=noninteractive TZ=Asia/Kolkata apt-get -y install tzdata

ENV TZ="Asia/Calcutta"

RUN apt install -y openjdk-19-jre openjdk-19-jdk
COPY target/inboundemailadapter-0.0.1-SNAPSHOT.jar  app.jar 
ENTRYPOINT ["java", "-jar", "app.jar"]
