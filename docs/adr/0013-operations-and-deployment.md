# ADR-0013: 운영은 NCP 서버 한 대에 Docker Compose로 올리고, 이미지는 CI가 만들어 GHCR에 두며, 서버에는 Tailscale로만 들어가 배포한다

- 날짜: 2026-11-26
- 상태: 승인 (2026-11-28, 정현)
- 작성: 초안은 멘토 AI, 판단은 정현

> 7번 운영 구성의 1부(M2 전에 정할 결정 1~14)다. 2부(Redis 운영, 백업과 복구 뒤 다시 지우기, 부하 테스트 대상)는 받기 전에 ADR-0015로 따로 정한다. 관측성은 ADR-0014다.

> **쉽게 말하면**
> 1. 운영 서버는 NCP 서버 한 대(CPU 2개, 메모리 8GB)이고, 그 안에서 Docker Compose로 Nginx·Spring·MySQL(받기 전에 Redis)을 띄운다. 밖으로 열린 문은 80·443 둘뿐이다.
> 2. main에 병합하면 GitHub Actions가 이미지 둘을 만들어 GHCR에 올리고, 서버에 들어가 새 이미지로 바꾼다. 이미지 이름표가 커밋 번호라서, 되돌릴 때는 이전 번호로 다시 띄운다.
> 3. 서버의 관리 문(SSH)은 인터넷에 열지 않는다. 정현의 기기와 배포 작업만 Tailscale(우리 기기끼리만 보이는 사설망)로 들어간다.
> 4. https 인증서는 Let's Encrypt에서 무료로 받아 자동으로 바꾼다. 주소록(DNS)은 Cloudflare에 두되 사이에 끼어들게(프록시) 하지 않는다.
> 5. 파일 창고는 NCP Object Storage, 운영 비밀값은 서버의 파일 한 곳, 출시 전 잠금은 서버 설정값 하나로 건다.

## 맥락

- 운영은 NCP 서버 한 대 + Compose이고 앞에 Nginx를 둔다. HTTPS는 Nginx에서 끝나고 Spring은 http로 받는다. Spring은 `forward-headers-strategy: native`로 Nginx가 덮어쓴 메모만 믿으며, 그 전제로 Spring의 포트를 서버 밖에 열지 않는다(ADR-0005, ADR-0007 3-4). 운영 설정 `application-prod.yaml`은 이미 DB 주소·비밀번호를 환경 변수로 받고 springdoc을 끈다.
- M2(목표 12/3, 공식 12/6)부터 main 병합이 곧 운영 배포다(ADR-0006, 요구사항 N-10). M2에는 공개 URL에서 목록·상세가 보이고, 앱이 죽거나 서버가 멈추면 서버 밖 감시가 알린다(ADR-0014).
- 저장소는 공개다. 비밀값·서버 IP·관리 도구 주소는 공개 문서에 쓰지 않는다(N-6, 03 9-2). 공개 저장소에서 자체 러너는 쓰지 않는다(01의 10번).
- 프론트 AI는 `frontend/` 밖을 고칠 수 없다. 새 최상위 폴더가 생기면 `.claude/settings.json`의 Edit deny에 더해야 한다(ADR-0012 감수).
- 크레딧: 그린루키 20만 원(2027-11-30까지), 신규 가입 10만 원(발급일부터 3개월, 첫 서버 직전에 신청). 지금 예산 알림은 월 3만 원이다(03 7번).
- NCP 요금(11/26, VAT 별도): High CPU-g3(CPU 2·메모리 4GB) 월 66,240원, Standard-g3(CPU 2·메모리 8GB) 월 82,240원, 공인 IP 월 4,032원, 서버 아웃바운드는 월 20GB 무료 뒤 GB당 100원. 3세대 서버 요금에는 기본 스토리지가 들어 있지 않다. 계산은 결정 1.
- 정현은 배포·리눅스·Nginx·HTTPS·NCP가 처음이다. 첫 배포(어림 16시간, 1.8배로 약 29시간)가 M2의 가장 큰 위험이다(03 12번). board에서는 Docker·Compose, GitHub Actions(CI), Redis 운영 설정을 해 봤다.
- 기기: 맥(Apple 칩, 개발), 윈도우 데스크탑(x86, 무거운 실험), NCP(운영). 이미지는 CI(x86)에서 만든다(01의 9번).
- Let's Encrypt는 만료 알림 메일을 2025-06-04에 끝냈고, 인증서 유효 기간을 2027-02-10부터 64일, 2028-02-16부터 45일로 줄인다.
- 지금 `backend/compose.yaml`은 로컬 개발 전용(MySQL 하나)이다. 운영 Compose는 이 ADR이 새로 정한다.

## 결정 1: 서버는 NCP 3세대 Standard s2-g3(CPU 2·메모리 8GB) 한 대로 시작한다

- VPC, KVM 3세대 Standard s2-g3, Ubuntu 24.04 LTS [확인 필요: g3에서 고를 수 있는지], 기본 스토리지 SSD(CB1) 30GB, 공인 IP 1개. 서버는 월 요금제로 만든다(31일 달에는 시간 요금제가 2,208원 비싸다) [확인 필요: 첫 달 일할 방식].
- 한 달 약 90,460원 + VAT. VAT는 별도 결제라(11/26 정현 확인) 크레딧은 이용료만 덮어 약 3.3개월(3개월 10일쯤) 가고, 그동안 정현이 매달 VAT 약 9,000원을 낸다 [확인 필요: 첫 청구서]. 유효 기간이 짧은 신규 크레딧 10만 원부터 빠져 두 번째 달 초에 다 쓰므로 버려지는 금액은 없다.
- 컨테이너마다 메모리 상한을 두고(결정 10), 첫 배포 뒤 `docker stats`로 실측한다. 어림은 약 1.9~3.2GB다(M4 관측성 포함). 8GB면 M4까지 여유가 있다.
- 스왑 파일 2GB를 둔다 [잠정]: 갑자기 몰릴 때 프로세스가 죽는 대신 느려지게 한다. 스왑을 자주 쓰는 것이 사양을 올릴 신호다.
- 그래도 모자라면 관측성을 Grafana Cloud로 빼거나(ADR-0014 결정 5의 대안), 같은 Standard 종류 안에서 스펙 변경으로 CPU 4·메모리 16GB(월 170,240원)로 올린다.
- 예산 알림을 월 12만 원(50·80·100%)으로 다시 정한다(03 7번의 "예상 월 비용 × 1.2": 약 10만 원 × 1.2).

선택지:

| | c2-g3 4GB | **s2-g3 8GB (선택)** | Micro-g3 1GB | DB·Redis를 매니지드로 |
| --- | --- | --- | --- | --- |
| 월 (VAT 포함 어림) | 약 8.2만 원 | 약 10만 원 | 서버 1년 무료, 공인 IP 등은 과금 | 서버 + 매니지드 요금 [확인 필요] |
| 메모리 여유 | 어림으로 M4까지 들어감, 빠듯 | 넉넉 | Spring 하나도 빠듯 | 서버는 줄일 수 있음 |
| 크레딧 기간 (VAT는 별도 결제라 이용료만) | 약 4.0개월 | 약 3.3개월 | — | 더 짧아질 가능성 |

이유:
1. v1 규모에서 서버를 정하는 것은 요청 수가 아니라 메모리다(요구사항 3번의 용량 산정). 우리 묶음의 어림은 1.9~3.2GB이고 컨테이너 상한 합(3.42GB)과 서버 자체(0.4~0.6GB)를 더하면 4GB에 거의 닿아, c2-g3는 빠듯하다.
2. c2-g3에서 8GB로 가는 길은 스펙 변경이 아니라 서버를 옮기는 일이다(스펙 변경은 같은 서버 타입 안에서만, 11/28 검토 T2). 처음부터 s2-g3면 그 일이 없다.
3. 크레딧은 약 3.3개월로, 정현이 정한 "크레딧으로 3개월 이상"을 지킨다. CPU 1개에 메모리가 큰 상품은 3세대에 없다(CPU 1개는 Micro 1GB뿐).

