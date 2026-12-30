# 런북: Redis 디스크 정리

ADR-0015 결정 1, ADR-0016 결정 3. 공개 문서라 IP, 메일, 계정 이름은 적지 않는다.

## 1. 왜 하루에 한 번 정리하나

받은 수를 세려고 방문자 IP를 바꾼 값을 Redis에 1시간 둔다. 받기 횟수 제한도 같은 방법으로 바꾼 값을 10분 둔다(ADR-0017). 만료되면 Redis에 물어도 없다고 하지만, 디스크에는 새로 쓸 때까지 남는다. 처리방침은 "서버 디스크에 남은 기록도 하루에 한 번 지워서 늦어도 이틀 안에 지워져요"라고 약속했다. 이 작업이 그 약속을 지킨다.

| 만료된 값이 남는 자리 | 사라지는 때 |
| --- | --- |
| `/data/dump.rdb` (RDB, 가끔 찍는 사진) | `BGSAVE`로 새로 찍을 때 |
| `/data/appendonlydir/` (AOF, 매초 쓰는 일기장) | `BGREWRITEAOF`로 새로 쓸 때 |
| `/data/temp-*` (저장하는 도중 Redis가 죽으면 남는 임시 파일) | 저절로는 사라지지 않는다. 정리가 60분 넘은 것을 지운다 |
| `SLOWLOG` (메모리에 있는 느린 명령 기록) | `SLOWLOG RESET`, 또는 Redis가 다시 켜질 때 |

정리하는 순간 아직 살아 있던 값은 새 파일에도 들어가고, 다음 날 정리에서 사라진다. 그래서 길면 25시간이다. 하루를 거르면 49시간이 되어 이틀을 넘으므로, 실패하면 그날 안에 다시 한다.

## 2. 정리가 도는 길

```
damda-redis-clean.timer (매일 05시. 서버가 꺼져 놓치면 켜진 뒤 한 번)
  → damda-redis-clean.service → /usr/local/sbin/damda-redis-clean (저장소 docker/scripts/redis-clean.sh)
      1. BGSAVE → 끝나기를 기다림 → 성공했나
         BGREWRITEAOF → 끝나기를 기다림 → 성공했나
      2. 남은 임시 파일 지우기, SLOWLOG RESET
      3. 하트비트   (주소는 .env의 REDIS_CLEAN_HEARTBEAT_URL, 없으면 건너뜀)
  하나라도 실패하면 하트비트를 보내지 않고, 1시간 뒤 다시 한다 (20시간 안에 18번까지, 05시부터면 22시까지)
  하트비트가 1일 + 2시간 넘게 없으면 서버 밖 감시가 Slack으로 알린다 (05시와 06시가 모두 실패하면 07시쯤)
```

성공했는지는 셋을 함께 본다: 도는 저장이 없고, 마지막 결과가 `ok`이고, 횟수(`rdb_saves`, `aof_rewrites`)가 늘었다. 마지막 저장 시각(`LASTSAVE`)으로는 알 수 없다. Redis가 켜질 때도 그 시각이 새로 적히기 때문에, 저장하는 도중 죽었다 켜져도 저장한 것처럼 보인다.

## 3. 확인

| 보고 싶은 것 | 어디서 |
| --- | --- |
| 다음에 도는 때와 마지막에 돈 때 | `systemctl list-timers --all \| grep damda` |
| 정리 기록(개인정보 파기 기록을 겸한다) | `sudo journalctl -t damda-redis-clean --no-pager` |
| 실패한 뒤 다시 시도를 기다리는 중인지 | `systemctl status damda-redis-clean.service`의 `Active:`가 `activating (auto-restart)` |

디스크에서 정말 사라지는지는 시험 키로 본다. 키 이름은 20자 안쪽으로 짓는다(긴 이름은 RDB가 압축할 수 있어 찾지 못한다).

```
sudo docker exec damda-redis-1 redis-cli set clean-test-old 1 EX 20
```

20초가 지난 뒤 파일마다 그 이름이 든 줄을 센다. 정리하기 전에는 `incr.aof`에 2(넣음, 지움), 정리한 뒤에는 모두 0이어야 한다.

```
sudo docker exec damda-redis-1 grep -rac clean-test-old /data
```

## 4. 하트비트 알림을 받았을 때

