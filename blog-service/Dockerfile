# 基础镜像
FROM openjdk:17-jdk-slim

# 设置工作目录
WORKDIR /app

# 将 jar 包复制到容器中
COPY target/order-service.jar app.jar

# 启动命令
ENTRYPOINT ["java","-jar","app.jar"]