감수하는 것:
- c2-g3보다 한 달 약 1.8만 원(VAT 포함) 더 들고 크레딧이 약 0.7개월 일찍 끝난다. 크레딧은 2027-03 중순쯤 끝나고, 그대로 두면 그 뒤 매달 약 10만 원(VAT 포함)이 든다. 크레딧을 거의 다 쓸 때 **정현의 집 서버(성능은 높지 않음)로 옮기는 것을 1순위로 검토**한다(11/26 정현). Compose는 그대로이고, 들어오는 길은 Cloudflare Tunnel이 후보라 그때 결정 3·5와 ADR-0007 3-4를 다시 본다. 다음 후보는 Lightsail 4GB 같은 싼 곳이다.
- 서버 한 대라 서버가 멈추면 사이트 전체가 멈춘다. 알림은 서버 밖 감시가 하고(ADR-0014), 서버를 잃으면 백업으로 새로 세운다(2부).
- 메모리 어림이 틀리면 M4에 사양을 올리거나 관측성을 줄인다.

## 결정 2: 서버 한 대에 Docker Compose로 띄우고, 밖으로는 80·443만 연다

```
NCP ACG: 들어오는 문 80, 443 (모두에게)  ·  22 없음 (결정 7)  ·  나가는 문 TCP·UDP 1-65535, ICMP (0.0.0.0/0)
 │
 └ 서버 (Ubuntu 24.04)
    ├ web    Nginx + 화면 파일       공개: 80, 443
    ├ api    Spring                  8080(Nginx만), 8081 관리(Compose 안 + 서버의 127.0.0.1)
    ├ mysql  MySQL 8.4 + 볼륨         3306(Compose 안)
    └ redis  (2부) Redis + 볼륨       6379(Compose 안)
```

- 운영 DB는 같은 서버의 MySQL 컨테이너다(ERD 9번이 넘긴 "운영 DB 자리").
- 바깥 벽은 NCP의 ACG다. 직접 만든 ACG에는 기본 규칙이 없어 나가는 규칙(Outbound)도 적어야 한다. 없으면 apt, GHCR, Let's Encrypt, Resend 465, 창고, Tailscale, Better Stack·Slack으로 가는 요청이 막힌다.
- Docker가 공개한 포트로 오는 요청은 ufw 규칙을 거치기 전에 컨테이너로 돌려진다(Docker 문서 "Docker with ufw"). 그래서 ufw에 기대지 않고, 공개할 것(web의 80·443) 말고는 포트를 열지 않거나 `127.0.0.1`에만 묶는다.
- M4 관측성은 별도 Compose 파일로 더한다(ADR-0014 결정 5).

버린 선택지:
- **서버 둘(web과 앱을 나눔)**: 장애를 나눌 수 있지만 비용이 두 배이고 v1에 얻는 것이 없다.
- **Cloud DB for MySQL(매니지드)**: 백업·패치를 NCP가 해 주는 큰 장점이 있다. 하지만 월 비용이 더 들고 [확인 필요], 백업·복구 리허설(M4)을 직접 해 보는 이야기가 줄어든다.
- **쿠버네티스**: v3(01의 6번 표).

감수하는 것:
- OS·DB·이미지 패치와 백업을 정현이 직접 한다. OS 보안 업데이트는 자동 설치(unattended-upgrades)하고, 재부팅이 필요한지는 주간 점검에서 본다(2부의 백업, 런북).

## 결정 3: HTTPS 인증서는 Let's Encrypt를 서버의 certbot으로 받고 자동으로 바꾼다

- certbot은 snap으로 설치한다(ARI는 certbot 4.1.0부터이고, 우분투 24.04 apt판은 2.9.0이다). 웹 루트 방식으로, Nginx가 `/.well-known/acme-challenge/`를 서버의 한 폴더에서 내준다. 인증서 폴더(`/etc/letsencrypt`)는 web 컨테이너에 읽기 전용으로 연결한다.
- 첫 발급만 Nginx를 띄우기 전에 standalone 방식으로 한 번 한다(인증서가 없으면 443 설정으로 Nginx가 뜨지 않기 때문). 첫 발급 방식은 갱신 설정에 남아 다음 갱신 때 80번을 두고 Nginx와 부딪히므로, Nginx를 띄운 직후 `certbot reconfigure --cert-name damda.dev --webroot -w <확인 폴더>`로 바꾸고 `certbot renew --dry-run`으로 확인한다(M2 확인 목록).
- 갱신은 `renew.sh` 타이머 하나(하루 두 번, 무작위 지연)가 하고, certbot이 설치하며 만든 기본 타이머는 끈다. 둘이 따로 돌면 한쪽이 certbot 잠금에 걸려 거짓 실패가 난다(ADR-0014 결정 3). 새 인증서를 받으면 `/etc/letsencrypt/renewal-hooks/deploy/`의 훅이 web 컨테이너의 Nginx를 다시 읽게 한다(끊기지 않음).
- 갱신 시점은 날짜를 박지 않고 certbot 기본값과 ARI(인증 기관이 알려 주는 갱신 시점)를 따른다. 그러면 64일·45일로 짧아져도 설정을 바꿀 필요가 없다.
- 대상은 `damda.dev`와 `www.damda.dev`(결정 5) [잠정].
- DNS에 CAA 레코드를 두어 Let's Encrypt만 우리 도메인의 인증서를 발급할 수 있게 한다.
- 만료·갱신 실패 감시는 ADR-0014 결정 3이다.

버린 선택지:
- **NCP Certificate Manager**: 무료(Cloud Basic) 인증서는 NCP 로드 밸런서·Global Edge에만 붙는다. 서버의 Nginx에 쓰려면 유료(Advanced)이고, 로드 밸런서는 월 요금이 더 든다.
- **유료 SSL**(Name.com 권유): 돈을 내도 자동 갱신의 일은 그대로다.
- **Caddy**: 자동 HTTPS가 들어 있는 웹 서버라 이 결정이 거의 필요 없어진다. 하지만 Nginx로 정한 ADR-0005·0007의 설정과 이야기를 바꾸고, 국내 실무 자료는 Nginx가 훨씬 많다.
- **certbot을 컨테이너로**: 가능하지만 서버에 설치하는 것보다 한 단계(갱신 루프, 다시 읽기 신호) 더 복잡하다.

감수하는 것:
- 서버에 certbot이라는 프로그램 하나와 타이머가 더 생기고, 갱신 실패는 우리가 지켜봐야 한다(ADR-0014 결정 3).

## 결정 4: Nginx는 경로를 나누고 헤더를 정리하며, 화면 응답에 보안 헤더를 붙인다

경로:

```
80   /.well-known/acme-challenge/   → 인증서 확인 파일
     그 밖                           → https로 301
443  /api/                           → api:8080
     /assets/                        → 화면 파일, Cache-Control: public, max-age=31536000, immutable
     그 밖                            → 화면 파일, 없는 파일이면 index.html (index.html은 Cache-Control: no-cache)
     (패스키 때) /webauthn/, /login/webauthn → api (주소를 /api로 옮길 수 없을 때만, ADR-0007 결정 5)
     (소셜 로그인을 하면) 돌아오는 주소     → api (ADR-0005, 경로는 그때)
```

