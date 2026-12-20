-- 실험 1에서 재는 질의 (앱이 보내는 SQL과 같은 모양, 값은 직접 넣음)
-- 앱의 실제 SQL은 bootRun 화면의 "Hibernate:" 줄에서 볼 수 있다(SPRING_JPA_SHOW_SQL=true로 띄웠을 때).
-- 쓰는 법: docker exec -i damda-exp mysql --default-character-set=utf8mb4 -uroot -pexp damda < queries.sql
-- 한 질의를 두 번 돌려 두 번째 값을 적는다(첫 번째는 데이터를 메모리에 올리는 시간이 섞임).

-- ① 첫 쪽 (필터 없음, 0쪽)
EXPLAIN ANALYZE
SELECT t.id, t.title, t.thumbnail_key, t.format, t.category, t.access_type,
       COALESCE(s.download_count, 0), c.name, c.official, t.first_published_at
FROM template t
JOIN creator c ON c.id = t.creator_id
LEFT JOIN template_stat s ON s.template_id = t.id
WHERE t.status = 'PUBLISHED'
ORDER BY t.first_published_at DESC, t.id DESC
LIMIT 20 OFFSET 0\G

-- ② 개수 (필터 없음)
EXPLAIN ANALYZE
SELECT COUNT(t.id) FROM template t WHERE t.status = 'PUBLISHED'\G

-- ③ 깊은 쪽 (4000쪽 = 앞의 80,000개를 건너뜀)
EXPLAIN ANALYZE
SELECT t.id, t.title, t.thumbnail_key, t.format, t.category, t.access_type,
       COALESCE(s.download_count, 0), c.name, c.official, t.first_published_at
FROM template t
JOIN creator c ON c.id = t.creator_id
LEFT JOIN template_stat s ON s.template_id = t.id
WHERE t.status = 'PUBLISHED'
ORDER BY t.first_published_at DESC, t.id DESC
LIMIT 20 OFFSET 80000\G

-- ④ 검색: 드문 낱말 "한정판"
EXPLAIN ANALYZE
SELECT t.id, t.title, t.thumbnail_key, t.format, t.category, t.access_type,
       COALESCE(s.download_count, 0), c.name, c.official, t.first_published_at
FROM template t
JOIN creator c ON c.id = t.creator_id
LEFT JOIN template_stat s ON s.template_id = t.id
WHERE t.status = 'PUBLISHED' AND t.title LIKE '%한정판%' ESCAPE '!'
ORDER BY t.first_published_at DESC, t.id DESC
LIMIT 20 OFFSET 0\G

-- ⑤ 검색: 흔한 낱말 "플래너"
EXPLAIN ANALYZE
SELECT t.id, t.title, t.thumbnail_key, t.format, t.category, t.access_type,
       COALESCE(s.download_count, 0), c.name, c.official, t.first_published_at
FROM template t
JOIN creator c ON c.id = t.creator_id
LEFT JOIN template_stat s ON s.template_id = t.id
WHERE t.status = 'PUBLISHED' AND t.title LIKE '%플래너%' ESCAPE '!'
ORDER BY t.first_published_at DESC, t.id DESC
LIMIT 20 OFFSET 0\G

-- ⑥ 검색 "플래너"의 개수
EXPLAIN ANALYZE
SELECT COUNT(t.id) FROM template t
WHERE t.status = 'PUBLISHED' AND t.title LIKE '%플래너%' ESCAPE '!'\G

-- ⑦ 카테고리 "발표"의 개수
EXPLAIN ANALYZE
SELECT COUNT(t.id) FROM template t
WHERE t.status = 'PUBLISHED' AND t.category = 'PRESENTATION'\G
