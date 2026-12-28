# 개인정보 처리방침 — QuillIndex

**시행일:** 2026년 12月 28日  
**개발자:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**연락처:** `support@northfieldsoftware.co.uk` · `+447821354276`

## 1. 오프라인 우선 로컬 저장소
QuillIndex는 기본적으로 오프라인에서 작동합니다. 스캔, CLAHE 필터 설정, 필사본 및 성씨 색인은 앱의 개인 Room 데이터베이스와 DataStore 설정에 로컬로 안전하게 저장됩니다.

## 2. 선택적 클라우드 기능 (Pro 티어)
- **Gemini 2.5 Flash 고문서 해독 (Firebase AI Logic):** Pro가 활성화된 상태에서 명시적으로 **페이지 필사**를 탭하면, 보정된 원고 이미지가 구조화된 필사 JSON 반환 목적으로만 Google Firebase AI Logic에 안전하게 전송됩니다.
- **선택적 Google 로그인 및 클라우드 백업:** 설정 내 Google Credential Manager를 통한 로그인은 엄격히 선택 사항입니다. 활성화되면 문서와 색인은 Cloud Firestore (`quill-index`)의 개인 사용자 테넌트 경로 (`users/{uid}/...`)에 저장됩니다.

## 3. 권한 및 제3자 광고 추적기 부재
- **카메라 (`android.permission.CAMERA`):** 작업대 내에서 원고 스캔을 캡처하기로 선택한 경우에만 사용됩니다.
- **사진 선택기:** 안드로이드의 권한 없는 시스템 사진 선택기를 사용합니다.
- QuillIndex에는 **광고가 전혀 없으며 제3자 행동 분석 SDK도 포함되어 있지 않습니다**.

## 4. 데이터 삭제
`support@northfieldsoftware.co.uk`으로 연락하여 언제든지 로그아웃, 로컬 샘플 폴리오 지우기 또는 클라우드 동기화 기록의 완전한 삭제를 요청하실 수 있습니다.