Spring으로 넘길 때 (ADR-0006 결정 5, ADR-0007 3-4):
- `X-Forwarded-For $remote_addr`(덧붙이지 않고 덮어씀), `X-Forwarded-Proto $scheme`, `X-Forwarded-Host $host`, `X-Forwarded-Port $server_port`, `Host $host`
- `traceparent ""`, `tracestate ""`: 빈 값으로 두면 Nginx가 그 헤더를 넘기지 않는다. 밖에서 온 값을 지우는 것이다.
- `api`라는 이름은 Nginx가 켤 때 한 번만 IP로 바꿔 둔다. api만 다시 만들어지면 옛 IP로 보내 502가 이어지므로 `upstream api { zone api 64k; server api:8080 resolve; }`와 `resolver 127.0.0.11 valid=10s;`(Docker 안 DNS)로 넘긴다(무료판은 1.27.3부터).

화면 응답에 붙이는 헤더:
- `Content-Security-Policy` 초안
  ```
  default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self' data: https://<썸네일 버킷 공개 주소>;
  font-src 'self'; connect-src 'self'; object-src 'none'; base-uri 'self'; form-action 'self';
  frame-ancestors 'none'; upgrade-insecure-requests
  ```
  [확인 필요: 첫 배포 때 브라우저 콘솔. 프론트 라이브러리가 `<style>` 태그를 끼워 넣으면 `style-src`를 고친다. 썸네일 공개 주소의 모양]
- `Strict-Transport-Security: max-age=31536000; includeSubDomains`
- `X-Content-Type-Options: nosniff`, `Referrer-Policy: strict-origin-when-cross-origin`
- `/studio`, `/admin`, `/me`, `/library`로 시작하는 화면에는 `X-Robots-Tag: noindex`(N-12). 화면은 SPA라 HTML 하나를 같이 쓰므로, 주소마다 다른 noindex는 응답 헤더로 준다. `robots.txt`는 이 네 구역을 Disallow하지 않는다. 막으면 로봇이 noindex를 보지 못해 다른 곳의 링크로 검색에 남을 수 있다(요구사항 N-12의 "robots.txt와 noindex로"는 ADR PR에서 "noindex로(robots.txt로 막지 않음)"로).
- 접속 로그 형식(쿼리 문자열·Referer를 남기지 않음)은 ADR-0014 결정 4다.

그 밖:
- API 응답의 보안 헤더는 Spring Security 기본값을 쓰고 Nginx가 또 붙이지 않는다.
- `server_tokens off`(버전 숨김), TLS 1.2·1.3, HTTP/2 [확인 필요: 그때의 Mozilla 권장 설정].
- Nginx의 `add_header`는 현재 블록에 하나도 없을 때만 위의 것을 물려받고, `always`가 없으면 200·301 같은 응답에만 붙는다(404·5xx에서 CSP·HSTS가 빠짐). 보안 헤더는 `always`를 붙여 파일 하나로 묶고 블록마다 `include`한다. `proxy_set_header`(`X-Forwarded-*`·`traceparent`)도 상속 규칙이 같아 파일 하나로 묶는다.
- 첫 배포 때 확인: `/api/없는주소`가 HTML이 아니라 404 ProblemDetail(ADR-0005), 로그에 실제 사용자 IP(ADR-0007 3-4), `traceparent`를 넣어 보내도 응답의 `X-Trace-Id`가 서버가 만든 값, 404 응답에도 보안 헤더, api만 다시 띄운 뒤 `/api`가 502로 남지 않음.
- 올리기 크기 상한(`client_max_body_size`)은 제작자 화면 때 정한다(ADR-0010 결과의 4주 차).

이유:
1. 02의 3번 "7번"과 ADR-0005·0006·0007이 넘긴 규칙을 한곳에 모은다.
2. CSP는 HTML 문서를 지키는 헤더라서 HTML을 주는 Nginx가 붙인다. 화면 응답은 Spring을 거치지 않는다.
3. `index.html`을 캐시하지 않고 이름에 해시가 붙은 파일만 오래 캐시해야, 배포 뒤에 옛 화면이 남지 않는다(ADR-0005 결과).

버린 선택지:
- **보안 헤더를 모두 Spring에서**: 화면 파일은 Spring을 거치지 않아 CSP가 붙지 않는다.
- **CSP를 처음에는 보고만(Report-Only)**: 위반을 막지 않고 알리기만 하는 방식이다. 화면이 단순하고 첫 배포 때 브라우저로 바로 확인할 수 있어 처음부터 막는다.

감수하는 것:
- CSP가 화면 기능을 막을 수 있다. 첫 배포와 새 프론트 라이브러리를 들일 때 콘솔을 본다. 프론트 AI의 계획 7항목에 "CSP에 걸리는 것"을 묻는 줄을 더할지는 하네스 셋째 칸(07 6-1)에서 본다.

## 결정 5: DNS는 Cloudflare에 두고 프록시는 끄며, v1에 CDN은 두지 않는다

- Cloudflare 무료 플랜에 `damda.dev`를 더하고, Name.com에서 네임서버만 Cloudflare 것으로 바꾼다. 등록 업체와 갱신은 Name.com 그대로다(03 9-1, 2027-10 검토).
- 모든 레코드는 DNS only(회색 구름)다.
  - `damda.dev` A → 공인 IP
  - `www` CNAME → `damda.dev`, Nginx가 `https://damda.dev`로 301 [잠정]
  - CAA → Let's Encrypt만(결정 3)
  - Resend의 발신 도메인 레코드(SPF·DKIM·DMARC, 도쿄, ADR-0011)
- 바꾸기 전에 같은 레코드를 Cloudflare에 먼저 만들어 둔다(네임서버가 바뀌는 동안 두 곳이 섞여도 같은 답).
- 바꾸기 전에 Name.com에서 DNSSEC(DS 레코드)이 꺼져 있는지 본다. 켜진 채 바꾸면 연결 오류가 나므로, 켜져 있으면 끄고 하루 넘게 기다린다. Cloudflare의 DNSSEC은 그 뒤에 켠다.
- 공인 IP는 DNS를 보면 누구나 알 수 있지만, 공개 문서에는 `<운영 서버>`로 쓴다(03 9-2).
- CDN은 v2 후보다. 그때는 썸네일 버킷만 앞에 둘 수 있게 ADR-0010이 버킷을 나눠 두었다.

이유:
1. 2027-10에 Cloudflare 등록 업체로 옮기면 DNS도 Cloudflare여야 한다(03 9-1). 지금 옮겨 두면 메일 레코드 같은 것을 두 번 옮기지 않는다.
2. 프록시를 끄면 사용자가 NCP 서버에 바로 오므로 ADR-0007 3-4의 "믿을 프록시"와 Nginx가 보는 사용자 IP가 그대로다.
3. 무료다.

버린 선택지:
- **Name.com DNS 그대로**: 지금 할 일이 하나 적다. 옮기기로 하면 그때 다시 옮긴다. 옮기지 않기로 하면 이것도 괜찮은 선택이다.
- **NCP Global DNS**: 존당 월 550원 + 질의 요금으로 작지만 무료가 아니고, 주소록이 NCP 계정에 묶인다(서버를 옮길 때 같이 옮겨야 함).
- **Cloudflare 프록시 켜기**: CDN·공격 완화가 붙지만, 사용자 IP 읽기·인증서·믿을 프록시 목록이 모두 바뀐다(ADR-0007 3-4). v2에 CDN을 볼 때 다시 본다.

감수하는 것:
- 계정이 하나 늘어난다(운영 구글 메일 + 2단계 인증).

## 결정 6: 이미지는 CI가 두 개 만들어 GHCR에 공개로 올리고, 이름표는 커밋 번호다

