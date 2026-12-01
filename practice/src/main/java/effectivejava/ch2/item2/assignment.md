# 빌더 패턴 구현 과제: 회원 프로필 만들기

## 목표

빌더 패턴을 사용하여 `UserProfile` 객체를 구현한다.

## 속성

`UserProfile`은 다음 속성을 가진다.

- `name`: 필수
- `age`: 선택, 기본값 `0`
- `email`: 선택
- `city`: 선택
- `receiveEmail`: 선택, 기본값 `false`

## 기대하는 사용 방법

```java
UserProfile profile = new UserProfile.Builder("홍길동")
        .age(25)
        .email("hong@example.com")
        .city("서울")
        .receiveEmail(true)
        .build();
```

## 필수 요구사항

1. `UserProfile` 내부에 `Builder` 클래스를 만든다.
2. `name`은 `Builder`의 생성자로 전달받는다.
3. 선택 속성은 메서드 체이닝으로 설정한다.
4. 각 빌더 메서드는 `Builder` 자신을 반환한다.
5. `build()`는 설정된 값을 이용해 `UserProfile` 객체를 생성한다.
6. `UserProfile`의 생성자는 외부에서 직접 호출할 수 없게 한다.
7. 생성된 `UserProfile`의 값을 변경할 수 없게 한다.
8. 각 속성을 확인할 수 있는 getter를 만든다.
9. 객체의 내용을 확인할 수 있도록 `toString()`을 구현한다.

## 간단한 유효성 검사

`build()`를 호출할 때 다음 조건을 검사한다.

- `name`이 `null`이거나 공백이면 `IllegalArgumentException`을 발생시킨다.
- `age`가 음수이면 `IllegalArgumentException`을 발생시킨다.
