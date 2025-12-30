# MCP CalDAV Server

CalDAV 캘린더 작업을 위한 MCP (Model Context Protocol) 서버입니다. OAuth2 인증을 지원합니다.

## 요구 사항

- Java 17+
- OAuth2를 지원하는 CalDAV 서버 (예: [FastCal](https://github.com/eunmin/fastcal))
- OAuth2 제공자 (예: Keycloak)

## 환경 변수

| 변수 | 설명 | 기본값 |
|------|------|--------|
| `SERVER_PORT` | MCP 서버 포트 | `8081` |
| `CALDAV_URL` | CalDAV 서버 URL | `http://localhost:8080` |
| `OAUTH2_ISSUER_URI` | OAuth2 JWT 발급자 URI | `http://localhost:8082/realms/fastcal` |
| `OAUTH2_RESOURCE_URI` | OAuth2 리소스 URI | `http://localhost:8081/mcp` |

## 빌드

```bash
./gradlew build
```

## 실행

```bash
./gradlew bootRun
```

## MCP 툴

| 툴 | 설명 | CalDAV 메서드 |
|----|------|---------------|
| `listCalendars` | 사용자의 모든 캘린더 목록 조회 | PROPFIND |
| `getCalendar` | 특정 캘린더 상세 정보 조회 | PROPFIND |
| `createCalendar` | 새 캘린더 생성 | MKCALENDAR |
| `updateCalendar` | 캘린더 속성 수정 (이름, 설명, 색상) | PROPPATCH |
| `deleteCalendar` | 캘린더 삭제 | DELETE |
| `listEvents` | 캘린더의 모든 이벤트 목록 조회 | REPORT (calendar-query) |
| `getEvent` | 특정 이벤트 상세 정보 조회 | GET |
| `createEvent` | 새 이벤트 생성 | PUT |
| `updateEvent` | 이벤트 수정 | PUT (If-Match) |
| `deleteEvent` | 이벤트 삭제 | DELETE |
| `searchEvents` | 시간 범위로 이벤트 검색 | REPORT (calendar-query) |
| `freeBusy` | 시간 범위의 바쁨/여유 정보 조회 | REPORT (free-busy-query) |

## 인증

OAuth2 JWT 인증을 사용합니다. MCP 클라이언트는 다음 흐름을 따릅니다:

1. OAuth2 Authorization Server(예: Keycloak)에서 Access Token 발급
2. MCP 요청 시 `Authorization: Bearer <token>` 헤더에 토큰 포함
3. 서버가 JWT를 검증하고 claims에서 사용자 정보(`email`) 추출
4. CalDAV 서버 요청 시 해당 토큰을 전달

### JWT Claims

서버는 JWT에서 다음 claim을 사용합니다:
- `email`: CalDAV 사용자 식별자 (필수)

## 라이선스

Apache License 2.0