- `damda-api`: `backend/Dockerfile`. 다단계(Gradle 빌드 → `eclipse-temurin:25-jre`), 루트가 아닌 사용자로 실행.
- `damda-web`: `docker/web.Dockerfile`. 다단계(CI와 같은 `.nvmrc`의 Node 24로 `frontend` 빌드 → Nginx 안정판 + `docker/nginx/` 설정). 화면 파일과 Nginx 설정이 한 상자에 들어가 함께 바뀐다(02의 3번 "정적 파일을 이미지에 싣는 방법").
- 빌드는 CI(ubuntu, x86)에서 `linux/amd64` 하나만 만든다(01의 9번).
- 레지스트리는 GHCR(`ghcr.io/galaxyfog0427/damda-api`, `…/damda-web`)의 공개 이미지다. 워크플로의 `GITHUB_TOKEN`(`packages: write`)으로 올린다. 공개 여부는 저장소에서 물려받지 않으므로, 첫 push 뒤 두 패키지의 설정에서 Public으로 바꾼다. 그 뒤 서버는 로그인 없이 받는다.
- 이름표는 커밋 번호(짧은 SHA)다. `latest`는 쓰지 않는다(ADR-0003의 기반 이미지 규칙과 같은 이유: 어느 상자인지 알 수 없다).
- 기반 이미지는 메이저·마이너를 고정하고, Dependabot에 `docker` 생태계를 더한다 [잠정].
- 이미지에 `.env`나 비밀값을 넣지 않는다(`.dockerignore`, 결정 9).

이유:
1. 공개 저장소라 이미지에 감출 것이 없고, GitHub Packages는 공개 패키지가 무료다.
2. `GITHUB_TOKEN`으로 올려 따로 키를 만들지 않는다.
3. 같은 상자를 어디서든 쓴다(서버, 필요하면 데스크탑의 부하 테스트 환경).

버린 선택지:
- **NCP Container Registry**: 서버와 같은 클라우드라 받기가 빠르지만, 저장에 Object Storage 요금이 붙고 NCP 키를 GitHub에 넣어야 한다.
- **Docker Hub**: 익명 내려받기 한도가 있다 [확인 필요].
- **서버에서 빌드**: 서버의 메모리·CPU를 빌드가 쓰고, "CI가 시험한 그 상자를 올린다"가 깨진다.

감수하는 것:
- 한 번 공개한 패키지는 비공개로 되돌릴 수 없다(GitHub 문서). 이미지에 비밀값이 들어가지 않는지는 PR 템플릿의 "공개 금지 정보 없음" 확인으로 본다.

## 결정 7: 배포는 GitHub Actions가 하고, 서버에는 Tailscale로만 들어간다

흐름 (M2 전에는 손으로 실행, M2부터 main 병합마다):

```
1. CI(ci.yml) 통과
2. 이미지 둘 빌드 → GHCR에 올림 (이름표 = 커밋)
3. Tailscale GitHub Action: 러너가 임시 노드(tag:ci)로 tailnet에 들어옴
     연결 값은 신원 연동(OIDC): 워크플로에 id-token: write, Tailscale에 이 저장소 main으로 묶은 신원.
     tag:ci는 정책 파일에 먼저 만든다
4. 배포 전용 SSH 키로 서버의 배포 사용자에 접속 → deploy.sh <커밋> 만 실행
     authorized_keys의 restrict,command= 로 이 키는 deploy.sh만. deploy.sh는 SSH_ORIGINAL_COMMAND에서
     커밋 하나만 받아 16진수 7~40자인지 검사한 뒤 쓴다. 러너는 고정해 둔 서버 호스트 키로 확인
5. deploy.sh: 이전 이름표 적기 → compose pull → up -d
     → 준비됨(127.0.0.1:8081/actuator/health/readiness)을 최대 90초 기다림
     → 화면과 목록 API를 한 번씩 불러 봄
     → 실패: 이전 이름표로 다시 띄우고 Slack 알림, 실패로 끝남
     → 성공: 오래된 이미지 정리
6. 배포 둘이 겹치지 않게 concurrency 그룹
```

- 서버의 SSH(22)는 ACG에서 막는다. 정현의 맥·폰도 Tailscale로 접속한다.
- tailnet 정책 파일을 기본(모든 기기가 서로 통신)에서 바꾼다: `tag:ci` → `tag:server:22`, 정현 → `tag:server:22`(M4에 Grafana 포트를 더함), 그 밖은 막는다. 서버는 `tag:server`로 등록해 키 만료가 꺼지게 한다(사용자 기기로 등록하면 180일 뒤 만료되어 배포와 접속이 함께 끊긴다).
- 서버를 만든 첫날만 정현의 지금 IP에 22를 잠깐 열어 Tailscale을 설치하고 닫는다(런북 "서버 준비").
- 비상: Tailscale이 안 될 때는 NCP 콘솔에서 ACG에 정현의 IP로 22를 잠깐 연다(런북 "비상 SSH").
- 외부 액션은 커밋 SHA로 고정한다(지금 `ci.yml`의 규칙과 같음).
- 배포 실패는 GitHub의 기본 실패 메일과 `deploy.sh`의 Slack 알림으로 안다. Slack 주소는 서버의 `.env`에 있어 GitHub에 두지 않는다.

선택지:

| | 가. 22번 열기(키로만) | **나. Tailscale (선택)** | 다. 서버가 당겨 가기 | 라. 자체 러너 |
| --- | --- | --- | --- | --- |
| 인터넷에 열린 관리 문 | 22 | 없음 | 없음 | 없음 |
| GitHub에 두는 것 | SSH 키 | SSH 키(서버까지 가는 길은 tailnet뿐) + 연결 값 | 없음 | 러너 등록 |
| 배포 결과가 보이는 곳 | Actions | Actions | 서버 로그·Slack | Actions |
| 더 배울 것 | 없음 | Tailscale | 감시 스크립트·타이머 | — |
| 비고 | 국내 글에 가장 흔함 | 관리 도구 접속 길도 생김 | 쿠버네티스 GitOps와 같은 생각 | 공개 저장소라 금지(01의 10번) |

이유:
1. 회사에서는 서버의 관리 문을 인터넷에 직접 열지 않고 VPN이나 배스천 뒤에 둔다. Tailscale은 그것을 개인 규모로 하는 방법이다.
2. 같은 통로로 M4의 Grafana·actuator를 공개 도메인 없이 본다(N-12, ADR-0014 결정 5). SSH 터널을 따로 배울 필요가 없다.
3. GitHub 쪽이 털려도 그 키로 할 수 있는 일은 `deploy.sh` 하나이고, 그것도 tailnet 안에서만이다.
4. Jenkins는 서버나 컨테이너를 하나 더 운영하는 일이라 M2 전에 들이지 않는다. 비교는 v2다(03 15번 2, 4-2).

버린 선택지:
- **가. 22번 열기(키로만)**: 가장 흔하고 단순하며, 비밀번호를 끄고 키만 쓰면 대부분 충분하다. 다만 봇의 두드림이 하루 종일 로그를 채우고, SSH 프로그램에 취약점이 나오면 바로 노출된다. **M2가 Tailscale 때문에 막히면 가로 바꾸는 것을 비상안으로 둔다.**
- **다. 서버가 당겨 가기**: 열 문이 아예 없는 큰 장점이 있다. 하지만 서버에 새 이미지 감시 스크립트와 타이머를 직접 짜야 하고, 배포 성공·실패가 Actions에 보이지 않는다.
- **라. 자체 러너**: 공개 저장소에서는 남의 PR이 우리 서버에서 코드를 돌릴 수 있어 GitHub이 권하지 않는다.
- **Jenkins**: v2.

감수하는 것:
- 계정이 하나 늘어난다. Tailscale의 무료 Personal 플랜은 비상업 용도다(우리는 무료 개인 프로젝트). 임시 노드는 월 1,000분이고 액션이 끝나면 바로 로그아웃해 배포 한 번은 몇 분이다 [어림 3분]. 사용량은 주간 점검에서 본다.
- Tailscale이 멈추면 배포와 정현의 접속이 멈춘다. 사이트는 계속 돈다.
- 배포마다 api가 다시 뜨는 수십 초 동안 `/api`가 502다. 무중단 배포는 v2다. 서버 밖 감시는 연속 실패 때만 알리게 해서 배포마다 울리지 않게 한다(ADR-0014 결정 1).

