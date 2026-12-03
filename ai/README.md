# FeedBridge AI | 사료 소비량 예측 및 업무 지원 AI 에이전트

> Python · XGBoost · PyTorch GRU · FastAPI · Oracle · Ollama / Qwen

농가·상품별 사료 소비량을 예측하고, 현재 보유량과 결합하여 부족 위험과 공급 우선순위를 분석하는 AI 서비스입니다. 독립 FastAPI 시연 화면과 Spring Boot·React 기반 FeedBridge 사업자 대시보드의 AI 에이전트 연동을 지원합니다.

## 1. 개발 목적

- 일별 사료 소비 이력을 활용하여 다음 날과 향후 7일 소비량 예측
- 머신러닝(XGBoost)과 딥러닝(GRU)의 예측 성능 비교
- 현재 사료 보유량, 소비량 예측, 납품 정보를 활용한 부족 위험 및 권장 공급량 계산
- 사업자별 Oracle 운영 데이터를 활용한 업무 질의응답
- 수치 계산과 자연어 생성을 분리하여 응답 정확도와 효율성을 개선

주요 개발 기록은 2026년 12월 2~3일입니다. 로컬 LLM 자체를 재학습한 프로젝트가 아니라, 별도의 소비량 예측 모델을 학습하고 사전 학습된 로컬 LLM을 업무 설명과 자연어 질의응답에 활용한 프로젝트입니다.

## 2. 기술 스택

| 구분 | 기술 |
| --- | --- |
| Language / Environment | Python 3.12.16, Conda |
| Data Processing | pandas, NumPy |
| Machine Learning | XGBoost |
| Deep Learning | PyTorch, GRU |
| Evaluation | scikit-learn, MAE, RMSE, 7일 누적 MAE |
| API | FastAPI, Uvicorn, Pydantic Settings |
| Database | Oracle, python-oracledb |
| LLM | Ollama, `qwen3.5:2b` |
| Visualization | Matplotlib, HTML, CSS, JavaScript |
| Test | pytest |
| Packaging | pyproject.toml, environment.yml |

개발 기록에서 사용한 환경 기준이며, 세부 라이브러리 버전은 프로젝트의 `pyproject.toml` 및 환경 설정을 확인합니다.

## 3. 시스템 아키텍처

```mermaid
flowchart TD
    CSV[V4 학습 CSV] --> PRE[전처리 / 피처 생성]
    PRE --> X[XGBoost 회귀]
    PRE --> G[GRU 시계열]
    X --> E[모델 평가 및 비교]
    G --> E
    X --> F[향후 7일 반복 예측]
    O[(Oracle 운영 데이터)] --> R[부족 위험 및 공급량 계산]
    F --> R
    F --> API[FastAPI]
    R --> API
    API --> UI[독립 AI 대시보드]
    B[React / Spring Boot] -->|인증된 사업자 ID| API
    API --> A[AI 에이전트]
    A -->|읽기 전용 조회| O
    A --> Q[Python 집계]
    A --> L[Ollama / Qwen]
```

### 역할 분리

- **예측 모델**: 소비량 수치를 학습·예측
- **위험 분석**: 보유량과 예측값을 사용하여 예상 소진일, 부족 위험 및 권장 공급량 계산
- **AI 에이전트**: 사업자별 데이터 조회, 집계, 질문 처리 및 자연어 설명

## 4. 학습 데이터 및 전처리

V4 CSV 데이터를 사용합니다. 개발 당시 약 49만 건의 일별 소비 기록을 활용했으며, 예측 단위는 `farm_id + product_id + usage_date`입니다.

필요한 원본 데이터는 `data/raw/`에 별도로 준비합니다.

- `farm_daily_consumptions.csv`: 사용일별 소비량 학습 이력
- `farms.csv`: 농가 정보
- `products.csv`: 상품 정보

농가·상품별 시계열 순서를 유지하여 달력 정보, 직전 소비량, 이동평균 등 과거 데이터를 기반으로 피처를 생성합니다. GRU는 과거 30일 시퀀스를 입력으로 사용합니다. 미래 예측 기간은 7일이며, 30일 입력 이력과 구분됩니다.

학습·검증은 시간 순서로 분리하는 방식으로 구성하여 미래 정보가 학습 입력에 섞이지 않도록 했습니다.

