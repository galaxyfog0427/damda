#!/usr/bin/env bash
# Redis 디스크 기록 정리 (ADR-0016 결정 3, #141).
# 만료된 값은 메모리에서는 바로 사라지지만, 디스크(RDB 사진, AOF 일기장)에는 새로 쓸 때까지 남는다.
# 서버 자리: /usr/local/sbin/damda-redis-clean (root, 755). damda-redis-clean.timer가 하루 한 번 부른다.
#   1. 사진(BGSAVE)과 일기장(BGREWRITEAOF)을 지금 메모리로 새로 쓴다
#   2. 만료된 키 이름이 남는 다른 두 자리를 비운다: 저장하다 죽어 남은 임시 파일, 느린 명령 기록(SLOWLOG)
#   3. 모두 되면 하트비트. 하나라도 안 되면 보내지 않고 1로 끝낸다. 그러면 systemd가 1시간 뒤 다시 부른다
# 기록은 journald(damda-redis-clean)이고 개인정보 파기 기록을 겸한다. 키 이름과 값은 찍지 않는다.
# 하트비트 주소는 /opt/damda/.env의 REDIS_CLEAN_HEARTBEAT_URL 한 줄만 읽는다(없으면 건너뜀).
set -euo pipefail

ENV_FILE=/opt/damda/.env
CONTAINER=damda-redis-1
WAIT_SECONDS=300      # 도는 저장이 끝나기를 기다리는 상한
info=""               # INFO persistence의 마지막 답. read_info가 채운다

log() {
  echo "[redis-clean] $*"
}

fail() {
  log "실패: $*"
  exit 1
}

# Redis에 명령 하나. 비밀번호는 컨테이너 안의 REDISCLI_AUTH를 redis-cli가 스스로 읽는다.
# -e가 없으면 Redis가 에러로 답해도 redis-cli는 성공(0)으로 끝난다
redis() {
  docker exec "$CONTAINER" redis-cli -e "$@"
}

# 저장 상태를 물어 info에 담는다. 줄 끝의 \r은 지운다(남으면 "0"과 같지 않다)
read_info() {
  info=$(redis INFO persistence | tr -d '\r') || fail "Redis가 대답하지 않음"
}

# info에서 칸 하나의 값. 예: value rdb_saves
value() {
  sed -n "s/^$1://p" <<<"$info"
}

# 도는 저장도, 차례를 기다리는 저장도 없을 때까지 기다린다
wait_idle() {
  SECONDS=0
  read_info
  while [ "$(value rdb_bgsave_in_progress) $(value aof_rewrite_in_progress) $(value aof_rewrite_scheduled)" != "0 0 0" ]; do
    if [ "$SECONDS" -ge "$WAIT_SECONDS" ]; then
      fail "저장이 ${WAIT_SECONDS}초 안에 끝나지 않음"
    fi
    sleep 1
    read_info
  done
}

# 새로 쓰기 하나: 시키고, 끝나기를 기다리고, 이번 것이 성공했는지 본다
#   $1 명령   $2 몇 번 했나(Redis가 켜진 뒤부터)   $3 마지막 것이 성공했나
rewrite() {
  local before
  wait_idle      # 저절로 도는 저장과 겹치면 Redis가 거절한다
  before=$(value "$2")
  redis "$1" >/dev/null || fail "$1 명령을 Redis가 받지 않음"
  wait_idle
  # 횟수까지 보는 까닭: 도중에 Redis가 죽었다 켜지면 상태는 ok, LASTSAVE는 새 시각이라 한 것처럼 보인다. 횟수는 0으로 돌아간다
  if [ "$(value "$2")" -gt "$before" ] && [ "$(value "$3")" = ok ]; then
    log "$1 성공"
  else
    fail "$1 결과가 성공이 아님"
  fi
}

# 1. 만료된 값은 메모리에 없으므로 새로 쓴 파일에 들어가지 않는다
read_info
old_size=$(value aof_current_size)
rewrite BGSAVE rdb_saves rdb_last_bgsave_status
rewrite BGREWRITEAOF aof_rewrites aof_last_bgrewrite_status

# 2. 임시 파일은 60분 넘게 그대로인 것만 지운다(지금 저장하는 중인 파일을 건드리지 않게)
docker exec "$CONTAINER" find /data -maxdepth 1 -name 'temp-*' -mmin +60 -print -delete || fail "임시 파일을 지우지 못함"
redis SLOWLOG RESET >/dev/null || fail "느린 명령 기록을 비우지 못함"
left=$(redis DBSIZE) || fail "남은 값의 수를 읽지 못함"
log "파기 끝: 일기장 ${old_size} → $(value aof_current_size)바이트, 남은 값 ${left}개"

# 3. 하트비트
url=$(grep '^REDIS_CLEAN_HEARTBEAT_URL=' "$ENV_FILE" | cut -d= -f2- || true)
if [ -z "$url" ]; then
  log "하트비트 주소 없음: 건너뜀"
  exit 0
fi
curl -fsS -m 10 -o /dev/null "$url" || fail "하트비트를 보내지 못함"
log "성공: 하트비트 보냄"
