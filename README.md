# 콘서트 예약 서비스 API 명세서

## 개요
콘서트 좌석 예약을 위한 대기열 시스템과 결제 서비스를 제공합니다.

---

## 공통 사항
- **Base URL**: `https://api.concert.com`
- **Content-Type**: `application/json`
- **Authentication**:
    - 모든 API는 `Authorization: Bearer <queueToken>` 헤더 필요
- **좌석 정책**:
    - 좌석 번호는 `1 ~ 50`까지 숫자로 관리됩니다.

---

## 1. 유저 토큰 발급 API
- **Endpoint**: `POST /api/v1/auth/token`
- **Description**: 유저 식별을 위한 토큰을 발급합니다.
- **Request**
```json
{
  "userId": "user-uuid-1234"
}
```
- **Response**
```json
{
  "success": true,
  "data": {
    "token": "asdWFESFCQWjnfdasdjkna21sdDF3...",
    "queuePosition": 15,
    "estimatedWaitTimeSec": 120
  },
  "message": "토큰이 발급되었습니다."
}
```
- **Error Response**
```json
{
  "success": false,
  "error": {
    "code": "QUEUE_FULL",
    "message": "대기열이 가득찼습니다. 잠시 후 다시 시도해주세요."
  }
}
```

## 2. 예약 가능 날짜 / 좌석 조회 API
### 예약 가능 날짜 조회
- **Endpoint**: `GET /api/v1/concerts/{concertId}/dates`
- **Description**: 예약 가능한 날짜 및 좌석 정보를 조회합니다.
- **Request**
```
Path Parameter: concertId (Long)
Header: Authorization: Bearer {token}
```
- **Response**
```json
{
  "success": true,
  "data": {
    "concertId": 1,
    "dates": [
      "2025-09-01",
      "2025-09-02",
      "2025-09-03"
    ]
  }
}

```
### 해당 날짜의 좌석 조회
- **Endpoint**: `GET /api/v1/concerts/{concertId}/dates/{date}/seats`
- **Description**: 특정 날짜의 예약 가능 좌석을 조회합니다.
- **Request**
```
Path Parameter:
  - concertId (Long)
  - date (String, YYYY-MM-DD)
Header: Authorization: Bearer {token}
```
- **Response**
```json
{
  "success": true,
  "data": {
      "date": "2025-09-01",
      "seats": [
        {"seatNumber": 1, "status": "AVAILABLE"},
        {"seatNumber": 2, "status": "RESERVED"},
        {"seatNumber": 3, "status": "AVAILABLE"}
      ]
  }
}
```
#### 좌석 상태 코드
- `AVAILABLE`: 예약 가능
- `UNAVAILABLE`: 판매 불가
- `PENDING`: 임시 점유 (다른 사용자가 예약 진행 중)
- `OCCUPIED`: 예약 완료


## 3.좌석 예약 요청 API
- **Endpoint**: `POST /api/v1/reservations`
- **Description**: 특정 날짜와 좌석을 임시 예약합니다.
  예약된 좌석은 약 5분간 임시 배정되며, 결제 완료 전까지 다른 유저가 예약할 수 없습니다.
- **Request**
```json
{
  "concertId": 1,
  "date": "2025-09-01",
  "seatNumber": 1,
  "userId": "user-uuid-1234"
}

```
- **Response**
```json
{
  "success": true,
  "data": {
    "reservationId": "rsv-1234",
    "concertId": 1,
    "date": "2025-09-01",
    "seatInfo": {
      "seatId": 1,
      "section": "standard",
      "price": 50000
    },
    "status": "PENDING",
    "expireAt": "2025-08-25T15:25:00"
  },
  "message": "좌석이 임시 예약되었습니다. 5분 내에 결제를 완료해주세요."
}
```
- **Error**
```json
{
  "success": false,
  "error": {
    "code": "SEAT_ALREADY_OCCUPIED",
    "message": "이미 예약된 좌석입니다."
  }
}
```

## 4.잔액 충전 / 조회 API
### 잔액 충전
- **Endpoint**: `POST /api/v1/users/{userId}/balance/charge`
- **Description**: 잔액을 충전합니다.
- **Request**
```json
{
  "userId": "user-uuid-1234",
  "amount": 50000,
  "paymentMethod": "CARD"
}
```
- **Response**
```json
{
  "success": true,
  "data": {
    "userId": "user-uuid-1234",
    "chargeAmount": 50000,
    "balanceAfter": 50000,
    "chargedAt": "2025-08-25T15:25:00"
  },
  "message": "잔액이 충전되었습니다."
}
```
### 잔액 조회
- **Endpoint**: `GET /api/v1/users/{userId}/balance`
- **Description**: 잔액을 조회합니다.
- **Request**
```
Path Parameter: userId (String)
Header: Authorization: Bearer {token}
```
- **Response**
```json
{
  "success": true,
  "data": {
    "userId": "user-uuid-1234",
    "balance": 500000,
    "lastChargedAt": "2025-08-25T15:25:00"
  }
}
```

