# 🧴 멘탈크림 (Mental Cream)

> 마음에 바르는 보습제. 오늘의 기분과 해낸 일을 기록하면, 쌓인 기록을 분석해 내일 할 수 있는 **작은 행동 하나**를 추천합니다.

취업 준비나 긴 프로젝트를 하다 보면 불안 때문에 계획을 크게 세우고, 지키지 못하면 다시 자책하는 흐름에 빠지기 쉽습니다. 멘탈크림은 큰 목표 대신 **실제로 해낸 작은 일**을 기록하게 하고, 그 기록에서 나에게 맞는 회복 행동을 찾아 줍니다.

```
기록한다 → 분석한다 → 하나만 추천한다 → 했어요 / 못 했어요 → 다음 추천에 반영한다
```

## 주요 기능

| 기능 | 설명 |
|---|---|
| 오늘의 마음 기록 | 기분·에너지(1~5), 고민 한 줄과 고민의 무게(0~5), 메모를 날짜별로 저장 |
| 성취 기록 | 오늘 해낸 일을 카테고리(STUDY / RUN / PROJECT / LIFE)와 함께 기록 |
| AI 보습 솔루션 | 전날 기록과 최근 패턴을 분석해 다음 날 할 작은 행동 하나를 Gemini로 생성 |
| 했어요 / 못 했어요 | 추천에 응답하면 "했어요"는 성취 기록으로 옮겨지고, 응답 이력이 다음 추천 정책에 반영 |
| 주간 통계 | 주간 평균 기분·에너지, 카테고리별 활동 수, 날짜별 에너지 추이, 회복 흐름 (기록하지 않은 날은 감점하지 않고, 기록이 2일 미만이면 판단 보류) |
| 회원 기능 | 회원가입·로그인, 모든 기록과 추천·통계를 사용자별로 분리 |

## 기술 스택

| 영역 | 기술 |
|---|---|
| Backend | Java 17, Spring Boot 3.4, Spring Security, Spring Validation |
| Data | Oracle XE 21c, Spring Data JPA, MyBatis |
| AI | Google Gemini API (`gemini-2.5-flash`, JSON 스키마 응답) |
| Frontend | HTML/CSS/JavaScript (Fetch API), Thymeleaf (로그인·통계 화면) |
| Docs / Test | SpringDoc OpenAPI, JUnit 5, Mockito, MockMvc, H2 |

## 아키텍처

```
Browser (index.html / stats.html)
   │  Fetch + CSRF 토큰
   ▼
Spring Security (폼 로그인, BCrypt)
   ▼
Controller ──▶ Service ──┬──▶ JPA Repository ──▶ Oracle   (저장·단건 조회)
                         ├──▶ MyBatis Mapper  ──▶ Oracle   (집계 SQL)
                         └──▶ GeminiAiService ──▶ Gemini API
```

- **JPA**는 사용자·일일 기록·성취·추천의 저장과 조회를, **MyBatis**는 Oracle 집계 SQL(누적 보습량, 연속 기록, 회복 지수, 카테고리별 다음 날 에너지 변화)을 맡습니다.
- 모든 Repository 메서드와 SQL에 `user_id` 조건이 들어가 사용자 간 데이터가 섞이지 않습니다.

## 추천은 이렇게 만들어집니다

`SuggestionService`가 아래 순서로 추천 하나를 결정합니다. 각 단계는 별도 컴포넌트로 나뉘어 있습니다.

1. **공백일 처리** (`ZeroDayHandler`): 전날 해낸 일이 없으면 분석 없이 "5분 리셋 액션" 같은 최소 회복 행동을 추천합니다.
2. **에너지 확인**: 최근 3일 평균 에너지가 2 이하이면 무리한 제안을 막기 위해 일상·회복(LIFE) 카테고리로 고정합니다.
3. **패턴 분석** (`EnergyPatternAnalyzer`): 최근 14일 동안 **다음 날 에너지를 가장 많이 올려 준 카테고리**를 Oracle SQL로 찾습니다.
4. **반복 정책** (`SuggestionPolicyEngine`): 같은 카테고리를 2번 연속 "못 했어요"라고 했거나, 3번 반복됐는데 모두 수행하지는 않았다면 다른 카테고리로 바꿉니다. 3번 모두 "했어요"라면 잘 맞는 추천으로 보고 유지합니다. 단, 2단계에서 에너지가 낮아 휴식으로 고정된 경우에는 이 정책을 적용하지 않습니다.
5. **문구 생성** (`GeminiAiService`): 정해진 카테고리와 사용자 상태를 Gemini에 넘겨 제목과 이유를 JSON으로 받습니다. API 키가 없거나 호출이 실패하면 기본 추천으로 대신해 서비스가 멈추지 않습니다. 연결 3초·응답 10초 타임아웃이 걸려 있고, AI 응답을 기다리는 동안 DB 트랜잭션을 잡지 않습니다.

## 실행 방법

