-- 실험 1 가상 데이터: 가상 템플릿 @n개와 가상 제작자 @creators명
-- 실험용 DB에만 넣는다. 운영 DB에는 절대 넣지 않는다.
-- 같은 번호에는 늘 같은 값이 나온다(CRC32). 그래서 몇 번을 다시 넣어도 같은 데이터로 잴 수 있다.
-- 다시 실행하면 앞서 넣은 가상 줄을 지우고 새로 넣는다. 크기를 바꿀 때는 아래 @n만 고친다.
-- 쓰는 법: docker exec -i damda-exp mysql --default-character-set=utf8mb4 -uroot -pexp damda < seed.sql
--   (--default-character-set을 빼면 컨테이너의 언어 설정에 따라 한글이 latin1로 두 번 인코딩될 수 있다)

SET @n := 100000;      -- 가상 템플릿 수: 10000 / 100000 / 300000 / 1000000
SET @creators := 200;  -- 가상 제작자 수
SET SESSION cte_max_recursion_depth = 2000000;   -- 기본값 1000으로는 1000을 넘는 숫자 줄을 만들지 못한다

-- 1. 앞서 넣은 가상 줄 지우기 (외래 키 때문에 자식 표부터)
DELETE FROM template_stat WHERE template_id > 100000;
DELETE FROM template WHERE id > 100000;
DELETE FROM creator WHERE id > 1000;
DELETE FROM member WHERE id > 1000;

-- 2. 진짜 시드 14개의 설명·썸네일·링크를 빌려 쓴다 (한 줄의 길이를 운영과 비슷하게)
DROP TEMPORARY TABLE IF EXISTS seed_src;
CREATE TEMPORARY TABLE seed_src AS
SELECT ROW_NUMBER() OVER (ORDER BY id) AS k, description, thumbnail_key, link_url
FROM template WHERE id <= 14;

-- 3. 가상 회원과 제작자 (번호 1001부터: 진짜 시드의 1번과 겹치지 않게)
INSERT INTO member (id, nickname, status, terms_version, created_at, updated_at)
WITH RECURSIVE seq (k) AS (SELECT 1 UNION ALL SELECT k + 1 FROM seq WHERE k < @creators)
SELECT 1000 + k, CONCAT('가상', k), 'ACTIVE', 'SEED', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6) FROM seq;

INSERT INTO creator (id, member_id, name, bio, official)
WITH RECURSIVE seq (k) AS (SELECT 1 UNION ALL SELECT k + 1 FROM seq WHERE k < @creators)
SELECT 1000 + k, 1000 + k, CONCAT('가상 제작자 ', k), NULL, FALSE FROM seq;

-- 4. 가상 템플릿 (번호 100001부터)
--    상태: 공개 90% · 작성 중 7% · 내림 3%
--    카테고리: 플래너 30 · 공부 20 · 취업 15 · 업무 15 · 생활 15 · 발표 5 (%)
--    형식: 노션 75% · PPT 25%
--    제목: 성격 8 × 종류 10 × 이름 10 낱말을 섞음 (예: "심플 주간 플래너"). 1만 개에 하나는 끝에 "한정판"
--    처음 공개한 시각: 2024-12-01부터 730일 사이 (진짜 시드 14개가 가장 새것으로 남게)
INSERT INTO template (id, creator_id, title, description, format, category, access_type, status,
                      first_published_at, thumbnail_key, link_url, created_at, updated_at)
WITH RECURSIVE seq (n) AS (SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < @n),
rnd AS (
  SELECT n,
         MOD(CRC32(CONCAT('st', n)), 100) AS st,
         MOD(CRC32(CONCAT('ca', n)), 100) AS ca,
         MOD(CRC32(CONCAT('fo', n)), 100) AS fo,
         1 + MOD(n, 14)                    AS src
  FROM seq
)
SELECT 100000 + r.n,
       1001 + MOD(CRC32(CONCAT('cr', r.n)), @creators),
       CONCAT_WS(' ',
         ELT(1 + MOD(CRC32(CONCAT('a', r.n)), 8), '심플', '미니멀', '파스텔', '모던', '귀여운', '깔끔한', '다크', '빈티지'),
         ELT(1 + MOD(CRC32(CONCAT('b', r.n)), 10), '주간', '월간', '연간', '하루', '공부', '독서', '여행', '운동', '가계', '프로젝트'),
         ELT(1 + MOD(CRC32(CONCAT('c', r.n)), 10), '플래너', '노트', '기록장', '트래커', '보드', '체크리스트', '다이어리', '일지', '정리', '회의록'),
         IF(MOD(r.n, 10000) = 0, '한정판', NULL)),
       s.description,
       IF(r.fo < 75, 'NOTION', 'PPT'),
       CASE WHEN r.ca < 30 THEN 'PLANNER' WHEN r.ca < 50 THEN 'STUDY' WHEN r.ca < 65 THEN 'CAREER'
            WHEN r.ca < 80 THEN 'WORK' WHEN r.ca < 95 THEN 'LIFE' ELSE 'PRESENTATION' END,
       IF(MOD(CRC32(CONCAT('ac', r.n)), 100) < 2, 'DROP_ONLY', 'GENERAL'),
       CASE WHEN r.st < 90 THEN 'PUBLISHED' WHEN r.st < 97 THEN 'DRAFT' ELSE 'UNPUBLISHED' END,
       IF(r.st BETWEEN 90 AND 96, NULL,
          TIMESTAMP '2024-12-01 00:00:00' + INTERVAL MOD(CRC32(CONCAT('t', r.n)), 730 * 86400) SECOND),
       s.thumbnail_key,
       IF(r.fo < 75, s.link_url, NULL),
       TIMESTAMP '2024-12-01 00:00:00',
       TIMESTAMP '2024-12-01 00:00:00'
FROM rnd r JOIN seed_src s ON s.k = r.src;

-- 5. 받은 수 (작성 중이 아닌 가상 템플릿마다 한 줄)
INSERT INTO template_stat (template_id, download_count)
SELECT id, MOD(CRC32(CONCAT('d', id)), 1000) FROM template WHERE id > 100000 AND status <> 'DRAFT';

-- 6. 테이블을 빽빽하게 다시 만들고 통계를 다시 계산한다
--    크게 넣었다 지운 자리가 남으면 같은 줄 수라도 페이지가 흩어져 느려진다(100만 → 30만에서 겪음).
--    InnoDB의 OPTIMIZE는 "recreate + analyze"라는 note를 내며 다시 만들고 통계도 계산한다.
OPTIMIZE TABLE template, template_stat;
ANALYZE TABLE creator, member;

-- 7. 넣은 결과 확인
SELECT status, COUNT(*) AS cnt FROM template GROUP BY status ORDER BY status;
SELECT COUNT(*) AS published FROM template WHERE status = 'PUBLISHED';
SELECT id, title, CHAR_LENGTH(title) AS chars, LENGTH(title) AS bytes FROM template WHERE id IN (100001, 110000);
SET SESSION information_schema_stats_expiry = 0;   -- 기억해 둔 크기 대신 지금 크기를 보게
SELECT ROUND(data_length / 1024 / 1024) AS data_mb, ROUND(index_length / 1024 / 1024) AS index_mb
FROM information_schema.tables WHERE table_schema = 'damda' AND table_name = 'template';