## 5.결제 API
- **Endpoint**: `POST /api/v1/payments`
- **Description**: 임시 예약된 좌석을 결제합니다.
- **Request**
```json
{
  "reservationId": "rsv-1234",
  "userId": "user-uuid-1234",
  "paymentMethod": "BALANCE"
}
```
- **Response**
```json
{
  "success": true,
  "data": {
    "paymentId": "pay-1234",
    "reservationId": "rsv-1234",
    "amount": 50000,
    "paymentMethod": "BALANCE",
    "paymentStatus": "COMPLETED",
    "balanceAfter": 0,
    "paidAt": "2025-08-25T15:25:00",
    "reservation": {
      "concertId": 1,
      "concertDate": "2025-09-01",
      "seatInfo": {
        "section": "VIP",
        "seatNumber": "1"
      },
      "reservationStatus": "CONFIRMED"
    }
  },
  "message": "결제가 완료되었습니다."
}
```
- **Error**
```json
{
  "success": false,
  "error": {
    "code": "INSUFFICIENT_BALANCE",
    "message": "잔액이 부족합니다. 현재 잔액: 0원, 필요 금액: 50000원"
  }
}
```

---

## ❌ 주요 에러 코드

| 에러 코드                   | HTTP 상태 | 설명             |
|-------------------------|-----|----------------|
| `INVALID_TOKEN`         | 401 | 유효하지 않은 토큰  |
| `EXPIRED_TOKEN`         | 401 | 토큰 만료         |
| `QUEUE_FULL`            | 429 | 대기열 가득 참     |
| `SEAT_NOT_FOUND`        | 404 | 좌석을 찾을 수 없음 |
| `SEAT_ALREADY_OCCUPIED` | 409 | 이미 예약된 좌석   |
| `RESERVATION_EXPIRED`   | 410 | 예약 시간 만료     |
| `INSUFFICIENT_BALANCE`  | 400 | 잔액 부족         |
| `PAYMENT_FAILED`        | 500 | 결제 실패         |

---

## ERD
### 관계
- User 1 : N Reservation
- User 1 : N Payment
- User 1 : N QueueToken
- Concert 1 : N ConcertDate
- ConcertDate 1 : N Seat
- Seat 1 : 1 Reservation (하나의 좌석은 특정 시점에 하나의 예약만 가능)
- Reservation 1 : 1 Payment

```mermaid
erDiagram
    USER {
        string userId PK
        int balance
        datetime lastChargedAt
    }

    CONCERT {
        int concertId PK
        string name
    }

    CONCERT_DATE {
        int dateId PK
        int concertId FK
        date concertDate
    }

    SEAT {
        int seatNumber PK
        int concertId FK
        string section
        int price
        string status
    }

    RESERVATION {
        string reservationId PK
        int concertId FK
        int dateId FK
        int seatNumber FK
        string userId FK
        string status
        datetime expireAt
    }

    PAYMENT {
        string paymentId PK
        string reservationId FK
        string userId FK
        int amount
        string paymentMethod
        string paymentStatus
        datetime paidAt
    }

    %% 관계 정의
    USER ||--o{ RESERVATION : "makes"
    USER ||--o{ PAYMENT : "pays"

    CONCERT ||--o{ CONCERT_DATE : "has"
    CONCERT_DATE ||--o{ RESERVATION : "for"
    CONCERT ||--o{ SEAT : "includes"
    SEAT ||--o{ RESERVATION : "reserved"

    RESERVATION ||--|| PAYMENT : "paid by"
```

---

## 인프라 구성도
```mermaid
graph TD
    A["Client<br>(Users)"] --> B[Load Balancer]
    B --> C[Application Server 1]
    B --> D[Application Server 2]
    B --> E[Application Server N]

    C --> F[API Gateway]
    D --> F
    E --> F

    F --> G["Queue Manager<br>(RabbitMQ)"]
    F --> H["Database<br>(PostgreSQL)"]
    F --> I["Cache<br>(Redis)"]

    G --> J["Worker Pool<br>(Task Processing)"]
    I --> Q["Token Store<br>(Temporary Seat Locks)"]
    I --> R["Preloaded Data\n(SEAT, CONCERT_DATE)"]

    J --> H
    J --> I

    subgraph "External Services"
        S["Payment Gateway<br>(네이버페이, 카카오페이 등)"]
        T["Notification Service<br>(카카오톡/문자/이메일)"]
    end

    F --> S
    J --> T
```
### 설명
#### 1. client
- 사용자들이 API 요청을 시작하는 엔드포인트.
#### 2. Load Balancer
- 다중 인스턴스 지원을 위해 트래픽을 Application Server로 분산.
#### 3. Application Server(1,2,3, ..., N)
- 여러 인스턴스가 동작하며, API Gateway를 통해 요청을 처리.
#### 4. API Gateway
- 요청 라우팅, 인증(토큰 검증), 대기열 관리, 동시성 제어를 중개.
- 대기열 토큰 검증.
#### 5. Queue Manager (RabbitMQ)
- 대기열 시스템 구현.
- 사용자 토큰과 대기 순서를 관리하며, 동시성을 제어하기 위한 작업 큐 제공.
#### 6. Database (PostgreSQL)
- 좌석 예약, 사용자 잔액, 충전/결제 내역을 저장.
- 동시성 제어와 트랜잭션 관리가 중요하므로 MVCC 와 락 메커니즘에 유리
#### 7. Cache (Redis)
- 임시 데이터 저장(예: 5분 임시 좌석 락, 토큰 정보). 빠른 읽기/쓰기 성능 제공.
#### 8. Worker Pool
- 대기열에서 작업을 꺼내 처리. 예: 임시 배정 시간 만료 후 좌석 해제, 결제 완료 후 소유권 업데이트.
#### 9. External Services
- Payment Gateway: 결제 처리.
- Notification Service: 결제 성공/실패 알림.



