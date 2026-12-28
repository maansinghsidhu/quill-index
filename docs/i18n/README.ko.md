# QuillIndex — Cursive Paleography &amp; Census Ledger Workbench (Korean)

**QuillIndex** (`com.northfield.quillindex`)는 **100% 오프라인 잉크 보정**, **행 고정 흘림체 필사**, 그리고 **구조화된 인구조사 열 색인**을 위해 구축된 전용 안드로이드 족보 및 기록 원고 스튜디오입니다.

## 주요 기능
- **기기 내 CLAHE 잉크 번짐 및 얼룩 제거 엔진**: 희미한 철분진 잉크와 연필 스트로크를 변색된 얼룩 및 배어 나옴으로부터 분리하는 대화형 `Canvas`.
- **동기화된 분할 스크롤 작업대**: 원본 스캔 옆에 보정된 플레이트를 나란히 비교하고 행 단위로 편집합니다.
- **권한 없는 사진 선택기 및 공유 대상**: 스캔을 가져오고 홈 화면용 Jetpack Glance 위젯을 제공합니다.
- **QuillIndex Pro**: **Gemini 2.5 Flash** 고문서 해독, 나란히 보기 **PDF 문서**, **ZIP 연구 번들**, 교차 문서 성씨 색인, 선택적 **Cloud Firestore 백업**.

## 빌드 및 검증
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## 개인정보 보호 및 지원
- 개인정보 처리방침: [PRIVACY_POLICY.ko.md](PRIVACY_POLICY.ko.md)
- 개발자: Northfield Software LTD (`support@northfieldsoftware.co.uk`)