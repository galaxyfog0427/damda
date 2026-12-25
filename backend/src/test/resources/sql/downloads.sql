-- 받기 시험 데이터. templates.sql 다음에 넣는다(회원·제작자 1001과 템플릿 1001~1005를 쓴다). 테스트가 끝나면 @Transactional이 되돌린다.

-- 1006 공개, 드롭 전용 → 일반 받기로는 못 받는다(409 DROP_ONLY_TEMPLATE)
-- 1007 공개, 노션인데 링크가 아직 없음 → 받을 것이 없다(409 TEMPLATE_NOT_DOWNLOADABLE)
INSERT INTO template (id, creator_id, title, description, format, category, access_type, status,
                      first_published_at, thumbnail_key, link_url, created_at, updated_at)
VALUES
  (1006, 1001, '드롭 노트',       '설명6', 'NOTION', 'STUDY', 'DROP_ONLY', 'PUBLISHED', '2026-12-04 00:00:00', NULL, 'https://example.com/6', NOW(6), NOW(6)),
  (1007, 1001, '링크 없는 노트',  '설명7', 'NOTION', 'STUDY', 'GENERAL',   'PUBLISHED', '2026-12-04 00:00:00', NULL, NULL,                    NOW(6), NOW(6));

-- 받은 수 줄. 1002는 일부러 빼 둔다(줄이 없을 때도 링크는 주는지 본다)
INSERT INTO template_stat (template_id, download_count) VALUES (1003, 0), (1006, 0), (1007, 0);
