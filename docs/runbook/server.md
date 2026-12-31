# 런북: 서버 준비·비밀값·비상 SSH

ADR-0013 결정 2·7·9. 공개 문서라 IP, 메일, tailnet 이름, 계정 이름은 적지 않는다. 명령까지 적힌 단계별 안내는 개인 가이드북에 있다. 여기에는 순서와 이 서버에서 손본 것만 적는다.

## 1. 서버 준비 순서

1. 맥: 서버 전용 SSH 열쇠, 사본은 비밀번호 관리자
2. Tailscale 정책 파일: `tag:server`·`tag:ci`, 사람과 `tag:ci`는 `tag:server`의 22번만, 서버에서 나가는 길 없음
3. 서버 만들기: ACG는 80·443 + 22는 그날 집 IP 하나에만 잠깐(여기부터 22 열림)
4. 첫 접속, 호스트 키 날짜 확인(이미지에 들어 있던 것이면 새로 만들기)
5. 계정 둘: 관리 계정(sudo), `deploy`(비밀번호 없음, docker 그룹)
6. Tailscale 설치, `tag:server`로 등록
7. tailnet으로 접속하고 호스트 키 지문 대조
8. root·비밀번호 로그인 끄기, `AllowUsers`
9. ACG에서 22 지우기(여기까지가 22 열린 구간)
10. 자동 보안 업데이트, Docker(공식 저장소), journald 94일·합 2GB, 스왑 2GB, `/opt/damda/.env`, 안 쓰는 문 닫기
11. 재부팅 시험
12. 첫 배포(손으로), 배포 열쇠, 자동 배포(deploy.md)
13. 인증서: certbot, 첫 발급, 갱신 타이머(cert.md)
14. Redis 디스크 정리 타이머(redis.md)
15. 서버 안 모니터링(monitoring.md)

## 2. NCP 이미지에서 손본 것 (ubuntu-24.04-base, 2026-12)

클라우드 이미지는 Ubuntu 기본값과 다를 수 있다. 가정하지 말고 확인한다.

| 무엇 | 이미지 그대로 | 손본 뒤 |
| --- | --- | --- |
| SSH 호스트 키 | 이미지를 만들 때 넣은 것 | 새로 만듦 |
| 자동 보안 업데이트 | 꺼짐 | 켬 |
| SSH root·비밀번호 로그인 | 켜짐 | 끔(`00-damda.conf`가 먼저 읽혀 이김) |
| rpcbind(111번) | 켜짐 | 끄고 막음 |
| rsyslog | 켜짐 | 끄고 막음(로그는 journald 하나로) |
| 스왑 | 없음 | 2GB, swappiness 10 |
| snapd | 없음 | 설치(certbot을 snap으로, cert.md) |

## 3. 서버의 파일 자리

| 파일 | 주인·권한 | 무엇 |
| --- | --- | --- |
| `/opt/damda/compose.yaml` | deploy, 640 | 저장소 `docker/compose.yaml`의 사본(deploy.md 4번으로만 바꿈) |
| `/opt/damda/deploy.sh` | deploy, 750 | 저장소 `docker/scripts/deploy.sh`의 사본(같음) |
| `/opt/damda/redis/redis.conf` | deploy, 644 | 저장소 `docker/redis/redis.conf`의 사본(같음). 컨테이너의 redis 사용자가 읽는다 |
| `/opt/damda/compose.monitoring.yaml` | deploy, 640 | 저장소 `docker/compose.monitoring.yaml`의 사본(monitoring.md 3번으로 바꿈) |
| `/opt/damda/monitoring/` | deploy, 폴더 755·파일 644 | 저장소 `docker/monitoring/`의 `prometheus.yml`·`alerts.yml`·`alertmanager.yml`의 사본. 컨테이너의 nobody 사용자가 읽는다 |
| `/opt/damda/.env` | deploy, 600 | 비밀값. 저장소에는 이름만(`docker/.env.example`) |
| `/home/deploy/.ssh/authorized_keys` | deploy, 600 | CI 열쇠 한 줄. `restrict,from="100.64.0.0/10",command="/opt/damda/deploy.sh"` |
| `/etc/ssh/sshd_config.d/00-damda.conf` | root | 열쇠 로그인만, root 금지, `AllowUsers` |
| `/etc/systemd/journald.conf.d/zz-damda.conf` | root | 로그 94일(한 줄은 93~95일 남음), 합 2GB까지(ADR-0014 결정 4의 89일을 12/15에 늘림) |
| `/etc/sysctl.d/99-damda.conf` | root | swappiness 10 |
| `/etc/docker/daemon.json` | root | 컨테이너 로그도 journald로 |
| `/etc/letsencrypt/` | root | 인증서(certbot이 씀). web에는 `live`·`archive`만 읽기 전용으로 연결 |
| `/var/www/certbot/` | root, 755 | 인증서 확인 쪽지(webroot). web에 읽기 전용으로 연결 |
| `/usr/local/sbin/damda-renew` | root, 755 | 저장소 `docker/scripts/renew.sh`의 사본 |
| `/etc/letsencrypt/renewal-hooks/deploy/damda-reload-nginx.sh` | root, 755 | 저장소 `docker/scripts/reload-nginx.sh`의 사본 |
| `/etc/systemd/system/damda-renew.service`·`.timer` | root, 644 | 저장소 `docker/systemd/`의 사본 |
| `/usr/local/sbin/damda-redis-clean` | root, 755 | 저장소 `docker/scripts/redis-clean.sh`의 사본 |
| `/etc/systemd/system/damda-redis-clean.service`·`.timer` | root, 644 | 저장소 `docker/systemd/`의 사본 |

