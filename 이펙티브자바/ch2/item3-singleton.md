# 아이템 3. private 생성자나 열거 타입으로 싱글턴임을 보증하라

> **싱글턴(singleton)** : 인스턴스를 오직 하나만 생성할 수 있는 클래스

싱글턴은 애플리케이션 전체에서 하나의 객체를 공유해야 할 때 사용한다.
예) 설정 관리자, 캐시 관리자, 상태 없는 서비스 객체 등

사용자, 주문, 장바구니처럼 사용자별·요청별 상태를 가지는 객체에는 적합하지 않음
또한 싱글턴 객체의 필드에 변경 가능한 상태가 있다면 여러 스레드가 동시에 접근할 수 있으므로 별도의 동시성 처리 필요

## 싱글턴의 두 가지 분류 기준

싱글턴 구현은 다음 두 관점으로 나누어 생각할 수 있다.

### 1. 인스턴스를 외부에 어떻게 공개하는가

이펙티브 자바에서는 다음 세 가지 대표 방식을 소개함

1. `public static final` 필드 방식
2. 정적 팩터리 메서드 방식
3. 열거 타입 방식

### 2. 인스턴스를 언제, 어떻게 초기화하는가

- Eager Initialization
- Static Block Initialization
- Lazy Initialization
- Thread-Safe Initialization
- Double-Checked Locking
- Bill Pugh Solution

이 둘은 서로 경쟁하는 구현 목록이 아니라 **분류 기준 자체가 다름**

```text
싱글턴
├── 외부에 어떻게 공개하는가?
│   ├── public static final 필드
│   ├── 정적 팩터리 메서드
│   └── 열거 상수
│
└── 언제, 어떻게 초기화하는가?
    ├── 즉시 초기화
    ├── 정적 블록 초기화
    ├── 지연 초기화
    ├── 동기화된 지연 초기화
    ├── 이중 검사 잠금
    └── 정적 내부 클래스(Bill Pugh)
```

정적 내부 클래스나 이중 검사 잠금도 외부에서는 결국 `getInstance()`를 호출하므로 **정적 팩터리 방식의 내부 구현 변형**임

---

## 1. `public static final` 필드 방식

```java
public class Elvis {

    public static final Elvis INSTANCE = new Elvis();

    private Elvis() {
    }
}
```

사용하는 쪽에서는 공개된 필드에 직접 접근

```java
Elvis elvis = Elvis.INSTANCE;
```

### 장점

- 구현 단순
- 공개 API에 `Elvis.INSTANCE`가 나타나므로 대표 인스턴스가 하나라는 의도가 명확
- 클래스 초기화 시 JVM이 인스턴스를 생성하므로 별도의 동기화 없이 스레드 안전하게 공개됨

`final`은 `INSTANCE`가 다른 객체를 참조하지 못하게 함. 객체 내부의 상태까지 불변으로 만드는 것은 아님

`public static final` 필드만 선언한다고 싱글턴이 되는 것은 아님. 외부에서 새로운 객체를 만들지 못하도록 **생성자**가 `private`이어야 함

---

## 2. 정적 팩터리 메서드 방식

```java
public class Elvis {

    private static final Elvis INSTANCE = new Elvis();

    private Elvis() {
    }

    public static Elvis getInstance() {
        return INSTANCE;
    }
}
```

사용하는 쪽에서는 정적 팩터리 메서드 호출

```java
Elvis elvis = Elvis.getInstance();
```

### 장점

- API를 변경하지 않고 인스턴스 제공 정책 변경 가능
  - 클라이언트는 계속 `Elvis.getInstance()`를 호출하고, 내부 구현만 전체에서 하나·스레드마다 하나·호출마다 새 객체 등으로 변경 가능
  - 호출마다 새 객체를 반환하면 더 이상 싱글턴은 아니지만 클라이언트 API는 바뀌지 않음
- 제네릭 싱글턴 팩터리 생성 가능
  - 하나의 인스턴스를 여러 타입으로 안전하게 재사용할 때 활용
- 메서드 참조를 `Supplier`로 사용 가능
  - 객체 자체가 아니라 객체를 제공하는 방법을 다른 코드에 전달 가능

```java
Supplier<Elvis> supplier = Elvis::getInstance;
```

### 공개 필드 방식과의 차이

```java
Elvis.INSTANCE;      // 공개 필드
Elvis.getInstance(); // 정적 팩터리 메서드
```

`Elvis.INSTANCE`는 공개 API에 대표 객체가 직접 나타남

반면 `getInstance()`는 구현에 따라 같은 객체 또는 새로운 객체 반환 가능

```java
public static Elvis getInstance() {
    return new Elvis();
}
```

