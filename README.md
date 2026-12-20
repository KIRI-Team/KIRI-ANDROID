# KIRI ANDROID

**KIRI** 안드로이드 레포입니다.

## 기술 스택

| 구분 | 사용 기술 |
|---|---|
| 언어·UI | Kotlin 2.2, Jetpack Compose (BOM 2025.12), Navigation Compose |
| 구조 | 멀티 모듈, 클린 아키텍처(domain / data / feature), MVI |
| DI | Hilt |
| 네트워크 | Retrofit 3, OkHttp 5, kotlinx.serialization |
| 저장 | DataStore |
| 이미지 | Coil 3 |
| 로그인 | Kakao SDK, Credential Manager (Google) |
| 푸시·분석 | Firebase Cloud Messaging, Firebase Analytics |
| 빌드 | AGP 8.13, Gradle 컨벤션 플러그인(`build-logic`) |

- minSdk 26 / targetSdk 36 / JDK 17
- 버전은 모두 [`gradle/libs.versions.toml`](gradle/libs.versions.toml)에서 관리합니다. 버전을 묶어서 올려야 하는 항목은 파일 안 주석을 확인하세요.

## 시작하기

1. JDK 17과 Android SDK 36을 설치합니다.
2. 루트의 `local.properties`에 아래 값을 넣습니다. 이 파일은 git에 올리지 않습니다. 값은 팀 채널에서 받으세요.

   ```properties
   KIRI_API_BASE_URL=...      # KIRI 서버 주소
   KAKAO_NATIVE_APP_KEY=...   # 카카오 로그인·카카오톡 공유
   GOOGLE_WEB_CLIENT_ID=...   # 구글 로그인
   ```

   `local.properties`에 없으면 Gradle 속성(`-P`), 그다음 환경 변수 순서로 읽습니다.
3. 빌드하고 실행합니다.

   ```bash
   ./gradlew :app:assembleDebug
   ```

## 모듈 구조

```
app ─┬─> feature:* ──> domain
     ├─> data ───────> domain
     └─> uikit <────── feature:*
```

| 모듈 | 역할 | 참고 문서 |
|---|---|---|
| `:app` | 모든 모듈을 조립하는 곳. Root/Main NavHost, Firebase, 푸시 | [Skill-App-Structure](app/Skill-App-Structure.md), [Skill-Navigation](app/src/main/java/com/kiri/app/navigation/Skill-Navigation.md) |
| `:domain` | 업무 모델, Repository 인터페이스, UseCase. Android에 의존하지 않음 | [Skill-Domain-Structure](domain/Skill-Domain-Structure.md) |
| `:data` | Repository 구현(Retrofit, DataStore)과 Hilt 바인딩 | [Skill-Data-Structure](data/Skill-Data-Structure.md) |
| `:uikit` | 디자인 토큰(색, 글꼴)과 공용 Compose 컴포넌트 | [Skill-UIKit](uikit/Skill-UIKit.md) |
| `:feature:auth` | 스플래시, 소셜 로그인, 약관 동의 | [Skill-Auth-Structure](feature/auth/Skill-Auth-Structure.md) |
| `:feature:onboarding` | 닉네임·역할 입력, 가족 만들기·참여·둘러보기 | [Skill-Onboarding-Structure](feature/onboarding/Skill-Onboarding-Structure.md) |
| `:feature:home` | 홈 탭(오늘의 질문, 주간 미션, 다가오는 약속), 알림함, 가족 초대 | [Skill-Home-Structure](feature/home/Skill-Home-Structure.md) |
| `:feature:place` | 미션 탭(미션 피드, 필터, 끼리 픽, 버킷 저장) | [Skill-Place-Structure](feature/place/Skill-Place-Structure.md) |
| `:feature:record` | 기록 탭(캘린더, 버킷리스트), 일정 잡기·응답·수정, 후기 | [Skill-Record-Structure](feature/record/Skill-Record-Structure.md) |
| `:feature:detail` | 미션 상세·미리보기, 컨디션 맞춤. home·place·record가 재사용 | [Skill-Detail-Structure](feature/detail/Skill-Detail-Structure.md) |
| `:feature:mypage` | 마이페이지와 설정 화면 | [Skill-Mypage-Structure](feature/mypage/Skill-Mypage-Structure.md), [화면 목록](feature/mypage/README.md) |
| `build-logic` | 컨벤션 플러그인(`kiri.library`, `kiri.compose`, `kiri.hilt`, `kiri.feature`, `kiri.serialization`) | - |

