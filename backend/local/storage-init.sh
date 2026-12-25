#!/bin/bash
# LocalStack이 준비되면 한 번 돈다(/etc/localstack/init/ready.d). 볼륨이 없어서, 껐다 켜면 빈 창고에서 다시 시작한다
set -euo pipefail

BUCKET=damda-templates
PPTX=application/vnd.openxmlformats-officedocument.presentationml.presentation

awslocal s3api create-bucket --bucket "$BUCKET"

# sample-files.sql의 템플릿 9001이 가리키는 시험 파일 둘. 내용은 글자 다섯 개다
for n in 1 2; do
  printf 'damda' | awslocal s3 cp - "s3://$BUCKET/00000000-0000-4000-8000-00000000000$n.pptx" --content-type "$PPTX"
done
