FROM harbor.cqwyp.edu.cn/library/alpine:3.19

LABEL maintainer="tanhong"

# 安装 JDK8 和 Tomcat 8.5
RUN apk add --no-cache openjdk8 && \
    wget -q http://192.168.20.90/docker/apache-tomcat-8.5.100.tar.gz -O /tmp/tomcat.tar.gz && \
    tar xzf /tmp/tomcat.tar.gz -C /opt && \
    mv /opt/apache-tomcat-8.5.100 /opt/tomcat && \
    rm -f /tmp/tomcat.tar.gz && \
    rm -rf /opt/tomcat/webapps/* /opt/tomcat/webapps.dist

ENV JAVA_HOME=/usr/lib/jvm/java-1.8-openjdk
ENV PATH="$JAVA_HOME/bin:$PATH"

# 复制 WAR 包
COPY target/java-web.war /opt/tomcat/webapps/ROOT.war

EXPOSE 8080

CMD ["/opt/tomcat/bin/catalina.sh", "run"]