따라서 싱글턴을 보장한다면 메서드 이름이나 API 문서에 항상 같은 인스턴스를 반환한다는 사실을 명시해야 함

---

## 3. 열거 타입 방식

```java
public enum Elvis {
    INSTANCE;

    public void sing() {
        System.out.println("Love me tender");
    }
}
```

```java
Elvis.INSTANCE.sing();
```

### 장점

- 구현 간단
- 일반적인 리플렉션 공격으로 추가 인스턴스 생성 불가
- 직렬화와 역직렬화 후에도 동일한 열거 상수 유지
- 별도의 `readResolve()` 불필요

대부분의 상황에서는 원소가 하나인 열거 타입이 가장 권장됨

### 한계

열거 타입은 이미 `Enum`을 상속하므로 다른 클래스 상속 불가. 인터페이스 구현은 가능

---

## 세 가지 공개 방식 비교

| 방식 | 외부 사용법 | 장점 | 주의점 |
|---|---|---|---|
| `public static final` 필드 | `Elvis.INSTANCE` | 단순하고 싱글턴이라는 의도가 API에 명확함 | 리플렉션 대응 필요, 직렬화 사용 시 별도 대응 필요 |
| 정적 팩터리 메서드 | `Elvis.getInstance()` | 구현 변경이 유연하고 메서드 참조 가능 | 리플렉션 대응 필요, 직렬화 사용 시 별도 대응 필요 |
| 열거 타입 | `Elvis.INSTANCE` | 구현이 간단하고 리플렉션·직렬화에 안전함 | 다른 클래스를 상속할 수 없음 |

---

## `private` 생성자와 리플렉션

첫 번째와 두 번째 방식은 리플렉션으로 `private` 생성자에 접근하여 새로운 인스턴스 생성 가능

```java
Constructor<Elvis> constructor =
        Elvis.class.getDeclaredConstructor();

constructor.setAccessible(true);
Elvis another = constructor.newInstance();
```

- `getDeclaredConstructor()` : `private` 생성자까지 조회
- `setAccessible(true)` : 자바의 접근 제한 검사 우회
- `newInstance()` : 조회한 생성자를 호출하여 새로운 객체 생성

```java
Elvis first = Elvis.INSTANCE;
Elvis second = constructor.newInstance();

System.out.println(first == second); // false
```

생성자에서 두 번째 생성을 감지해 예외를 던지는 방어 코드 추가 가능

```java
private Elvis() {
    if (INSTANCE != null) {
        throw new IllegalStateException("이미 인스턴스가 생성되었습니다.");
    }
}
```

위 코드는 `Constructor.newInstance()`를 이용한 일반적인 두 번째 생성을 막음. 다만 `Unsafe` 같은 저수준 수단까지 막는 것은 아님

일반적인 리플렉션 공격과 직렬화 문제까지 간단하게 막으려면 열거 타입이 더 적합

> Java 9 이상의 모듈 환경에서는 패키지가 열려 있지 않으면 `setAccessible(true)`가 제한될 수 있음

---

## 직렬화 문제

첫 번째와 두 번째 방식이 `Serializable`을 구현하면 역직렬화 과정에서 새로운 인스턴스가 만들어질 수 있음

인스턴스 필드가 있다면 `transient`로 선언하고 `readResolve()` 제공 필요

```java
public class Elvis implements Serializable {

    public static final Elvis INSTANCE = new Elvis();

    private Elvis() {
    }

    private Object readResolve() {
        return INSTANCE;
    }
}
```

`readResolve()`는 역직렬화로 만들어진 객체 대신 기존 `INSTANCE` 반환

열거 타입은 자바가 직렬화를 특별하게 처리하므로 별도 코드 불필요

---

## 초기화 기법과 공개 방식의 관계

| 초기화 기법 | `public static final` 공개 | 정적 팩터리 공개 | 특징 |
|---|:---:|:---:|---|
| Eager Initialization | 가능 | 가능 | 클래스 초기화 시 즉시 생성 |
| Static Block Initialization | 가능 | 가능 | 정적 블록에서 생성하며 예외 처리 가능 |
| Lazy Initialization | 부적합 | 사용 | 최초 요청 시 생성, 단순 구현은 스레드에 안전하지 않음 |
| Thread-Safe Initialization | 부적합 | 사용 | 동기화된 메서드로 안전하게 지연 생성 |
| Double-Checked Locking | 부적합 | 사용 | `volatile`과 이중 검사로 동기화 비용 감소 |
| Bill Pugh Solution | 부적합 | 사용 | 정적 내부 클래스로 안전하게 지연 생성 |

### Eager Initialization

```java
private static final Elvis INSTANCE = new Elvis();

public static Elvis getInstance() {
    return INSTANCE;
}
```

