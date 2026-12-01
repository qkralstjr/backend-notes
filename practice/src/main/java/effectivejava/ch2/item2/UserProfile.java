package effectivejava.ch2.item2;

public class UserProfile {
    private final String name;
    private final int age;
    private final String email;
    private final String city;
    private final boolean receiveEmail;

    private UserProfile(Builder builder) {
        //if(builder.name == null || builder.name.isEmpty()){       imEmpty()는 "   "는 처리하지 못함
        if(builder.name == null || builder.name.isBlank()){
            throw new IllegalArgumentException("name은 필수 값");
        }

        if(builder.age<0){
            throw new IllegalArgumentException("age는 0이상");
        }
        name = builder.name;
        age = builder.age;
        email = builder.email;
        city = builder.city;
        receiveEmail = builder.receiveEmail;
    }

    public String getName() {

        return name;
    }

    public int getAge() {

        return age;
    }

    public String getEmail() {

        return email;
    }

    public String getCity() {

        return city;
    }

    public boolean isReceiveEmail() {

        return receiveEmail;
    }

    @Override
    public String toString() {

        return "UserProfile{" +
                "name='" + name + '\'' +
                ", age=" + age +
                ", email='" + email + '\'' +
                ", city='" + city + '\'' +
                ", receiveEmail=" + receiveEmail +
                '}';
    }

    static class Builder{
        private final String name;
        private int age = 0;
        private String email;
        private String city;
        private boolean receiveEmail = false;

        public Builder(String name){
            this.name = name;
        }

        public Builder age(int age){
            this.age = age;
            return this;
        }
        public Builder email(String email){
            this.email = email;
            return this;
        }
        public Builder city(String city){
            this.city = city;
            return this;
        }
        public Builder receiveEmail(boolean receiveEmail){
            this.receiveEmail = receiveEmail;
            return this;
        }

        public UserProfile build(){
            return new UserProfile(this);
        }


    }


}
