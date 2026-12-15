-- 쪽 나누기 테스트용 공개 템플릿 18개. templates.sql의 공개 3개와 합쳐 21개 (20개 + 1개)
-- 공개 시각을 12/5 이후로 둬서 기존 셋보다 최신 → 2쪽에는 가장 오래된 1001 하나만 남는다
INSERT INTO template (id, creator_id, title, description, format, category, access_type, status,
                      first_published_at, thumbnail_key, link_url, created_at, updated_at)
WITH RECURSIVE seq (n) AS (SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 18)
SELECT 2000 + n, 1001, CONCAT('쪽 시험 ', n), '설명', 'NOTION', 'LIFE', 'GENERAL', 'PUBLISHED',
       TIMESTAMPADD(MINUTE, n, '2026-12-05 00:00:00'), NULL, NULL, NOW(6), NOW(6)
FROM seq;