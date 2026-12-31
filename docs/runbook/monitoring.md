# 런북: 서버 안 모니터링 (ERROR → Slack)

ADR-0014 결정 5의 최소 조각. 공개 문서라 IP, 메일, 웹훅 주소는 적지 않는다. 서버 밖 모니터링(Better Stack)은 ADR-0014 결정 1이다.

## 1. 무엇이 도나

```
api (Micrometer가 ERROR 로그의 횟수를 셈)
  ▲ 15초마다 읽음 (api:8081/actuator/prometheus)
Prometheus ── 규칙을 계산 ──▶ Alertmanager ── 묶어서 ──▶ Slack #damda-alerts
                                   └─ 5분마다 신호 ──▶ Better Stack 하트비트 (끊기면 Better Stack이 알림)
```

- 사이트와 다른 Compose 프로젝트(`damda-monitoring`)다. 배포(deploy.sh)는 이 컨테이너들을 건드리지 않는다.
- Slack에는 ERROR 로그의 줄 수만 간다. 로그의 내용은 서버 밖으로 나가지 않는다.
- 웹훅과 하트비트 주소는 `/opt/damda/.env`에만 있다. Compose가 컨테이너 안의 `/run/secrets/` 파일로 넣어 준다.

| 파일 (저장소 → 서버) | 무엇 |
| --- | --- |
| `docker/compose.monitoring.yaml` → `/opt/damda/compose.monitoring.yaml` | 컨테이너 둘, 네트워크, 메모리 상한 |
| `docker/monitoring/prometheus.yml` → `/opt/damda/monitoring/` | 읽을 곳과 간격 |
| `docker/monitoring/alerts.yml` → 〃 | 알림 규칙과 Slack에 쓸 글 |
| `docker/monitoring/alertmanager.yml` → 〃 | 묶는 방법과 보낼 곳 |
| `docker/monitoring/alerts.test.yml` | 규칙의 테스트. CI만 쓴다 |

## 2. 알림이 왔을 때

| Slack 글 | 뜻 | 할 일 |
| --- | --- | --- |
| api에 ERROR 로그가 생겼어요 (최근 5분에 약 N줄) | 앱이 "우리 잘못"이라고 본 일이 생겼다. N은 알림을 보낼 때의 줄 수라 그 뒤로 더 늘 수 있다 | 글에 있는 명령으로 ERROR 줄과 `Caused by`를 본다. 줄의 대괄호 안 긴 번호가 traceId다 |
| 5분 동안 새 ERROR 로그가 없어요 | 더 늘지 않는다. 고쳐졌다는 뜻은 아니다 | 원인을 아직 보지 않았으면 본다 |
| api의 메트릭을 5분 넘게 읽지 못했어요 | 이 동안에는 ERROR가 나도 알림이 오지 않는다 | 글에 있는 명령의 상태 코드로 나눈다. 200인데도 오면 메트릭 이름이 바뀐 것이다(`logback_events_total`) |
| (Better Stack) damda 모니터링 하트비트가 끊김 | Prometheus나 Alertmanager가 멈췄거나, 서버에서 밖으로 나가는 길이 막혔다 | `sudo docker ps -a \| grep monitoring`, 6번의 로그 |

- ERROR가 이어지면 처음에 한 번, 그 뒤로 4시간마다 한 번 온다.
- 이어지는 동안 다른 종류의 ERROR가 새로 나도 따로 알리지 않는다. 횟수만 보기 때문이다. 알림을 받으면 종류를 한 번 훑는다:

```
sudo journalctl -t damda-api-1 --since today -o cat --no-pager | grep ' ERROR ' | cut -c1-200 | tail -30
```

이 알림이 놓치는 것:

- 앱이 꺼지기 직전(길면 15초)에 난 ERROR. Prometheus가 읽기 전에 횟수가 사라진다. 로그에는 남는다.
- Prometheus가 멈춘 동안의 ERROR. 이때는 ERROR가 이어져도 약 4분 뒤 "새 ERROR 로그가 없어요"가 올 수 있다. 멈춘 것은 하트비트가 20분쯤 뒤에 알린다.
- Slack 웹훅만 고장 난 때. 하트비트는 계속 가므로 Better Stack도 조용하다. 주간 점검에서 6번의 로그로 본다.

## 3. 처음 놓을 때, 파일을 고쳤을 때

이 파일들은 운영 파일 지문에 들지 않는다. 저장소에서 고쳐도 배포가 멈추지 않으므로, 잊지 말고 손으로 다시 놓는다. 사이트가 먼저 떠 있어야 한다(네트워크를 사이트가 만든다).

