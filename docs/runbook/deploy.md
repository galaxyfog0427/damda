# 런북: 배포·되돌리기

ADR-0013 결정 7·8. 공개 문서라 IP, 메일, tailnet 이름은 적지 않는다.

## 1. 평소: 자동 배포

main에 병합하면 몇 분 뒤 서버에 새 버전이 뜬다.

```
병합 → CI(push) 통과 → Deploy 워크플로
  images job: 이미지 둘을 GHCR에 (이름표 = 커밋 앞 7자리)
  deploy job (production 환경): Tailscale 신원 연동(tag:ci) → 배포 열쇠로 서버 접속 → deploy.sh "이름표 지문"
```

서버의 `/opt/damda/deploy.sh`가 하는 일:

| # | 단계 | 실패하면 |
| --- | --- | --- |
| 1 | 입력 모양 검사(이름표, CI면 지문도) | 거절, 아무것도 안 바뀜 |
| 2 | 운영 파일 셋(`compose.yaml`·`deploy.sh`·`redis.conf`)의 지문 대조(CI만) | 멈춤 + Slack, 아무것도 안 바뀜 → 4번 |
| 3 | 잠금(배포는 한 번에 하나) | "다른 배포가 도는 중" |
| 4 | 지금 떠 있는 api의 이름표를 "이전"으로 기억 | |
| 5 | 서버에 없는 이미지만 받기 → 띄우기. api·web은 커밋마다 이름표가 새것이라 늘 받고, DB와 Redis는 `compose.yaml`에서 판을 올렸을 때만 받는다(5번) | 받기 실패면 멈춤 + Slack, 떠 있는 것은 그대로 |
| 6 | 준비됨(최대 90초) → 화면: http로 들어가 https로 넘겨받고 `/assets/`가 있음 → API: https로 끝나고 5xx가 아님(501은 아직 만들지 않은 기능이라 예외). http에서 바로 답하면 실패(#87) | 이전 이름표로 되돌림 + Slack |
| 7 | 성공: 만든 지 7일 넘은 이미지 중 지금 쓰지 않는 것을 정리. 직전 이미지도 지워질 수 있지만, 되돌릴 때 GHCR에서 다시 받는다 | |

이미지 빌드의 캐시(#100):

- api 이미지의 중간 층을 GHCR `damda-api` 패키지의 `buildcache` 이름표에 둔다. 쓰는 곳은 Deploy의 images job 하나이고, PR 검사(`docker` job)는 읽기만 한다. 서버에 띄우는 이미지가 아니다(배포하는 이름표는 늘 커밋 번호).
- 소스만 바뀐 빌드는 Gradle과 라이브러리를 다시 받지 않는다. 다시 받지 않았으면 로그에 `BUILD SUCCESSFUL`이 한 번만 있고 `services.gradle` 줄이 없다(맥에서 빌드하면 `Empty.java`가 든 단계에 `CACHED`가 보인다).
- 아래가 바뀌면 처음부터 다시 받는다: `build.gradle`·`settings.gradle`·Gradle wrapper, `backend/Dockerfile`의 그 윗줄, 기반 이미지(같은 이름표라도 새로 만들어지면). 이때 Maven Central이 429를 주면 코드 문제가 아니므로 실패한 job만 다시 돌린다: `gh run rerun RUNID --failed`.
- 캐시가 의심스러우면 GitHub 패키지 화면에서 `buildcache` 이름표의 버전을 지운다. 다음 배포가 새로 만든다.

결과 보는 곳:

- Actions의 Deploy 실행 로그(`[deploy]`로 시작하는 줄)
- 저장소 첫 화면의 Deployments
- 서버: `sudo journalctl -t damda-deploy --no-pager` (docker의 받기·띄우기 출력도 여기에 있다. Actions 로그에는 `[deploy]` 단계 줄만 나온다)
- Slack `#damda-alerts`: 실패만 온다

## 2. 실패 알림을 받았을 때

| Slack 글 | 뜻 | 할 일 |
| --- | --- | --- |
| 배포 멈춤: 운영 파일(compose.yaml·deploy.sh·redis.conf)이 저장소와 다름 | 운영 파일을 바꾼 PR이 병합됐는데 서버 파일은 옛것 | 4번으로 올린 뒤 Actions에서 Re-run failed jobs |
| 배포 실패: 새것 (이유) → 이전 것 으로 되돌림 | 사이트는 이전 버전으로 돌고 있다 | 아래 명령으로 원인을 보고, 고치는 PR |
| … / Flyway 실패 의심 | DB 바꾸기가 중간에 실패했을 수 있다. 표가 반쯤 바뀌었을 수 있다 | ERD 7번: 손으로 되돌림 → `repair` → 다시 배포 |
| 되돌리기도 실패, 되돌릴 다른 상자 없음 | 사이트가 멈췄을 수 있다 | 바로 서버를 본다 |
| 이미지를 받지 못함 | 그 이름표의 이미지가 GHCR에 없거나, `compose.yaml`에서 판을 올린 DB·Redis 이미지를 Docker Hub에서 받지 못했거나, 서버 `.env`에 값이 빠져 `docker compose`가 받기 전에 멈췄다 | `sudo journalctl -t damda-deploy --no-pager`에서 어느 이미지인지 본다. Docker Hub 쪽이면 잠시 뒤 Re-run failed jobs, 아니면 이름표와 `.env`의 이름을 확인한다 |

서버에서 원인 보기(맥에서 `ssh damda` 뒤):

```
sudo -iu deploy
```

```
cd /opt/damda
```

```
export TAG=지금이름표
```

compose 명령은 모두 이 `export` 뒤에 친다. 없으면 `required variable TAG is missing a value`가 난다. 지금 이름표는 `docker inspect --format '{{.Config.Image}}' damda-api-1`의 `:` 뒤다.

```
docker compose ps
```

```
docker compose logs api --tail 100
```

로그를 이슈·채팅에 붙일 때는 `Using generated security password` 줄과 사용자 정보를 지운다. 같은 이유로 deploy.sh는 Actions 로그(공개)에 앱 로그를 찍지 않는다.

같은 커밋을 Re-run all jobs로 다시 돌리면 이미지가 같은 이름표로 다시 만들어진다. 서버에 그 이름표가 이미 있으면 배포는 새로 받지 않는다. 새로 만든 것이 꼭 필요하면 `export TAG=다시만든이름표`(지금 떠 있는 이름표가 아닐 수 있다) 뒤에 `docker compose pull api web`을 치고 Re-run failed jobs가 아니라 3번의 Run workflow로 그 이름표를 다시 배포한다.

## 3. 되돌리기

기본: GitHub → Actions → Deploy → Run workflow → 이름표 칸에 되돌릴 이름표 → Run workflow. 평소 배포와 같은 길이라 지문 대조와 확인을 모두 거친다.

되돌릴 이름표 찾기: 서버 `sudo journalctl -t damda-deploy --no-pager`의 `성공: A → B` 줄, 또는 GitHub 패키지 화면(`damda-api`)의 이름표 목록.

되돌릴 수 있는 이름표는 https가 들어간 `47de39c`(#86)부터다. 그 앞의 상자는 http에서 바로 답해서 배포 확인에서 실패한다(#87).

비상(GitHub이나 Tailscale 신원 연동이 안 될 때): `ssh damda` → `sudo -iu deploy` → `/opt/damda/deploy.sh 이름표`. 손으로 부르면 지문 대조는 건너뛴다.

DB는 되돌리지 않는다(결정 8). 표를 바꾸는 변경은 "더하기 → 옮기기 → 빼기"를 서로 다른 배포로 나눈다.

## 4. 운영 파일 올리기

`docker/compose.yaml`, `docker/scripts/deploy.sh`, `docker/redis/redis.conf` 가운데 하나라도 바꾼 PR은 서버에 먼저 올리고 병합한다. 올리지 않고 병합하면 자동 배포가 2단계에서 "지문 다름"으로 멈춘다(사이트는 그대로다). CI는 서버 파일을 바꿀 수 없게 해 두었다(CI 열쇠로 compose를 바꿀 수 있으면 서버 root를 얻을 수 있다).

| 때 | 맥에서 파일을 꺼내는 곳 | 올린 뒤 |
| --- | --- | --- |
| 병합하기 전(보통) | CI와 리뷰가 끝난 그 PR의 브랜치. main보다 뒤처졌으면 먼저 `gh pr update-branch PR번호`로 맞추고 받는다(아니면 옛 운영 파일을 올리게 된다). Dependabot PR은 `gh pr checkout PR번호` | 바로 그 PR을 병합한다. 다른 PR을 먼저 병합하면 그 배포가 멈춘다 |
| 이미 병합해서 멈춘 뒤 | 최신으로 받은 main | Actions의 멈춘 Deploy 실행에서 Re-run failed jobs |

맥, 그 브랜치의 저장소 맨 위에서:

```
scp docker/compose.yaml docker/scripts/deploy.sh docker/redis/redis.conf damda:/tmp/
```

서버에서:

```
sudo install -o deploy -g deploy -m 640 /tmp/compose.yaml /opt/damda/compose.yaml
```

```
sudo install -o deploy -g deploy -m 750 /tmp/deploy.sh /opt/damda/deploy.sh
```

```
sudo install -d -o deploy -g deploy -m 755 /opt/damda/redis
```

```
sudo install -o deploy -g deploy -m 644 /tmp/redis.conf /opt/damda/redis/redis.conf
```

```
rm /tmp/compose.yaml /tmp/deploy.sh /tmp/redis.conf
```

`redis.conf`만 644다. 컨테이너 안의 redis 사용자가 읽어야 해서, 640이면 `can't open config file`로 켜지지 않는다.

`redis.conf`만 바꿨다면 배포해도 Redis는 옛 설정으로 계속 돈다(Compose는 연결한 파일의 내용이 바뀐 것을 모른다). 올린 뒤 2번처럼 `export TAG`를 하고 `docker compose restart redis`를 친다.

올린 뒤 지문을 맞춰 본다. 맥에서:

```
cat docker/compose.yaml docker/scripts/deploy.sh docker/redis/redis.conf | shasum -a 256
```

서버에서:

```
sudo cat /opt/damda/compose.yaml /opt/damda/deploy.sh /opt/damda/redis/redis.conf | sha256sum
```

두 값이 같으면 위 표의 "올린 뒤"를 한다.

새 비밀값 이름이 생기는 PR은 병합 전에 서버 `.env`에 먼저 넣는다(server.md 4번).

## 5. DB와 Redis 이미지 새로 받기 (한 달에 한 번)

Docker Hub의 `mysql`과 `redis`는 이름표가 그대로여도 내용이 새로 올라온다(기반 이미지의 보안 고침 등). 2026-12-25에는 배포할 때 이것까지 새로 받아서 DB가 예고 없이 다시 켜졌다. 그래서 배포는 이 둘을 받지 않고, 한 달에 한 번 주간 점검에서 우리가 정한 때에 받는다.

방문자가 적은 때에, 2번처럼 `sudo -iu deploy` → `cd /opt/damda` → `export TAG=지금이름표` 뒤에 아래를 이어서 친다. 끝날 때까지 병합하지 않는다. 받기만 하고 멈추면 다음 배포가 DB를 다시 켠다.

되돌릴 때 쓸 수 있게 지금 이미지에 이름을 하나 더 붙인다(판 번호는 `compose.yaml`과 같게).

```
docker image tag mysql:8.4.13.1 mysql:before
```

```
docker image tag redis:8.12.2 redis:before
```

```
docker compose pull mysql redis
```

```
docker compose up -d mysql redis
```

```
docker compose ps
```

- 새 이미지가 온 것만 다시 만든다. 데이터는 볼륨에 있어 그대로다. api와 web은 다시 켜지지 않는다.
- MySQL이 다시 켜지는 몇십 초 동안 목록과 상세가 실패할 수 있다. 마지막 명령에서 `(healthy)`가 된 뒤 사이트의 목록을 한 번 열어 본다.
- `(healthy)`가 되지 않으면 옛 이미지로 되돌린다. redis도 같은 모양이다. `before`는 다음 배포의 이미지 정리 때 지워질 수 있어서, 병합하기 전에 확인을 끝낸다.

```
docker image tag mysql:before mysql:8.4.13.1
```

```
docker compose up -d mysql
```

- 판을 올리는 것(예: `redis:8.12.2` → `8.12.3`)은 다르다. Dependabot PR이 `compose.yaml`을 바꾸므로 4번대로 병합하기 전에 서버에 올리고 그 PR을 병합하면, 배포가 새 판을 받아 띄운다.