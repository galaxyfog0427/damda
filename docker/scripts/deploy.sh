#!/usr/bin/env bash
# 서버의 배포 스크립트 (ADR-0013 결정 7·8).
# 서버 자리: /opt/damda/deploy.sh (deploy 사용자). 배포 열쇠는 authorized_keys의 command=로 이 파일만 부른다.
#   CI:   SSH_ORIGINAL_COMMAND="이름표 지문"   (지문 = 저장소의 compose.yaml + deploy.sh + redis.conf를 이어 붙인 sha256)
#   사람: /opt/damda/deploy.sh 이름표          (지문 대조를 건너뜀. 비상 되돌리기용)
# 공개 저장소의 Actions 로그에 찍히므로 단계·상태 코드·초만 출력하고 앱 로그는 찍지 않는다.
set -euo pipefail

# 러너가 끊겨도(취소·시간 초과·tailnet 끊김) 끝까지 가서 되돌리기·Slack을 마친다 (#76 리뷰 1)
trap '' HUP PIPE

APP_DIR=/opt/damda
LOCK_FILE="$APP_DIR/.deploy.lock"
READY_URL=http://127.0.0.1:8081/actuator/health/readiness
SITE=damda.dev
WEB_URL="http://$SITE/"
API_URL="http://$SITE/api/v1/templates"
# 손님처럼 http로 들어가 https로 한 번 넘겨받고, 마지막에 닿은 주소가 https://인지 본다 (#87).
# http에서 바로 답하면 실패다(https가 없던 47de39c 이전 상자로는 되돌릴 수 없다).
# 주소록(DNS) 대신 이 서버(127.0.0.1)로 가고, 인증서는 진짜로 검사한다 (-k 없음)
SITE_CURL=(--resolve "$SITE:80:127.0.0.1" --resolve "$SITE:443:127.0.0.1" --location --max-redirs 1 --proto-redir "=https")
READY_SECONDS=90
API_RETRY_SECONDS=30   # api가 막 떠서 8080을 열기 전에는 502일 수 있다 (#80)
LOG_TAG=damda-deploy
API_CONTAINER=damda-api-1
CI_PATTERN='^([0-9a-f]{7,40}) ([0-9a-f]{64})$'
HAND_PATTERN='^([0-9a-f]{7,40})$'
FAIL_STEP=""

# 화면(Actions 로그)과 journald에 같은 한 줄을 남긴다
log() {
  echo "[deploy] $*" 2>/dev/null || true
  logger -t "$LOG_TAG" -- "$*" || true
}

# Slack에 한 줄. 웹훅은 .env에서 그 줄만 읽는다. 실패해도 배포 판단은 바꾸지 않는다
notify() {
  local url
  url=$(grep '^SLACK_WEBHOOK_URL=' "$APP_DIR/.env" | cut -d= -f2- || true)
  if [ -z "$url" ]; then
    log "Slack 주소가 .env에 없음"
    return 0
  fi
  curl -s -m 10 -o /dev/null -X POST -H 'Content-type: application/json' \
    --data "{\"text\":\"$(hostname): $1\"}" "$url" || log "Slack 보내기 실패"
}

# 상태 코드만. 서버에 닿지 못하면 000. 받은 것(옵션·주소)을 그대로 curl에 넘긴다
http_code() {
  curl -s -o /dev/null -w '%{http_code}' -m 3 "$@" || true
}

# 사이트 주소를 손님처럼 열어 상태 코드만. 서버에 닿지 못하면 000.
# 답은 받았는데 마지막에 닿은 주소가 https://가 아니면 http
site_code() {
  local code url
  read -r code url <<<"$(curl -s -o /dev/null -w '%{http_code} %{url_effective}' -m 3 "${SITE_CURL[@]}" "$1" || true)"
  if [ "$code" != 000 ] && [[ "$url" != https://* ]]; then
    code=http
  fi
  echo "$code"
}

# 준비됨 → 화면 → API 순서로 확인. 실패하면 FAIL_STEP에 이유를 남기고 1
check() {
  local code=000 out body final rc=0

  SECONDS=0
  while [ "$SECONDS" -lt "$READY_SECONDS" ]; do
    code=$(http_code "$READY_URL")
    if [ "$code" = 200 ]; then
      break
    fi
    sleep 2
  done
  if [ "$code" != 200 ]; then
    FAIL_STEP="준비됨 ${READY_SECONDS}초 초과(마지막 $code)"
    log "$FAIL_STEP"
    return 1
  fi
  log "준비됨 200 (${SECONDS}초)"

  # curl 실패 번호: 7 연결 안 됨, 22 4xx·5xx, 35 TLS 연결 실패, 60 인증서 검사 실패, 47 넘김이 너무 많음, 1 https가 아닌 곳으로 넘김
  # 본문 뒤에 줄을 바꿔, curl이 마지막에 닿은 주소를 붙인다(-w)
  out=$(curl -sf -m 5 "${SITE_CURL[@]}" -w '\n%{url_effective}' "$WEB_URL") || rc=$?
  if [ "$rc" != 0 ]; then
    FAIL_STEP="화면 확인 실패 (curl $rc)"
    log "$FAIL_STEP"
    return 1
  fi
  final="${out##*$'\n'}"
  body="${out%$'\n'*}"
  if [[ "$final" != https://* ]]; then
    FAIL_STEP="화면이 https로 끝나지 않음 ($final)"
    log "$FAIL_STEP"
    return 1
  fi
  if ! grep -q '/assets/' <<<"$body"; then
    FAIL_STEP="화면에 /assets/ 없음"
    log "$FAIL_STEP"
    return 1
  fi
  log "화면 통과 ($final)"

  # 5xx면 실패(Nginx가 api에 못 닿거나 앱이 고장). 3xx는 https로 따라가지 못하고 멈춘 것. 501(아직 만들지 않은 기능)만 예외
  # http는 https로 끝나지 않은 것이라 기다리지 않고 바로 실패
  SECONDS=0
  while :; do
    code=$(site_code "$API_URL")
    case "$code" in
      http)
        FAIL_STEP="API가 https로 끝나지 않음"
        log "$FAIL_STEP"
        return 1
        ;;
      501) log "API 통과 ($code, 아직 만들지 않은 기능)"; return 0 ;;
      000|3??|5??) ;;
      *) log "API 통과 ($code)"; return 0 ;;
    esac
    if [ "$SECONDS" -ge "$API_RETRY_SECONDS" ]; then
      FAIL_STEP="API가 $code"
      log "$FAIL_STEP"
      return 1
    fi
    sleep 1
  done
}

