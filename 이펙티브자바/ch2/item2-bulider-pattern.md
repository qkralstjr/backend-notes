# 아이템 1. 생성자에 매개변수가 많다면 빌더를 고려하라

> **빌더 패턴 고려** : 정적 팩터리와 new 생성자는 선택적 매개변수가 많을 때 대응이 어려움

## 선택적 매개변수가 많을 때 쓸 수 있는 방법

### 1. 점층적 생성자 패턴 (Telescoping Constructor Pattern)

- 필수 매개변수만 받는 생성자, 필수+선택1 생성자, 필수+선택1+선택2 생성자... 이런 식으로 생성자를 계속 늘려가는 방식
  ```java
  public UserProfile(String name) { this(name, 0); }
  public UserProfile(String name, int age) { this(name, age, null); }
  public UserProfile(String name, int age, String email) { this(name, age, email, null); }
  public UserProfile(String name, int age, String email, String city) { ... }

  new UserProfile("홍길동", 25, null, "서울"); // 원하지 않는 매개변수에도 값을 넘겨야 함
  ```
- 단점
    - 매개변수가 많아지면 생성자 코드가 길어지고 읽기 어려움
    - 각 값이 무슨 의미인지, 몇 개인지 일일이 세어 봐야 함
    - 타입이 같은 매개변수의 순서를 바꿔 넣어도 컴파일 에러가 안 남 → 런타임에 엉뚱하게 동작

### 2. 자바빈즈 패턴 (JavaBeans Pattern)

- 매개변수 없는 생성자로 객체를 만든 뒤 setter로 값 설정
  ```java
  UserProfile p = new UserProfile();
  p.setName("홍길동");
  p.setAge(25);
  p.setEmail("hong@example.com");
  ```
- 장점 : 생성자가 하나라서 인스턴스 만들기 쉽고 읽기도 쉬움
- 단점
    - 객체 하나 만들려면 메서드를 여러 번 호출해야 함
    - 객체가 완성되기 전까지 **일관성(consistency)이 깨진 상태**가 생김 (필수값 없는 객체가 존재할 수 있음)
    - setter가 있으니 **불변 객체로 만들 수 없음** → 스레드 안전성을 따로 챙겨야 함

### 3. 빌더 패턴 (Builder Pattern)

- 점층적 생성자 패턴의 **안전성**과 자바빈즈 패턴의 **가독성**을 합친 방식
- 순서
    1. 필수 매개변수만으로 생성자(또는 정적 팩터리)를 호출해 빌더 객체를 얻음
    2. 빌더의 setter 같은 메서드로 선택 매개변수 설정 (메서드 체이닝)
    3. `build()`를 호출해 불변 객체를 얻음

---

## 실습

- 요구사항 : [assignment.md](../../practice/src/main/java/effectivejava/ch2/item2/assignment.md)
- 구현 코드 : [UserProfile.java](../../practice/src/main/java/effectivejava/ch2/item2/UserProfile.java)
- 테스트 코드 : [UserProfileTest.java](../../practice/src/test/java/effectivejava/ch2/item2/UserProfileTest.java)

  ### 구현 포인트
    - 빌더는 생성할 클래스 안에 **정적 멤버 클래스**로 만드는 게 보통
    - 대상 클래스의 필드는 모두 `final`이고 setter가 없음 → **불변 객체**
    - 대상 클래스의 생성자는 `private` → 빌더를 통해서만 생성 가능
    - 빌더의 setter 메서드는 빌더 자신(`this`)을 반환 → **플루언트 API(메서드 연쇄)**
    - 기본값은 빌더 필드 초기값으로 지정

## 정리

- 생성자나 정적 팩터리가 처리할 매개변수가 많다면 빌더 패턴을 선택하는 게 낫다
- 점층적 생성자보다 읽고 쓰기 쉽고, 자바빈즈보다 안전하다 (불변성 보장)
- new 생성자나 정적 팩터리 방식에서 빌더 패턴으로 전환할 수 있지만 API 설계 시점에서 매개변수가 많아질 여지가 있으면 처음부터 빌더 패턴쓰는게 나을수도.