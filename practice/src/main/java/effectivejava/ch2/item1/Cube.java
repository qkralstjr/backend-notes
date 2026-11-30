package effectivejava.ch2.item1;

/**
 * item1 정적 팩터리 메서드
 * 일반 회원과 소셜 회원 생성
 */
public class Cube {

    private final double length;

    private Cube(double length){
        this.length = length;
    }

    public static Cube fromVolume(double volume){
        double length = Math.pow(volume, 1.0 / 3);
        return new Cube(length);
    }

    public static Cube fromLength(double length){
        return new Cube(length);
    }

    public double getLength(){
        return length;
    }

    public double getVolume(){
        return Math.pow(length, 3);
    }

}
