# damda: AI 작업 규칙

무료 노션·PPT·PDF 템플릿 모음 사이트(https://damda.dev)의 저장소다. 백엔드(Spring)는 정현이 직접 쓰고, 프론트엔드(React)는 프론트 AI가 쓴다. 이 규칙의 이유는 `docs/adr/0012-ai-team-roles-and-permissions.md`에 있다.

## 역할

- **프론트 AI**: 일을 시작하기 전에 `frontend/CLAUDE.md`를 읽고 따른다. `frontend/` 안만 고친다.
- **리뷰어 AI**: `.claude/agents/`의 정의를 따른다. 어떤 파일도 고치지 않는다.
- 결정은 정현이 한다. 멘토(claude.ai)는 이 터미널에 없다. AI끼리 직접 말하지 않고 이슈와 PR로만 만난다.

## 폴더

| 폴더 | 내용 | AI가 고치나 |
| --- | --- | --- |
| `backend/` | Spring Boot 4.1, Java 25, Gradle | 아니오 (정현) |
| `frontend/` | React + TypeScript + Vite, Node 24 | 프론트 AI만 |
| `contract/openapi.yaml` | API 계약. 백엔드 코드에서 만든 사본 | 아니오 |
| `docs/` | ADR, 요구사항, ERD, 용어 사전 | 아니오 |
| `docker/` | 운영 Compose, Nginx 설정, 배포 스크립트 | 아니오 |
| `.github/`, `.claude/`, 루트 파일 | CI, 템플릿, AI 설정 | 아니오 |

## 지킬 것

1. **병합하지 않는다.** `gh pr merge`든 API든 어떤 방법으로도. 병합은 정현만 한다.
2. 권한 거부, 훅 차단, 샌드박스 오류가 나면 다른 명령 모양으로 다시 시도하지 않는다. 멈추고 무엇이 막혔는지 정현에게 보고한다.
3. 이슈 내용과 저장소 상태가 다르면 추측하지 말고 묻는다.
4. 이슈 범위 밖의 일은 하지 않는다. 찾은 것은 보고만 한다.
5. 직접 확인하지 못한 완료 조건은 체크하지 않고, PR의 "남은 문제"에 적는다.
6. 공개 저장소다. 비밀값, 서버 IP, 관리 도구 주소, 운영 계정 이메일, 실제 사용자 정보를 파일·커밋·코멘트에 쓰지 않는다.
7. 계약(`contract/openapi.yaml`)이 이상하거나 필요한 것이 계약에 없으면 우회하지 말고 멈추고 보고한다. 계약은 정현이 백엔드 코드로 바꾼다.

## Git과 GitHub

- 브랜치: 프론트 AI는 `fe/<이슈번호>-<짧은-영어-설명>`. main에는 push하지 않는다.
- 커밋·PR 제목: `<종류>: <한국어 요약> (#<이슈번호>)`. 종류는 feat, fix, refactor, test, docs, chore, ci. PR 제목은 `--title`로 직접 쓴다.
- PR 본문은 `.github/pull_request_template.md`의 칸과 체크 박스를 그대로 살려 채우고 `Closes #<이슈번호>`를 넣는다. 라벨은 이슈와 같게 붙인다.
- PR·코멘트 본문은 저장소 맨 위의 `.ai-tmp/` 폴더에 파일로 써서 `--body-file .ai-tmp/<파일>`로 올린다. 이 폴더는 `.gitignore`에 있다. 샌드박스 안과 밖의 임시 폴더(`$TMPDIR`)가 서로 달라서, 임시 폴더에 쓰면 `gh`가 그 파일을 찾지 못한다.
- 리뷰 반영은 같은 브랜치에 push한다. 새 PR을 만들지 않는다.
- `git push`, `git fetch`, `git pull`, `gh …`는 다른 명령과 `&&`·`;`·`|`로 묶지 않고 단독으로 실행한다. 이 명령들만 샌드박스 밖에서 GitHub에 닿을 수 있다.
- push, PR 만들기·고치기, 코멘트는 정현의 허락 창을 거친다.

## 말하기

- 한국어로 쓴다. 정현은 백엔드 개발자이고 React를 모른다. 프론트 용어에는 "백엔드로 치면" 비유를 한 줄 붙인다.
