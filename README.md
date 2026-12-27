# App Block

Android에서 앱별로 항상 차단하거나 요일과 시간대를 정해 차단할 수 있습니다. 차단 중인 앱을 열면 홈 화면으로 돌아갑니다.

<img src="design/midnight/schedule/SVMAX.png" width="270" alt="항상 차단과 시간대별 차단 목록 디자인">

## 사용 방법

1. App Block에서 **차단 시작하기**를 누르고 Android 접근성 설정에서 App Block을 켭니다.
2. 일반 삭제를 제한하려면 **삭제 보호**를 켜고 기기 관리자 권한을 승인합니다.
3. **앱 추가**에서 앱을 선택하고 항상 차단 또는 시간대별 차단을 설정합니다.

시간대 편집에서 요일을 고르고 **하루 종일**을 켜면 해당 요일의 0시부터 다음 날 0시까지 차단합니다. 다른 요일에는 별도 시간대를 추가할 수 있습니다. 자정을 넘기는 구간도 지원합니다. 차단 대상은 패키지명으로 저장해 앱을 다시 설치해도 유지합니다. 차단 시간을 줄이거나 차단을 해제하려면 대기 창을 계속 열어 둔 채 화면이 켜진 상태로 10분을 채우고 직접 확정해야 합니다. 대기 중에는 화면이 자동으로 꺼지지 않습니다. 화면을 끄거나 대기 창을 닫거나 다른 앱으로 이동하면 10분이 다시 시작됩니다.

접근성 서비스는 창 전환 이벤트의 패키지명을 확인합니다. 화면 내용 읽기 권한은 요청하지 않습니다. Android 설정에서 접근성 서비스를 끄면 실행 차단이 중단됩니다. App Block을 삭제하려면 기기 관리자 설정에서 삭제 보호를 먼저 해제하세요.

## 빌드

Android 10 이상에서 실행됩니다. JDK 17과 Android SDK 36이 필요합니다.

```sh
./gradlew assembleDebug
```

APK는 `build/outputs/apk/debug/AppBlock-debug.apk`에 생성됩니다.

## 시간대 테스트

```sh
mkdir -p build/week-check/classes
javac -encoding UTF-8 -d build/week-check/classes src/main/java/kr/jwchoi/appblock/Schedule.java tests/ScheduleTest.java
java -cp build/week-check/classes kr.jwchoi.appblock.ScheduleTest
```

[Midnight 디자인 원본](design/midnight/Midnight.pen)
