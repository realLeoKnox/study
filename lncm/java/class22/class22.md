# Class 22：Lambda 表达式、方法引用与枚举

> 上节课把接口的设计原则和 `default`、`static`、`private` 扩展方式吃透了。平时用函数式接口时，每次都写一个实现类或匿名内部类未免太啰嗦；本课先学习用 **Lambda 表达式** 和 **方法引用** 把代码写得像说话一样简洁，再学习表示固定常量集合的 **Java 枚举（`enum`）**（课堂时间：2026-12-08 10:30 Asia/Shanghai）。

## 本课目标

- 理解 Lambda 表达式的本质（把方法逻辑作为参数传递），看懂它与传统匿名内部类的简化关系。
- 掌握 Lambda 的标准语法和 4 条简略规则，特别是“加了大括号 `{}` 就必须写 `return`”。
- 理解**函数式接口（7.6.2）**的门槛（有且只有一个抽象方法）及 `@FunctionalInterface` 的作用。
- 会把只调用单个现成方法的 Lambda 改写为**方法引用（`::`）**，分清 4 种方法引用格式。
- 掌握 `enum` 枚举的定义、4 个常用内置方法、带属性与私有构造的写法、配合 `switch` 使用及 4 个常见避坑点。

---

## 课前衔接：接口扩展方式速查

开课前先用一张表把 Class 21 的接口扩展方式再钉牢一次：

| 扩展方式 | 核心作用 | 访问方式 | 能否重写 |
| --- | --- | --- | --- |
| 默认方法（`default`） | 接口平滑升级，提供默认实现 | 实现类实例对象调用 | **可以** |
| 静态方法（`static`） | 封装接口相关的工具/工厂方法 | 仅 `接口名.方法名()` | **不能** |
| 私有方法（`private` / `private static`） | 抽取多个默认/静态方法的公共逻辑 | 仅当前接口内部调用 | **不能**（不可见） |

---

## 一、Lambda 表达式的概念与语法（7.6.1）

### 1. 先看痛点：“雇专人做奶茶” vs “直接说需求”

假设开了一家奶茶店，点单规则接口 `OrderRule` 规定了做奶茶的动作。为了喝一杯“珍珠 5 分糖”，传统方式和 Lambda 方式的差距非常明显：

```java
@FunctionalInterface
interface OrderRule {
    String makeMilkTea(String taste, int sugar);
}

// 传统方式：必须先专门写一个实现类（“雇专职奶茶师”）
class MilkTeaMaker implements OrderRule {
    @Override
    public String makeMilkTea(String taste, int sugar) {
        String sugarDesc = (sugar == 0) ? "无糖" : (sugar + "分糖");
        return "制作了一杯" + taste + "口味、" + sugarDesc + "的奶茶";
    }
}
```

即使改成匿名内部类，也还是得写 `new OrderRule() { @Override public String makeMilkTea(...) { ... } }` 这一大堆样板代码——**我们明明只关心“做什么（逻辑）”，却被迫写了一堆“雇人建类”的套话**。

Lambda 登场后，直接把**方法逻辑本身**传过去：

```java
// Lambda 方式：省掉实现类和类名，直接传“怎么做”
OrderRule maker = (taste, sugar) -> {
    String sugarDesc = (sugar == 0) ? "无糖" : (sugar + "分糖");
    return "制作了一杯" + taste + "口味、" + sugarDesc + "的奶茶";
};
System.out.println(maker.makeMilkTea("珍珠", 5));
```

- **Lambda 的概念**：一种**匿名方法**的简写形式（没有方法名、没有修饰符、不用显式写返回值类型）。
- **Lambda 的本质**：**把方法（行为逻辑）当作参数进行传递**，用来以更简洁的方式实现**函数式接口**。

### 2. 标准语法格式（三部分）

```text
([参数列表]) -> { 语句; }
```

