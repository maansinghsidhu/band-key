# BandKey — 전술 RF 필드 매뉴얼 &amp; FCC 아마추어 무선 시험 대비

**BandKey**(`com.northfield.bandkey`)는 **Northfield Software LTD**가 개발한 100% 오프라인 지원 아마추어 무선 시험 워크북, 인터랙티브 벡터 회로도 트레이너, 다이폴/급전선 계산기 및 ITU/ARRL 밴드플랜 아틀라스입니다.

## 주요 특징

### 넉넉한 무료 버전 (100% 오프라인, 광고 및 강제 로그인 없음)
- **완벽한 테크니션, 제너럴 및 엑스트라 시험 훈련**: FCC NCVEC 공개 문제 풀이를 활용한 라이트너 방식의 취약 서브엘리먼트 간격 가중치 훈련.
- **인터랙티브 회로도 인스펙터**: 벡터 RLC 공진, 파이 매치, NPN 공통 에미터, 브리지 정류기, 저역 통과 필터 및 방향성 SWR 커플러 다이어그램과 탭하여 부품 역할을 검사하는 기능.
- **인터랙티브 밴드플랜 스펙트럼 룰러**: 160m–70cm 터치 스크럽 밴드 룰러로 면허 등급, 모드(CW, 데이터/FT8, SSB, FM) 및 주파수 검색 필터링 지원.
- **다이폴 &amp; 급전선 실험실**: 반파장(`468 / f_MHz`) 및 1/4파장(`234 / f_MHz`) 형상 시각화 도구, RG-58, RG-8X, RG-213, LMR-400 및 450옴 래더라인 감쇄 + SWR 불일치 ERP 계산.
- **오늘의 FCC 무선 퀴즈 알림**: 앱을 열지 않고 안드로이드 알림창에서 직접 A/B/C/D 정답 선택.
- **일반 텍스트, CSV 및 JSON 백업**: 수식 삽입 방지 기능이 포함된 휴대용 학습 로그.

### BandKey Pro (Google Play 결제)
- **Gemini 2.5 Flash RF 개념 튜터**: 구조화된 필드 비유, 단계별 옴/데시벨 수학, 놓친 시험 문제에 대한 기억 보조 도구.
- **인쇄 가능한 PDF 진단 패킷**: 안드로이드 공유 시트를 통한 서브엘리먼트 준비 상태 및 다이폴 빌드 사양서 내보내기.
- **선택적 멀티 기기 클라우드 동기화**: 테크놀로지 스코프 Google 로그인 + Cloud Firestore 백업.
- **맞춤형 취약 주제 훈련 Generator**: 74% FCC 합격 기준 미달인 서브엘리먼트에 집중.

## 소스 코드 빌드 (GitHub Actions / Gradle)
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## 개인정보 처리방침
자세한 내용은 [개인정보 처리방침](PRIVACY_POLICY.md) 또는 `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#band-key`를 참조하세요.
