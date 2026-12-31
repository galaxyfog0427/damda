# damda (담다)

필요한 노션·PPT·PDF 템플릿을 골라 담아 가는 무료 템플릿 사이트다. **https://damda.dev** 에서 운영하고 있다.

[![CI](https://github.com/galaxyfog0427/damda/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/galaxyfog0427/damda/actions/workflows/ci.yml)
[![Deploy](https://github.com/galaxyfog0427/damda/actions/workflows/deploy.yml/badge.svg)](https://github.com/galaxyfog0427/damda/actions/workflows/deploy.yml)

## 왜 만들었나

처음 떠올린 주제는 홈쇼핑이었다. 연습용으로 끝내지 않고, 실제로 공개해 운영하는 서비스를 만들고 싶었다. 그런데 홈쇼핑의 핵심은 실제 돈이 오가는 결제이고, 개인이 결제를 받으려면 사업자 등록 같은 행정 절차가 필요했다. 그대로 만들면 데모로 끝날 것 같았다.

그래서 무료로 나눠 줄 수 있는 디지털 상품인 템플릿으로 주제를 바꿨다. 결제와 배송이 빠져 혼자 운영할 수 있는 크기가 됐고, 상품을 고르고 받아서 보관하는 커머스의 흐름은 설계에 남겼다. 수량을 정해 선착순으로 나눠 주는 기능도 계획하고 있어, 홈쇼핑에서 생기는 동시성 문제도 다룰 예정이다.

## 지금 되는 것과 다음

| 기능 | 상태 |
| --- | --- |
| 템플릿 목록과 상세, 카테고리·형식 필터, 제목 검색 | 운영 중 |
| 로그인 없이 받기 | 노션 링크와 파일 받기 API는 만듦, 화면은 만드는 중 (공개 전이라 잠가 둠) |
| 가입과 로그인, 내 라이브러리 | 만드는 중 (API 계약만 있음) |
| 수량과 기간을 정한 선착순 받기 | 계획 |

## 구성

![damda 배치 그림: 방문자는 HTTPS로 Nginx에 들어오고, Nginx가 Spring Boot로 넘긴다. Spring Boot는 MySQL과 Redis를 쓴다. main에 병합하면 GitHub Actions가 이미지를 만들어 서버에 배포한다. Better Stack이 서버 밖에서 감시하고 Slack으로 알린다.](docs/images/architecture.png)

| 영역 | 기술 |
| --- | --- |
| 백엔드 | Java 25, Spring Boot 4.1, Spring Security, JPA, QueryDSL, Flyway, MySQL 8.4, Redis 8.12 |
| 테스트 | JUnit, Testcontainers(MySQL·Redis), ArchUnit |
| 프론트엔드 | React 19, TypeScript, Vite |
| 운영 | NCP, Docker Compose, Nginx, GitHub Actions, GHCR, Tailscale, Better Stack |

## 이렇게 만들었다

- **목록은 많아야 쿼리 두 번으로 끝난다.** 템플릿, 제작자, 받은 수를 조인해 한 번에 읽고, 전체 개수가 필요할 때만 한 번 더 센다. 템플릿이 늘어도 쿼리 수는 그대로다.
- **API 계약은 코드에서 만든다.** 컨트롤러에서 [`contract/openapi.yaml`](contract/openapi.yaml)을 뽑고, 프론트엔드 타입은 이 파일에서 만든다. ([ADR-0006](docs/adr/0006-api-contract.md))
- **계층 규칙을 테스트로 지킨다.** 컨트롤러가 리포지토리를 바로 부르거나 기능끼리 순환이 생기면 ArchUnit 테스트가 실패한다. ([ADR-0004](docs/adr/0004-repository-and-code-structure.md))
- **설정이 빠지면 잠긴다.** 공개 전 기능은 서버 설정으로 막는다. 값이 없을 때의 기본값은 열림이 아니라 잠금이다. ([ADR-0013](docs/adr/0013-operations-and-deployment.md))
- **배포가 실패하면 되돌린다.** main에 병합하면 자동으로 배포하고, 준비 상태와 화면과 API를 차례로 확인한다. 하나라도 실패하면 이전 이미지로 돌아가고 Slack으로 알린다. ([런북](docs/runbook/deploy.md))
- **감시는 서버 밖에 둔다.** 서버가 통째로 멈춰도 알 수 있어야 하기 때문이다. 운영 서버를 일부러 멈춰 시험했을 때 1~2분 뒤 알림이 왔다. ([ADR-0014](docs/adr/0014-observability.md))

## 누가 무엇을 했나

| 영역 | 맡은 쪽 |
| --- | --- |
| 백엔드(Spring) 코드 | 직접 작성 |
| 운영 설정, 설계 문서 | AI가 초안을 쓰고, 판단과 적용과 확인은 직접 |
| 프론트엔드(React) 코드 | AI가 작성하고, 시안 선택과 병합은 직접 |

AI가 고칠 수 있는 범위와 병합을 막는 방법은 [ADR-0012](docs/adr/0012-ai-team-roles-and-permissions.md)에 있다.

## 실행 방법

Java 25, Docker, Node 24가 필요하다.

```bash
# 백엔드: http://localhost:8080 (MySQL과 Redis는 Docker Compose로 함께 뜬다)
cd backend
./gradlew bootRun
```

```bash
# 로컬에서 파일 받아 보기 1: 출시 전 잠금을 풀고 백엔드를 켠다 (backend/.env에 LocalStack 토큰이 있어야 한다)
cd backend
DAMDA_PRELAUNCH_DOWNLOAD_LOCKED=false ./gradlew bootRun
```

```bash
# 로컬에서 파일 받아 보기 2: 다른 터미널에서 파일 창고를 켜고, 시험 템플릿 9001을 DB에 넣는다
cd backend
docker compose up -d localstack
docker compose exec -T mysql mysql -udamda -plocal-only-password --default-character-set=utf8mb4 damda < local/sample-files.sql
```

```bash
# 프론트엔드: http://localhost:5173 (VITE_MOCK=off를 빼면 백엔드 없이 가짜 응답으로 뜬다)
cd frontend
npm ci
VITE_MOCK=off npm run dev
```

```bash
# 백엔드 테스트 (Docker가 켜져 있어야 한다. 파일 창고 시험에는 LocalStack 토큰이 필요하다: backend/.env에 LOCALSTACK_AUTH_TOKEN=토큰)
cd backend
./gradlew test
```

## 문서

- [요구사항](docs/requirements.md), [ERD](docs/erd.md), [용어 사전](docs/glossary.md)
- [설계 결정 기록(ADR) 17개](docs/adr)
- [런북](docs/runbook): 서버, 배포와 되돌리기, 인증서, Redis 디스크 정리, 출시 전 잠금, 모니터링
