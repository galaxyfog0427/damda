-- V3: 공식 템플릿 7개 더하기 (ERD 7번, 2026-12-17)
-- V2는 운영에서 이미 돌았으므로 고치지 않고 새 번호로 더한다(Flyway가 체크섬을 기억함). 이 파일도 병합하면 고치지 않는다.
-- 제작자는 V2가 넣은 공식 제작자(id 1)를 그대로 쓴다. 시각은 UTC_TIMESTAMP(6)(ERD 0번).

-- 노션(받는 방식 LINK), 받는 조건 GENERAL, 공개(PUBLISHED). 썸네일은 이번부터 WebP(ADR-0015 결정 5)
-- 목록은 처음 공개한 시각 ↓, 같으면 id ↓(ERD 6번). V2보다 늦게 돌므로 일곱 개가 모두 V2의 앞에 온다.
-- 일곱 줄끼리는 같은 시각이라 V2처럼 거꾸로 적는다: 맨 아래 줄(id 14)이 목록 맨 앞이다.
-- 순서는 카테고리 타일 순으로 한 바퀴(플래너·공부·취업·업무·생활), 그다음 남은 둘이다. 첫 화면 앞 세 장의 색이 갈린다.
-- 번호(8~14)를 직접 적는 이유: 아래 받은 수 줄이 같은 번호를 가리킨다.
INSERT INTO template (id, creator_id, title, description, format, category, access_type, status,
                      first_published_at, thumbnail_key, link_url, created_at, updated_at)
VALUES
  (8, 1, '가계부',
   '쓴 돈을 적으면 분류마다 이번 달 예산이 얼마나 남았는지 보여 주는 가계부예요. 매달 나가는 고정 지출과 구독도 따로 모아, 계속 쓸지 한눈에 점검해요.',
   'NOTION', 'LIFE', 'GENERAL', 'PUBLISHED', UTC_TIMESTAMP(6),
   'd1f46e06-5bea-47c4-b092-8f58ee2fad30.webp', 'https://chalk-cause-fb8.notion.site/438fd786785b818990c8e88ba9aa366d',
   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
  (9, 1, '심플 주간 플래너',
   '요일 칸에 할 일을 적고 끝나면 체크하는 가벼운 주간 플래너예요. 날짜를 넣지 않아도 되고, 끝낸 일은 저절로 치워져서 남은 일만 보여요.',
   'NOTION', 'PLANNER', 'GENERAL', 'PUBLISHED', UTC_TIMESTAMP(6),
   '52ce7a4a-4678-44ad-bd59-cfe51f69f612.webp', 'https://chalk-cause-fb8.notion.site/438fd786785b81d3996fc55b01f4621a',
   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
  (10, 1, '습관 트래커',
   '습관마다 요일 칸을 체크하면 이번 주에 얼마나 지켰는지 바로 보이는 트래커예요. 언제 할지와 아주 작게 하는 방법을 함께 적어, 바쁜 날에도 이어 가게 도와줘요.',
   'NOTION', 'LIFE', 'GENERAL', 'PUBLISHED', UTC_TIMESTAMP(6),
   '587030af-8adf-463a-baa0-433fcb81917e.webp', 'https://chalk-cause-fb8.notion.site/438fd786785b812cac21cc77e2edb324',
   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
  (11, 1, '회의록·업무 일지',
   '회의에서 정한 것과 하루 동안 한 일을 한곳에 적는 노트예요. 회의에서 나온 할 일이 마감 순서로 모이고, 한 주 동안 끝낸 일은 주간 보고에 바로 옮겨 쓸 수 있어요.',
   'NOTION', 'WORK', 'GENERAL', 'PUBLISHED', UTC_TIMESTAMP(6),
   'b495b684-6a8f-4804-8534-71a2f44443f9.webp', 'https://chalk-cause-fb8.notion.site/438fd786785b8103a82cf4a36041f3cc',
   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
  (12, 1, '면접 준비 노트',
   '다가오는 면접과 먼저 연습할 질문을 한 화면에서 보는 노트예요. 자주 나오는 질문 15개가 들어 있고, 면접이 끝나면 받은 질문과 바꿀 점을 남겨 다음 면접에 써요.',
   'NOTION', 'CAREER', 'GENERAL', 'PUBLISHED', UTC_TIMESTAMP(6),
   'ef7e69fc-5549-4e5e-8123-ff152c46d205.webp', 'https://chalk-cause-fb8.notion.site/438fd786785b81cc9e85ca737ae4beda',
   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
  (13, 1, '시험 준비 노트',
   '시험마다 남은 날과 준비한 만큼을 보고, 단원을 잊을 때쯤 다시 보게 해 주는 노트예요. 틀린 문제는 이유와 함께 모아 두고 맞힐 때까지 다시 풀어요.',
   'NOTION', 'STUDY', 'GENERAL', 'PUBLISHED', UTC_TIMESTAMP(6),
   'cc43efb1-476e-4f5f-9f39-cac1848be7b2.webp', 'https://chalk-cause-fb8.notion.site/438fd786785b817e8834e6555f309579',
   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
  (14, 1, '월간 플래너',
   '한 달 일정을 달력에 모으고, 꼭 기억할 날까지 며칠 남았는지 보는 플래너예요. 달이 끝나면 한 달을 짧게 돌아보고 기록으로 남겨요.',
   'NOTION', 'PLANNER', 'GENERAL', 'PUBLISHED', UTC_TIMESTAMP(6),
   'efda493e-751f-43d9-a5b2-449bc11f0c94.webp', 'https://chalk-cause-fb8.notion.site/438fd786785b81a9b1f4e01fbba5b7c9',
   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6));

-- 받은 수 줄: 템플릿마다 하나, 0에서 시작(ERD 3-2)
INSERT INTO template_stat (template_id, download_count)
VALUES (8, 0), (9, 0), (10, 0), (11, 0), (12, 0), (13, 0), (14, 0);
