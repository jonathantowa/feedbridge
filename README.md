<div align="center">

# FeedBridge | AI 기반 배합사료 유통·재고 통합관리 플랫폼

**Spring Boot · React · Oracle · Python을 활용한 배합사료 유통 및 농가 재고 관리 웹 애플리케이션**

![Java 21](https://img.shields.io/badge/Java-21-007396?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-Backend-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-ORM-6DB33F?style=flat-square)
![Oracle](https://img.shields.io/badge/Oracle-Database-C74634?style=flat-square)
![React](https://img.shields.io/badge/React-19-61DAFB?style=flat-square&logo=react&logoColor=black)
![Python](https://img.shields.io/badge/Python-3.12-3776AB?style=flat-square&logo=python&logoColor=white)
![FastAPI](https://img.shields.io/badge/FastAPI-API-009688?style=flat-square&logo=fastapi&logoColor=white)
![PyTorch](https://img.shields.io/badge/PyTorch-GRU-EE4C2C?style=flat-square&logo=pytorch&logoColor=white)
![Ollama](https://img.shields.io/badge/Ollama-Local_LLM-475569?style=flat-square)

[프로젝트 개요](#1-프로젝트-개요) · [담당 업무 및 기여](#2-담당-업무-및-기여) · [시스템 아키텍처](#4-시스템-아키텍처) · [핵심 구현](#5-핵심-구현) · [트러블슈팅](#6-트러블슈팅) · [실행 화면](#7-주요-기능-및-실행-화면) · [실행 방법](#12-실행-방법)

</div>

<h3 align="center">프로젝트 시연 영상 (1분 12초)</h3>

<!-- VIDEO_EMBED_MAIN: feedbridge-demo.mp4 파일 첨부 후 생성된 URL을 이 주석 아래에 단독 한 줄로 삽입 -->

<p align="center"><em>사업자 로그인부터 대시보드, 상품·농가 및 사료 관리, AI 소비량 예측과 정해진 업무 질문에 대한 집계 응답까지 주요 기능을 시연합니다.</em></p>
<p align="center"><a href="docs/video/feedbridge-demo.mp4">대표 시연 영상 파일 보기 (MP4)</a></p>

## 1. 프로젝트 개요

FeedBridge는 배합사료 유통 사업자가 농가, 상품, 공급업체, 농가별 사료 보유량과 일일 소비량을 관리하고, AI 예측 및 업무 질의응답을 통해 공급 우선순위를 검토할 수 있도록 설계한 팀 프로젝트입니다.

- **개발 형태:** 7인 팀 파이널 프로젝트
- **주요 개발 기록:** 2026년 11월 17일~12월 3일
- **목표:** 분산된 농가·상품·공급업체 데이터를 통합하고 사료 부족 위험에 대한 의사결정을 지원
- **사용자:** 마스터 관리자(`MASTER`), 유통 사업자(`BUSINESS`)
- **개발 방식:** 요구사항·ERD·DFD 설계 → 도메인별 백엔드 개발 → React REST API 연동 → Oracle 통합 → Python AI 연동

**소개 범위:** 본인 담당 영역과 연동이 확인된 기능을 중심으로 소개합니다. 발주·입고·LOT·주문·출고 등은 전체 플랫폼의 설계 범위에 포함됩니다.

## 2. 담당 업무 및 기여

팀 프로젝트에서 초기 설계부터 담당 기능 구현, 데이터베이스 연동 및 AI 서비스 통합까지 참여했습니다. 전체 플랫폼의 설계 범위와 개인 담당 영역을 구분하여 소개합니다.

### 2.1 기획 및 설계

- 프로젝트 초기 기획, 데이터베이스·시스템 아키텍처·React 화면 구조 설계 참여
- 인증·권한, 마스터 사업자·계정, 농가, 공급업체·공급업체별 상품의 DFD 및 개발 기준 정리

### 2.2 담당 기능 및 연동

- 인증·권한, 마스터 사업자·계정, 농가, 공급업체·공급업체별 상품 백엔드 구현
- H2 기반 초기 검증과 Oracle DDL·데이터 연동
- 농가별 사료 보유량·일일 소비량 CRUD 확장 및 대시보드 통합
- React의 목업 기반 화면을 실제 REST API와 연동
- Python AI 모듈의 소비량 예측·위험 분석 및 로컬 LLM 에이전트 개발, Spring Boot 중계와 React 위젯 통합

### 2.3 공동 구현 및 개발 도구 활용

- 상품 DTO 및 연관 도메인 연동 검토: 상품 CRUD 최초 담당과 구분되는 공동 구현 영역
- 개발 과정에서 Codex를 활용하여 요구사항 정리, 코드 작성·수정, 오류 분석 및 코드 검토를 진행했으며, 빌드와 실제 실행 결과를 통해 구현 내용을 확인했습니다.

발주·입고·LOT·주문·출고 등은 전체 팀의 설계 범위에 포함되며, 이 문서의 개인 구현 소개는 위 담당 영역과 연동을 확인한 기능을 기준으로 합니다.

## 3. 기술 스택

| 구분 | 기술 |
| --- | --- |
| Language | Java 21, JavaScript, Python 3.12 |
| Backend | Spring Boot, Spring MVC, Spring Data JPA |
| Security | Spring Security, 세션 인증, CSRF, 역할별 접근 제어 |
| Frontend | React 19, Vite, Axios Interceptor |
| Database | Oracle Database, H2 (개발·검증) |
| AI | FastAPI, XGBoost, PyTorch GRU, Ollama / Qwen3.5 2B |
| Build | Gradle Wrapper, npm |
| Development | IntelliJ IDEA, SQL Developer, Codex |

AI 모델 및 독립 분석 서비스의 상세 내용은 [AI README](ai/README.md)를 참고하세요.

관련 설정: [백엔드 빌드 설정](backend/build.gradle) · [프론트엔드 패키지 설정](frontend/package.json) · [AI 패키지 설정](ai/pyproject.toml)

## 4. 시스템 아키텍처

```mermaid
flowchart LR
    U[사용자] --> R[React / Vite]
    R -->|Axios / REST| S[Spring Boot / Spring Security]
    S --> J[Service / Spring Data JPA]
    J --> O[(Oracle)]
    J -. 개발 검증 .-> H[(H2)]
    S -->|사업자 ID 검증 후 중계| F[FastAPI]
    F -->|읽기 전용 조회| O
    F --> P[XGBoost / GRU]
    F --> L[Ollama / Qwen]
```

React는 Axios를 통해 Spring Boot REST API를 호출합니다. Spring Security가 인증 및 역할을 확인하고, 각 도메인의 Service에서 로그인한 사용자의 소속 사업자와 해당 데이터에 접근할 수 있는지 확인합니다. Entity는 데이터베이스 테이블과 연결되고, DTO는 요청과 응답에 필요한 데이터를 전달하는 데 사용합니다.

AI 기능은 Spring Boot를 통해 Python FastAPI에 연결됩니다. 소비량 집계, 향후 소비량 예측, 자연어 답변은 각각 목적에 맞는 방식으로 처리합니다. 브라우저에서 전달한 사업자 ID를 그대로 신뢰하지 않고, 로그인 세션에서 확인된 사업자 ID를 기준으로 AI 조회 범위를 제한합니다.

## 5. 핵심 구현

### 5.1 세션 인증과 사업자별 데이터 접근 제한

- Spring Security의 세션 기반 로그인과 CSRF 보호
- 마스터와 사업자 역할에 따른 화면·API 접근 분리
- 사업자 요청 시 인증된 계정의 소속 사업자를 기준으로 데이터 조회
- 생성 시 활성 상태 기본 설정, 수정에서 상태 관리
- Axios 공통 인터셉터를 통한 인증·오류 처리

### 5.2 농가 상세 및 연관 데이터 조회

농가 기본 정보, 사료 보유량, 일일 소비량을 동일한 `farmId`를 중심으로 연결했습니다.

```text
React 화면
 → farmApi.js / farmFeedProfileApi.js / farmDailyConsumptionApi.js
 → REST Controller
 → Service (로그인 계정·소속 사업자 확인)
 → Repository
 → Oracle
 → Entity → DTO → JSON → 화면
```

단순 조회와 건수 계산에는 Spring Data JPA 메서드를 우선 활용하고, 보유량·소비량 조회를 각 전용 Repository로 분리했습니다.

### 5.3 사료 보유량 및 소비량 집계

대시보드에서는 활성 농가의 보유량과 소비량을 통합 집계합니다.

- 최근 14일 소비 추이 및 누적 소비량
- 농가별 재고량과 상품별·급여단계별 비중
- 보고 시각과 소비 이력을 고려한 예상 소진일 및 부족 주의 대상

기본 업무 계산은 `현재 보유량 ÷ 최근 일평균 소비량`이며, AI 모듈의 향후 7일 예측 기반 부족 위험 계산과 구분됩니다.

### 5.4 AI 서비스 연동과 기능별 역할 분리

```text
React AiChatbotWidget
 → POST /api/ai/chat
 → AiChatRestController / AiChatService
 → FastAPI /api/chat/business/{businessId}
 → Oracle 조회·Python 집계 또는 Ollama 자연어 응답
```

정확한 수치를 계산하는 업무와 향후 소비량을 예측하는 업무, 자연어로 답변하는 업무를 구분했습니다.

- **데이터 집계:** 미리 정한 질문은 `intent_code`(업무 질문을 구분하는 값)를 전달하고 Python에서 실제 데이터를 집계합니다.
- **소비량 예측:** XGBoost와 PyTorch GRU를 이용해 소비 이력을 기반으로 향후 소비량을 예측하고 부족 위험을 확인합니다.
- **자연어 응답:** 사용자가 직접 입력한 질문은 사업자 데이터 요약을 포함하여 Ollama에 전달합니다.

위젯은 사업자 화면에서 제공하며 마스터 화면과 분리했습니다. 시연 데이터 기반 동작 확인과 실제 운영 데이터에 대한 예측 정확도 검증은 구분합니다.

### 5.5 입력값 확인 및 삭제 처리

- 등록 화면에서 입력 조건에 맞지 않는 항목에 대한 안내를 표시합니다.
- 농가 삭제 화면은 체크박스로 삭제 대상을 확인하며, 선택 시 배경색과 대상명을 강조하도록 구성했습니다.
- 관련 데이터가 있어 삭제할 수 없는 경우 사용자에게 안내합니다. 공급상품은 공급 중단 상태로 관리할 수 있습니다.
- 기능에 따라 별도 삭제 확인 페이지 또는 모달을 사용합니다.

### 5.6 반응형 화면 구성

- PC·태블릿·모바일 화면 크기에 맞춰 메뉴와 대시보드 콘텐츠를 재배치합니다.
- 모바일 농가 목록은 좁은 화면에 맞게 테이블 대신 카드 형태로 표시합니다.
- 실제 화면 비교는 [7.5 반응형 웹 UI](#75-반응형-웹-ui)에서 확인할 수 있습니다.

## 6. 트러블슈팅

개발 및 기능 통합 과정에서 발생한 문제와 수정 내용을 정리했습니다.

| 문제 | 원인 또는 확인한 부분 | 해결 |
| --- | --- | --- |
| `/api/auth/me` 반복 401 요청 | 인증 실패 응답이 세션 갱신 이벤트에 연결되면서 반복 호출 발생 | 인증 실패 응답을 세션 갱신 이벤트에서 제외 |
| CORS·preflight 오류 | 개발 서버 Origin, 인증 정보 전달 및 OPTIONS 요청 설정 확인 필요 | Origin, credentials, OPTIONS 및 필요한 헤더 설정 정리 |
| 삭제 요청에서 `record.name` 참조 오류 | 삭제 요청에도 저장용 데이터 참조가 발생 | 저장 요청에서만 Request Body를 작성하도록 분기 |
| 공급업체 상품 삭제 후 목록에 계속 표시 | 비활성화 상태가 목록 조회에 반영되지 않음 | 비활성화 후 활성 상태 기준으로 목록 재조회 |
| 농가별 사료 집계가 0kg으로 표시 | `farmId`의 숫자·문자열 타입 불일치로 Map에서 값 조회 실패 | JavaScript Map 키를 일관된 타입으로 정리 |
| Oracle `ORA-02291` | 부모 데이터의 참조 관계 및 삽입 순서 확인 필요 | 부모 사업자 데이터 선행 삽입 등 FK 순서 점검 |
| Spring Boot → FastAPI 422 오류 | FastAPI가 받는 요청 본문의 전송 문제 | 명시적 요청 DTO 적용 및 HTTP 요청 팩토리 변경 |
| 모듈 이동 후 빌드 경로 불일치 | 변경된 모듈 경로와 기존 빌드 경로 불일치 | Gradle 프론트 경로와 Vite 정적 산출물 경로 재연결 |

**검증 범위:** 개발 당시 확인한 Gradle·React 빌드, Oracle 연동, FastAPI 직접 호출 및 Spring Boot 중계 응답 등의 기록은 [11. 검증 결과](#11-검증-결과)에 정리했습니다. 각 오류에 대한 별도의 재현 테스트 결과까지 확보한 것은 아닙니다.

## 7. 주요 기능 및 실행 화면

| 영역 | 주요 기능 |
| --- | --- |
| 인증·권한 | 로그인·로그아웃, 세션 사용자 확인, CSRF 처리, 인증 오류 안내 |
| 마스터 운영실 | 사업자 등록·조회·수정·상태 관리, 소속 계정 발급 및 관리 |
| 상품 | 사업자 범위 상품 조회·연동, 상품 및 급여단계 데이터 활용 |
| 농가 | 농가 정보 CRUD, 소속 사업자 검증, 상세 탭 연결 |
| 농가별 보유량 | 농가·상품별 보고 재고, 보고 시각, 출처 관리 |
| 농가별 일일 소비량 | 농가·상품·사용일별 소비 기록 관리 |
| 공급업체 | 업체 기본 정보 및 상태 관리 |
| 공급업체별 상품 | 취급 상품·납품 정보 관리, 비활성화 및 목록 반영 |
| 사업자 대시보드 | 농가 수, 상품 수, 보유량, 14일 소비 추이, 급여단계 구성 및 부족 주의 목록 |
| AI 소비량 예측 | 소비 이력 기반 예측 그래프와 사료 부족 위험 확인 |
| AI 에이전트 | 사업자별 업무 질의, 정형 집계 응답, 자연어 응답, 예측·공급 질문 |
| 반응형 웹 | PC·태블릿·모바일에 따른 메뉴 및 콘텐츠 배치 변경 |

### 7.1 사업자 대시보드

농가·상품 수, 사료 보유량, 최근 소비 추이와 급여단계 구성, 공급 우선 확인 현황을 한 화면에서 확인할 수 있도록 구성했습니다.

<p align="center">
  <img src="docs/img/auth/business-dashboard-top.png" alt="사업자 대시보드 — 주요 지표 및 소비 추이" width="960">
</p>
<p align="center"><em>사업자 대시보드 — 주요 지표 및 소비 추이</em></p>

<details>
<summary><strong>대시보드 하단 — 공급 우선 확인 현황</strong></summary>

<p align="center">
  <img src="docs/img/auth/business-dashboard-bottom.png" alt="사료 부족 주의 및 공급 우선 확인 현황" width="960">
</p>
<p align="center"><em>사료 부족 주의 및 공급 우선 확인 현황</em></p>

</details>


### 7.2 인증 및 마스터 운영실

마스터와 사업자 역할에 따라 서로 다른 화면과 관리 메뉴를 제공합니다. 마스터는 사업자와 소속 계정을 관리합니다.

<details>
<summary><strong>로그인 및 마스터 운영실 화면</strong></summary>

<table>
  <tr>
    <th>로그인</th>
    <th>마스터 운영실</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/auth/login.png" alt="로그인" width="460"></td>
    <td align="center"><img src="docs/img/auth/master-dashboard.png" alt="마스터 운영실" width="460"></td>
  </tr>
</table>

</details>

<details>
<summary><strong>인증 및 마스터 관리 시연 영상 (1분 10초)</strong></summary>

<!-- VIDEO_EMBED_MASTER: feedbridge-master.mp4 파일 첨부 후 생성된 URL을 이 주석 아래에 단독 한 줄로 삽입 -->

<p align="center"><em>마스터 로그인과 사업자·소속 계정 관리 흐름을 시연합니다.</em></p>
<p align="center"><a href="docs/video/feedbridge-master.mp4">시연 영상 파일 보기 (MP4)</a></p>

</details>

<details>
<summary><strong>사업자·계정 관리 추가 화면</strong></summary>

<table>
  <tr>
    <th>사업자 관리</th>
    <th>계정 관리</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/auth/master-business.png" alt="사업자 관리" width="460"></td>
    <td align="center"><img src="docs/img/auth/master-account.png" alt="계정 관리" width="460"></td>
  </tr>
</table>

<table>
  <tr>
    <th>사업자 등록</th>
    <th>계정 등록</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/auth/master-business-insert.png" alt="사업자 등록" width="460"></td>
    <td align="center"><img src="docs/img/auth/master-account-insert.PNG" alt="계정 등록" width="460"></td>
  </tr>
</table>

<p align="center">
  <img src="docs/img/auth/master-business-insert-validation.png" alt="사업자 등록 입력값 검증" width="960">
</p>
<p align="center"><em>사업자 등록 입력값 검증</em></p>


</details>


### 7.3 농가 및 사료 관리

농가 기본 정보와 농가별 사료 보유량·일일 소비량을 연결하여 관리합니다. 입력 조건에 맞지 않거나 삭제할 수 없는 경우 안내를 표시합니다.

<details>
<summary><strong>농가 및 사료 관리 대표 화면</strong></summary>

<table>
  <tr>
    <th>농가 목록</th>
    <th>농가 상세</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/farm/farm-list.png" alt="농가 목록" width="460"></td>
    <td align="center"><img src="docs/img/farm/farm-detail.png" alt="농가 상세" width="460"></td>
  </tr>
</table>

<table>
  <tr>
    <th>농가별 사료 보유량</th>
    <th>농가별 일일 소비량</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/farm-feed-profile/farm-feed-profile-list.png" alt="농가별 사료 보유량" width="460"></td>
    <td align="center"><img src="docs/img/farm-daily-consumption/farm-daily-consumption-list.png" alt="농가별 일일 소비량" width="460"></td>
  </tr>
</table>

</details>

<details>
<summary><strong>농가·사료·공급업체 관리 시연 영상 (1분 51초)</strong></summary>

<!-- VIDEO_EMBED_MANAGEMENT: feedbridge-management.mp4 파일 첨부 후 생성된 URL을 이 주석 아래에 단독 한 줄로 삽입 -->

<p align="center"><em>농가, 사료 보유량·일일 소비량 및 공급업체 관리의 주요 흐름을 시연합니다.</em></p>
<p align="center"><a href="docs/video/feedbridge-management.mp4">시연 영상 파일 보기 (MP4)</a></p>

</details>

<details>
<summary><strong>농가 등록·수정·삭제 및 입력값 검증</strong></summary>

<table>
  <tr>
    <th>농가 등록 입력값 검증</th>
    <th>농가 수정</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/farm/farm-insert-validation.png" alt="농가 등록 입력값 검증" width="460"></td>
    <td align="center"><img src="docs/img/farm/farm-update.png" alt="농가 수정" width="460"></td>
  </tr>
</table>

<table>
  <tr>
    <th>농가 삭제 대상 확인</th>
    <th>농가 삭제 제한 안내</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/farm/farm-delete.PNG" alt="농가 삭제 대상 확인" width="460"></td>
    <td align="center"><img src="docs/img/farm/farm-delete-validation.PNG" alt="농가 삭제 제한 안내" width="460"></td>
  </tr>
</table>

</details>

<details>
<summary><strong>농가별 사료 보유량 상세 화면</strong></summary>

<p align="center">
  <img src="docs/img/farm-feed-profile/farm-feed-profile.png" alt="사료 보유량 관리 화면" width="960">
</p>
<p align="center"><em>사료 보유량 관리 화면</em></p>

<table>
  <tr>
    <th>보유량 상세</th>
    <th>보유량 등록</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/farm-feed-profile/farm-feed-profile-detail.png" alt="보유량 상세" width="460"></td>
    <td align="center"><img src="docs/img/farm-feed-profile/farm-feed-profile-insert.png" alt="보유량 등록" width="460"></td>
  </tr>
</table>

<table>
  <tr>
    <th>보유량 수정</th>
    <th>보유량 삭제 확인</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/farm-feed-profile/farm-feed-profile-update.png" alt="보유량 수정" width="460"></td>
    <td align="center"><img src="docs/img/farm-feed-profile/farm-feed-profile-delete.png" alt="보유량 삭제 확인" width="460"></td>
  </tr>
</table>

<p align="center">
  <img src="docs/img/farm-feed-profile/farm-feed-profile-insert-validation.png" alt="보유량 등록 입력값 검증" width="960">
</p>
<p align="center"><em>보유량 등록 입력값 검증</em></p>

</details>

<details>
<summary><strong>농가별 일일 소비량 상세 화면</strong></summary>

<p align="center">
  <img src="docs/img/farm-daily-consumption/farm-daily-consumption.png" alt="일일 소비량 관리 화면" width="960">
</p>
<p align="center"><em>일일 소비량 관리 화면</em></p>

<table>
  <tr>
    <th>소비량 상세</th>
    <th>소비량 등록</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/farm-daily-consumption/farm-daily-consumption-detail.png" alt="소비량 상세" width="460"></td>
    <td align="center"><img src="docs/img/farm-daily-consumption/farm-daily-consumption-insert.png" alt="소비량 등록" width="460"></td>
  </tr>
</table>

<table>
  <tr>
    <th>소비량 수정</th>
    <th>소비량 삭제 확인</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/farm-daily-consumption/farm-daily-consumption-update.png" alt="소비량 수정" width="460"></td>
    <td align="center"><img src="docs/img/farm-daily-consumption/farm-daily-consumption-delete.png" alt="소비량 삭제 확인" width="460"></td>
  </tr>
</table>


</details>


### 7.4 공급업체 및 공급업체별 상품

공급업체 정보와 업체별 취급 상품을 연결하고, 공급 상태를 관리합니다.

<details>
<summary><strong>공급업체 및 공급업체별 상품 대표 화면</strong></summary>

<table>
  <tr>
    <th>공급업체 목록</th>
    <th>공급업체별 상품 목록</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/suppliers/suppliers-list.png" alt="공급업체 목록" width="460"></td>
    <td align="center"><img src="docs/img/supplier-products/suppliers-products-list.png" alt="공급업체별 상품 목록" width="460"></td>
  </tr>
</table>

</details>

<details>
<summary><strong>공급업체 관리 및 공급 상태 변경 화면</strong></summary>

<table>
  <tr>
    <th>공급업체 상세</th>
    <th>공급업체 수정</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/suppliers/suppliers-detail.png" alt="공급업체 상세" width="460"></td>
    <td align="center"><img src="docs/img/suppliers/suppliers-update.png" alt="공급업체 수정" width="460"></td>
  </tr>
</table>

<table>
  <tr>
    <th>공급업체 입력값 검증</th>
    <th>공급업체 삭제 제한</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/suppliers/suppliers-insert-validation.png" alt="공급업체 입력값 검증" width="460"></td>
    <td align="center"><img src="docs/img/suppliers/suppliers-delete-validation.png" alt="공급업체 삭제 제한" width="460"></td>
  </tr>
</table>

<table>
  <tr>
    <th>공급상품 상세</th>
    <th>공급상품 수정</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/supplier-products/suppliers-products-detail.png" alt="공급상품 상세" width="460"></td>
    <td align="center"><img src="docs/img/supplier-products/suppliers-products-update.png" alt="공급상품 수정" width="460"></td>
  </tr>
</table>

<table>
  <tr>
    <th>공급상품 입력값 검증</th>
    <th>공급 중단 확인</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/supplier-products/suppliers-products-insert-validation.png" alt="공급상품 입력값 검증" width="460"></td>
    <td align="center"><img src="docs/img/supplier-products/suppliers-products-supply-stop.png" alt="공급 중단 확인" width="460"></td>
  </tr>
</table>

</details>


### 7.5 반응형 웹 UI

PC에서는 좌측 메뉴와 넓은 대시보드를 사용하고, 태블릿에서는 메뉴와 통계 카드 배치를 조정하며, 모바일에서는 하단 내비게이션과 카드 중심의 화면을 제공합니다. PC 대시보드는 [7.1 사업자 대시보드](#71-사업자-대시보드)에서 확인할 수 있습니다.

<table>
  <tr>
    <th>태블릿 대시보드</th>
    <th>모바일 대시보드</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/auth/business-dashboard-tablet.png" alt="태블릿 대시보드" width="330"></td>
    <td align="center"><img src="docs/img/auth/business-dashboard-mobile.png" alt="모바일 대시보드" width="330"></td>
  </tr>
</table>

<table>
  <tr>
    <th>모바일 전체 메뉴</th>
    <th>모바일 농가 목록</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/auth/business-dashboard-mobile-menu.png" alt="모바일 전체 메뉴" width="310"></td>
    <td align="center"><img src="docs/img/farm/farm-list-mobile.png" alt="모바일 농가 목록" width="310"></td>
  </tr>
</table>

<details>
<summary><strong>반응형 웹 시연 영상 (27초)</strong></summary>

<!-- VIDEO_EMBED_RESPONSIVE: feedbridge-responsive.mp4 파일 첨부 후 생성된 URL을 이 주석 아래에 단독 한 줄로 삽입 -->

<p align="center"><em>모바일 화면에서 메뉴와 콘텐츠 배치가 달라지는 모습을 시연합니다.</em></p>
<p align="center"><a href="docs/video/feedbridge-responsive.mp4">시연 영상 파일 보기 (MP4)</a></p>

</details>


### 7.6 AI 소비량 예측 및 공급 운영 에이전트

사료 소비 이력을 활용한 예측 결과와 공급 우선 검토 정보를 제공합니다. 에이전트에서는 미리 정한 업무 질문을 선택하거나 직접 질문할 수 있습니다.

<p align="center">
  <img src="docs/img/ai-forecast/ai-forecast-before.png" alt="AI 소비량 예측 화면" width="960">
</p>
<p align="center"><em>AI 소비량 예측 화면</em></p>

<table>
  <tr>
    <th>정해진 질문 — 최근 7일 소비량 집계</th>
    <th>직접 질문 — 긴급 공급 농가 안내</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/img/ai-agent/ai-agent-intent.png" alt="정해진 질문 — 최근 7일 소비량 집계" width="380"></td>
    <td align="center"><img src="docs/img/ai-agent/ai-agent-chat.png" alt="직접 질문 — 긴급 공급 농가 안내" width="380"></td>
  </tr>
</table>

시연 화면은 업무 질의와 예측 결과를 표시하는 기능을 보여줍니다. 현재 확보한 소비 이력과 시연 데이터의 한계로 예측 실행 전후 그래프의 변화는 크지 않았으며, 실제 운영 데이터에 대한 예측 정확도 검증은 향후 개선 범위입니다.

<details>
<summary><strong>AI 예측 및 에이전트 시연 영상 (43초)</strong></summary>

<!-- VIDEO_EMBED_AI: feedbridge-ai.mp4 파일 첨부 후 생성된 URL을 이 주석 아래에 단독 한 줄로 삽입 -->

<p align="center"><em>소비량 예측 화면과 AI 공급 운영 에이전트의 업무 질의응답을 시연합니다.</em></p>
<p align="center"><a href="docs/video/feedbridge-ai.mp4">시연 영상 파일 보기 (MP4)</a></p>

</details>

## 8. 프로젝트 구조

12월 2일 이후 정리된 모듈 구조를 기준으로 핵심 경로만 표시했습니다.

<details>
<summary>프로젝트 디렉터리 구조 보기</summary>

```text
FeedBridge/
├── backend/
│   ├── build.gradle
│   ├── settings.gradle
│   ├── gradlew.bat
│   └── src/main/
│       ├── java/com/feedbridge/api/
│       │   ├── auth/
│       │   ├── master/
│       │   ├── product/
│       │   ├── farm/
│       │   ├── consumption/
│       │   ├── supplier/
│       │   └── ai/
│       └── resources/
│           ├── application.properties
│           ├── application-h2.yml
│           ├── application-oracle.yml
│           ├── schema-h2.sql
│           ├── schema.sql
│           ├── data.sql
│           └── static/react/
├── frontend/
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── api/
│       ├── common/
│       ├── auth/
│       ├── master/
│       ├── farms/
│       ├── suppliers/
│       └── dashboard/
├── ai/
│   ├── pyproject.toml
│   └── src/feedbridge_ai/
└── docs/
    ├── img/
    └── video/
```

</details>

각 업무 도메인은 Controller·Service·Repository·Entity·DTO를 중심으로 책임을 분리합니다. Gradle은 `../frontend`를 참조하고, Vite 빌드 결과는 백엔드의 `src/main/resources/static/react`로 연결됩니다.

## 9. 데이터베이스 설계

전체 설계는 Oracle 기준 22개 테이블로 구성했습니다. 본인 담당 기능 및 AI에서 주로 사용하는 관계는 다음과 같습니다.

관련 파일: [Oracle schema.sql](backend/src/main/resources/schema.sql) · [H2 schema-h2.sql](backend/src/main/resources/schema-h2.sql)

```mermaid
erDiagram
    BUSINESSES ||--o{ ACCOUNTS : contains
    BUSINESSES ||--o{ FARMS : manages
    BUSINESSES ||--o{ PRODUCTS : owns
    BUSINESSES ||--o{ SUPPLIERS : manages
    FARMS ||--o{ FARM_FEED_PROFILES : reports
    PRODUCTS ||--o{ FARM_FEED_PROFILES : identifies
    FARMS ||--o{ FARM_DAILY_CONSUMPTIONS : records
    PRODUCTS ||--o{ FARM_DAILY_CONSUMPTIONS : identifies
    SUPPLIERS ||--o{ SUPPLIER_PRODUCTS : supplies
    PRODUCTS ||--o{ SUPPLIER_PRODUCTS : offers
```

- `BUSINESSES`, `ACCOUNTS`: 사업자와 다중 사용자 계정 관계
- `FARMS`, `PRODUCTS`: 사업자별 농가·상품 기준 정보
- `FARM_FEED_PROFILES`: 농가·상품별 보고 보유량과 보고 시각
- `FARM_DAILY_CONSUMPTIONS`: 농가·상품·사용일별 소비량
- `SUPPLIERS`, `SUPPLIER_PRODUCTS`: 공급업체와 취급 상품 및 납품 소요일

전체 DDL에는 이 외에도 대체상품, 발주·입고, LOT·재고원장, 주문·출고, 예측, 공급차질 관련 설계가 포함됩니다. PK·FK·UNIQUE·CHECK 등으로 데이터 정합성을 유지하며, 이력 참조가 있는 데이터는 삭제 대신 비활성화하는 방식을 우선 검토했습니다.

### 9.1 Entity와 데이터베이스 매핑

- Oracle `schema.sql`을 기준으로 8개 Entity에 컬럼의 NULL 허용 여부, 문자열 길이, 숫자의 전체 자릿수와 소수점 자릿수를 명시했습니다.
- `@Column`의 `nullable`, `length`, `precision`, `scale`과 `@JoinColumn`의 `nullable` 속성을 적용했습니다.
- 데이터베이스에서는 NOT NULL, UNIQUE, CHECK, FK 등의 제약조건을 통해 데이터를 관리하고, Service에서는 소속 사업자, 중복 여부, 삭제 가능 여부 등을 확인하도록 구성했습니다.
- 활성화 상태는 기존 Oracle 테이블 구조에 맞춰 `Y`와 `N`으로 관리합니다.
- `ddl-auto=none` 설정을 사용하여 Entity 변경으로 기존 Oracle 테이블 구조가 자동 변경되지 않도록 구성했습니다.

## 10. 주요 API

| 경로 | 용도 |
| --- | --- |
| `/api/auth/me` | 현재 로그인 사용자 확인 |
| `/api/products` | 상품 조회 |
| `/api/farms` | 농가 관리 |
| `/api/farms/{farmId}/feed-profiles` | 농가별 보유량 관리 |
| `/api/farms/{farmId}/consumptions` | 농가별 소비량 관리 |
| `/api/suppliers` | 공급업체 관리 |
| `/api/supplier-products` | 공급업체 취급 상품 관리 |
| `POST /api/ai/chat` | 인증된 사업자의 AI 질의 중계 |

상세 요청 메서드와 파라미터는 각 REST Controller 및 프론트 API 파일을 기준으로 확인합니다.

## 11. 검증 결과

개발 당시 로그에서 확인한 결과입니다.

- Gradle `compileJava` 및 백엔드 테스트 성공 기록
- React `npm run build` 성공 기록
- Oracle 22개 테이블 생성 및 상품 조회 연결 확인
- 사업자별 농가·부족 위험 데이터 분리 확인 (시연 데이터 기준 각각 농가 10곳, 위험 결과 90건)
- FastAPI 직접 호출 HTTP 200 및 Spring Boot 중계 응답 확인
- Python 에이전트 테스트 7건 통과 기록

위 결과는 개발 당시 확인한 기능별 검증 기록이며, 전체 팀 도메인 통합 테스트 및 모든 권한·자연어 질의에 대한 검증은 개선 범위에 포함됩니다.

## 12. 실행 방법

### 환경 준비

JDK 21, Node.js/npm, Oracle Database 또는 H2, Python Conda 환경, Ollama를 준비합니다. 저장소에는 비밀번호를 포함하지 않고 환경별 설정을 사용합니다.

### Backend

```powershell
cd backend
.\gradlew.bat bootRun
```

`application.properties`와 프로파일 설정을 확인합니다. H2는 개발·검증용이며, Oracle 사용 시 Oracle 프로파일과 접속 정보를 자신의 환경에 맞게 구성하고 `schema.sql` 및 필요한 초기 데이터를 적용합니다. 이미 데이터가 존재하는 DB에 초기화 SQL을 무조건 재실행하지 않습니다.

### Frontend (별도 개발 서버)

프로젝트 루트에서:

```powershell
cd frontend
npm install
npm run dev
```

개발 당시 기본 접속 주소는 React `http://localhost:5173`, 백엔드 `http://localhost:8080`입니다. 포트와 프록시 설정은 로컬 구성에 따라 달라질 수 있습니다.

### AI

[ai/README.md](ai/README.md)의 환경 설치 및 실행 절차를 따라 FastAPI를 `127.0.0.1:8000`에서 구동하고 Ollama를 실행합니다. 이후 사업자 계정으로 로그인하여 AI 에이전트를 사용합니다.

## 13. 개선 방향

- 발주·입고·출고·재고원장 등 전체 팀 도메인의 통합 검증 확대
- 다른 사업자의 데이터에 접근할 수 없는지 확인하는 권한 관련 자동화 테스트 강화
- 대시보드 집계 및 AI 중계 응답 성능 개선
- 실제 운영 환경의 소비 이력 확보 및 AI 예측 정확도 검증
- AI 자연어 답변의 수치 정확도·근거 표시·복합 질의 평가
- 배포 환경별 비밀정보 관리와 운영 모니터링 강화
