# api 이미지 (ADR-0013 결정 6·10·14). 빌드는 CI가 linux/amd64로 한다.

# ---- 1단계: 빌드 (JDK + 저장소의 Gradle wrapper) ----
FROM eclipse-temurin:25.0.5.1_2-jdk-noble AS build
WORKDIR /src

# 부품 목록만 먼저 복사한다. 이 파일들이 그대로면 아래 "받기" 층을 다시 쓴다 (web.Dockerfile의 npm ci와 같은 이유, #100)
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle

# 받기: 빈 앱으로 bootJar를 한 번 돌려 Gradle과 라이브러리를 모두 받아 둔다
# (gradle dependencies는 목록(pom)만 받고 jar는 받지 않아서 쓰지 않는다)
RUN mkdir -p src/main/java \
    && echo 'class Empty { public static void main(String[] args) {} }' > src/main/java/Empty.java \
    && ./gradlew bootJar --no-daemon \
    && rm -r src build

COPY src ./src

# 테스트는 CI가 이미 돌렸으므로 실행 jar만 만든다 (이름은 build.gradle에서 application.jar로 고정)
# --offline: 위 층에 없는 부품이 있으면 몰래 받지 않고 여기서 실패한다
RUN ./gradlew bootJar --no-daemon --offline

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