서버 이미지나 스냅샷을 만들 때는 먼저 Redis 정리를 한 번 돌린다(redis.md 5번). 만료된 값이 디스크에 남은 채로 복사되지 않게 하려는 것이다.

## 4. 비밀값

자리: 서버 `/opt/damda/.env` 한 곳 + 비밀번호 관리자 사본. GitHub에는 배포에 필요한 것만, production 환경 비밀값으로 둔다: `TS_OAUTH_CLIENT_ID`, `TS_AUDIENCE`, `DEPLOY_SSH_KEY`, `DEPLOY_KNOWN_HOSTS`, `DEPLOY_HOST`.

넣기: 비밀번호 관리자에서 만들어 서버 편집기로만 넣는다. 맥 파일·채팅·셸 기록을 거치지 않는다.

```
sudo -u deploy nano /opt/damda/.env
```

```
sudo -u deploy cut -d= -f1 /opt/damda/.env
```

두 번째 명령은 이름만 보여 준다.

바꾸기: `.env`를 고친 뒤 그 서비스만 다시 띄운다(deploy.md 2번처럼 `export TAG` 뒤 `docker compose up -d 서비스`).

MySQL 비밀번호는 예외다(해 보지 않음). MySQL은 처음 켤 때만 `.env` 값으로 계정을 만든다. 그래서 MySQL 안에서 먼저 바꾸고(`ALTER USER`), 그다음 `.env`를 맞추고, api를 다시 띄운다.

Redis 비밀번호(`REDIS_PASSWORD`)는 `.env`를 고친 뒤 둘을 함께 다시 띄운다: `docker compose up -d redis api`. `DAMDA_DOWNLOAD_IP_HASH_KEY`를 바꾸면 그 한 시간 동안 받은 수가 한 번씩 더 세어질 수 있다. 두 값은 영문·숫자로만 만든다(`$`는 Compose가 변수로 읽는다).

배포 열쇠 바꾸기(샜다고 의심될 때): 맥에서 새 열쇠 → 서버 `authorized_keys`의 줄을 새 자물쇠로 바꿈(앞의 조건은 그대로) → `gh secret set DEPLOY_SSH_KEY --env production` → 맥의 열쇠 파일을 지움.

## 5. 비상 SSH: tailnet이 안 될 때

1. 맥에서 `curl -4 ifconfig.me`로 그날 집 IP를 본다(어디에도 적지 않는다).
2. NCP 콘솔: ACG Inbound에 TCP 22, 그 IP/32를 넣는다.
3. 맥의 서버 열쇠로 관리 계정에 들어간다. 비밀번호 로그인은 꺼져 있다.
4. 고친 뒤 22 줄을 지운다.

배포 열쇠는 `from=`으로 tailnet 주소에서만 받으므로, 22를 열어도 인터넷에서는 쓸 수 없다.

## 6. 비용이 갑자기 늘 때

ADR-0015 결정 5. 전송 요금만 세는 예산(월 3,000원)을 넘으면 운영 메일로 알림이 온다. 예산 자료는 하루 늦게 모인다.

1. NCP 콘솔 → Cost Explorer → Cost Insight에서 늘어난 항목을 본다. `Network - Object Storage`면 창고에서 나간 것, `Network - Server&LoadBalancer`면 서버에서 나간 것이다.
2. 창고면 썸네일 공개를 끈다: Object Storage → 썸네일 버킷 → 파일을 골라 공개 설정을 "공개 안 함"으로 바꾼다 [확인 필요: 여러 파일을 한 번에 바꾸는 메뉴]. 화면은 그림을 받지 못하면 카테고리 색과 제목을 보여 주므로 사이트는 그대로 돈다. 템플릿 파일은 비공개라 받으려면 만료 링크가 필요하고, 그 링크는 받기 API에서만 나온다. 링크 하나를 되풀이해 여는 것은 횟수 제한이 막지 못하므로, 템플릿 파일에서 나간 것이면 받기를 잠근다(prelaunch.md 6번). 나간 링크도 5분이면 만료된다.
3. 서버면 접속 로그에서 요청이 많은 IP를 본다(접속 로그 줄의 첫 칸이 IP다).

   ```
   sudo journalctl -t damda-web-1 --since today -o cat | awk '{print $1}' | sort | uniq -c | sort -rn | head
   ```

   막는 길은 VPC의 Network ACL(거부 규칙)이다 [확인 필요: 처음 쓸 때 화면]. 받기 POST만은 앱이 IP마다 10분에 100번으로 막는다(ADR-0017).
4. 진정되면 공개를 되돌리고, 원인과 막을 일을 주간 점검에 적는다. 같은 일이 다시 생기면 문지기(CDN 또는 Nginx, ADR-0015 결정 5)를 앞당긴다.
