Galaxy Live Wallpaper - Android 12 재구성 프로젝트

대상: Galaxy Note10+ / Android 12
빌드: Android Gradle Plugin 8.2.2, Gradle 8.2.1, Kotlin 1.9.22, JDK 17

구성:
- app/: Android 앱 및 라이브 배경화면 서비스 소스
- .github/workflows/android.yml: GitHub Actions 자동 빌드 워크플로

주의:
이 프로젝트는 Android 2.3의 기존 ODEX/RenderScript 코드를 실행하지 않습니다.
사용자가 제공한 원본 이미지 리소스를 사용해 Canvas 기반으로 새로 재구성한 버전입니다.
원본과 픽셀 단위로 동일하지 않으며, 기기 설치 및 실기기 테스트가 필요합니다.

GitHub 사용:
프로젝트 파일 전체를 저장소 루트에 업로드합니다.
중요: .github/workflows/android.yml 파일도 반드시 저장소에 포함되어야 Actions가 실행됩니다.
Actions 탭에서 "Build Galaxy Live Wallpaper APK"를 실행한 뒤 Artifact에서 APK를 받습니다.

[변경 사항 - Note10 / Android 12 대응]
- targetSdk 31 (Android 12), minSdk 21
- 런처 아이콘 추가: 앱 실행 시 라이브 배경화면 적용 화면이 바로 열립니다.
- space.jpg(실제 PNG)를 space.png로 정리

[APK 빌드 방법]
A) GitHub Actions: 저장소에 올린 뒤 Actions > Build Galaxy Live Wallpaper APK 실행 > Artifact 다운로드
B) 로컬: Android Studio에서 폴더 열기 > Build > Build APK(s)
   또는 JDK17 + Android SDK(platform 34) + Gradle 8.2.1 환경에서: gradle :app:assembleDebug
   결과: app/build/outputs/apk/debug/app-debug.apk

[설치]
APK를 폰에 옮겨 설치(출처를 알 수 없는 앱 허용) > "Galaxy Live Wallpaper" 실행 > 배경화면으로 설정
