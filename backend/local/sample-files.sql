-- 로컬에서만 쓴다: 파일로 받는 시험 템플릿 하나(9001)와 파일 둘(남색, 파랑). 운영 시드(db/migration)와는 상관없다.
-- 여러 번 돌려도 된다. 지우려면 아래 DELETE 세 줄만 돌린다.
-- 창고의 파일은 storage-init.sh가 넣는다(이름이 같아야 한다).
DELETE FROM template_file WHERE template_id = 9001;
DELETE FROM template_stat WHERE template_id = 9001;
DELETE FROM template WHERE id = 9001;

INSERT INTO template (id, creator_id, title, description, format, category, access_type, status,
                      first_published_at, created_at, updated_at)
VALUES (9001, 1, '다리 제안서', '로컬에서 파일 받기를 해 보는 시험 템플릿이에요.', 'PPT', 'WORK', 'GENERAL', 'PUBLISHED',
        UTC_TIMESTAMP(6), UTC_TIMESTAMP(6), UTC_TIMESTAMP(6));

INSERT INTO template_stat (template_id, download_count) VALUES (9001, 0);

-- 남색이 먼저다: 번호가 가장 작은 파일이 화면에서 처음 고를 파일이다
INSERT INTO template_file (id, template_id, file_key, file_size, content_type, orientation, page_size, color, created_at)
VALUES
  (9001, 9001, '00000000-0000-4000-8000-000000000001.pptx', 5,
   'application/vnd.openxmlformats-officedocument.presentationml.presentation', 'NONE', 'NONE', 'NAVY', UTC_TIMESTAMP(6)),
  (9002, 9001, '00000000-0000-4000-8000-000000000002.pptx', 5,
   'application/vnd.openxmlformats-officedocument.presentationml.presentation', 'NONE', 'NONE', 'BLUE', UTC_TIMESTAMP(6));