Oracle은 현재 운영 보유량 및 소비량·농가·상품·공급업체 정보를 조회하는 데 사용합니다. CSV 학습 데이터와 Oracle 운영 데이터는 역할을 구분합니다.

## 5. 모델 설계

### XGBoost — 주력 예측 모델

농가·상품별 과거 소비량 통계와 시간 관련 피처를 활용하여 다음 날 소비량을 예측하는 회귀 모델입니다.

7일 예측은 다음 날 예측값을 다음 입력 이력에 반영하는 반복 예측 방식입니다.

```text
최근 소비 이력 → 1일 차 예측
               → 예측값을 이력에 추가
               → 2일 차 예측
               → ... → 7일 차 예측
               → 일별 및 누적 소비량 산출
```

### GRU — 시계열 비교 모델

PyTorch 기반 GRU를 활용하여 농가·상품별 과거 30일 소비량 시퀀스의 시간적 패턴을 학습합니다. XGBoost와 동일한 검증 기간에서 성능을 비교하고, 독립 AI 시연 화면에서 딥러닝 모델의 결과를 확인하는 용도로 활용합니다.

### 모델 평가 결과

개발 세션의 평가 실행 기록에 표시된 수치입니다. 오차 지표는 모두 낮을수록 좋습니다.

| 모델 | MAE (kg) | RMSE (kg) | 7일 누적 MAE (kg) |
| --- | ---: | ---: | ---: |
| XGBoost | **5.7045** | **11.8714** | **17.2379** |
| GRU | 6.2165 | 12.6110 | 19.2239 |

해당 검증 데이터에서는 XGBoost가 세 지표에서 더 낮은 오차를 보여 사업자 서비스의 주력 모델로 선택했습니다. 이 결과는 특정 개발 데이터 및 검증 기간의 결과이며 실제 농가 운영 전반의 예측 정확도를 보장하지 않습니다.

## 6. 부족 위험 및 공급 지원

단순히 다음 날 예측값에 7을 곱하는 대신 실제 7일 반복 예측의 누적 소비량을 사용합니다.

- 7일 예상 소비량과 현재 보유량 비교
- 예측 일평균 소비량 기반 예상 소진일 산출
- 긴급·확인 필요·양호 위험 단계 분류
- 권장 공급량 및 공급 우선 확인 대상 제공
- 공급업체별 취급 상품과 납품 소요일 참조

개발 당시 시연 데이터 검증:

| 항목 | 결과 |
| --- | ---: |
| 농가·상품 예측 조합 | 270개 |
| 7일 일별 예측 | 1,890건 |
| Oracle 최근 60일 소비 기록 | 16,200건 |
| Oracle 재고 프로필 | 270개 |
| 부족 위험 결과 | 270건 |
| 긴급 / 확인 필요 / 양호 | 71 / 108 / 91건 |

위 수치는 V4 시연 데이터 적재 당시 기준으로, 실시간 운영 수치가 아닙니다.

## 7. 업무 지원 AI 에이전트

### 7.1 사업자 데이터 범위

Spring Boot는 로그인 세션에서 사업자 ID를 확인하고 FastAPI에 전달합니다. Python은 바인딩된 사업자 ID를 기준으로 다음 Oracle 데이터를 읽기 전용으로 조회합니다.

- `PRODUCTS`: 상품 정보
- `FARMS`: 농가 정보
- `FARM_FEED_PROFILES`: 농가별 사료 보유량
- `FARM_DAILY_CONSUMPTIONS`: 일일 소비량
- `SUPPLIERS`: 공급업체
- `SUPPLIER_PRODUCTS`: 공급업체와 취급 상품의 연결 관계

보유량과 소비량은 원본 행 기준으로 별도 집계하여 조인 때문에 합계가 중복되는 문제를 방지합니다. 계정 및 인증 정보는 업무 질의 대상에서 제외합니다.

### 7.2 질문 처리 흐름

```mermaid
flowchart TD
    U[질문 입력] --> C{intent_code 존재?}
    C -->|예상 질문 버튼| P[Python 조회 및 즉시 집계]
    C -->|자연어 직접 입력| S[사업자 데이터 요약]
    S --> L[Ollama Qwen]
    P --> R[답변 반환]
    L --> R
```

