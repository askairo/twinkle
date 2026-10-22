FROM jdk17:bida

WORKDIR /home/work

ARG JAR_FILE=target/*.jar

COPY ${JAR_FILE} app.jar

EXPOSE 8080

# 设置环境变量 LANG
ENV LANG C.UTF-8


ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","--add-opens","java.base/java.lang=ALL-UNNAMED","-Xmx1024m","-Xms256m","-XX:+HeapDumpOnOutOfMemoryError","-jar","/home/work/app.jar"]