- **`()`**：声明形参列表，多个参数用逗号分隔；没有参数时写空括号 `()`。
- **`->`**：Lambda 箭头操作符（读作“goes to”），把左侧的参数传递给右侧的方法体。
- **`{}`**：实现功能的代码块（方法体）。

### 3. 四种常见形式与四条简略规则

| 场景 | 写法示例 | 适用的简略规则 |
| --- | --- | --- |
| 无参数、单条语句 | `() -> System.out.println("Hello Lambda")` | 只有一条语句，省略 `{}` 和末尾分号 |
| 单个参数、单个表达式 | `x -> x * x` | **单参可省 `()`**；省略参数类型、 `{}` 与 `return` |
| 多个参数、单个表达式 | `(int a, int b) -> a + b` 或 `(a, b) -> a + b` | 多个参数**必须保留 `()`**；参数类型可由编译器推断 |
| 有返回值且多条语句 | `(a, b) -> { System.out.println("Calc"); return a * b; }` | 多条语句**必须保留 `{}`**，且**必须显式写 `return`** |

> **极易出错的一条**：如果方法体加了大括号 `{ }`（哪怕里面只有一条语句），只要接口方法有返回值，就**必须写 `return` 和分号**！写成 `(a, b) -> { a + b; }` 会编译报错。

### 4. 课堂实战：三代写法对比（`MilkTeaShop`）

```java
@FunctionalInterface
interface MakeMilkTea {
    void make(String cupSize);
}

class MilkTeaShop {
    public static void order(String name, String cup, MakeMilkTea act) {
        System.out.println("=== 开始制作：" + name + " ===");
        System.out.println("1. 拿取 " + cup + " 专用杯");
        act.make(cup); // 执行传入的具体制作逻辑
        System.out.println("3. 封口、贴标签，制作完成！\n");
    }
}

public class MilkTeaDemo {
    public static void main(String[] args) {
        // 写法 1：传统匿名内部类
        MilkTeaShop.order("原味珍珠奶茶", "大杯", new MakeMilkTea() {
            @Override
            public void make(String cup) {
                System.out.println("2. 加红茶、牛奶与黑糖珍珠（" + cup + "）");
            }
        });

        // 写法 2：完整 Lambda 表达式
        MilkTeaShop.order("芋泥波波奶茶", "中杯", (String cup) -> {
            System.out.println("2. 抹芋泥，倒绿茶与脆波波（" + cup + "）");
        });

        // 写法 3：最简 Lambda（省类型、省小括号、省大括号与分号）
        MilkTeaShop.order("多肉葡萄", "大杯", s ->
            System.out.println("2. 捣葡萄，加乌龙冰沙与奶盖（" + s + "）")
        );
    }
}
```

---

## 二、Lambda 进阶：方法引用（`::`）

### 1. 什么时候能用方法引用？

如果 Lambda 的方法体**只做了一件事——直接调用一个现成的方法**，没有任何额外加工逻辑，就可以用双冒号 **`::`** 把 Lambda 进一步简写成**方法引用**。

**等价公式**：`(参数) -> 现成方法(参数)` ≡ `现成方法所在类或对象::方法名`

### 2. 三步改写实战

```java
@FunctionalInterface
interface MilkTeaPriceCalculator {
    int calculate(int price1, int price2);
}

// 1. Lambda 版：方法体只是把 p1、p2 原封不动转交给 Integer.sum
MilkTeaPriceCalculator c1 = (p1, p2) -> Integer.sum(p1, p2);

// 2. 方法引用版：直接把 Integer 的 sum 方法“拿过来用”
MilkTeaPriceCalculator c2 = Integer::sum;
System.out.println(c2.calculate(15, 18)); // 输出：33
```

课堂补充 `IntAdder` 对比：直接写成 `((IntAdder) Integer::sum).add(3, 5)` 需要每次强转接口类型；更好的做法是先用接口变量接住 `IntAdder adder = Integer::sum;`（或 `= (a, b) -> a + b;`），后面就能直接反复调用 `adder.add(3, 5)`、`adder.add(10, 25)`。