## 결정 8: 되돌리기는 이전 이름표로 다시 띄우는 것이고, DB 바꾸기는 앞으로만 간다

- 되돌리기는 `deploy.sh <이전 커밋>`이다(런북 "롤백"). 서버는 직전 이름표를 적어 두고, GHCR에는 이름표가 모두 남는다.
- Flyway 마이그레이션은 되돌리지 않는다(ERD의 Flyway 규칙). 표를 바꾸는 변경은 "더하기 → 옮기기 → 빼기"를 서로 다른 배포로 나눠, 어느 단계에서든 직전 상자로 되돌릴 수 있게 한다. ADR-0006의 "계약을 깨는 변경의 순서"와 같은 생각이다.
- 마이그레이션이 중간에 실패하면 MySQL은 되돌리지 못해 표가 반쯤 바뀐 채 실패 기록이 남고, Flyway는 그 버전을 다시 돌리지 않는다. 이전 이름표로 되돌려도 표는 그대로다. 런북 "롤백"에 ERD 7번의 "손으로 되돌림 → repair → 다시 배포"를 넣고, deploy.sh의 실패 알림에 Flyway 실패인지 적는다.
- 데이터가 망가졌을 때의 복구는 백업으로 한다(2부).

버린 선택지:
- **`latest`로 띄우기**: 무엇이 떠 있는지, 무엇으로 되돌릴지 알 수 없다.
- **DB도 함께 되돌리기**: 그 사이에 쌓인 데이터를 잃는다.

감수하는 것:
- 표나 칸을 지우는 배포 뒤에는 상자를 되돌릴 수 없다. 빼기 단계는 옮기기 단계를 하루 이상 지켜본 뒤에 한다.

## 결정 9: 운영 비밀값은 서버의 파일 한 곳에 둔다

- `/opt/damda/.env`: 배포 사용자만 읽을 수 있게(권한 600) 두고, Compose가 `env_file`로 넣는다.
  - DB 비밀번호, (2부) Redis 비밀번호, Resend API 키(ADR-0011), Object Storage 키(서브 계정, 결정 11), 받은 수 세기의 IP 해시 키(ADR-0010), 출시 전 잠금 값과 허용 목록(결정 13), Slack 웹훅 주소(ADR-0014), Spring 프로필 `prod`.
- 사본은 정현의 비밀번호 관리자에 둔다(서버를 잃었을 때 다시 만들기용).
- 공개 저장소에는 이름만 적은 `docker/.env.example`을 둔다. 이 파일은 `.claude/settings.json`의 `Read(**/.env.*)` 금지에 걸려 AI가 열지 못하므로, 리뷰는 PR diff로 본다.
- GitHub Secrets에는 배포에 필요한 것만 둔다: Tailscale Client ID·Audience(OIDC라 오래 사는 비밀은 없음), 배포 SSH 키, 서버 호스트 키(known_hosts용). LocalStack 토큰은 파일 저장 PR에서 더한다(ADR-0010, 지금 `ci.yml`에는 Secrets가 없다).
- 비밀값을 바꿀 때(런북): `.env`를 고치고 그 서비스만 `docker compose up -d`로 다시 띄운다.

이유:
1. 비밀값이 있는 곳이 적을수록 샐 곳도 적다. GitHub 계정이 털려도 앱의 비밀값은 나가지 않는다.
2. 배포가 비밀값을 옮기지 않으므로 Actions 로그에 실수로 찍힐 일이 없다.

버린 선택지:
- **GitHub Secrets에 두고 배포 때 `.env`를 써 주기**: 흔한 방식이지만 비밀값이 두 곳에 생기고, 앱 비밀값이 GitHub을 지나간다.
- **NCP Secret Manager**: 앱이 시작할 때 SDK로 읽어 와야 하고 요금이 있다 [확인 필요]. 비밀값이 열 개도 안 되는 v1에는 무겁다.

감수하는 것:
- 서버 안에서는 docker 권한이 있으면 `docker inspect`로 환경 변수가 보인다. docker 권한은 루트와 같으므로, 배포 사용자를 지키는 것이 곧 비밀값을 지키는 것이다(결정 7의 키 묶기, tailnet).

## 결정 10: 앱은 UTC로 돌고, 관리 주소는 서버 안에만 두며, 천천히 끈다

- 시간대: JVM에 `-Duser.timezone=UTC`(ERD 0번: Spring 패스키 표가 시각을 시간대 없이 넘김). 컨테이너 기본도 UTC다. MySQL 서버도 UTC인지 첫 배포 때 확인한다 [확인 필요: `SELECT @@global.time_zone`].
- 관리 포트: `management.server.port=8081`. Compose 안과 서버의 `127.0.0.1:8081`에만 열고, Nginx는 이 포트를 모른다(ADR-0005, N-12). 내보내는 것은 `health`(M4에 `prometheus`)뿐이다.
- 헬스 그룹: 쿠버네티스 밖이라 `management.endpoint.health.probes.enabled=true`로 직접 켠다. 준비됨에는 DB와 (2부) Redis를 넣는다. 메일은 넣지 않고 메일 헬스 지표를 끈다(`management.health.mail.enabled=false`, ADR-0011).
- 종료: Spring 기본의 우아한 종료(단계마다 최대 30초) + Compose `stop_grace_period: 40s`(ADR-0011: docker stop은 기본 10초 뒤 강제로 끈다). Dockerfile의 ENTRYPOINT는 exec 형식(`["java", …]`)으로 써서 JVM이 SIGTERM을 직접 받게 한다(셸 형식이면 신호가 JVM에 가지 않는다).
- 메모리: 컨테이너 상한(`mem_limit`)과 JVM `-XX:MaxRAMPercentage=60` [잠정: 첫 배포 실측 뒤 숫자].
- 다시 시작: 모든 서비스 `restart: unless-stopped`. MySQL·Redis에 헬스체크를 두고 api는 `depends_on: condition: service_healthy`.
- 로그는 표준 출력으로만 쓴다(파일 없음). 모으고 지우는 것은 ADR-0014 결정 4다.

이유:
1. ERD와 ADR-0011이 7번으로 넘긴 것(JVM UTC, `stop_grace_period`, 메일 헬스)을 받는다.
2. 관리 주소를 다른 포트에 두면 Nginx 설정을 실수해도 actuator가 밖으로 열리지 않는다. 두 겹이다.
3. 살아 있음·준비됨이 있어야 배포가 "떴다"와 "손님을 받을 수 있다"를 구별한다(N-10, 쿠버네티스로 옮길 때도 그대로 쓴다).

버린 선택지:
- **관리 주소를 8080에 함께**: 설정 하나가 적지만, Nginx가 `/actuator`를 넘기는 실수 하나로 열린다.

감수하는 것:
- 테스트·로컬 설정에서 관리 포트를 신경 써야 한다(로컬은 8080에 같이 두어도 됨) [잠정].

## 결정 11: 파일 창고는 NCP Object Storage로 정한다

ADR-0010 결정 1이 "7번에서 요금·공개 방식·정식 출시 여부를 보고 고른다"고 넘긴 것이다.

- 버킷: 썸네일(파일마다 읽기 공개, 목록 비공개), 템플릿(비공개, 만료 링크로만), (2부) 백업(비공개). 이름은 [잠정].
- 키: Sub Account로 Object Storage 권한만 가진 사용자를 만들어 그 키를 서버 `.env`에 둔다(ADR-0010 결과). 정현의 메인 계정 키는 쓰지 않는다.
- 요금: 저장 GB·월 28원, 쓰기 요청 1만 건 45원·읽기 1만 건 4원, 인터넷 아웃바운드 GB당 100원. 우리 규모에서는 거의 아웃바운드만 남는다(월 수백 원 어림).
- M2 썸네일: 템플릿 시험의 썸네일(07 7-3)을 `UUID.png`로 콘솔에서 올리고 파일마다 공개한 뒤 V2 시드에 키를 넣는다(ERD 7번). CSP `img-src`에 썸네일 공개 주소를 넣는다(결정 4).
- 만료 링크 동작(이름 붙이기, Cache-Control)과 체크섬은 5주 차 첫 파일 배포 때 운영에서 받기 한 번으로 확인한다(ADR-0010 결과 그대로) [확인 필요].

