# 모임별 기도제목

셀모임·소그룹별로 기도제목을 나누고 함께 기도하는 웹앱입니다. 같은 파일을 그대로 안드로이드 앱(WebView)으로 감싸 배포합니다.

- 웹앱: https://workto0725.github.io/cell-prayer/
- 안드로이드 APK: https://github.com/workto0725/cell-prayer/releases/tag/debug-latest

## 구성

| 경로 | 설명 |
| --- | --- |
| `index.html` | 웹앱 본체 (단일 파일, 외부 라이브러리 없음) |
| `manifest.json` | PWA 매니페스트 (홈 화면 추가) |
| `supabase-schema.sql` | 실시간 공유 DB를 쓸 때 Supabase에 실행할 스키마 |
| `android/` | 안드로이드 WebView 래퍼 (`io.github.workto0725.cellprayer`) |
| `.github/workflows/pages.yml` | GitHub Pages 자동 배포 |
| `.github/workflows/android-apk.yml` | Debug APK 자동 빌드 + `debug-latest` 릴리스 업로드 |

## 데이터 저장 방식

`index.html`의 `SUPABASE_URL` / `SUPABASE_ANON_KEY`가 채워져 있어 기도제목은 Supabase
실시간 공유 DB에 저장됩니다(비어 있으면 localStorage로 자동 대체). DB와 계정을 새로 만들려면
`supabase-schema.sql`을 실행하고 두 값을 채워 다시 배포하세요.

- 웹 버전과 APK는 같은 DB를 보므로 어느 기기에서 올린 기도제목이든 함께 보입니다.
- Supabase 값이 비어 있으면 예전처럼 브라우저·앱의 localStorage에만 저장됩니다.
- 네트워크가 없으면 읽기·쓰기가 되지 않습니다(오프라인 저장은 지원하지 않음).

## 회원가입 · 로그인

로그인 없이도 기도제목을 읽고 쓸 수 있고, 로그인하면 작성자 이름이 자동으로 채워집니다.

- **이메일**: 이메일 + 비밀번호 + 이름(닉네임)
- **네이버 아이디 / 카카오 아이디**: 아이디 + 비밀번호 + 이름(닉네임)
  - 실제 네이버·카카오 계정과 연동하는 OAuth가 아니라, `<아이디>@naver-id.cellprayer.local`
    형태의 내부 계정으로 Supabase Auth에 만들어지는 우리 모임 전용 계정입니다.
  - 어느 기기에서든 같은 아이디·비밀번호로 다시 로그인됩니다.
- 계정 프로필은 `prayer_members` 테이블에 저장되며, 본인 행만 조회·수정할 수 있습니다.
- 이메일 인증은 꺼져 있습니다(Supabase Auth > Sign In / Providers > Confirm email OFF).

## APK 빌드

`android/`에서 `gradle :app:assembleDebug` (JDK 17, Android SDK 36). CI에서는 `main`에 푸시하면
`index.html`·`manifest.json`이 자동으로 `android/app/src/main/assets/`로 복사된 뒤 빌드됩니다.