클래스 초기화 시점에 인스턴스 즉시 생성. JVM의 클래스 초기화 보장으로 스레드 안전

### Static Block Initialization

```java
private static final Elvis INSTANCE;

static {
    try {
        INSTANCE = new Elvis();
    } catch (Exception e) {
        throw new ExceptionInInitializerError(e);
    }
}
```

즉시 초기화와 생성 시점은 같음. 생성 과정에 예외 처리나 추가 로직 작성 가능

### Lazy Initialization

```java
private static Elvis instance;

public static Elvis getInstance() {
    if (instance == null) {
        instance = new Elvis();
    }
    return instance;
}
```

최초 호출 시 생성. 여러 스레드가 동시에 접근하면 인스턴스가 여러 개 만들어질 수 있어 스레드 안전하지 않음

### Thread-Safe Initialization

```java
private static Elvis instance;

public static synchronized Elvis getInstance() {
    if (instance == null) {
        instance = new Elvis();
    }
    return instance;
}
```

스레드 안전하지만 인스턴스 생성 후에도 호출할 때마다 동기화 비용 발생

### Double-Checked Locking

```java
private static volatile Elvis instance;

public static Elvis getInstance() {
    if (instance == null) {
        synchronized (Elvis.class) {
            if (instance == null) {
                instance = new Elvis();
            }
        }
    }
    return instance;
}
```

인스턴스가 없을 때만 동기화. 객체 생성 과정의 명령 재배치 문제를 막기 위해 `volatile` 필수

### Bill Pugh Solution

```java
public class Elvis {

    private Elvis() {
    }

    private static class Holder {
        private static final Elvis INSTANCE = new Elvis();
    }

    public static Elvis getInstance() {
        return Holder.INSTANCE;
    }
}
```

`getInstance()`가 처음 호출되어 `Holder`가 초기화될 때 인스턴스 생성

- 지연 초기화 가능
- JVM의 클래스 초기화 보장으로 스레드 안전
- `synchronized`, `volatile` 불필요
- Double-Checked Locking보다 구현 단순

외부 공개 방식은 정적 팩터리, 내부 초기화 전략은 Bill Pugh 방식

---

## 왜 책에서는 세 가지 방식만 소개하는가

이 아이템의 목적은 가능한 모든 초기화 알고리즘을 나열하는 것이 아님

인스턴스를 외부에 제공하는 대표적인 API 형태와 각각의 장단점을 설명하는 것이 목적

Lazy Initialization, Double-Checked Locking, Bill Pugh Solution 등은 대부분 정적 팩터리 메서드 내부의 생성 방법만 다름. 새로운 공개 방식이 아니라 **정적 팩터리 방식의 초기화 전략**임

특별한 이유가 없다면 복잡한 지연 초기화보다 JVM의 클래스 초기화 보장을 이용하는 단순한 즉시 초기화가 나음. 지연 초기화가 꼭 필요하다면 Bill Pugh 방식 고려

---

## 실무에서의 선택

- 가장 단순하고 리플렉션·직렬화에도 안전해야 함 → 열거 타입
- 싱글턴이라는 사실을 API에 명확하게 드러내야 함 → `public static final` 필드
- 구현 변경 가능성이나 메서드 참조가 필요함 → 정적 팩터리
- 지연 초기화가 반드시 필요함 → Bill Pugh 방식 고려
- Spring 사용 → 직접 구현보다 컨테이너에 객체 생명주기 관리 위임

Spring의 기본 singleton 스코프는 JVM 전체에 하나라는 뜻이 아님. 정확히는 **Spring 컨테이너당, 빈 정의(빈 이름)당 하나**

일반적인 싱글턴은 **클래스 로더당 하나** 존재. 하나의 JVM에서도 같은 클래스를 여러 클래스 로더가 각각 로딩하면 인스턴스가 여러 개 생길 수 있음

서버가 여러 대라면 서버마다 인스턴스가 하나씩 생김. 여러 서버가 하나의 상태를 공유해야 한다면 데이터베이스, Redis, 분산 락 같은 외부 저장소와 동기화 수단 필요

## 핵심 정리

- 싱글턴은 외부 객체 생성을 막고 하나의 인스턴스만 제공
- `public static final`, 정적 팩터리, 열거 타입은 인스턴스의 **공개 방식**
- Eager, Lazy, Double-Checked Locking, Bill Pugh 등은 인스턴스의 **초기화 전략**
- 첫 번째와 두 번째 방식은 리플렉션 대응 필요. `Serializable` 구현 시 직렬화도 별도 대응 필요
- 대부분의 일반적인 싱글턴에는 원소가 하나인 열거 타입이 가장 안전하고 간단
