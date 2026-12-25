package class27;
import java.util.ArrayList;

public class ArrayListDemo {
    static void main(String[] args) {
        ArrayList<String> cart = new ArrayList<>();
        cart.add("牛奶");
        cart.add("面包");
        cart.add(1,"苹果");
        System.out.println("数量:"+cart.size());
        System.out.println("第2件:"+cart.get(1));
        cart.remove("面包");
        System.out.println(cart);
    }
}
