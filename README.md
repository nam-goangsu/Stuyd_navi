# ComposeLearningApp

Android Jetpack Compose + Kotlin 학습용 샘플 프로젝트입니다.

## 포함 기능
- 하단 가로 스크롤 탭을 통한 11개 화면 이동
- 홈 및 각 페이지의 버튼을 통한 화면 이동
- `rememberSaveable`을 이용한 화면 내부 상태 갱신
- Retrofit + Coroutine을 이용한 JSONPlaceholder REST API 통신
- Room(SQLite)을 이용한 데이터 추가/조회/수정/삭제(CRUD)
- Flow + StateFlow를 이용한 데이터 변경 시 UI 자동 갱신

## 실행 방법
1. Android Studio에서 압축 해제한 `ComposeLearningApp` 폴더를 엽니다.
2. Gradle Sync를 실행합니다.
3. JDK 17을 사용하도록 설정합니다.
4. 에뮬레이터 또는 Android 기기를 선택하고 Run 합니다.

## 요구 환경
- Android Studio 최신 안정 버전 권장
- JDK 17
- Android SDK 35
- Gradle 8.9
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21

## 인터넷 API
`https://jsonplaceholder.typicode.com/posts/{id}`

에뮬레이터/기기에서 인터넷 연결이 필요합니다.

## SQLite
Room이 내부적으로 SQLite를 사용합니다. DB 이름은 `learning_database`이며 테이블은 `users`입니다.

## 참고
이 배포본에는 Gradle Wrapper 실행 파일(`gradle-wrapper.jar`)을 포함하지 않았습니다.
Android Studio에서 프로젝트를 열면 설치된 Gradle 또는 IDE의 Gradle 동기화 기능으로 가져올 수 있습니다.
필요하면 로컬에서 `gradle wrapper --gradle-version 8.9` 명령으로 Wrapper를 생성할 수 있습니다.


## 추가 페이지 기능 (3~6)
- 페이지 3: 버튼으로 로컬 샘플 이미지를 화면의 절반가량 표시/숨김.
- 페이지 4: Android 문서 선택기로 외부 파일 앱/클라우드의 텍스트, PDF, 동영상 파일 선택. 텍스트 파일은 UTF-8 본문 일부, PDF는 파일 정보, 동영상은 길이/해상도 표시.
- 페이지 5: 카메라 촬영 → 미리보기 → 갤러리 저장 또는 취소. 저장 위치: `Pictures/ComposeLearning`.
- 페이지 6: 시스템 파일 탐색기에서 파일 선택, 파일 정보 표시 및 이미지 미리보기.

### 제한 사항
PDF 본문 추출과 동영상 음성의 텍스트 변환은 포함하지 않았습니다. 별도 PDF 파서 또는 음성 인식 라이브러리가 필요합니다. 카메라 예제는 미리보기 Bitmap을 저장하는 교육용 구현입니다.
