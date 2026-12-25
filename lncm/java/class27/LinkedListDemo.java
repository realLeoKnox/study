package class27;

import java.util.LinkedList;

public class LinkedListDemo {
    static void main(String[] args) {
        LinkedList<String> link = new LinkedList<>();
        link.add("D");
        link.addFirst("A");
        link.addFirst("C");
        System.out.println(link);
        link.removeFirst();
        System.out.println("删除队首后:"+link);

    }
}
