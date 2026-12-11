-- V2: 첫 템플릿 시드 (ERD 7번, 2026-12-11)
-- 제작자 화면이 생기기 전이라 첫 공식 템플릿을 이 파일로 넣는다. 자리 회원은 CREATOR 런북에서 진짜 공식 계정으로 옮긴다(ERD 7번).
-- 이 파일은 병합하면 고치지 않는다(Flyway가 체크섬을 기억함). 바꿀 것은 V3부터 새 파일로.
-- 시각은 UTC_TIMESTAMP(6)(ERD 0번). 한 문장 안의 UTC_TIMESTAMP(6)는 모두 같은 값이다.

-- 자리 회원: 이메일 로그인 정보가 없어 로그인할 수 없다. 약관 버전 SEED = 동의 기록이 아님(ERD 2-1)
INSERT INTO member (id, nickname, status, terms_version, created_at, updated_at)
VALUES (1, 'damda', 'ACTIVE', 'SEED', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6));

-- 공식 제작자 프로필
INSERT INTO creator (id, member_id, name, bio, official)
VALUES (1, 1, 'damda', NULL, TRUE);

-- 템플릿 7개: 노션(받는 방식 LINK), 받는 조건 GENERAL, 공개(PUBLISHED)
-- 목록은 처음 공개한 시각 ↓, 같으면 id ↓(ERD 6번). 일곱 줄이 같은 시각이라 id가 큰 줄이 목록 앞에 온다.
-- 그래서 목록 순서의 거꾸로 적는다: 맨 아래 줄(id 7)이 목록 맨 앞이자 첫 화면 "새로 담은 템플릿"의 앞 장.
INSERT INTO template (id, creator_id, title, description, format, category, access_type, status,
                      first_published_at, thumbnail_key, link_url, created_at, updated_at)
VALUES
  (1, 1, '발표 준비 노트',
   '발표 하나를 준비할 때 필요한 것을 한 페이지에 모아요. 다음 발표까지 며칠 남았는지 보고, 발표마다 한 줄 메시지·대본·예상 질문·리허설 기록을 채워요.',
   'NOTION', 'PRESENTATION', 'GENERAL', 'PUBLISHED', UTC_TIMESTAMP(6),
   'cb18b1ea-43f2-4493-bb0a-90af94e874b9.png', 'https://chalk-cause-fb8.notion.site/42ffd786785b817ebc09f5cae03dd16c',
   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
  (2, 1, '독서 기록장',
   '읽고 싶은 책부터 다 읽은 책까지 한 책장에 모아요. 읽은 쪽을 적으면 지금 읽는 책이 얼마나 남았는지 막대로 보여요.',
   'NOTION', 'LIFE', 'GENERAL', 'PUBLISHED', UTC_TIMESTAMP(6),
   'd0712ed2-6e2a-44b3-a536-02b47d2e47c2.png', 'https://chalk-cause-fb8.notion.site/42ffd786785b816d9652f400bf8e044a',
   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
  (3, 1, '팀 프로젝트 보드',
   '여럿이 함께하는 프로젝트의 할 일과 회의록을 한 페이지에 모아요. 지금 누가 무엇을 하는지, 마감까지 며칠 남았는지 첫 화면에서 보여요.',
   'NOTION', 'WORK', 'GENERAL', 'PUBLISHED', UTC_TIMESTAMP(6),
   'f21eb99f-8faa-4e99-9293-b537e251aaaa.png', 'https://chalk-cause-fb8.notion.site/42ffd786785b81f6a5d4eb60b07e803f',
   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
  (4, 1, '경험 정리·자기소개서 노트',
   '내 경험을 한 번 정리해 두고, 자기소개서 문항마다 꺼내 쓰는 노트예요. 마감이 가까운 문항과 경험 카드를 한 화면에서 보고, 어떤 경험을 몇 번 썼는지도 보여요.',
   'NOTION', 'CAREER', 'GENERAL', 'PUBLISHED', UTC_TIMESTAMP(6),
   'e842acec-12a4-47f8-93ab-b8623a270a6b.png', 'https://chalk-cause-fb8.notion.site/42ffd786785b81d297ebc58230508f6e',
   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
  (5, 1, '개발자 취업 준비 플래너',
   '신입 개발자 취업 준비를 한 페이지에서 관리하는 플래너예요. 마감이 가까운 공고와 연습할 면접 질문을 첫 화면에서 보고, 지원 현황·코딩 테스트 기록·면접 질문이 서로 이어져 있어요.',
   'NOTION', 'CAREER', 'GENERAL', 'PUBLISHED', UTC_TIMESTAMP(6),
   '83ca55f5-06b6-44b9-bd78-5399e0639be8.png', 'https://chalk-cause-fb8.notion.site/423fd786785b8178b3bed20c2104fc79',
   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
  (6, 1, '수업 노트·과제 관리',
   '수업마다 노트와 과제를 한곳에 모으는 템플릿이에요. 이번 주 마감과 과목별 진행을 첫 화면에서 보고, 과목 카드를 열면 그 과목의 노트와 과제가 모여 있어요.',
   'NOTION', 'STUDY', 'GENERAL', 'PUBLISHED', UTC_TIMESTAMP(6),
   '684cdebb-0a38-4447-94d9-6bd47990379a.png', 'https://chalk-cause-fb8.notion.site/42ffd786785b815caabad7775cfe073f',
   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
  (7, 1, '목표·돌아보기 주간 플래너',
   '한 주의 목표와 할 일을 한 화면에 두는 플래너예요. 오늘 할 일과 이번 주 일정을 바로 보고, 주말에 한 주를 돌아봐요.',
   'NOTION', 'PLANNER', 'GENERAL', 'PUBLISHED', UTC_TIMESTAMP(6),
   '80ccf7bc-99d4-414c-9d7b-c4501ef549f6.png', 'https://chalk-cause-fb8.notion.site/42ffd786785b81709865ebba8f543f2f',
   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6));

-- 받은 수 줄: 템플릿마다 하나, 0에서 시작(ERD 3-2)
INSERT INTO template_stat (template_id, download_count)
VALUES (1, 0), (2, 0), (3, 0), (4, 0), (5, 0), (6, 0), (7, 0);
