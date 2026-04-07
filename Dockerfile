# 使用 OpenJDK 17 的基础镜像
FROM openjdk:17-jdk-slim

# 设置工作目录
WORKDIR /app

# 将打包好的 JAR 文件复制到镜像中
# 注意：target/xxx.jar 需要改成你项目实际打包后的文件名
COPY target/zhnblog-0.0.1-SNAPSHOT.jar app.jar

# 暴露后端服务端口（默认8080）
EXPOSE 8080

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]