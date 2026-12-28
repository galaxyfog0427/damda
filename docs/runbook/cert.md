# 런북: 인증서 (HTTPS)

ADR-0013 결정 3·4, ADR-0014 결정 3. 공개 문서라 IP, 메일, 계정 이름은 적지 않는다. 명령까지 적힌 단계별 안내는 개인 가이드북에 있다.

## 1. 지금 모습

| 무엇 | 어디 |
| --- | --- |
| 인증서 | Let's Encrypt, `damda.dev` 하나, ECDSA. 지금은 90일짜리(2027-02부터 64일, 2028-02부터 45일로 줄어든다) |
| 발급·갱신 도구 | certbot(snap). NCP 이미지에는 snapd가 없어 설치했다 |
| 인증서 파일 | 서버 `/etc/letsencrypt/live/damda.dev/`. live의 파일은 `archive/`의 진짜 파일을 가리키는 바로가기다 |
| Nginx에 연결 | compose의 web에 `live`·`archive`만 읽기 전용으로 연결(계정 열쇠가 든 `accounts/`는 연결하지 않음) |
| 확인 쪽지 | certbot이 서버 `/var/www/certbot`에 놓고, Nginx 80번이 `/.well-known/acme-challenge/`로 내준다. 80번의 나머지는 https로 301 |
| 갱신 방식 | webroot(`certbot reconfigure`로 바꿈). 첫 발급만 standalone이었다 |
| 갱신 시각 | `damda-renew.timer`: 하루 두 번(03시·15시 + 무작위 최대 1시간). snap 기본 타이머는 끔 |

## 2. 갱신이 도는 길

```
damda-renew.timer → damda-renew.service → /usr/local/sbin/damda-renew (저장소 docker/scripts/renew.sh)
  1. certbot renew        때가 아니면 아무것도 안 함(ARI로 Let's Encrypt가 알려 주는 때를 따름)
                          실패하면 2분 뒤 한 번 더(snap 타이머와 겹친 잠금일 수 있음)
       └ 인증서가 바뀌면 deploy 훅 → web 컨테이너 nginx -t → nginx -s reload (접속은 안 끊김)
  2. 손님이 받는 인증서가 14일 넘게 남았나   (Nginx가 새 것을 다시 읽었는지까지)
  3. 둘 다 통과 → 하트비트   (주소는 .env의 RENEW_HEARTBEAT_URL, 없으면 건너뜀)
```

하트비트가 정해진 시간 안에 오지 않으면 서버 밖 감시가 Slack으로 알린다(ADR-0014 결정 3). 갱신이 실패해도 인증서가 끝나기 몇 주 전부터 알게 된다.

## 3. 확인

| 보고 싶은 것 | 어디서 |
| --- | --- |
| 인증서 이름·만료일 | `sudo certbot certificates` |
| 갱신이 실제로 되는지(연습, 스테이징) | `sudo certbot renew --dry-run` |
| 갱신 타이머가 하나만 도는지 | `systemctl list-timers --all`에 `damda-renew.timer`가 있고 `snap.certbot.renew.timer`가 없거나 꺼져 있음(`damda-redis-clean.timer`는 Redis 정리다, redis.md) |
| 갱신 기록 | `sudo journalctl -t damda-renew --no-pager` |
| certbot 자세한 기록 | `/var/log/letsencrypt/letsencrypt.log` |

주간 점검: 타이머 줄을 본다. snap 기본 타이머는 재부팅이나 snap 업데이트 뒤 다시 켜진다는 보고가 있다. 켜져 있으면 다시 끈다(`sudo snap stop --disable certbot.renew`).

## 4. 하트비트 알림을 받았을 때

1. `sudo journalctl -t damda-renew --no-pager`의 마지막 줄로 어느 단계에서 멈췄는지 본다.
2. "갱신 다시 실패": `letsencrypt.log`를 본다. 흔한 원인은 80번 쪽지 길이 막힘(Nginx 설정, ACG 80), DNS(A·CAA), Let's Encrypt 쪽 장애.
3. "손님이 받는 인증서가 14일 안에 끝남": 갱신은 됐는데 Nginx가 다시 읽지 않았을 수 있다. 훅 기록("Nginx 다시 읽음")을 보고, 없으면 손으로 다시 읽게 한다(5번).
4. 고친 뒤 `sudo systemctl start damda-renew.service`로 한 번 돌리고 기록을 본다.

## 5. 손으로 갱신·다시 읽기

- 한 번 돌리기: `sudo systemctl start damda-renew.service`(타이머가 하는 것과 같다).
- Nginx만 다시 읽기: 훅과 같은 일(`docker exec damda-web-1 nginx -s reload`, 앞에 `nginx -t`).
- 강제로 새 인증서: 인증서가 샜다고 의심될 때만. Let's Encrypt는 같은 이름의 인증서 수에 주간 한도가 있다. 먼저 `--dry-run`으로 길을 확인한다.

## 6. 새 서버에서 처음

새 서버의 web 상자는 처음부터 443 설정이 들어 있어, 인증서가 없으면 Nginx가 뜨지 않는다. 그래서 첫 발급만 certbot이 직접 80번을 잡는다(standalone).

1. DNS A 레코드가 새 서버를 가리키는지, CAA가 `letsencrypt.org`를 허락하는지, AAAA가 없는지 본다.
2. snapd가 없으면 설치 → certbot(snap) → `/usr/bin/certbot` 바로가기 → `/var/www/certbot` 폴더.
3. 80번을 쓰는 것이 없을 때 standalone으로 연습(`--dry-run`) → 진짜 발급(메일 없이).
4. 배포(deploy.md). web이 443으로 뜬다.
5. `certbot reconfigure`로 webroot로 바꾼다(`/var/www/certbot`) → `certbot renew --dry-run`.
6. 서버 자리 표(server.md 3번)대로 renew.sh·훅·타이머를 놓는다 → `systemctl daemon-reload` → 타이머 켬 → snap 기본 타이머 끔 → 한 번 돌려 기록 확인.

http만 열린 옛 서버에서 옮겨 오는 경우(2026-12 damda가 그랬다): 3번 동안 web을 잠깐 멈추고, 인증서를 받은 뒤 다시 켠다. 그다음 443 설정이 든 상자를 배포한다.