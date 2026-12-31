# 런북: 출시 전 잠금 열기와 다시 잠그기

요구사항 X-1, ADR-0017 결정 1. 공개 문서라 IP, 메일, 계정 이름은 적지 않는다.

## 1. 잠금은 둘이다

| 잠금 | 서버 `.env`의 이름 | 잠겨 있으면 | 여는 날 |
| --- | --- | --- | --- |
| 받기 | `DAMDA_PRELAUNCH_DOWNLOAD_LOCKED` | 받기 POST에 403 `PRELAUNCH_LOCKED`. 허용 목록 계정으로 로그인했을 때만 통과 | 2번이 모두 참인 날 |
| 메일 | `DAMDA_PRELAUNCH_MAIL_LOCKED` | 허용 목록 밖의 주소에는 보내지 않는다(응답은 누구에게나 같음). 가입 코드를 받을 수 없어 가입도 끝나지 않는다. 메일 기능은 아직 없고, 만들 때 이 값을 본다 | 가입을 여는 날(M3) |

- `true`는 잠김, `false`는 열림이다. 이름이 없거나 값이 비어도 잠긴다.
- 허용 목록(`DAMDA_PRELAUNCH_ALLOWLIST`)은 둘이 함께 쓴다.
- 화면의 받기 버튼은 따로다(`frontend/src/flags.ts`의 `OPEN_IN_PRODUCTION`). 막는 것은 서버이고 버튼은 안내다.

## 2. 받기를 열기 전에

모두 참이어야 연다. 하나라도 아니면 날을 미룬다.

1. `https://damda.dev/privacy`가 2027. 1. 2. 판이고 "바뀔 예정" 상자가 없다. 그 전에는 열지 않는다.
2. Redis 디스크 정리가 날마다 성공했다(redis.md 3번).
3. 받기 횟수 제한이 배포돼 있다(ADR-0017 결정 2. 같은 IP에서 10분에 100번). 여기에 쓰는 값을 처리방침에 어떻게 적을지 정했고, 고치기로 했으면 새 판이 적용됐다.
4. 일부러 낸 ERROR 하나가 Slack에 온다(monitoring.md 4번).
5. 템플릿 파일 버킷의 접근 로그가 꺼져 있다.
6. 개인정보 유출과 침해사고 때 할 일이 적혀 있다.
7. 공개한 노션 템플릿의 링크가 모두 열린다.

## 3. 값 바꾸기 (열 때와 잠글 때가 같다)

먼저 도는 배포가 없는지 본다. 맥의 저장소에서:

```
gh run list --branch main --limit 5
```

CI와 Deploy가 모두 `completed`여야 한다. Deploy는 main의 CI가 끝난 뒤에 시작하므로, CI가 돌고 있으면 곧 배포가 시작된다. 도는 것이 있으면 Deploy까지 끝나기를 기다린다. 배포 도중에 옛 이름표로 api를 띄우면 새 버전이 옛 버전으로 돌아갈 수 있다. 4번의 확인이 끝날 때까지 다른 PR을 병합하지 않는다.

서버에서:

```
sudo -u deploy nano /opt/damda/.env
```

열 때는 `DAMDA_PRELAUNCH_DOWNLOAD_LOCKED=false`, 잠글 때는 `true`. 메일 줄은 건드리지 않는다.

```
sudo -iu deploy
```

```
cd /opt/damda
```

```
docker inspect --format '{{.Config.Image}}' damda-api-1
```

`:` 뒤가 지금 이름표다. 다른 이름표를 넣으면 api의 버전이 바뀐다.

```
export TAG=지금이름표
```

```
docker compose config | grep _LOCKED
```

두 줄의 값이 뜻대로인지 본다. `flase` 같은 오타면 api가 켜지지 않으므로 여기서 멈추고 고친다.

```
docker compose up -d api
```

```
docker exec damda-api-1 printenv DAMDA_PRELAUNCH_DOWNLOAD_LOCKED DAMDA_PRELAUNCH_MAIL_LOCKED
```

- 바뀌는 동안 목록과 상세가 십여 초 실패할 수 있다. MySQL과 Redis는 다시 켜지지 않는다.
- **`docker compose restart api`로는 바뀌지 않는다.** 환경 변수는 컨테이너를 만들 때 정해지고, `restart`는 만들어 둔 컨테이너를 껐다 켤 뿐이다.

## 4. 확인

맥에서:

```
curl -s -c xsrf-jar.txt -o /dev/null https://damda.dev/api/v1/templates
grep XSRF-TOKEN xsrf-jar.txt | cut -f7 | sed 's/^/X-XSRF-TOKEN: /' > xsrf-header.txt
curl -s -b xsrf-jar.txt -H @xsrf-header.txt -X POST https://damda.dev/api/v1/templates/1/downloads
rm xsrf-jar.txt xsrf-header.txt
```

| 값 | 기대 |
| --- | --- |
| 열림 | `"deliveryType":"LINK"`와 노션 링크 |
| 잠김 | `"code":"PRELAUNCH_LOCKED"` |

## 5. 받기를 여는 날의 순서

1. 2번을 확인한다.
2. 3번으로 서버를 연다. 4번으로 확인한다. 이 확인도 받은 수에 들어간다.
3. `OPEN_IN_PRODUCTION`을 `true`로 바꾸는 PR을 병합한다. 화면을 먼저 켜면 방문자가 버튼을 누르고 403을 본다.
4. 배포가 끝나면 4번에서 쓰지 않은 템플릿 하나를 골라 받은 수를 적고, 와이파이와 휴대폰 데이터로 한 번씩 받는다. 2가 올라야 한다. 1만 오르면 앱이 모든 방문자를 한 사람으로 보고 있는 것이므로 6번으로 잠그고 원인을 찾는다.

## 6. 급히 다시 잠그기

3번으로 `true`로 바꾸고 4번으로 확인한다. 화면 버튼은 그대로 두어도 된다. 누르면 지금은 받을 수 없다는 문구가 나온다.

- 이미 내준 파일 링크는 막지 못한다. 만료되는 5분 뒤에 닫힌다. 노션 링크는 만료되지 않는다.

## 7. 메일 열기 (M3)

메일과 가입을 만든 뒤 여는 조건을 여기에 적는다. 그 전에는 `true`로 둔다.

## 8. 이미지를 되돌릴 때

잠금을 나누기 전의 이미지는 새 이름을 모른다. 옛 이름의 값도 받지 못하므로, 그 이미지로 되돌리면 받기가 잠긴다.
