======================================================
[ 가정간호노트 안드로이드 릴리즈 빌드 & 배포 가이드 ]
======================================================

1. 앱 버전 올리기 (필수)
- 구글 플레이는 동일한 버전 번호 업로드를 거부하므로 배포 전 반드시 수정
- 파일 경로: pubspec.yaml
- 수정 내용:
  version: 1.0.0+2 -> version: 1.0.1+3 형태로 변경
  (+ 뒤의 숫자는 빌드/배포할 때마다 1씩 무조건 증가)


2. 릴리즈 빌드 실행 커맨드 (PowerShell)
아래 명령어를 복사하여 PowerShell에 순서대로 실행:

cd C:\Users\user\Desktop\gajeongnote
flutter clean
flutter pub get
cd android
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat bundleRelease
  (또는 프로젝트 루트에서:
   flutter build appbundle --release --obfuscate --split-debug-info=build/symbols )
- build/symbols 폴더는 크래시 리포트 해독용이므로 버전별로 보관


3. 생성된 배포 파일 위치
- 파일 경로: C:\Users\user\Desktop\gajeongnote\build\app\outputs\bundle\release\app-release.aab
- 업로드 위치: 구글 플레이 콘솔 -> [프로덕션] -> [새 버전 만들기]


4. 서명 키 (절대 삭제/분실 금지, 저장소에 커밋 금지)
- android/upload-keystore.jks (서명 키 파일)
- android/key.properties (서명 연동 설정 파일, 아래 형식)

    storePassword=<비밀번호>
    keyPassword=<비밀번호>
    keyAlias=upload
    storeFile=upload-keystore.jks

- 두 파일은 .gitignore 로 제외되어 있다. 비밀번호는 이 문서나 소스에 적지 않는다.
- key.properties 가 없으면 release 빌드는 오류 메시지와 함께 중단된다.
