# ---- Build stage ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /src

# Gradle wrapper 먼저 복사해 의존성 캐시 레이어 분리
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
RUN chmod +x gradlew && ./gradlew --no-daemon dependencies || true

# 소스 복사 후 빌드
COPY src ./src
RUN ./gradlew --no-daemon clean bootJar -x test

# ---- Runtime stage ----
FROM eclipse-temurin:21-jre
WORKDIR /app

# 비루트 사용자로 실행
RUN groupadd -r qms && useradd -r -g qms qms
COPY --from=build /src/build/libs/*.jar app.jar
USER qms

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