최종 구현에서는 예상 질문 버튼에 `intent_code`를 전달하고, 사용자가 직접 입력한 질문은 키워드별 고정 응답 분기를 제거하여 Ollama 자연어 처리 경로로 연결합니다.

지원 카테고리:

- 재고 현황: 보유량, 재고 확인 대상 등
- 소비량: 최근 소비량, 기간별 소비량 등
- 공급업체: 업체 및 취급 상품, 납품 관련 정보
- 예측·공급: 부족 위험, 공급 우선 확인 대상

자연어 응답은 사업자 핵심 요약 데이터를 근거로 생성됩니다. 복합 질문이나 모든 원본 행에 대한 임의 분석의 정확성이 검증된 범용 에이전트는 아닙니다.

### 7.3 모듈별 책임

| 모듈 | 역할 |
| --- | --- |
| `ai_agent.py` | 질문 흐름 조정, 즉시 응답 또는 Ollama 호출 |
| `ai_agent_answer.py` | 정형 질문 처리, 필터·집계·답변 구성 |
| `ai_agent_oracle.py` | 사업자 범위 Oracle 읽기 전용 조회 및 캐시 |
| `ai_agent_ollama.py` | 시스템 프롬프트, 요약 포맷, Ollama 통신·오류 처리 |
| `chatbot.py` | 기존 저장 결과 기반 챗봇 호출 호환성 유지 |

## 8. 프로젝트 구조

핵심 파일을 중심으로 표시한 축약 구조입니다.

```text
ai/
├── pyproject.toml
├── environment.yml
├── .env.example
├── data/
│   ├── raw/
│   └── snapshots/
├── artifacts/
│   ├── models/
│   ├── metrics/
│   ├── predictions/
│   └── reports/
├── src/feedbridge_ai/
│   ├── main.py
│   ├── settings.py
│   ├── evaluate.py
│   ├── shortage.py
│   ├── models/
│   │   ├── xgboost_consumption.py
│   │   └── gru_consumption.py
│   ├── llm/
│   │   ├── ai_agent.py
│   │   ├── ai_agent_answer.py
│   │   ├── ai_agent_oracle.py
│   │   ├── ai_agent_ollama.py
│   │   └── chatbot.py
│   └── web/
│       ├── templates/index.html
│       └── static/ai.css
└── tests/
```

주요 모델 산출물은 `xgboost_consumption.json`, `gru_consumption.pt`이며, 7일 예측 결과는 `xgboost_7day_forecast_daily.csv`, `xgboost_7day_forecast_summary.csv`로 저장합니다.

## 9. API 및 화면

| API | 용도 |
| --- | --- |
| `GET /health` | 서비스 상태 확인 |
| `GET /api/forecasts/xgboost/seven-days` | 농가·상품별 7일 소비량 예측 |
| `POST /api/chat/business/{businessId}` | 사업자별 AI 질문 처리 |
| `/` | 독립 AI 대시보드 |
| `/docs` | FastAPI API 문서 |

독립 AI 화면에서는 모델 평가, 예측 결과, 위험 분포, KPI 및 공급 지원 결과를 확인할 수 있습니다. 통합 서비스에서는 Spring Boot에서 인증을 거친 사업자 화면의 AI 에이전트 위젯을 사용합니다.

## 10. 트러블슈팅

### CSV와 Oracle 식별자 불일치

학습 CSV의 농가·상품 조합과 Oracle 운영 재고 조합이 달라 부족 위험 API가 실패했습니다. 시연 데이터의 식별자와 적재 구조를 V4 기준으로 맞추고 예측 결과와 운영 재고를 연결했습니다.

### GPU 미사용 및 모델 선택

개발 PC의 PyTorch가 CPU 빌드여서 GRU 학습이 GPU를 활용하지 못했습니다. 두 모델의 검증 성능을 비교한 후 더 낮은 오차를 보인 XGBoost를 통합 서비스의 주력 모델로 선택했습니다. GPU 가속 학습을 완료했다고 주장하지 않습니다.

### 집계 범위 오류

상위 5개 상세 행만 LLM에 전달하면 전체 농가·상품 수를 잘못 답할 수 있었습니다. 전체 집계값과 상위 위험 상세 목록을 구분하고 정형 질문은 Python에서 직접 계산하도록 분리했습니다.