# 1. 입력 모양 검사. 받은 글 자체는 로그에 찍지 않는다
input="${SSH_ORIGINAL_COMMAND:-$*}"
want=""
if [ -n "${SSH_ORIGINAL_COMMAND:-}" ]; then
  if [[ "$input" =~ $CI_PATTERN ]]; then
    tag="${BASH_REMATCH[1]}"
    want="${BASH_REMATCH[2]}"
  else
    log "입력 모양이 아님 (CI)"
    exit 2
  fi
else
  if [[ "$input" =~ $HAND_PATTERN ]]; then
    tag="${BASH_REMATCH[1]}"
  else
    log "입력 모양이 아님. 사용법: deploy.sh 이름표(커밋 앞 7자리)"
    exit 2
  fi
fi

# 2. 운영 파일 지문 대조 (CI만). 다르면 컨테이너를 건드리기 전에 멈춘다
if [ -n "$want" ]; then
  # 파일이 없어도 여기서 끊기지 않고(|| true) 지문이 달라져 아래 알림으로 간다
  have=$({ cat "$APP_DIR/compose.yaml" "$APP_DIR/deploy.sh" "$APP_DIR/redis/redis.conf" || true; } | sha256sum | cut -c1-64)
  if [ "$have" != "$want" ]; then
    log "운영 파일이 저장소와 다름"
    notify "배포 멈춤: 운영 파일(compose.yaml·deploy.sh·redis.conf)이 저장소와 다름. 올린 뒤 Re-run"
    exit 1
  fi
  log "운영 파일 지문 같음"
else
  log "손으로 실행: 지문 대조 건너뜀"
fi

# 3. 한 번에 배포 하나
exec 9>"$LOCK_FILE"
if ! flock -n 9; then
  log "다른 배포가 도는 중"
  exit 1
fi

# 4. 지금 떠 있는 api의 이름표 = 되돌릴 곳 (손 배포처럼 스크립트 밖에서 띄운 것도 잡는다)
prev_image=$(docker inspect --format '{{.Config.Image}}' "$API_CONTAINER" 2>/dev/null || true)
prev="${prev_image##*:}"

# 5. 받기 → 띄우기 → 확인
cd "$APP_DIR"
log "시작: ${prev:-없음} → $tag"
export TAG="$tag"
# 서버에 없는 이미지만 받는다. api·web은 커밋마다 이름표가 새것이라 늘 받는다.
# mysql·redis는 같은 이름표로 다시 올라와도 받지 않는다. 받으면 배포할 때 DB가 다시 켜진다(12/25). 새로 받는 때는 우리가 정한다(런북 deploy.md 5번)
if ! docker compose pull --quiet --policy missing 2>&1 | logger -t "$LOG_TAG"; then
  log "이미지 받기 실패"
  notify "배포 실패: $tag 이미지를 받지 못함 (떠 있는 것은 그대로)"
  exit 1
fi

if docker compose up -d 2>&1 | logger -t "$LOG_TAG" && check; then
  docker image prune -af --filter until=168h 2>&1 | logger -t "$LOG_TAG" || log "이미지 정리 실패"
  log "성공: ${prev:-없음} → $tag"
  exit 0
fi

# 6. 실패: Flyway 오류인지 보고(로그는 옮기지 않음) 이전 이름표로 되돌린다
log "실패: $tag"
flyway=""
api_logs=$(docker logs --tail 300 "$API_CONTAINER" 2>&1 || true)
if grep -qiE 'flyway.*(exception|failed|error)' <<<"$api_logs"; then
  flyway=" / Flyway 실패 의심"
fi

if [ -z "$prev" ] || [ "$prev" = "$tag" ]; then
  notify "배포 실패: $tag (${FAIL_STEP:-띄우기 실패}${flyway}). 되돌릴 다른 상자 없음, 서버를 봐 주세요"
  exit 1
fi

export TAG="$prev"
if docker compose up -d 2>&1 | logger -t "$LOG_TAG" && check; then
  log "되돌림 성공: $prev"
  notify "배포 실패: $tag (${FAIL_STEP:-띄우기 실패}${flyway}) → $prev 로 되돌림"
else
  log "되돌리기도 실패: $prev"
  notify "배포 실패: $tag, 되돌리기($prev)도 실패. 바로 서버를 봐 주세요${flyway}"
fi
exit 1