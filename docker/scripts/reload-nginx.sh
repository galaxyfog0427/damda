#!/usr/bin/env bash
# certbot deploy 훅: 인증서가 실제로 바뀌었을 때만 certbot이 부른다 (ADR-0013 결정 3).
# 서버 자리: /etc/letsencrypt/renewal-hooks/deploy/damda-reload-nginx.sh (root, 755)
# Nginx는 켤 때 읽은 인증서를 쥐고 있다. 설정 검사 뒤 다시 읽게(reload) 한다. 이미 열린 접속은 끊기지 않는다.
set -euo pipefail

WEB_CONTAINER=damda-web-1

docker exec "$WEB_CONTAINER" nginx -t -q
docker exec "$WEB_CONTAINER" nginx -s reload
logger -t damda-renew -- "Nginx 다시 읽음 (${RENEWED_LINEAGE:-인증서 이름 모름})"