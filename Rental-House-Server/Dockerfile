# 1. 基础镜像（轻量级 JDK 21）
FROM eclipse-temurin:21-jre-alpine

# 2. 设置容器内的工作目录
WORKDIR /usr/local/service/rental-house

# 3. 将 target 目录下的 jar 包复制到镜像中，并重命名为 app.jar
COPY rental-house-server.jar rental-house-server.jar

# 4. 声明容器运行时监听的端口（仅作文档说明，真正映射靠 -p）
EXPOSE 8001

# 5. 启动命令：限制 JVM 最大/初始堆内存为 128m
ENTRYPOINT ["java", "-Xmx128m", "-Xms128m", "-jar", "rental-house-server.jar"]

