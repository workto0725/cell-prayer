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

`index.html`의 `SUPABASE_URL` / `SUPABASE_ANON_KEY`가 자리표시자(`__SUPABASE_URL__`)이면
기도제목은 브라우저·앱의 localStorage에 저장됩니다. 여러 기기에서 같은 내용을 보려면
Supabase 프로젝트를 만들고 `supabase-schema.sql`을 실행한 뒤, 두 값을 채워 다시 배포하세요.

- 웹 버전과 APK는 저장 공간(origin)이 다릅니다. APK는 `android_asset`의 로컬 파일을 열기 때문에
  앱 안에 저장한 내용은 웹 페이지와 자동으로 섞이지 않습니다.
- Supabase를 연결해 실시간 공유 모드로 쓰는 경우에는 네트워크가 필요합니다.

## APK 빌드

`android/`에서 `gradle :app:assembleDebug` (JDK 17, Android SDK 36). CI에서는 `main`에 푸시하면
`index.html`·`manifest.json`이 자동으로 `android/app/src/main/assets/`로 복사된 뒤 빌드됩니다.
