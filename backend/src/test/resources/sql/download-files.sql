-- 파일 받기 시험 데이터. templates.sql 다음에 넣는다(회원·제작자 1001을 쓴다). 테스트가 끝나면 @Transactional이 되돌린다.

-- 1008 공개, 파일 둘(남색이 먼저) → 고른 파일을 받는다
-- 1009 공개 전, 파일 하나(2013)    → 다른 템플릿의 주소로 이 번호를 보내도 못 받는다
-- 1010 공개, 드롭 전용, 파일 하나(2014) → 위와 같음. 받을 수 있으면 드롭 전용 파일이 로그인 없이 샌다
-- 1011 공개, 톤이 파스텔, 파일 하나 → 색 이름이 톤을 따른다(BLUE = 하늘)
-- 1012 공개, PDF, 베이지 파일 하나 → 새 형식과 색이 DB에서 읽힌다
INSERT INTO template (id, creator_id, title, description, format, category, access_type, status,
                      first_published_at, thumbnail_key, link_url, tone, created_at, updated_at)
VALUES
  (1008, 1001, '다리 제안서',      '설명8',  'PPT', 'WORK',    'GENERAL',   'PUBLISHED', '2026-12-04 00:00:00', NULL, NULL, NULL,     NOW(6), NOW(6)),
  (1009, 1001, '공개 전 제안서',   '설명9',  'PPT', 'WORK',    'GENERAL',   'DRAFT',     NULL,                  NULL, NULL, NULL,     NOW(6), NOW(6)),
  (1010, 1001, '드롭 제안서',      '설명10', 'PPT', 'WORK',    'DROP_ONLY', 'PUBLISHED', '2026-12-04 00:00:00', NULL, NULL, NULL,     NOW(6), NOW(6)),
  (1011, 1001, '파스텔 플래너',    '설명11', 'PPT', 'PLANNER', 'GENERAL',   'PUBLISHED', '2026-12-04 00:00:00', NULL, NULL, 'PASTEL', NOW(6), NOW(6)),
  (1012, 1001, '가름끈 점 노트',   '설명12', 'PDF', 'LIFE',    'GENERAL',   'PUBLISHED', '2026-12-04 00:00:00', NULL, NULL, 'PASTEL', NOW(6), NOW(6));

INSERT INTO template_stat (template_id, download_count) VALUES (1008, 0), (1010, 0), (1011, 0), (1012, 0);

INSERT INTO template_file (id, template_id, file_key, file_size, content_type, orientation, page_size, color, thumbnail_key, created_at)
VALUES
  (2011, 1008, '6f1c2a9e-0000-4000-8000-000000000011.pptx', 262000, 'application/vnd.openxmlformats-officedocument.presentationml.presentation', 'NONE',      'NONE',        'NAVY', '7a0d5c1e-0000-4000-8000-000000000011.webp', NOW(6)),
  (2012, 1008, '6f1c2a9e-0000-4000-8000-000000000012.pptx', 261000, 'application/vnd.openxmlformats-officedocument.presentationml.presentation', 'NONE',      'NONE',        'BLUE', NULL, NOW(6)),
  (2013, 1009, '6f1c2a9e-0000-4000-8000-000000000013.pptx', 260000, 'application/vnd.openxmlformats-officedocument.presentationml.presentation', 'NONE',      'NONE',        'NAVY', NULL, NOW(6)),
  (2014, 1010, '6f1c2a9e-0000-4000-8000-000000000014.pptx', 260000, 'application/vnd.openxmlformats-officedocument.presentationml.presentation', 'NONE',      'NONE',        'NAVY', NULL, NOW(6)),
  (2015, 1011, '6f1c2a9e-0000-4000-8000-000000000015.pptx', 260000, 'application/vnd.openxmlformats-officedocument.presentationml.presentation', 'LANDSCAPE', 'RATIO_16_10', 'BLUE', NULL, NOW(6)),
  (2016, 1012, '6f1c2a9e-0000-4000-8000-000000000016.pdf',  190000, 'application/pdf', 'PORTRAIT', 'A4', 'BEIGE', NULL, NOW(6));

-- 1008의 안쪽 그림 둘. 번호와 보이는 순서가 거꾸로다 → 순서대로 나오는지 본다
INSERT INTO template_image(id, template_id, orientation, color, image_key, caption, sort_order, created_at)
VALUES
  (3001, 1008, 'NONE', 'NAVY', '9b3e7f2a-0000-4000-8000-000000000001.webp', '예산', 2, NOW(6)),
  (3002, 1008, 'NONE', 'NAVY', '9b3e7f2a-0000-4000-8000-000000000002.webp', '일정', 1, NOW(6));