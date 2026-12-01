package effectivejava.ch2.item2;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserProfileTest {

    @Test
    @DisplayName("모든 값을 설정하여 UserProfile을 생성한다")
    void buildWithAllValues() {
        UserProfile profile = new UserProfile.Builder("홍길동")
                .age(25)
                .email("hong@example.com")
                .city("서울")
                .receiveEmail(true)
                .build();

        assertThat(profile.getName()).isEqualTo("홍길동");
        assertThat(profile.getAge()).isEqualTo(25);
        assertThat(profile.getEmail()).isEqualTo("hong@example.com");
        assertThat(profile.getCity()).isEqualTo("서울");
        assertThat(profile.isReceiveEmail()).isTrue();
    }

    @Test
    @DisplayName("선택값을 설정하지 않으면 기본값을 사용한다")
    void buildWithDefaultValues() {
        UserProfile profile = new UserProfile.Builder("홍길동").build();

        assertThat(profile.getName()).isEqualTo("홍길동");
        assertThat(profile.getAge()).isZero();
        assertThat(profile.getEmail()).isNull();
        assertThat(profile.getCity()).isNull();
        assertThat(profile.isReceiveEmail()).isFalse();
    }

    @Test
    @DisplayName("빌더 설정 메서드는 같은 Builder 객체를 반환한다")
    void builderMethodsReturnSameBuilder() {
        UserProfile.Builder builder = new UserProfile.Builder("홍길동");

        assertThat(builder.age(25)).isSameAs(builder);
        assertThat(builder.email("hong@example.com")).isSameAs(builder);
        assertThat(builder.city("서울")).isSameAs(builder);
        assertThat(builder.receiveEmail(true)).isSameAs(builder);
    }

    @Test
    @DisplayName("이름이 null이면 예외가 발생한다")
    void rejectNullName() {
        assertThatThrownBy(() -> new UserProfile.Builder(null).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("name은 필수 값");
    }

    @Test
    @DisplayName("이름이 빈 문자열이면 예외가 발생한다")
    void rejectEmptyName() {
        assertThatThrownBy(() -> new UserProfile.Builder("").build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("name은 필수 값");
    }

    @Test
    @DisplayName("이름이 공백으로만 구성되면 예외가 발생한다")
    void rejectBlankName() {
        assertThatThrownBy(() -> new UserProfile.Builder("   ").build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("name은 필수 값");
    }

    @Test
    @DisplayName("나이가 음수이면 예외가 발생한다")
    void rejectNegativeAge() {
        assertThatThrownBy(() -> new UserProfile.Builder("홍길동")
                .age(-1)
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("age는 0이상");
    }
}