기록의 마지막 `실패:` 줄을 본다.

| 마지막 줄 | 뜻 | 할 일 |
| --- | --- | --- |
| Redis가 대답하지 않음 | 컨테이너가 멈췄거나 켜지는 중이다 | `sudo docker ps -a`, `sudo docker logs damda-redis-1 --tail 50` |
| BGSAVE(또는 BGREWRITEAOF) 결과가 성공이 아님 | 디스크에 쓰지 못했거나, 저장하는 도중 Redis가 다시 켜졌다 | `df -h /`, 위의 로그. BGSAVE가 실패한 동안 Redis는 새로 쓰기를 거절한다: 받기는 되지만 받은 수가 오르지 않고 횟수 제한도 걸리지 않는다 |
| 저장이 300초 안에 끝나지 않음 | 디스크가 아주 느리다 | `df -h /`, `sudo docker stats --no-stream` |
| BGSAVE(또는 BGREWRITEAOF) 명령을 Redis가 받지 않음 | 다른 저장과 겹쳤거나, 그 순간 Redis가 멈췄다 | 바로 윗줄의 에러 글. 겹친 것이면 5번으로 한 번 더 |
| 임시 파일을 지우지 못함, 느린 명령 기록을 비우지 못함, 남은 값의 수를 읽지 못함 | 새로 쓰기는 끝났고 그 뒤에 Redis나 docker가 대답하지 않았다 | `sudo docker ps -a`, 바로 윗줄의 에러 글 |
| 하트비트를 보내지 못함 | 정리는 끝났고 신호만 못 보냈다 | 서버에서 밖으로 나가는 길, `.env`의 주소 |
| (05시 뒤에 새 줄이 없음) | docker가 대답하지 않아 systemd가 30분에 끊었거나, 타이머가 꺼졌다 | `sudo journalctl -u damda-redis-clean.service --no-pager`에 `timed out`이 있으면 docker를 본다(`sudo systemctl status docker`). 05시의 줄이 아예 없으면 `systemctl list-timers --all \| grep damda`, 거기에도 없으면 6번의 마지막 명령 |

고친 뒤에는 바로 한 번 돌린다(5번). 그냥 두어도 1시간 안에 다시 시도한다. 상한에 걸린 뒤라면 손으로 돌려야 그날을 거르지 않는다. 상한은 첫 시작부터 20시간을 센다. 낮에 켜져 계속 실패했다면 다음 날 05시쯤 상한에 걸려 그 뒤의 다시 시도가 없을 수 있다.

## 5. 손으로 돌리기

```
sudo systemctl restart damda-redis-clean.service
```

- `start`가 아니라 `restart`다. 실패한 뒤 다시 시도를 기다리는 동안 `start`를 치면 바로 돌지 않고, 다음 시도 때까지(길면 1시간) 명령이 끝나지 않는다.
- 상한(18번)에 걸린 뒤에는 `restart`도 거절된다(`systemctl status`에 `Start request repeated too quickly`). 먼저 `sudo systemctl reset-failed damda-redis-clean.service`를 친다.
- 서버 이미지나 스냅샷을 만들기 전에도 한 번 돌린다. 만료된 값이 든 파일이 그대로 복사되지 않게 하려는 것이다.

## 6. 새 서버에서 처음, 또는 파일을 고쳤을 때

이 세 파일은 운영 파일 지문에 들지 않는다. 저장소에서 고쳐도 배포가 멈추지 않으므로, 잊지 말고 손으로 다시 놓는다. 하트비트 주소는 그 전에 서버 `.env`에 넣는다(server.md 4번).

맥, 저장소 맨 위에서:

```
scp docker/scripts/redis-clean.sh docker/systemd/damda-redis-clean.service docker/systemd/damda-redis-clean.timer damda:/tmp/
```

서버에서:

```
sudo install -o root -g root -m 755 /tmp/redis-clean.sh /usr/local/sbin/damda-redis-clean
```

```
sudo install -o root -g root -m 644 /tmp/damda-redis-clean.service /tmp/damda-redis-clean.timer /etc/systemd/system/
```

```
rm /tmp/redis-clean.sh /tmp/damda-redis-clean.service /tmp/damda-redis-clean.timer
```

```
sudo systemctl daemon-reload
```

```
sudo systemctl enable --now damda-redis-clean.timer
```