### LLM 컨텍스트 초과 및 응답 지연

소형 로컬 모델의 입력 한도를 초과하여 오류가 발생했습니다. 전달 문맥을 최대 6,500자로 제한하고 줄 단위로 정리했으며, LLM 오류를 처리 가능한 응답으로 변환했습니다. 이후 정형 버튼 질문과 자연어 질문의 경로를 분리했습니다. 문자 수 제한은 토큰 수를 정확히 보장하는 방식은 아니므로 추가 개선 대상입니다.

### Spring Boot와 FastAPI 간 요청 본문 오류

FastAPI 422 응답 원인을 Spring Boot HTTP 요청 본문 전달에서 확인하고, 명시적인 DTO와 HTTP 요청 팩토리 변경을 통해 중계 통신을 수정했습니다.

## 11. 검증 결과

- XGBoost와 GRU 학습 및 모델 저장 완료 기록
- MAE·RMSE·7일 누적 MAE 비교 평가 완료
- 270개 농가·상품 조합의 7일 예측 및 API HTTP 200 확인
- Oracle 부족 위험 결과 조회 확인
- FastAPI 직접 호출과 Ollama 모델 응답 확인
- 에이전트 pytest 7건 통과 및 Python 문법 검사 통과
- React 에이전트 위젯 빌드 성공

모든 자연어 질의의 정확도, 실운영 데이터에서의 일반화 성능, 전체 보안 경계는 추가 검증이 필요합니다.

## 12. 설치 및 실행

아래 명령은 `ai/` 디렉터리에서 실행합니다.

### Python 환경 구성

```powershell
conda env create -f environment.yml
conda activate feedbridge-ai
python -m pip install -e .
```

환경 파일이 참조하는 의존성 잠금 파일도 함께 준비되어 있어야 합니다. Conda 환경을 이미 구성했다면 활성화 후 패키지만 설치합니다.

### 원본 데이터 및 Oracle 설정

V4 CSV 학습 파일을 `data/raw/`에 준비하고 `.env.example`을 참고해 로컬 `.env`를 생성합니다.

```dotenv
ORACLE_USER=your_user
ORACLE_PASSWORD=your_password
ORACLE_DSN=localhost:1521/FREEPDB1
```

실제 자격증명 및 원본 데이터는 GitHub에 올리지 않습니다.

### 모델 학습 및 평가

```powershell
python -m feedbridge_ai.models.xgboost_consumption
python -m feedbridge_ai.models.gru_consumption
python -m feedbridge_ai.evaluate
```

모델·지표·예측 산출물이 필요한 위치에 준비되어 있는지 확인합니다. 학습과 API 서버 실행은 별개입니다.

### 로컬 LLM 준비

Ollama를 설치한 후 모델을 준비합니다.

```powershell
ollama pull qwen3.5:2b
```

Ollama 서버가 실행 중인지 확인합니다. 기본 API 주소는 `http://127.0.0.1:11434`입니다.

### FastAPI 실행

```powershell
python -m uvicorn feedbridge_ai.main:app --host 127.0.0.1 --port 8000
```

- 독립 분석 화면: `http://127.0.0.1:8000/`
- API 문서: `http://127.0.0.1:8000/docs`

사업자 AI 에이전트는 상위 FeedBridge 프로젝트의 Spring Boot와 React를 함께 실행한 뒤 로그인하여 사용합니다. FastAPI 직접 접근은 로컬 개발용이며 공개 배포 시 별도 서비스 인증과 네트워크 보호가 필요합니다.

### 테스트

```powershell
python -m pytest
```

## 13. 한계 및 개선 방향

- 실제 현업 데이터 및 다중 시간 구간에 대한 모델 검증 확대
- 장기 반복 예측 오차, 기준 모델 대비 성능 및 예측 불확실성 평가
- 운영 데이터 갱신에 따른 예측 재생성·캐시 무효화 정책 개선
- 자연어 복합 질의의 정확성·근거·응답시간 평가
- FastAPI 중계 인증 및 사업자 데이터 격리 통합 테스트 강화
- 민감 데이터, 모델 산출물 및 환경 변수의 Git 제외 정책 검증