처음이면 서버 `.env`에 `MONITORING_HEARTBEAT_URL`을 먼저 넣는다(server.md 4번). Better Stack의 하트비트는 주기 15분, 여유 5분이다(신호는 5분마다 간다). `SLACK_WEBHOOK_URL`은 배포 알림과 같은 값을 쓴다.

맥, 저장소 맨 위에서:

```
ssh damda mkdir -p /tmp/monitoring
```

```
scp docker/compose.monitoring.yaml docker/monitoring/prometheus.yml docker/monitoring/alerts.yml docker/monitoring/alertmanager.yml damda:/tmp/monitoring/
```

서버에서:

```
sudo install -o deploy -g deploy -m 640 /tmp/monitoring/compose.monitoring.yaml /opt/damda/compose.monitoring.yaml
```

```
sudo install -d -o deploy -g deploy -m 755 /opt/damda/monitoring
```

```
sudo install -o deploy -g deploy -m 644 /tmp/monitoring/prometheus.yml /tmp/monitoring/alerts.yml /tmp/monitoring/alertmanager.yml /opt/damda/monitoring/
```

```
rm -r /tmp/monitoring
```

```
sudo -iu deploy
```

```
cd /opt/damda
```

```
docker compose -f compose.monitoring.yaml up -d
```

설정 파일만 고쳤으면 `up -d`로는 바뀌지 않는다(Compose는 연결한 파일의 내용이 바뀐 것을 모른다). 다시 켠다:

```
docker compose -f compose.monitoring.yaml restart
```

`.env`의 두 주소를 바꿨으면 컨테이너를 다시 만든다. `restart`로는 옛 값이 남는다:

```
docker compose -f compose.monitoring.yaml up -d --force-recreate alertmanager
```

끝나면 관리 계정으로 돌아온다. deploy 계정은 4번의 `sudo`를 쓸 수 없다:

```
exit
```

## 4. 확인

서버에서:

```
curl -s 'http://127.0.0.1:9090/api/v1/query?query=up' | grep -o '"value":.*'
```

끝의 값이 `"1"`이면 Prometheus가 api를 읽고 있다. `"0"`이면 읽지 못한다.

Alertmanager에서 Slack까지만 볼 때(가짜 알림, 5분 뒤 저절로 멎는다):

```
sudo docker exec damda-monitoring-alertmanager-1 amtool --alertmanager.url=http://127.0.0.1:9093 alert add TestAlert --annotation=summary=테스트 --annotation=resolved=테스트가_멎음
```

api부터 끝까지 볼 때는 진짜 ERROR를 낸다. MySQL을 1분쯤 멈추므로 그동안 목록과 상세가 열리지 않는다. 방문자가 적은 때에 하고, 도는 배포가 없는지 먼저 본다.

```
sudo docker stop damda-mysql-1
```

```
curl -s -m 50 -o /dev/null -w '%{http_code} %{time_total}\n' https://damda.dev/api/v1/templates
```

```
sudo docker start damda-mysql-1
```

- `curl`은 30초쯤 기다렸다가 `500`을 보여 준다(앱이 DB 연결을 기다리는 시간). 바로 세 번째 명령을 친다.
- 40초 안에 Slack에 온다.
- 끝나면 `sudo docker ps`에서 `damda-mysql-1`이 `(healthy)`인지, 사이트의 목록이 열리는지 본다.

## 5. 화면으로 보기

로그인이 없는 화면이라 서버 안에서만 열린다. 맥에서 SSH로 이어 본다. 창을 닫으면 끊긴다.

```
ssh -L 9090:127.0.0.1:9090 -L 9093:127.0.0.1:9093 damda
```

브라우저에서 `http://localhost:9090/alerts`(규칙과 지금 상태), `http://localhost:9093`(보낸 알림).

## 6. 끄기, 로그, 이미지 올리기

- 끄기: `/opt/damda`에서 `docker compose -f compose.monitoring.yaml down`. 저장한 메트릭은 볼륨에 남는다. 하트비트가 끊기므로 Better Stack이 알린다.
- 로그: `sudo journalctl -t damda-monitoring-prometheus-1 -t damda-monitoring-alertmanager-1 --since today --no-pager`
- Slack으로 보내지 못하면 Alertmanager 로그에 `Notify`가 든 줄이 남는다. 하트비트로는 알 수 없으므로 주간 점검에서 센다: `sudo journalctl -t damda-monitoring-alertmanager-1 --since "7 days ago" --no-pager | grep -c Notify`
- 이미지: Dependabot이 `compose.monitoring.yaml`을 고치는 PR을 올린다. 병합한 뒤 3번대로 파일을 놓고 `up -d`를 친다. Prometheus는 LTS 버전의 패치만 받는다.
