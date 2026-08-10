# ONF Quiz

ONF 대사 퀴즈 서비스 저장소입니다.

## Structure

- `frontend`: React + Vite 기반 퀴즈 화면
- `backend`: Spring Boot + PostgreSQL 기반 API

## Branch Strategy

- `main`: 배포 가능한 기본 브랜치
- `codex/*`: 기능 작업 브랜치
- 머지는 요청이 있을 때만 진행

## Frontend

```bash
cd frontend
npm install
npm run dev
```

- 기본 주소: `http://localhost:5173`
- 환경변수 예시: [frontend/.env.example](frontend/.env.example)
- 주요 환경변수: `VITE_API_BASE_URL`

## Backend

백엔드는 Gradle 기준으로 관리합니다.

```powershell
cd backend
.\gradlew.bat bootRun
```

- 기본 주소: `http://localhost:8080`
- 환경변수 예시: [backend/.env.example](backend/.env.example)
- 주요 환경변수:
  - `SPRING_DATASOURCE_URL`
  - `SPRING_DATASOURCE_USERNAME`
  - `SPRING_DATASOURCE_PASSWORD`
  - `ALLOWED_ORIGINS`
  - `SERVER_PORT`

## Gradle Notes

포함된 Gradle 파일:

- [backend/build.gradle](backend/build.gradle)
- [backend/settings.gradle](backend/settings.gradle)
- [backend/gradlew](backend/gradlew)
- [backend/gradlew.bat](backend/gradlew.bat)
- [backend/gradle/wrapper/gradle-wrapper.properties](backend/gradle/wrapper/gradle-wrapper.properties)

현재 이 저장소는 Maven 파일 없이 Gradle 기준으로 정리되어 있습니다.

다만 로컬 PC에서 아직 Gradle wrapper jar가 생성되지 않았으면 아래 중 하나가 필요합니다.

1. IntelliJ에서 `backend/build.gradle`을 열고 Gradle 프로젝트로 다시 import
2. PC에 Gradle 설치 후 `backend` 폴더에서 `gradle wrapper` 실행

그 다음부터는 `.\gradlew.bat bootRun`으로 실행하면 됩니다.

## API Overview

- `GET /api/health`
- `GET /api/quiz/questions`
- `POST /api/quiz/grade`
- `POST /api/quiz/sessions`
- `POST /api/quiz/sessions/grade`
- `GET /api/quiz/sessions/{sessionId}/result`

## Database

Flyway로 DB 스키마를 관리합니다.

- 초기 스키마: [backend/src/main/resources/db/migration/V1__init_quiz_schema.sql](backend/src/main/resources/db/migration/V1__init_quiz_schema.sql)
- 권장 DB: PostgreSQL

현재 구조는 아래 흐름을 기준으로 설계되어 있습니다.

1. 문제 데이터를 DB에 계속 누적 저장
2. 저장된 문제 중 랜덤 5문제를 세션 생성 시 출제
3. 사용자 답안을 제출
4. 채점 결과와 시도 기록 저장
5. 결과 화면에서 원본 링크까지 함께 제공

## Next Steps

- 관리자용 문제 등록/수정 API 추가
- 문제 입력용 어드민 화면 추가
- 배포 환경변수 분리
