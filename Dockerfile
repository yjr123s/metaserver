FROM bladex/alpine-java:openjdk8-openj9_cn_slim

ENV TZ=Asia/Shanghai

RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

RUN mkdir -p /lowcode

WORKDIR /lowcode

EXPOSE 8080

ADD ./target/webmodule-1.0.0-repackage.jar ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

#CMD ["--spring.profiles.active=cn.granitech.test"]