- feature 모듈은 서로를, 그리고 `data`를 의존하지 않습니다. 화면 사이의 이동은 `app`이 콜백으로 연결합니다.
- 모든 feature 화면은 같은 UI 규칙(MVI의 `UiState`/`UiEvent`/`UiEffect`, Route와 Screen 분리)을 따릅니다. [Skill-UI-Structure](feature/Skill-UI-Structure.md)를 먼저 읽으세요.
- 모듈을 수정하기 전에는 해당 모듈의 `Skill-*.md`를 읽고, 구조를 바꾸면 그 문서도 함께 고칩니다.

## 테스트와 검증

자세한 규칙은 [`AGENTS.md`](AGENTS.md)에 있습니다.

| 종류 | 위치 | 대상 |
|---|---|---|
| 단위 테스트 | 각 모듈의 `src/test` | 비즈니스 규칙, 상태 변화, 입력 오류, 경계 조건 |
| UI 테스트 | 각 모듈의 `src/androidTest` | Compose 화면 상호작용과 이동. 실제 서버 대신 대체 데이터 사용 |

```bash
./gradlew testDebugUnitTest              # 전체 단위 테스트
./gradlew :app:assembleDebug :app:lintDebug
./gradlew connectedDebugAndroidTest      # 기기·에뮬레이터 연결 필요
```

- PR을 올리면 GitHub Actions([`android.yml`](.github/workflows/android.yml))가 `assembleDebug`, `testDebugUnitTest`, `lintDebug`를 실행합니다.
- CI가 통과해도 실제 기기나 에뮬레이터에서 핵심 화면을 확인합니다.

## 브랜치 규칙

- 모든 작업용 브랜치는 develop[default] 브랜치로 부터 분기합니다.
- main 브랜치는 [default]로 두지 않으며, gradle.app의 versionCode가 변경될 시에만 develop과 동기화 합니다.

```
main         ← 버전 변경 전까지 머지 금지
└─ develop   ← 각 기능 브랜치에서 작업 완료 후 머지
   ├─ feat/onboarding-login/#1      ← 기능 브랜치 (feat/페이지명-기능명/#이슈번호)
   ├─ feat/home-initstorybook/#2ㄴ
   └─ fix/onboarding-login/#3       ← 디버깅 브랜치
```

- 되도록 **`페이지명-기능명-이슈번호`** 형식으로 세세하게 브랜치를 파는 것을 권장합니다.

## 커밋·PR

- 커밋 메시지는 `feat:`, `fix:`, `chore:`처럼 종류를 앞에 붙입니다.
- PR은 [PR 템플릿](.github/pull_request_template.md)을 채우고, 기능·버그 수정에는 그 동작을 검증하는 테스트를 함께 올립니다.
- 작업은 [이슈 템플릿](.github/ISSUE_TEMPLATE/task.md)으로 이슈를 만든 뒤 시작합니다.

## 기타 문서

- [AGP 9 업그레이드 체크리스트](AGP9_MIGRATION.md) - 현재 AGP 버전은 최신 버전이 아닙니다. hilt 모듈 도입 편의성을 위해 구버전을 사용하였으나 추후 정책의 변경으로 인해 마이그레이션이 필요할 경우 이 문서를 참고합니다.

- [우리 집 주소 검색 설계](docs/address-search.md)
