package class26;
public class IntegerTest {
    static void main(String[] args) {
        int i = 10;
        //装箱

        //Integer obj = Integer.valueOf(i);
        Integer obj = i;

        //拆箱
        //int n = obj.intValue();
        //double d = obj.doubleValue();
        int n = obj;



        Integer a = 127;
        Integer b = 127;
        System.out.println(a == b);

        Integer c = 128;
        Integer d = 128;
        System.out.println(c == d);

        //getClass

        Object obj1 = new Student();
        Object obj2 = new Teacher();

        System.out.println(obj1.getClass());

        //常用判断
        if (obj1.getClass() == Student.class) {
            System.out.println("这是一个学生对象");
        }

        try {
            int result = 10 / 0;
        } catch (ArithmeticException e) {
            System.err.println("发生数学运算异常：");
            e.printStackTrace();
            System.out.println("程序尝试恢复执行...");
        }

    }
}
class Student{}
class Teacher{}
