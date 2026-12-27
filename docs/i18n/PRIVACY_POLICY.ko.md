# 개인정보 처리방침 — InkMatrix

**시행일:** 2026년 12월 27일  
**개발사:** Northfield Software LTD, 89 Queens Head Road, Birmingham, UK  
**연락처:** maanindersinghsidhu@gmail.com  
**온라인 정책:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ink-matrix

## 1. 오프라인 우선 및 무추적 원칙
InkMatrix는 의류 사이즈별 견적, 실크스크린/자수 원가 산정, 작업 지시서 및 CSV 내보내기를 위해 기본적으로 100% 오프라인으로 작동합니다. **광고를 전혀 표시하지 않으며**, 제3자 광고 SDK나 행동 추적 트래커를 **포함하지 않습니다**.

## 2. 로컬에 저장되는 데이터
견적, 무지 의류 원가, 팬톤 스테이션 프리셋, 샵 시간당 임금 환경설정은 Android Room 및 DataStore Preferences를 사용하여 기기 내에 로컬로 안전하게 저장됩니다.

## 3. 선택적 클라우드 동기화 및 Google 로그인
설정에서 Google 로그인을 선택하는 경우, InkMatrix는 Google Credential Manager, 격리된 Firebase Authentication 테넌트 (`ink-matrix-bkdes`), 전용 Cloud Firestore 데이터베이스 (`ink-matrix`)를 사용하여 `/users/{uid}/` 경로 아래에 사용자 본인의 견적을 백업하고 동기화합니다.

## 4. 아트웍 사양 AI (Gemini 2.5 Flash)
AI 견적을 위해 목업 이미지를 명시적으로 선택한 경우, 선택된 이미지는 색상 분리와 자수 스티치 추정값만을 반환하기 위해 Firebase AI Logic (`gemini-2.5-flash`)을 통해 처리됩니다. 오프라인 상태일 때는 네트워크 전송 없이 로컬 휴리스틱 색상 분석을 수행합니다.

## 5. 구매 및 데이터 삭제
인앱 구독 및 평생 이용권 구매는 Google Play Billing을 통해 처리됩니다. 로컬 데이터를 삭제하려면 앱을 제거하거나 카탈로그 탭에서 저장된 견적을 삭제하세요. 클라우드 데이터 삭제를 요청하려면 `maanindersinghsidhu@gmail.com`으로 문의해 주세요.
