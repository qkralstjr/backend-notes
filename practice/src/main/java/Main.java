import effectivejava.ch2.item1.Cube;

public class Main {
    public static void main(String[] args) {
       Cube cube1 = Cube.fromLength(2);
       Cube cube2 = Cube.fromVolume(64);

        System.out.println("cube1 값");
        System.out.println(cube1.getLength());
        System.out.println(cube1.getVolume());
        System.out.println("-------------");
        System.out.println("cube2 값");
        System.out.println(cube2.getLength());
        System.out.println(cube2.getVolume());
        System.out.println("-------------");
    }
}
