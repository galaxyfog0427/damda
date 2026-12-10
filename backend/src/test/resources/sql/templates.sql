-- TemplateApiTest 데이터. 테스트마다 넣고 @Transactional이 되돌린다.
INSERT INTO member (id, nickname, status, terms_version, created_at, updated_at)
VALUES (1001, 'damda', 'ACTIVE', 'v1', NOW(6), NOW(6));

INSERT INTO creator (id, member_id, name, bio, official)
VALUES (1001, 1001, 'damda', NULL, TRUE);

-- 1001 공개, 썸네일·받은 수 있음 (가장 오래됨)
-- 1002 공개, 썸네일 없음, template_stat 줄 없음 → 받은 수 0이어야 함
-- 1003 공개, 1002와 같은 시각 → id가 큰 1003이 먼저. 제목에 % 가 들어감
-- 1004 DRAFT (공개 전) → 어디에도 안 보임
-- 1005 UNPUBLISHED (내림) → 어디에도 안 보임
INSERT INTO template (id, creator_id, title, description, format, category, access_type, status,
                      first_published_at, thumbnail_key, link_url, created_at, updated_at)
VALUES
  (1001, 1001, '주간 플래너',      '설명1', 'NOTION', 'PLANNER',      'GENERAL', 'PUBLISHED',   '2026-12-01 00:00:00', 'a.png', 'https://example.com/1', NOW(6), NOW(6)),
  (1002, 1001, '수업 노트',        '설명2', 'NOTION', 'STUDY',        'GENERAL', 'PUBLISHED',   '2026-12-03 00:00:00', NULL,    'https://example.com/2', NOW(6), NOW(6)),
  (1003, 1001, '발표 노트 100%',   '설명3', 'PPT',    'PRESENTATION', 'GENERAL', 'PUBLISHED',   '2026-12-03 00:00:00', NULL,    NULL,                    NOW(6), NOW(6)),
  (1004, 1001, '초안 노트',        '설명4', 'NOTION', 'STUDY',        'GENERAL', 'DRAFT',       NULL,                  NULL,    NULL,                    NOW(6), NOW(6)),
  (1005, 1001, '내린 노트',        '설명5', 'NOTION', 'STUDY',        'GENERAL', 'UNPUBLISHED', '2026-11-30 00:00:00', NULL,    NULL,                    NOW(6), NOW(6));

INSERT INTO template_stat (template_id, download_count) VALUES (1001, 5);