선택지:

| | **Object Storage (선택)** | Ncloud Storage |
| --- | --- | --- |
| 출시 상태 | 정식 상품 | 2025-04-17 OBT 출시. 릴리스 노트에 정식 출시 기록이 없다(2026-07 Object Lock 추가) |
| 공개 방식 | 버킷·파일마다 ACL | 버킷 정책 |
| 공개 차단 | 문서에 없음 | 있음 |
| 수명 주기(오래된 것 지우기) | 있음(2부 백업에 씀) | API 목록에 있음 |
| 저장 요금 | GB·월 28원 | 상품 페이지 예시 28원 또는 32원(판마다 다름) [확인 필요] |

이유:
1. 정식 상품을 먼저 쓴다. 11/13 정현의 판단("정식 출시 기록이 없어 구현에 제한된 게 있다면 조심스럽게 고려해야")과 같은 방향이다.
2. ADR-0010의 "버킷 둘" 규칙(템플릿 버킷에 파일을 올리는 길에는 공개 표시 코드가 아예 없다)이 공개 차단 기능 없이도 실수를 막는다.

버린 선택지:
- **Ncloud Storage**: 원하는 모양(버킷 정책, 공개 차단)에 더 가깝다. 정식 출시되면 v2에서 다시 본다.

감수하는 것:
- 템플릿 버킷을 창고 차원에서 잠그는 장치가 없다. 테스트("템플릿 버킷에 공개 파일이 없다", ADR-0010)로 지킨다.
- 업계 표준과 다르다. AWS S3는 2023-04부터 새 버킷에 공개 차단을 켜고 ACL을 끄는 것이 기본이고, 공개 그림은 비공개 버킷 + CDN으로 내는 모양이 흔하다. 썸네일의 파일마다 공개(ACL)는 그 전 방식이다. 템플릿 쪽(비공개 + 만료 링크)은 표준과 같다. NCP Object Storage의 버킷 정책 지원은 [확인 필요: 버킷 만들 때].

## 결정 12: 운영 파일은 ADR-0004가 정해 둔 `docker/`에, 썸네일 생성기는 새 폴더 `tools/thumbnails/`에 두고, 두 폴더를 프론트 AI의 쓰기 금지에 더한다

ADR-0004 결정 1의 저장소 그림에 `docker/`(compose·Nginx·모니터링 설정, board와 같은 이름)가 이미 있다. ADR-0012는 이 폴더를 "새 최상위 폴더가 생기면 Edit deny에 더한다"의 예로 들었다. 이 결정은 그 자리를 그대로 쓰고, `tools/`만 새로 더한다.

```
backend/Dockerfile                  api 이미지
docker/web.Dockerfile               web 이미지 (화면 빌드 + Nginx)
docker/compose.yaml                 운영 Compose
docker/nginx/                       Nginx 설정, 보안 헤더 파일
docker/scripts/deploy.sh            배포·되돌리기
docker/.env.example                 비밀값 이름만
(2부) docker/redis/redis.conf, docker/scripts/backup.sh
(M4) docker/compose.monitoring.yaml, docker/monitoring/
tools/thumbnails/make_thumb.py      썸네일 생성기 (07 7-3)
tools/thumbnails/specs/*.json       템플릿마다 명세
```

- 서버에는 저장소를 통째로 받지 않고 `docker/`의 필요한 파일만 둔다 [잠정: 옮기는 방법은 첫 배포 PR에서].
- 두 폴더를 만드는 PR에서 `.claude/settings.json`의 Edit deny에 `Edit(/docker/**)`, `Edit(/tools/**)`를 더한다. 그 경로는 샌드박스의 쓰기 금지에도 자동으로 더해진다(ADR-0012). 프론트 AI가 보안 헤더나 배포 스크립트를 바꾸지 못한다. 빠뜨려도 CI의 `fe-boundary`(`fe/` 브랜치는 `frontend/` 안만 바꿀 수 있음)가 3겹째로 막는다.
- `tools/`는 이 결정이 ADR-0004 결정 1의 저장소 그림을 넓힌 것이다. 승인한 ADR은 고치지 않으므로(용어 사전 "ADR") ADR-0004는 그대로 둔다.
- 썸네일 생성기에는 폰트 파일을 넣지 않는다(크고, Noto Sans CJK는 OFL이라 받아서 쓸 수 있다). 지금 코드의 폰트 경로는 리눅스 경로라 맥에서는 바로 돌지 않는다. 폰트가 든 컨테이너로 돌리는 방법을 README에 적는다 [잠정].

이유:
1. Nginx 설정에는 보안 헤더가 들어 있다. 화면 파일 옆(`frontend/`)에 두면 프론트 AI가 고칠 수 있다.
2. 썸네일을 20개, 50개로 늘리고 틀을 고칠 때 같은 결과를 다시 만들 수 있어야 한다. 생성기는 공개해도 되는 코드다. "썸네일을 코드로 만든 이야기"(07 1-5의 블로그 ⑤)의 근거도 저장소에 남는다.
3. `docker/`는 이미 승인된 ADR-0004의 이름이고 board와 같아, 새 이름을 만들 이유가 없다.

버린 선택지:
- **Nginx 설정을 `frontend/`에**: 프론트 AI가 고칠 수 있다.
- **`deploy/` 같은 새 이름**: ADR-0004와 이름이 어긋나고 얻는 것이 없다.
- **생성기를 프로젝트 문서에만**: 채팅 작업 공간이 사라지면 다시 만들기 어렵고, 저장소에서 보이지 않는다.

감수하는 것:
- `.claude/settings.json`을 바꾸는 PR은 하네스 규칙에 닿으므로, 망가뜨려 보기 한 줄(프론트 AI가 `docker/`에 쓰기 → 막힘)을 첫 배포 PR에서 다시 한다.

## 결정 13: 출시 전 잠금은 서버 설정값으로 걸고, 화면은 빌드 변수로 숨긴다

요구사항 X-1의 모양을 그대로 확정한다(03 4-1의 [잠정: 7번 채팅에서 설명 뒤 확정], 05의 11/12 "잠금 중 받기 POST는 서버도 막음").

- 서버: `.env`의 잠금 값(켬·끔)과 허용 목록(정현의 메일 셋: 운영 계정, 공식 제작자 계정, 역할 없는 시험 회원. 역할이 있는 계정은 탈퇴할 수 없어(A-10) 탈퇴까지 시험하려면 하나 더 필요하다).
  - ① 메일 다섯 종류는 보내기 직전 한 곳에서 허용 목록에만 실제로 보낸다(ADR-0011 결정 7). 응답은 누구에게나 같다.
  - ② 받기 POST는 허용 목록 계정으로 로그인했을 때만 통과한다. 그 밖은 로그인 여부와 관계없이 403 + 잠금 코드다 [잠정: 코드 이름은 구현 PR, 예 `PRELAUNCH_LOCKED`]. 로그인하지 않은 요청에 401을 주면 "로그인하면 받을 수 있다"로 읽히므로 같은 403을 준다.
  - 라이브러리 다시 받기는 주문이 있는 회원만 되므로, 잠금 중에는 허용 목록 계정만 해당된다. 따로 막지 않는다.