### 3. 方法引用的 4 种类型

核心区别在于“这个现成方法属于谁”——类、特定对象、任意对象，还是构造器：

| 类型 | 语法格式 | 奶茶场景类比 | 代码示例 |
| --- | --- | --- | --- |
| **静态方法引用** | `类名::静态方法名` | 调用奶茶店“通用计价规则” | `Integer::sum` |
| **实例方法引用（特定对象）** | `对象名::实例方法名` | 调用“张店员”的专属方法 | `System.out::println` |
| **实例方法引用（任意对象）** | `类名::实例方法名` | 调用“任意杯子/字符串”的基础方法 | `String::length` |
| **构造器引用** | `类名::new` | 新建一杯奶茶（调用构造方法） | `ArrayList::new` |

---

## 三、函数式接口（7.6.2）

并不是所有接口都能用 Lambda 和方法引用，必须跨过一道**硬门槛**：

- **函数式接口的定义**：接口内部**有且只有一个抽象方法**（不包括从 `Object` 父类继承来的 `toString()`、`equals()` 等方法）。
- **`@FunctionalInterface` 注解**：加在接口声明上方，作为编译器的语法检查器。若接口里没有抽象方法，或不小心写了 2 个及以上抽象方法，编译器会直接报错提醒。
- **提醒**：接口里可以有多个 `default`、`static` 或 `private` 方法，只要**抽象方法正好是 1 个**，它就依然是合法的函数式接口。

---

## 四、Java 枚举（`enum`）

### 1. 什么是枚举？为什么不用普通数字/字符串？

平时表示“季节”“星期”“订单状态”时，取值范围是**固定且有限**的。如果用 `int status = 1;` 或 `String season = "SPRING";`，别人传一个 `status = 99` 或拼错 `"SPRNG"`，编译器根本拦不住。

**枚举（`enum`）**是一种特殊的类，专门用来表示**固定数量的常量集合**：

- **本质**：用 `enum` 声明后，编译器会自动让它继承 `java.lang.Enum`，大括号里的每一个常量都是该类的一个**静态常量对象**（全局唯一实例）。
- **核心好处**：**取值受限、编译期类型安全**——只能传入预先定义好的几个值，彻底杜绝非法参数。

### 2. 基础定义与 4 个常用内置方法

```java
public enum Season {
    SPRING, SUMMER, AUTUMN, WINTER
}
```

写法要点：用 `enum` 关键字；常量名习惯**全部大写**，彼此用**逗号**分隔；使用时写成 `Season.SPRING`；直接打印枚举变量会输出它的常量名（如 `SPRING`）。

每个枚举都自带 4 个常用内置方法（`name()`、`ordinal()`、`values()`、`valueOf()`）：

| 方法 | 作用 | 说明与示例 |
| --- | --- | --- |
| `name()` | 返回常量名称字符串 | `Season.SPRING.name()` → `"SPRING"` |
| `ordinal()` | 返回定义时的序号 | 从 `0` 开始计数：`SPRING` 为 `0`，`SUMMER` 为 `1` |
| `values()` | 返回所有枚举常量数组 | 静态方法，常配合增强 `for` 遍历所有枚举值 |
| `valueOf(String)` | 按名字字符串取枚举对象 | `Season.valueOf("SPRING")`；名字不存在会抛异常 |

```java
for (Season s : Season.values()) {
    System.out.println(s.name() + " : " + s.ordinal());
}
// 输出：SPRING : 0 / SUMMER : 1 / AUTUMN : 2 / WINTER : 3
```

### 3. 给枚举加上属性和私有构造方法

实际开发中，订单状态通常既要有数字编码（`1`），又要有中文描述（`"待支付"`）。可以给枚举加上 `private final` 字段和**私有构造方法**：