### 1. 준비물

- JDK 17
- Oracle Database XE 21c (기본 서비스 이름 `xepdb1`)
- (선택) Gemini API 키: 없으면 기본 추천 문구로 동작합니다.

### 2. DB 계정과 스키마 만들기

SQL Developer 등에서 `SYSTEM` 계정으로 `xepdb1`에 접속해 애플리케이션 전용 계정을 만듭니다.

```sql
CREATE USER MENTALCREAM_V2 IDENTIFIED BY "<비밀번호>";
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE TO MENTALCREAM_V2;
ALTER USER MENTALCREAM_V2 QUOTA UNLIMITED ON USERS;
```

`MENTALCREAM_V2` 계정으로 다시 접속해 [`docs/v2-schema.sql`](docs/v2-schema.sql)을 실행합니다. 이 프로젝트는 `ddl-auto=none`이라 애플리케이션이 테이블을 만들지 않습니다.

> 이미 v2 스키마가 있는 환경이라면 [`docs/V2_USER_DATA.md`](docs/V2_USER_DATA.md)의 추가 ALTER 문만 실행하면 됩니다.

### 3. 설정 파일과 환경 변수

```bash
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

`application.properties`는 Git에 올라가지 않으며, 비밀값은 환경 변수로 넣습니다.

| 환경 변수 | 필수 | 기본값 |
|---|---|---|
| `SPRING_DATASOURCE_PASSWORD` | ✅ | 없음 |
| `SPRING_DATASOURCE_URL` | | `jdbc:oracle:thin:@localhost:1521/xepdb1` |
| `SPRING_DATASOURCE_USERNAME` | | `MENTALCREAM_V2` |
| `GEMINI_API_KEY` | | 없으면 기본 추천 사용 |

### 4. 실행

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

http://localhost:8080 에 접속해 `/register`에서 계정을 만들고 로그인합니다.

## API

로그인 세션이 필요하며, 상태를 바꾸는 요청에는 CSRF 토큰(`/api/auth/me` 응답에 포함)이 필요합니다. 로그인 후 `/swagger-ui.html`에서 전체 명세를 볼 수 있습니다.

| Method | Path | 설명 |
|---|---|---|
| GET | `/api/auth/me` | 현재 사용자 정보와 CSRF 토큰 |
| GET | `/api/today?date=` | 날짜별 화면 데이터(기록·성취·추천·보습량·흐름) |
| PUT | `/api/today?date=` | 오늘의 마음 저장 |
| POST | `/api/today/done?date=` | 성취 기록 추가 |
| DELETE | `/api/today/done/{id}` | 성취 기록 삭제 |
| POST | `/api/suggestion/generate?forDate=` | 해당 날짜의 추천 생성 |
| POST | `/api/suggestion/{id}/respond?done=` | 추천에 했어요(`true`) / 못 했어요(`false`) 응답 |
| GET | `/api/stats/weekly?weekStart=` | 주간 통계 |
| GET | `/api/stats/recovery-index?weekStart=` | 회복 지수와 흐름 |

## 테스트

```bash
./mvnw test
```

Oracle 없이 H2(Oracle 호환 모드)와 Mockito로 실행됩니다.

- 추천 생성: 공백일 회복 추천, 했어요 응답 시 성취 기록 등록·중복 방지·타인 추천 접근 차단
- 반복 정책: 연속 미수행 시 전환, 모두 수행 시 유지
- 회복 지수: 미기록일 감점 없음, 기록 부족 시 판단 보류
- 저에너지 휴식 추천 유지
- 인증 흐름: 비로그인 API 차단, 가입 시 BCrypt 저장, 로그인, 입력 검증 실패 시 400과 안전한 오류 메시지

## 프로젝트 구조

```
src/main/java/com/mentalcream/demo
├── config/        Security, Swagger 설정
├── controller/    REST API, 로그인·통계 화면
├── domain/        UserAccount, DailyLog, DoneItem, Suggestion
├── dto/           요청·응답 DTO
├── exception/     전역 예외 처리 (내부 메시지 비노출)
├── repository/    JPA Repository, MyBatis StatsMapper
├── security/      현재 사용자 조회, UserDetailsService
└── service/
    ├── component/ 패턴 분석, 반복 정책, 회복 지수, 공백일 처리
    └── ...        Today, Suggestion, Stats, Gamification, Gemini
src/main/resources
├── mapper/StatsMapper.xml   Oracle 집계 SQL
├── static/index.html        메인 화면
└── templates/               로그인·회원가입·통계 화면
```

## 문서

- [`docs/v2-schema.sql`](docs/v2-schema.sql): 전체 스키마
- [`docs/V2_USER_DATA.md`](docs/V2_USER_DATA.md): v1 → v2 다중 사용자 전환과 스키마 변경 안내
- [`docs/PROJECT_REVIEW.md`](docs/PROJECT_REVIEW.md): 프로젝트 분석과 개선 우선순위
