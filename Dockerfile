# 使用官方 OpenJDK 17 镜像作为基础镜像
FROM openjdk:17-jdk-slim

# 设置工作目录
WORKDIR /app

# 复制 Gradle 包装器文件
COPY gradle/ gradle/
COPY gradlew .
COPY gradle.properties .

# 复制构建文件
COPY build.gradle.kts .
COPY settings.gradle.kts .

# 复制源代码
COPY src/ src/

# 构建应用
RUN ./gradlew build --no-daemon

# 暴露端口
EXPOSE 8080

# 设置启动命令
CMD ["java", "-jar", "build/libs/xhs-oauth-server-1.0.0-all.jar"]