- 화면: 운영 빌드 변수(예 `VITE_PRELAUNCH=true`)로 가입·받기·라이브러리 입구를 숨긴다. 진짜 문은 서버이고 화면은 안내다.
- 켜는 때: M2 바로 뒤, 받기가 운영에 올라가기 전(4주 차, 03 4-1). 처음 배포할 때부터 켠 채로 둔다.
- 푸는 때: M3. 런북 "출시 전 잠금 풀기" = 서버 `.env`를 고쳐 api를 다시 띄우고, 화면 빌드 변수를 끄는 PR을 배포한다. M3 확인 목록에 "레이트 리밋·처리방침·운영 패스키·ERROR 알림이 동작한다"를 함께 둔다.
- 테스트: 잠금이 켜지면 허용 목록 밖 계정과 비로그인의 받기 POST는 403, 허용 목록 계정은 통과. 허용 목록 밖 주소로는 메일을 보내지 않음(ADR-0011의 테스트).

이유:
1. 진짜 문은 서버다. 주소는 공개 저장소와 API 문서에 다 보인다(03 4-1). ADR-0005 결정 3의 "운영 화면을 지키는 것은 주소 숨기기가 아니라 서버의 권한 검사"와 같은 생각이다.
2. 정현은 운영에서 실제 흐름(가입 → 받기 → 라이브러리)을 끝까지 시험할 수 있다.

버린 선택지:
- **화면만 숨김**: 주소를 알면 받기가 된다.
- **사이트 전체에 비밀번호(Basic 인증)**: 포트폴리오 URL을 면접관이 열 수 없고, 서버 밖 감시도 막힌다.
- **접속 IP 허용**: 정현이 밖에서 휴대폰으로 시험할 수 없다(ADR-0007의 "라. 접속 IP 제한"과 같은 이유).

감수하는 것:
- 서버 값과 화면 값이 따로라 어긋날 수 있다(화면은 열렸는데 서버가 잠겨 있으면 403 안내가 보인다). 풀 때는 런북 하나로 둘 다 바꾼다.

## 결정 14: 쿠버네티스에 올릴 수 있는 앱의 원칙을 지키고, MSA는 하지 않는다

원칙 (01의 6번 표 "6 배포"와 10번이 이 ADR에 적기로 한 것):
1. 앱은 상태를 갖지 않는다. 세션은 Redis(ADR-0007), 파일은 창고(ADR-0010)에 있다.
2. 설정·비밀값은 밖에서 넣는다(결정 9). 상자는 모든 환경에서 같다.
3. 이름표는 커밋 번호다. `latest`는 쓰지 않는다(결정 6).
4. 살아 있음·준비됨이 따로 있다(결정 10).
5. 우아하게 끈다(결정 10).
6. 로그는 표준 출력으로 쓴다(ADR-0014 결정 4).
7. 상자 하나에 프로세스 하나다(Nginx와 Spring을 한 상자에 넣지 않음).
8. 시간은 UTC다.
9. 예약 작업은 한 번만 돈다(v1에 생기면 그때, 03 5-1). 서버의 정기 작업(인증서 갱신, 백업)은 앱 밖, 서버의 타이머에 둔다.
10. 서버 안의 파일에 기대지 않는다. 볼륨은 DB·Redis·인증서(+ 확인 폴더)와 (M4) Prometheus·Grafana 데이터만이다.

MSA는 하지 않는다:
- 앱은 하나다(모듈러 모놀리스). 기능별 패키지 + 네 층 + ArchUnit이 기능 사이의 경계를 지킨다(ADR-0004).
- 이유: 혼자 만들고 서버도 한 대다. 서비스를 나누면 네트워크 호출, 분산 트랜잭션, 배포 순서가 새 실패 지점이 되는데 v1에서 얻는 것이 없다. 패키지 경계가 지켜지면 필요해질 때 떼어 낼 수 있다(progress-summary 13번의 판단).

감수하는 것:
- 한 기능의 메모리 문제가 앱 전체를 멈출 수 있다. 서버 밖 감시와 (M4) 서버 안 감시로 빨리 안다.

## 결과

- **첫 배포 PR(3주 차 끝~4주 차)**: `backend/Dockerfile`, `docker/`(Compose, Nginx, `deploy.sh`, web Dockerfile, `.env.example`), 배포 워크플로, `.claude/settings.json`의 Edit deny(`docker/`, `tools/`), `application-prod.yaml`(관리 포트, 헬스 그룹, 메일 헬스 끔), Dependabot `docker` [잠정]. 망가뜨려 보기: 프론트 AI가 `docker/`에 쓰기 → 막힘.
- **런북**(`docs/runbook/`, 공개 문서라 IP·주소는 자리 표시, 03 9-2): 서버 준비(첫날 22 → Tailscale(`tag:server`)·정책 파일 → 22 닫기, ACG Outbound, 배포 사용자, Docker, 보안 업데이트 자동 설치, 스왑, journald·rsyslog), 배포·되돌리기, 비밀값 바꾸기, 비상 SSH, 인증서 수동 갱신, 출시 전 잠금 풀기(M3).
- **판단 뒤 할 일 순서**: 계정 → Cloudflare(DNSSEC 확인 먼저) → Resend → NCP 크레딧·예산 알림·서브 계정·버킷·썸네일 → 서버 → 첫 배포 → 인증서 → 감시 → ADR-0011의 발송 확인.
- **ADR-0014**: 서버 밖 감시, 알림 통로, 인증서 만료·갱신 실패, 로그 보관, 서버 안 감시 방향, SLO.
- **2부(ADR-0015 예정)**: Redis 운영(받기 전), 백업과 복구 뒤 다시 지우기(M3 전), 부하 테스트 대상(9주 차 전).
- **요구사항**: 이 ADR과 함께 X-1·N-5·N-12, 3번 머리의 숫자 목표(SLO·용량 산정), 5번 열린 질문 표를 고친다. 용어 사전은 따로 보강한다.
- **아키텍처 그림**: 03 5번의 "7번 ADR의 배치 그림"은 7·10번 결정 때 그린 배치 그림을 다듬어 포트폴리오 v1 전에 쓴다.
- **11번(레이트 리밋)**: CDN이 없으므로 사용자 IP는 Nginx가 덮어쓴 `X-Forwarded-For` 하나다. Nginx에서 막을지 앱에서 막을지는 11번에서 정한다.
- **03 7번 표**: 예산 알림 12만 원, 신규 크레딧 신청은 서버를 만들기 직전.
- **승인한 ADR에 대한 06의 고침**(06 4번 끝, 문구는 ADR PR 때 옮김): 승인한 ADR은 고치지 않으므로 여기 남긴다. ADR-0007 3-3: `MeResponse`에 `email`이 있다(A-5의 비밀번호 바꾸기가 재설정 요청을 부르려면). 로그인·로그아웃 주소와 401·403 코드 이름(`UNAUTHENTICATED`, `ACCESS_DENIED`, `CSRF_TOKEN_INVALID`)은 계약을 따른다. ADR-0004 결정 2: ArchUnit 버전과 의존 방향 해석(기능의 domain → `global.error` 허용). 요구사항 쪽(5번 표 "에러 코드 이름"·D-9)은 요구사항을 고친다.

## 다시 검토할 때

- 메모리가 모자라거나 스왑을 자주 쓰면 → 결정 1(관측성을 밖으로, 또는 스펙 변경으로 4·16GB).
- 크레딧을 거의 다 쓸 때(2027-03 초쯤) → 1순위 정현의 집 서버(Cloudflare Tunnel), 다음 Lightsail 4GB 같은 싼 곳, 아니면 NCP 유지.
- Tailscale의 무료 조건이 바뀌거나 배포를 막으면 → 결정 7의 가.
- Ncloud Storage가 정식 출시되거나, CDN(v2)을 들이거나, 서버를 옮길 때 → 결정 11을 표준 모양(비공개 버킷 + 공개 차단 + CDN 또는 버킷 정책)으로.
- 결제·광고처럼 수익이 생기면 → Tailscale·Better Stack의 무료 조건(둘 다 개인·비상업용으로 본다).
- v2: 무중단 배포, CDN, Jenkins 비교, 다른 이용자 업로드(올리기 길과 창고를 다시 봄).

