# api 이미지 (ADR-0013 결정 6·10·14). 빌드는 CI가 linux/amd64로 한다.

# ---- 1단계: 빌드 (JDK + 저장소의 Gradle wrapper) ----
FROM eclipse-temurin:25.0.5.1_2-jdk-noble AS build
WORKDIR /src

COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
COPY src ./src

# 테스트는 CI가 이미 돌렸으므로 실행 jar만 만든다 (이름은 build.gradle에서 application.jar로 고정)
RUN ./gradlew bootJar --no-daemon

# 라이브러리와 우리 코드를 층으로 나눠 푼다 (코드만 바뀐 배포는 얇은 층만 오간다)
RUN java -Djarmode=tools -jar build/libs/application.jar extract --layers --destination extracted

# ---- 2단계: 실행 (JRE만) ----
FROM eclipse-temurin:25.0.5.1_2-jre-noble

RUN useradd --system --uid 10001 --no-create-home damda
WORKDIR /app

# 자주 안 바뀌는 층부터 쌓는다. 파일은 root 소유로 두어 damda는 읽기만 한다
COPY --from=build /src/extracted/dependencies/ ./
COPY --from=build /src/extracted/spring-boot-loader/ ./
COPY --from=build /src/extracted/snapshot-dependencies/ ./
COPY --from=build /src/extracted/application/ ./

USER damda
EXPOSE 8080 8081

# exec 형식: java가 PID 1이 되어 docker stop의 SIGTERM을 직접 받는다 (우아한 종료)
ENTRYPOINT ["java", "-Duser.timezone=UTC", "-XX:MaxRAMPercentage=60", "-jar", "application.jar"]