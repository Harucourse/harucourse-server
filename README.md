# harucourse-server

하루코스 백엔드 서버 저장소.

Java 21과 Spring Boot로 만든 멀티모듈 프로젝트이며, 서버 하나로 실행합니다.

## 실행

Java 21과 Docker가 필요합니다. 환경변수는 저장소 밖 `~/.harucourse/.env`에 저장됩니다.

환경변수 파일 만들기. 처음 한 번만 실행합니다.

```bash
scripts/env.sh init
```

로컬 MySQL 시작:

```bash
docker compose --env-file ~/.harucourse/.env up -d --wait
```

서버 시작:

```bash
./gradlew :app:bootRun
```

`http://localhost:8080/actuator/health`가 `UP`이면 정상입니다.

API 문서는 `http://localhost:8080/swagger-ui/index.html`에서 확인합니다.

## 검사

PR을 올리기 전에 실행합니다. 테스트가 MySQL 컨테이너를 사용하므로 Docker를 켜 두어야 합니다.

```bash
java tools/JavaCommentCheck.java
```

```bash
./gradlew build
```

## 브랜치

| 브랜치 | 역할 |
|---|---|
| `main` | 릴리스용 기본 브랜치 |
| `dev` | 개발 통합 |
| `<이슈 번호>-<type>-<설명>` | 작업용. 최신 `dev`에서 생성. 예: `12-feat-course-search` |

## 작업 순서

1. 이슈를 만들고 완료 조건을 적습니다.
2. 최신 `dev`에서 작업 브랜치를 만듭니다.
3. 템플릿을 채워 `dev`로 PR을 올립니다.
4. 팀원 1명의 승인과 리드의 허용을 받은 뒤 merge commit으로 병합합니다.

## 제목 형식

| 대상 | 형식 | 예 |
|---|---|---|
| 이슈, 커밋 | `type: summary` | `feat: add course search` |
| PR | `#<이슈 번호> type: summary` | `#12 feat: add course search` |

- type: `feat`, `fix`, `chore`, `docs`, `refactor`, `style`, `test`, `hotfix`, `perf`
- 제목은 영어 소문자 동사 원형으로 시작하고 50자 이내로 적습니다.

## 비밀값

비밀번호, 토큰, `.env` 파일은 저장소에 올리지 않습니다. 한 번이라도 올라간 값은 바로 폐기하고 새로 발급합니다.