## 참고

- NCP 지역별 요금: https://ncloud.com/charge/region
- NCP SSD Server 상품(3세대 요금에 기본 스토리지 미포함, 월·시간 요금제): https://www.ncloud.com/product/compute/ssdServer
- NCP Server 상품(Micro 1년 무료): https://www.ncloud.com/product/compute/server?region=KR
- NCP 서버 사양(g3): https://guide.ncloud-docs.com/docs/server-spec-vpc , 스펙 변경(같은 상품 유형 안에서만): https://api.ncloud-docs.com/docs/compute-vserver-server-changeserverinstancespec
- NCP 크레딧 이용 안내(유효 기간이 먼저 끝나는 것부터): https://ncloud.com/main/creditInfo , 신규 가입 크레딧: https://www.ncloud.com/main/creditEvent?tab=1
- NCP ACG(기본 규칙 없음): https://guide.ncloud-docs.com/docs/server-acg-vpc
- NCP Certificate Manager: https://guide.ncloud-docs.com/docs/certificatemanager-troubleshoot-issue
- Ncloud Storage 릴리스 노트: https://guide.ncloud-docs.com/docs/ncloudstorage-releasenote , Object Storage 사양·요금 기준: https://guide.ncloud-docs.com/docs/objectstorage-spec
- Docker와 ufw: https://docs.docker.com/engine/network/packet-filtering-firewalls/
- Let's Encrypt 만료 알림 종료: https://letsencrypt.org/2025/06/26/expiration-notification-service-has-ended , 64일: https://letsencrypt.org/2026/10/07/64-day-certs , 45일: https://letsencrypt.org/2025/12/02/from-90-to-45
- ACME Renewal Information(RFC 9773): https://datatracker.ietf.org/doc/html/rfc9773 , certbot 4.1.0(ARI): https://community.letsencrypt.org/t/certbot-4-1-0-release/238369 , 우분투 24.04 certbot 2.9.0: https://packages.ubuntu.com/noble/python3-certbot
- certbot reconfigure: https://www.simplified.guide/certbot/renewal-config-update
- nginx `proxy_set_header`: https://nginx.org/r/proxy_set_header , `add_header`: https://nginx.org/en/docs/http/ngx_http_headers_module.html#add_header , upstream `resolve`: https://www.getpagespeed.com/server-setup/nginx/nginx-upstream-resolve
- Google noindex와 robots.txt: https://developers.google.com/search/docs/advanced/crawling/block-indexing
- Cloudflare DNS FAQ·프록시 상태: https://developers.cloudflare.com/dns/troubleshooting/faq , https://developers.cloudflare.com/dns/proxy-status/ , DNSSEC 끄기: https://developers.cloudflare.com/learning-paths/get-started/add-domain-to-cf/disable-dnssec
- GitHub Packages 요금: https://docs.github.com/en/billing/concepts/product-billing/github-packages , 패키지 공개 여부: https://docs.github.com/en/packages/learn-github-packages/configuring-a-packages-access-control-and-visibility
- Tailscale 요금: https://tailscale.com/pricing?plan=personal , GitHub Action(OIDC): https://tailscale.com/kb/1276/tailscale-github-action , 정책 파일: https://tailscale.com/docs/features/access-control/acls , 키 만료: https://tailscale.com/docs/features/access-control/key-expiry , 태그: https://tailscale.com/docs/features/tags , 임시 노드: https://tailscale.com/docs/features/ephemeral-nodes
- Flyway 실패한 마이그레이션과 repair: https://www.baeldung.com/spring-boot-flyway-repair
- Spring Boot 참조 문서 "Kubernetes Probes": https://docs.spring.io/spring-boot/reference/actuator/endpoints.html#actuator.endpoints.kubernetes-probes
- docker stop 기본 대기: https://docs.docker.com/reference/cli/docker/container/stop.md
- S3 새 버킷의 공개 차단·ACL 끔 기본값(2023-04): https://aws.amazon.com/blogs/aws/heads-up-amazon-s3-security-changes-are-coming-in-april-of-2023

## 정현의 판단 (대화에서 옮김)

- 11/26 설명 확인(ADR-0005 전체, ADR-0007 3-4): 통과. 해시 붙은 파일 이름과 RemoteIpValve("보낸 쪽을 믿는다")는 설명 페이지 "요청이 지나가는 길"로 보충했다.
- 11/26 비용: VAT는 별도 결제다(정현 확인). "우선 NCP 크레딧은 다 써봐요 우리. 한 3 4개월 정도요. 우선 NCP로 쓰고, 크레딧을 거의 다 쓰는 시점에 가능하면 제 서버용 컴퓨터로 옮기는 방안도 생각해보자구요." 서버용 컴퓨터는 "성능이 막 좋지는 않을" 것이라고 했다.
- 11/27 결정 1·2·9·10: "묶음 A는 다 좋네요."
- 11/27 결정 11: Ncloud Storage가 정식 출시 기록이 없어 Object Storage로 가는 흐름이 맞는지 묻고("그냥 Object Storage를 사용해도 상관 없나요?"), 버킷 둘 규칙이 공개 차단을 대신한다는 설명을 들은 뒤 추천대로. S3는 공개 차단이 기본이라는 업계 표준과의 차이도 들었다(결정 11 감수).
- 11/27 결정 3·4·5: "일단 오케이입니다." "묶음 B들도 추천 좋네요"
- 11/27 결정 6·7·8·12: "Tailscale 등 안해본 것들도 있기도하고, 제 머릿속으론 그려지는데 좀 어려운 안도 있어서 말씀 주신 추천안들이 좋겠네요"
- 11/27 결정 13·14: "D와 E도 마찬가지에요. 제가 해보지 못 했던, 아직 개념들이 잘 머릿속으로 그려지지 않는 내용들이어서 추천대로 부탁드려요"
- 11/27 7번 나누기: "추천으로 하죠" → 2부는 ADR-0015로, 받기 전(12/7 주 전)에 판단한다.
- 11/27 계정: "이것도 추천으로 해요. 다 만들어 둔 계정은 따로 없어요" → Cloudflare·Better Stack·Tailscale·Slack을 운영 구글 메일로 새로 만든다.
- 11/28 최대 노력 검토 반영. T1(ERROR 알림을 M3 전에 최소 조각으로, ADR-0014 결정 5)과 T3(승인한 ADR은 고치지 않고 새 ADR에 대체·확장 문장을 적음, 결정 12의 `tools/`): "T1와 T3 모두 추천대로 부탁드려요." T2(스펙 변경은 같은 서버 타입 안에서만)는 c2-g3로 시작하는 판단은 그대로 두고 서버 첫날 확인한다. 나머지 고칠 것(A1~A28)은 검토 추천대로 넣었다.
- 11/28 승인 전 질문 둘(06 고침의 자리, 옛 ADR 상태 줄 표시): "추천대로 부탁드릴게요." → 06의 고침은 결과에 한 줄로 남기고 ADR-0007·ADR-0004는 고치지 않는다. 옛 ADR 상태 줄에는 "일부 대체" 표시를 달지 않는다(용어 사전 규칙 그대로).
- 11/28 승인: "오케이 다 훑어보긴 했고 승인할게요."
- 11/28 결정 1 다시: CPU 1개에 메모리를 늘린 상품을 물었고(3세대에는 없음), 크레딧 30만 원으로 3개월이 되는지 확인한 뒤 "오케이 c2가 간당간당하면 s2로 가야죠." → s2-g3.

