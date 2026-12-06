#!/usr/bin/env bash
# 인증서 갱신과 확인 (ADR-0013 결정 3, ADR-0014 결정 3).
# 서버 자리: /usr/local/sbin/damda-renew (root, 755). damda-renew.timer가 하루 두 번 부른다.
#   1. certbot renew: 바꿀 때가 아니면 아무것도 하지 않는다. 바꾸면 deploy 훅이 Nginx를 다시 읽게 한다
#   2. 손님이 받는 인증서가 14일 넘게 남았는지 (Nginx가 새 인증서를 다시 읽었는지까지 본다)
#   3. 둘 다 통과하면 하트비트. 하트비트가 끊기면 서버 밖 감시가 알린다
# 기록은 journald(damda-renew). 하트비트 주소는 /opt/damda/.env의 RENEW_HEARTBEAT_URL 한 줄만 읽는다(없으면 건너뜀).
set -euo pipefail

ENV_FILE=/opt/damda/.env
SITE=damda.dev
MIN_SECONDS=1209600   # 14일
RETRY_SECONDS=120     # snap 기본 타이머가 되살아나 같은 때 돌면 certbot 잠금에 걸린다. 잠깐 뒤 한 번 더

log() {
  echo "[renew] $*"
}

# 1. 갱신
if ! certbot renew --quiet; then
  log "갱신 실패, ${RETRY_SECONDS}초 뒤 한 번 더"
  sleep "$RETRY_SECONDS"
  if ! certbot renew --quiet; then
    log "갱신 다시 실패: 하트비트 보내지 않음 (자세한 것은 /var/log/letsencrypt/letsencrypt.log)"
    exit 1
  fi
fi
log "갱신 확인 끝"

# 2. 손님이 받는 인증서 (이 서버의 443에 damda.dev 이름으로 묻는다)
served=$(openssl s_client -connect 127.0.0.1:443 -servername "$SITE" </dev/null 2>/dev/null || true)
if ! printf '%s' "$served" | openssl x509 -noout -checkend "$MIN_SECONDS" >/dev/null 2>&1; then
  log "손님이 받는 인증서가 14일 안에 끝남(또는 확인 못 함): 하트비트 보내지 않음"
  exit 1
fi
log "손님이 받는 인증서 14일 넘게 남음"

# 3. 하트비트
url=$(grep '^RENEW_HEARTBEAT_URL=' "$ENV_FILE" | cut -d= -f2- || true)
if [ -z "$url" ]; then
  log "하트비트 주소 없음: 건너뜀"
  exit 0
fi
if curl -fsS -m 10 -o /dev/null "$url"; then
  log "성공: 하트비트 보냄"
else
  log "하트비트 보내기 실패"
  exit 1
fi