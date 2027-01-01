# Thought Diary

[![CI](https://github.com/happysongtan/thought-diary/actions/workflows/ci.yml/badge.svg?branch=dev)](https://github.com/happysongtan/thought-diary/actions/workflows/ci.yml)

인지행동치료(CBT)의 **생각 기록지**를 바탕으로 만든 감정·생각 일기 백엔드 서버입니다.
그날의 기분과 감정을 먼저 기록하고, 나중에 떠오른 부정적 생각에 숨은 인지 왜곡을 찾아 대안적인 생각으로 바꿔 보도록 돕습니다.

## 주요 기능

- **회원가입 / 로그인**: JWT Access Token + Refresh Token(Rotation), 로그아웃
- **생각 기록**: 기록 시각, 기록 전 기분, 제목, 상황 설명, 감정·활동 선택
- **생각 분석**: 부정적 생각 → 인지 왜곡 선택 → 근거 → 대안적 생각 → 기록 후 기분 (기록과 분리해서 나중에 작성 가능)
- **목록 필터**: 기간, 분석 여부로 조회 + 페이지네이션
- **통계**: 기간별 기분 변화, 분석 전후 기분 차이, 자주 나타난 인지 왜곡 TOP 5, 감정 분포
- **선택지 조회**: 감정 27종, 활동 14종, 인지 왜곡 14종(예시 문장 포함)

## 기술 스택

| 구분 | 사용 기술 |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2, Spring Web MVC, Spring Data JPA, Bean Validation |
| Security | Spring Security, OAuth2 Resource Server (Nimbus JWT, HS256) |
| Database | MySQL 8.4 |
| API 문서 | springdoc-openapi (Swagger UI) |
| Test | JUnit 5, AssertJ, MockMvc, Testcontainers (MySQL) |
| Infra | Docker Compose (로컬 DB), GitHub Actions (CI) |
| Build | Gradle |

## 프로젝트 구조

```
src/main/java/com/soonja/thought_diary
├── auth             # 회원가입, 로그인, 토큰 재발급, 로그아웃 / RefreshToken
├── global
│   ├── config       # SecurityConfig, JpaConfig, OpenApiConfig
│   ├── entity       # 생성/수정 시각 공통 엔티티
│   ├── exception    # ErrorCode, BusinessException, 전역 예외 처리, 401/403 핸들러
│   ├── response     # 공통 응답 ApiResponse
│   └── security     # JWT 설정, Access Token 발급, 토큰 해시 유틸
├── option           # 감정, 활동, 인지 왜곡 enum + 선택지 조회 API
├── record           # 생각 기록 CRUD, 분석, 목록 필터, 통계
└── user             # 사용자
```

## API

| Method | URL | 설명 | 인증 |
|---|---|---|---|
| POST | `/api/auth/signup` | 회원가입 | ❌ |
| POST | `/api/auth/login` | 로그인 (Access + Refresh Token 발급) | ❌ |
| POST | `/api/auth/refresh` | 토큰 재발급 (Refresh Token 교체) | ❌ |
| POST | `/api/auth/logout` | 로그아웃 (Refresh Token 폐기) | ❌ |
| GET | `/api/options` | 감정, 활동, 인지 왜곡 선택지 | ❌ |
| POST | `/api/records` | 기록 작성 | ✅ |
| GET | `/api/records` | 내 기록 목록 (`from`, `to`, `analyzed`, `page`, `size`) | ✅ |
| GET | `/api/records/{id}` | 기록 상세 | ✅ |
| PATCH | `/api/records/{id}` | 기록 부분 수정 | ✅ |
| PUT | `/api/records/{id}/analysis` | 생각 분석 저장/수정 | ✅ |
| DELETE | `/api/records/{id}` | 기록 삭제 | ✅ |
| GET | `/api/records/stats` | 통계 (`from`, `to`, 기본 최근 30일, 최대 365일) | ✅ |

다른 사용자의 기록에 접근하면 존재 여부를 노출하지 않도록 `404 RECORD_NOT_FOUND`로 응답합니다.

## 인증 흐름

```
1. POST /api/auth/login
   → accessToken (30분, JWT) + refreshToken (14일)

2. 인증이 필요한 요청
   → Authorization: Bearer <accessToken>

3. Access Token 만료 시 POST /api/auth/refresh { refreshToken }
   → 새 accessToken + 새 refreshToken (기존 refreshToken은 폐기)

4. POST /api/auth/logout { refreshToken }
   → refreshToken 폐기, 이후 재발급 불가
```

## 공통 응답 형식

모든 API는 `ApiResponse` 형식으로 응답합니다.

**성공**
```json
{ "success": true, "data": { }, "error": null }
```

**실패**
```json
{
  "success": false,
  "data": null,
  "error": { "code": "RECORD_NOT_FOUND", "message": "기록을 찾을 수 없습니다." }
}
```

**입력값 검증 실패** (`fields`는 필드별 에러가 있을 때만 포함)
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "INVALID_INPUT",
    "message": "입력값이 올바르지 않습니다.",
    "fields": [ { "field": "title", "reason": "제목은 100자 이하여야 합니다" } ]
  }
}
```

**인증 실패**: 토큰이 없으면 `401 UNAUTHORIZED`, 토큰이 잘못되었거나 만료되면 `401 INVALID_TOKEN`

## 실행 방법

**요구 사항**: JDK 21, Docker

```bash
# 1. 로컬 MySQL 실행 (포트 3307)
docker compose up -d

