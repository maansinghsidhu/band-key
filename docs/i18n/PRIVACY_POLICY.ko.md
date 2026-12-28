# 개인정보 처리방침 — BandKey (`com.northfield.bandkey`)

**시행일:** 2026년 12월 28일  
**개발사:** Northfield Software LTD (개발자: Maani Singh)  
**등록 주소:** 89 Queens Head Road, Birmingham, UK  
**연락처:** `maanindersinghsidhu@gmail.com`

## 1. 오프라인 우선 및 강제 계정 없음
BandKey의 핵심 FCC 시험 훈련, 벡터 회로도, 밴드플랜 아틀라스, 다이폴/SWR 계산기, 일일 퀴즈 알림은 Room 및 Android DataStore를 사용하여 기기에서 100% 로컬로 실행됩니다. 학습에 계정 생성이나 인터넷 연결이 필요하지 않습니다.

## 2. 선택적 Google 로그인 및 Cloud Firestore 동기화
설정에서 Google 로그인을 선택하여 시험 시도, 취약한 서브엘리먼트, AI 튜터 메모, 저장된 안테나 설계를 기기 간에 동기화하는 경우:
- 인증은 Google Credential Manager 및 Firebase Authentication(`fleet-04-maani`, 테넌트 `band-key-vwwzu`)을 통해 처리됩니다.
- 동기화된 레코드는 Cloud Firestore(`band-key`)의 개인 사용자 문서(`/users/{uid}/...`) 아래에 엄격하게 저장됩니다.
- 광고주나 제3자 데이터 브로커에게 귀하의 개인 데이터를 판매, 임대 또는 공유하지 않습니다.

## 3. 선택적 Gemini AI RF 개념 튜터
**Gemini RF 튜터에게 질문**을 탭하면, 선택한 공개 FCC 문제 텍스트, 서브엘리먼트 코드, 회로도 제목만 Firebase AI Logic(`gemini-2.5-flash`)으로 전송되어 RF 설명을 생성합니다. AI 프롬프트에는 개인 식별 정보가 포함되지 않습니다.

## 4. 결제 및 Google Play 빌링
구독 및 평생 소장 상품은 Google Play 빌링을 통해 직접 처리됩니다. Northfield Software LTD는 신용카드나 은행 계좌 세부 정보를 수신하거나 저장하지 않습니다.

## 5. 권한 및 데이터 삭제
BandKey는 민감한 런타임 권한(카메라, 위치, 마이크, 연락처)을 전혀 요청하지 않습니다. 알림(`POST_NOTIFICATIONS`)은 일일 퀴즈 액션을 위해 엄격히 선택 사항입니다. 언제든지 로그아웃하거나, 로컬 학습 기록을 내보내기/삭제하거나, `maanindersinghsidhu@gmail.com`으로 이메일을 보내 클라우드 레코드 삭제를 요청할 수 있습니다.
