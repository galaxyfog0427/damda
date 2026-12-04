# web 이미지: 화면 빌드 + Nginx (ADR-0013 결정 4·6). 빌드 재료는 저장소 맨 위.
#   docker build -f docker/web.Dockerfile -t damda-web:local .

# ---- 1단계: 화면 빌드 (.nvmrc와 같은 Node 24) ----
FROM node:24.23.0-alpine AS build
WORKDIR /src/frontend

# 의존성 목록만 먼저 복사해 npm ci 층을 재사용한다
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# ---- 2단계: Nginx (upstream resolve 때문에 1.27.3 이상) ----
FROM nginx:1.30.8-alpine

# 이미지에 들어 있는 기본 사이트 설정을 지우고 우리 것만 둔다
RUN rm /etc/nginx/conf.d/default.conf
COPY docker/nginx/conf.d/ /etc/nginx/conf.d/
COPY docker/nginx/snippets/ /etc/nginx/snippets/
COPY --from=build /src/frontend/dist/ /usr/share/nginx/html/