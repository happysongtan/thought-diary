# Thought Diary

인지행동치료(CBT)의 **생각 기록지**를 바탕으로 만든 감정·생각 일기 백엔드 서버입니다.
그날의 기분과 감정, 떠오른 부정적 생각을 기록하고, 그 생각에 숨은 인지 왜곡을 찾아 대안적인 생각으로 바꿔 보도록 돕습니다.

## 주요 기능

- **생각 기록**: 기록 시각, 기록 전 기분 점수, 제목, 상황 설명
- **감정 / 활동 선택**: 그때 느낀 감정과 하고 있던 활동을 여러 개 선택
- **생각 분석**: 부정적 생각 → 인지 왜곡 선택 → 근거 → 대안적 생각 → 기록 후 기분 점수
- **인지 왜곡 14종**: 파국화, 흑백논리, 독심술, 지나친 일반화 등

## 기술 스택

| 구분 | 사용 기술 |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2, Spring Web MVC, Spring Data JPA, Bean Validation |
| Database | MySQL |
| API 문서 | springdoc-openapi (Swagger UI) |
| Test | JUnit 5, MockMvc, Testcontainers (MySQL) |
| Build | Gradle |

## 프로젝트 구조

```
src/main/java/com/soonja/thought_diary
├── global
│   ├── config       # JPA Auditing 설정
│   ├── entity       # 생성/수정 시각 공통 엔티티
│   ├── exception    # ErrorCode, BusinessException, 전역 예외 처리
│   └── response     # 공통 응답 ApiResponse
├── option           # 감정, 활동, 인지 왜곡 enum
├── record           # 생각 기록
└── user             # 사용자
```

## 공통 응답 형식

모든 API는 `ApiResponse` 형식으로 응답합니다.

**성공**

```json
{
  "success": true,
  "data": { },
  "error": null
}
```

**실패**

```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "RECORD_NOT_FOUND",
    "message": "기록을 찾을 수 없습니다."
  }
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
    "fields": [
      { "field": "title", "reason": "must not be blank" }
    ]
  }
}
```

## 실행 방법

```bash
# 빌드
./gradlew build

# 실행
./gradlew bootRun
```

- 실행하려면 MySQL 접속 정보를 `application.yaml`에 설정해야 합니다.
- 테스트는 Testcontainers로 MySQL을 띄우므로 **Docker가 실행 중**이어야 합니다.
- 서버 실행 후 API 문서: `http://localhost:8080/swagger-ui/index.html`

## 브랜치 / 커밋 규칙

- 브랜치: `feature/{이슈번호}-{작업내용}` → `dev`로 PR
- 커밋: `feat`, `fix`, `test`, `docs`, `chore` + 설명 + `(#이슈번호)`