# 2. local 프로필로 서버 실행
./gradlew bootRun --args='--spring.profiles.active=local'
```

- API 문서: http://localhost:8080/swagger-ui/index.html
- Swagger에서 회원가입 → 로그인 후, 응답의 `accessToken`을 오른쪽 위 **Authorize** 버튼에 입력하면 인증이 필요한 API를 호출할 수 있습니다.
- 운영 환경에서는 `JWT_SECRET` 환경 변수(32자 이상)가 필요합니다.

## 테스트

```bash
./gradlew test
```

- Testcontainers가 MySQL 컨테이너를 띄우므로 **Docker가 실행 중**이어야 합니다.
- `dev`, `main` 브랜치로의 PR과 push마다 GitHub Actions에서 전체 테스트를 실행합니다.

| 종류 | 대상 |
|---|---|
| 단위 테스트 | 엔티티 도메인 로직, 통계 계산기 |
| 슬라이스 테스트 (`@DataJpaTest`, `@WebMvcTest`) | 레포지토리, 전역 예외 처리, 선택지 API |
| 통합 테스트 (`@SpringBootTest`) | 서비스, 인증 흐름 |

## 기술적 의사결정

- **JWT 라이브러리**: jjwt 0.13.0 이하에 압축 해제 DoS 취약점(CVE-2026-142242)이 있고 패치 버전이 없어, Spring Security 내장 JWT 지원(Nimbus)으로 대체했습니다. Boot 4의 Jackson 3와 충돌하는 문제도 함께 피했습니다.
- **Refresh Token 저장**: 토큰 원문 대신 SHA-256 해시를 DB에 저장해 DB 유출 시에도 토큰을 악용할 수 없게 했습니다. 재발급할 때마다 토큰을 교체(Rotation)해 탈취된 토큰의 재사용을 막습니다.
- **기록과 분석 API 분리**: "먼저 기록하고 나중에 분석"하는 사용 흐름에 맞춰 기록 수정(PATCH, 부분 수정)과 분석(PUT, 통째로 교체)을 나눴습니다. 분석의 필수 값 규칙을 요청 DTO 검증만으로 표현할 수 있습니다.
- **목록 필터**: 조건 조합이 많아 Spring Data JPA Specification으로 조건을 조립했고, 같은 기간 조건을 통계에서 재사용합니다.
- **통계 집계**: 사용자 한 명의 기록 수는 최대 기간(365일) 기준으로도 크지 않아, DB에서 한 번 조회한 뒤 Java에서 집계했습니다. 계산 로직을 별도 클래스로 분리해 DB 없이 단위 테스트합니다.
- **N+1 방지**: 감정·활동·인지 왜곡(`@ElementCollection`)은 `default_batch_fetch_size`로 묶어서 조회합니다.

## 브랜치 / 커밋 규칙

- 브랜치: `feature/{이슈번호}-{작업내용}` → `dev`로 PR
- 커밋: `feat`, `fix`, `refactor`, `test`, `docs`, `chore` + 설명 + `(#이슈번호)`