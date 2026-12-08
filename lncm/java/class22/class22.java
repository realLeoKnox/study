package class22;

// 1. 函数式接口（去掉 public，放在同级）
@FunctionalInterface
interface MakeMilkTea {
    void make(String cupSize);
}

// 2. 奶茶店类（去掉 public，放在同级）
class MilkTeaShop {
    public static void order(String name, String cupSize, MakeMilkTea action) {
        System.out.println("=== 开始制作：" + name + " ===");
        System.out.println("1. 拿取 " + cupSize + " 专用杯");

        // 执行传进来的具体制作逻辑（Lambda 表达式）
        action.make(cupSize);

        System.out.println("3. 封口、贴标签，制作完成！\n");
    }
}

// 3. 主类（与文件名 class22.java 保持一致，保留 public）
public class class22 {
    public static void main(String[] args) {
        // 写法 1：传统匿名内部类（代码臃肿）
        MilkTeaShop.order("原味珍珠奶茶", "大杯", new MakeMilkTea() {
            @Override
            public void make(String cupSize) {
                System.out.println("2. 加入红茶底、牛奶和两勺黑糖珍珠（" + cupSize + "份量）");
            }
        });

        // 写法 2：完整 Lambda 表达式
        MilkTeaShop.order("芋泥波波奶茶", "中杯", (String cupSize) -> {
            System.out.println("2. 杯壁抹厚芋泥，倒入绿茶底与脆波波（" + cupSize + "份量）");
        });

        // 写法 3：最简 Lambda 表达式（省参数类型、省小括号、省大括号与分号）
        MilkTeaShop.order("多肉葡萄", "大杯", size ->
                System.out.println("2. 手捣去皮巨峰葡萄，加入乌龙茶冰沙与芝士奶盖（" + size + "份量）")
        );
    }
}
