# Spring Modulith 학습 프로젝트

카페 주문 시스템을 통해 Spring Modulith의 모듈 경계, 이벤트 기반 통신, 트랜잭션 격리를 실습한 학습 프로젝트.

---

## 학습 목표

- Spring Modulith에서 모듈 경계를 어떻게 강제하는가
- 모듈 간 통신을 직접 호출 대신 이벤트로 전환하는 기준은 무엇인가
- `@ApplicationModuleListener`가 `@EventListener`와 트랜잭션 관점에서 어떻게 다른가
- 이벤트 발행 이후 장애 발생 시 데이터 정합성이 어떻게 보장되는가

---

## 시스템 구조

```
com.sample.modulith
├── order/          주문 접수
├── payment/        결제 처리
├── inventory/      원재료 재고
└── barista/        음료 제조 + 알림
```

### 이벤트 흐름

```
POST /orders
     │
     ▼
[order] 주문 생성 + OrderEvent 발행
     │
     ├──▶ [payment] PaymentEventHandler
     │         결제 처리 + PaymentCompletedEvent 발행
     │              │
     │              ├──▶ [order] 주문 상태 → PAID
     │              └──▶ [barista] 제조 시작 → 완료 알림
     │
     └──▶ [inventory] 재료 차감
```

### 모듈 의존성 규칙

- `order.internal` 패키지는 외부 모듈에서 접근 불가
- `order.event` 패키지만 `@NamedInterface("event")`로 외부에 노출
- payment 모듈은 `allowedDependencies = ["order::event"]`로 이벤트 패키지만 접근

---

## 핵심 학습 포인트

### 1. `@ApplicationModuleListener` vs `@EventListener`

| | `@EventListener` | `@ApplicationModuleListener` |
|---|---|---|
| 실행 시점 | 발행자 TX 안에서 즉시 | 발행자 TX 커밋 이후 |
| 트랜잭션 | 발행자 TX 공유 | 별도 TX (REQUIRES_NEW) |
| 발행자 롤백 영향 | 리스너도 같이 롤백 | 발행자 TX와 독립 |
| 실패 재시도 | 없음 | event_publications 테이블로 재시도 |

### 2. `event_publications` 상태값 (Spring Modulith 2.x)

Spring Modulith는 `@ApplicationModuleListener`가 등록된 이벤트를 발행자 TX 안에서 DB에 먼저 기록한다.

| 상태 | 의미 | 재처리 대상 |
|---|---|---|
| `PUBLISHED` | 이벤트 기록됨, 리스너가 **한 번도 실행되지 않음** | O |
| `FAILED` | 리스너가 실행됐지만 **예외로 실패** | O |
| `COMPLETED` | 리스너 **정상 완료** | X |

이벤트 저장과 주문 저장이 같은 TX에 묶이기 때문에, 주문이 커밋되면 이벤트 기록도 반드시 커밋된다. 서버 장애 이후에도 미완료 이벤트는 유실되지 않는다.

### 3. `@Transactional` 없이 이벤트를 발행하면

`@ApplicationModuleListener`는 내부적으로 `@TransactionalEventListener(phase = AFTER_COMMIT)`이다.

- **TX 있을 때**: 이벤트 기록 → TX 커밋 → AFTER_COMMIT 트리거 → 리스너 실행 → `COMPLETED`
- **TX 없을 때**: 이벤트 기록 (`PUBLISHED`) → 커밋할 TX 없음 → AFTER_COMMIT 트리거 없음 → 리스너 실행 안 됨 → `PUBLISHED` 고착

![event_publications PUBLISHED](published.png)

### 4. 미완료 이벤트 재처리

Spring Modulith는 재처리 인프라(`event_publications` 테이블)만 제공하고, **재처리 트리거는 직접 구현해야 한다.**

`IncompleteEventPublications` 빈을 주입받아 `@Scheduled`로 주기적으로 호출한다.

```kotlin
@Scheduled(fixedDelay = 1, timeUnit = TimeUnit.MINUTES)
fun resubmit() {
    // 1분 이상 된 PUBLISHED/FAILED 이벤트 재처리
    // duration 기준: 현재 처리 중인 이벤트와 겹치지 않게 하기 위함
    incompleteEventPublications.resubmitIncompletePublicationsOlderThan(Duration.ofMinutes(1))
}

Duration 필터가 없거나 너무 짧으면, 이벤트 처리중일 때 한번더 스캔하여 중복 이벤트 발행 가능성이 있음. 
스케줄링 기간동안은 Duration 이 안지났다면 체크하지 않음
위의 예시에서, 1분마다 스케줄을 실행하는데 publication_date 기준으로 1분이 지난 것들만 재시도.
```

`resubmitIncompletePublicationsOlderThan(Duration)`의 duration은 `publication_date` 기준이다.
너무 짧으면 처리 중인 이벤트를 중복 실행할 수 있고, 너무 길면 장애 복구가 늦어진다.

### 5. 멱등성 문제

리스너 재처리 시 멱등성이 없으면 동일한 이벤트를 중복 처리한다. (예: 같은 orderId로 결제가 두 번 생성)

---

## 실험 결과

### event_publications - 리스너 강제 실패 시

`PaymentEventHandler`에서 `RuntimeException`을 강제 발생시켰을 때 DB 상태.

> 주문은 생성됐지만 결제 리스너가 실패한 상태 — `completion_date = NULL + FAILED 임`

<!-- 이미지 삽입: event_publications 테이블 (completion_date NULL 상태) -->
![event_publications FAILED](failed.png)
---

### event_publications - 리스너 성공 시

> 결제 리스너 정상 처리 완료 — `completion_date` 업데이트, COMPLTED + completion_date가 추가된다.

<!-- 이미지 삽입: event_publications 테이블 (completion_date 채워진 상태) -->
![event_publications SUCCESS](batch.png)

---
