# ONF Quiz

ONF 콘텐츠 장면을 보고 다음 대사를 맞히는 퀴즈 서비스 저장소입니다.

## Structure

- `frontend`: React + Vite 프론트엔드
- `backend`: Spring Boot + PostgreSQL 백엔드

## Branch Strategy

- `main`: 배포 가능한 안정 브랜치
- `codex/*` 또는 기능 브랜치: 새 작업용 브랜치
- 머지는 요청이 있을 때만 진행

## Frontend

```bash
cd frontend
npm install
npm run dev
```

기본 개발 주소는 `http://localhost:5173` 입니다.

환경변수:

- `VITE_API_BASE_URL`: 백엔드 API 주소

예시는 [frontend/.env.example](frontend/.env.example)에 있습니다.

## Backend

```bash
cd backend
mvn spring-boot:run
```

기본 API 주소는 `http://localhost:8080` 입니다.

환경변수 예시는 [backend/.env.example](backend/.env.example)에 있습니다.

주요 환경변수:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `ALLOWED_ORIGINS`
- `SERVER_PORT`

## API Overview

- `GET /api/health`
- `GET /api/quiz/questions`
- `POST /api/quiz/grade`
- `POST /api/quiz/sessions`
- `POST /api/quiz/sessions/grade`
- `GET /api/quiz/sessions/{sessionId}/result`

## Database

데이터베이스 마이그레이션은 Flyway로 관리합니다.

- 초기 스키마: `backend/src/main/resources/db/migration/V1__init_quiz_schema.sql`
- 권장 운영 DB: PostgreSQL / Supabase Postgres

현재 구조는 다음 흐름을 기준으로 설계되어 있습니다.

1. 운영자가 문제를 DB에 추가
2. 활성화된 문제 중 랜덤 10문제를 세션에 저장
3. 사용자가 답안을 제출
4. 채점 결과와 시도 기록을 저장
5. 세션 결과 화면에서 원본 영상 링크를 함께 제공

## Next Steps

- 관리자용 문제 등록/수정 API 추가
- 문제 입력용 운영 화면 추가
- 배포 환경별 설정 분리
