package class27;
import java.util.HashSet;
public class HashSetDemo {
    static void main(String[] args) {
        HashSet<String> set = new HashSet<>();
        set.add("张三");
        set.add("李四");
        set.add("张三");
        set.add("王五");
        System.out.println("元素个数:"+ set.size());
        System.out.println("包含张三吗?"+ set.contains("张三"));
        System.out.println("全部元素:"+ set);
    }
}