```java
enum OrderStatus {
    WAIT_PAY(1, "待支付"),
    PAID(2, "已支付"),
    FINISH(3, "已完成"),
    CANCEL(4, "已取消");          // 后面还有字段/方法时，常量末尾必须加分号

    private final int code;
    private final String desc;

    // 枚举的构造方法必须是 private（省略时默认也是 private），外部不能 new
    private OrderStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() { return code; }
    public String getDesc() { return desc; }
}
```

### 4. 枚举配合 `switch` 使用

`switch` 语句可以直接传入枚举变量，而且 `case` 后面**直接写常量名（省略枚举类名）**，比判断字符串更安全、更简洁：

```java
OrderStatus status = OrderStatus.WAIT_PAY;
switch (status) {
    case WAIT_PAY:
        System.out.println("等待付款");
        break;
    case PAID:
        System.out.println("准备发货");
        break;
    default:
        System.out.println("其他状态");
}
```

### 5. 枚举常见坑与注意事项（课堂 4 条）

1. **不要把 `ordinal()` 存进数据库**：一旦你在枚举中间新增或删改一个常量，后面的 `ordinal()` 序号全会顺延变化，历史数据就会错乱；业务编码应使用自定义的 `code` 字段（如 `WAIT_PAY(1, "待支付")`）。
2. **`valueOf()` 找不到名称会抛异常**：传入不存在或大小写不匹配的常量名，会直接抛出 `IllegalArgumentException`，使用前应先做校验。
3. **构造方法必须私有，且不要写耗时逻辑**：公开构造方法（`public`）会编译报错；枚举常量在类加载阶段就会全部初始化，耗时操作会拖慢类加载。
4. **已被引用的常量名不要随意改动**：`name()`、序列化与反射都依赖常量名，随意改名会破坏跨模块或持久化数据。

---

## 常见错误

1. **对含 2 个抽象方法的接口用 Lambda**：只有“有且仅有一个抽象方法”的函数式接口才能使用 Lambda，建议加上 `@FunctionalInterface` 让编译器提前检查。
2. **Lambda 加了 `{}` 却漏写 `return`**：`(a, b) -> { a + b; }` 编译报错；有花括号且接口要求返回值时必须写 `return a + b;`。
3. **多个参数省略小括号**：单参可写 `x -> x * x`，但两个参数必须写成 `(a, b) -> a + b`，不能写 `a, b -> a + b`。
4. **带属性的枚举常量末尾漏写分号，或把构造器写成 `public`**：枚举常量列表后如果还有字段或方法，最后一个常量后必须加 `;`；枚举构造器只能是 `private`（或省略）。
5. **在 `switch` 的 `case` 里多写了枚举类名**：应写 `case WAIT_PAY:`，写 `case OrderStatus.WAIT_PAY:` 会编译报错。

## 本课小结

**Lambda 表达式**（`(参数) -> { 方法体 }`）的本质是把方法逻辑作为参数传递，用来简洁地实现**函数式接口**（有且只有一个抽象方法，可用 `@FunctionalInterface` 校验）；当 Lambda 只调用单个现成方法时，可进一步简化为**方法引用（`::`）**。**枚举（`enum`）**则用来类型安全地表示固定常量集合，常用 `values()`、`valueOf()`、`name()`、`ordinal()`，工程中常搭配 `private final` 字段、私有构造器和 `switch` 使用。

## 自测题

1. 使用 Lambda 表达式的前提是什么？`@FunctionalInterface` 注解有什么作用？
2. 下面哪种 Lambda 写法会编译报错？请指出错误原因：A. `() -> System.out.println("hi")`；B. `x -> x + 1`；C. `(a, b) -> { a + b; }`。
3. 已知接口 `Calc { int add(int a, int b); }`，请把 `(a, b) -> Integer.sum(a, b)` 改写成方法引用形式。
4. 为什么工程里不建议把枚举的 `ordinal()` 当作业务状态码存进数据库？应该怎么设计？
5. 在 `enum OrderStatus` 里，如果已经定义了 `WAIT_PAY(1, "待支付")` 并添加了字段与构造方法，外部代码能否执行 `new OrderStatus(5, "退款中")`？为什么？
