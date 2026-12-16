# Class 23：内部类与 Java 异常处理

> 前几课学了接口、匿名内部类和 Lambda 表达式。本课先把**内部类**四种形式彻底梳理清楚，讲透匿名内部类与 Lambda 的关系；随后进入 **Java 异常处理**，按“导入 → 概念 → 分类 → 常见异常 → 机制 → `try-catch-finally` → `throw`/`throws` → 断言”的完整脉络，学会让程序在出错时优雅兜底而不是直接崩溃（课堂日期：2026-12-11 Asia/Shanghai）。

## 本课目标

- 理解内部类的概念与封装价值，分清成员、静态、局部、匿名四种内部类的写法与适用场景。
- 能从适用对象、方法数量、编译产物与局部变量限制四个维度，说清匿名内部类与 Lambda 的区别。
- 理解 Java 异常体系（`Throwable` → `Error` vs `Exception`），分清受检异常与运行时异常。
- 熟练使用 `try-catch-finally` 捕获异常、用 `throw`/`throws` 抛出与声明异常，了解 `assert` 断言。

---

## 一、内部类（Inner Class）

### 1. 什么是内部类？

**在一个类的内部再定义的类，称为内部类**；包在它外面的类称为**外部类**。

就像“汽车”和“发动机”：发动机只服务于汽车，而且需要直接读取汽车的油路、电路。把它直接放进汽车类内部，有三个好处：

1. **封装更紧密**：把只服务于外部类的辅助类收拢进来，不暴露到外面包结构里。
2. **直接访问外部类成员**：内部类可以直接访问外部类的字段和方法（包括 `private` 成员）。
3. **逻辑内聚**：相关结构写在一起，代码归属一目了然。

### 2. 内部类的四种常见形式

| 形式 | 定义位置与标志 | 能否直接访问外部非静态成员 | 创建对象 / 使用方式 |
| --- | --- | --- | --- |
| **成员内部类** | 写在类内部、与成员变量同级 | **可以** | `new 外部类().new 内部类()` |
| **静态内部类** | 写在类内部、用 `static` 修饰 | **不可以**（只能访问外部静态成员） | `new 外部类.内部类()` |
| **局部内部类** | 写在方法或代码块内部 | 看所在方法是否静态 | 仅在当前方法/块内 `new`，出了作用域就访问不到 |
| **匿名内部类** | 没有类名，在 `new` 后直接写 `{}` 实现接口或继承类 | 看所在位置 | 定义与实例化合二为一，常用于回调/监听等一次性场景 |

```java
class Outer {
    private String name = "外部类";
    private static String tag = "StaticTag";

    // 1. 成员内部类
    class MemberInner {
        void show() { System.out.println("成员内部类访问：" + name); }
    }

    // 2. 静态内部类（不依赖外部类对象）
    static class StaticInner {
        void show() { System.out.println("静态内部类访问：" + tag); }
    }

    // 3. 局部内部类（写在方法内）
    void testLocal() {
        int localVal = 10; // 被局部内部类访问时，必须是 effectively final
        class LocalInner {
            void print() { System.out.println("局部内部类：" + localVal); }
        }
        new LocalInner().print();
    }
}
```

创建成员内部类与静态内部类对象的写法区分：

```java
Outer.MemberInner m = new Outer().new MemberInner(); // 先有外部对象，再造内部对象
Outer.StaticInner s = new Outer.StaticInner();       // 静态内部类直接通过外部类名创建
```

### 3. 匿名内部类与 Lambda 表达式的关系

在实际开发中，很多接口或抽象类只需要**临时用一次**（例如线程任务、按钮点击监听）。如果每次都专门写一个具名类太麻烦，就可以用**匿名内部类**——在 `new` 后面直接跟 `{ }` 重写方法，编译后会生成 `外部类$1.class` 这样的匿名类文件。

以 `Runnable` 接口为例，对比两种写法：

```java
// 写法一：匿名内部类
Runnable r1 = new Runnable() {
    @Override
    public void run() {
        System.out.println("子线程任务");
    }
};

// 写法二：Lambda 表达式（当接口只有一个抽象方法时可大幅简化）
Runnable r2 = () -> System.out.println("子线程任务");
```

| 对比维度 | 匿名内部类 | Lambda 表达式 |
| --- | --- | --- |
| **适用对象** | 可实现接口（任意个方法），也可**继承一个类** | **只能**用于函数式接口（有且仅有一个抽象方法） |
| **方法数量** | 类内可以编写多个方法 | 只能对应唯一的抽象方法 |
| **编译产物** | 生成独立的匿名 `.class` 文件（如 `Demo$1.class`） | 不生成单独类文件，底层由 `invokedynamic` 支持 |
| **局部变量限制** | 访问的局部变量需为 `effectively final`（事实不可变） | 规则相同，同样要求 `effectively final` |

> **核心关系**：Lambda 是函数式接口匿名内部类的语法糖；一旦需要**继承抽象类/普通类**，或者接口里**有多个抽象方法**，就仍然必须使用匿名内部类。

---

## 二、Java 异常处理

### 1. 导入与概念

平时写程序，遇到 `10 / 0`、访问空引用 `s.length()`、数组下标越界 `arr[99]` 时，JVM 会立刻中断当前流程并打印一串红色报错信息退出——这就是发生了**异常（Exception）**。

- **概念**：异常是指程序在**运行过程中**发生的不正常事件，它会打断正常的指令执行流。Java 把各种出错情况封装成一个个异常对象，交给异常处理机制来捕获和善后，从而避免程序动不动就“一碰即死”。

### 2. 异常的分类体系

Java 中所有错误和异常的共同老祖宗是 **`java.lang.Throwable`**，下面分为两大分支：

```text
Throwable
├── Error（严重错误）：如 OutOfMemoryError（内存溢出），程序自身无力挽回
└── Exception（异常）：程序可以捕获并处理的异常情况
    ├── 受检异常（Checked Exception）：编译期强制要求处理（如 IOException）
    └── 运行时异常（RuntimeException）：编译期不强制，多为逻辑/数据错误
```

| 类别 | 代表例子 | 编译器是否强制要求处理 | 应对思路 |
| --- | --- | --- | --- |
| `Error` | `OutOfMemoryError`、`StackOverflowError` | 否 | 属于 JVM 或系统级严重故障，排查代码死循环/内存泄漏 |
| 受检异常（非 `RuntimeException` 的 `Exception`） | `IOException`、`FileNotFoundException`、`ClassNotFoundException` | **是**（不处理就无法通过编译） | 必须用 `try-catch` 捕获，或在方法上用 `throws` 声明 |
| 运行时异常（`RuntimeException` 及其子类） | 见下表常见异常 | 否 | 靠严谨的逻辑判断预防（如判空、查边界），也可捕获 |

### 3. 开发中最常见的 6 个异常

| 异常类名 | 中文含义 | 常见触发场景 |
| --- | --- | --- |
| `NullPointerException` | 空指针异常 | 对 `null` 引用调用方法或访问属性 |
| `ArrayIndexOutOfBoundsException` | 数组下标越界 | 访问了 `< 0` 或 `>= arr.length` 的下标 |
| `ArithmeticException` | 算术异常 | 整数除以 `0`（如 `10 / 0`） |
| `ClassCastException` | 类型转换异常 | 向下转型失败（如把 `Object` 里的 `"abc"` 强转成 `Integer`） |
| `NumberFormatException` | 数字格式异常 | `Integer.parseInt("abc")` 无法解析成整数 |
| `IOException` | 输入输出异常 | 读写文件不存在、网络连接中断（受检异常） |

### 4. 捕获与处理：`try-catch-finally`

Java 异常处理的核心机制是**“把可能出错的代码放进 `try` 监护，出事了由匹配的 `catch` 接盘，最后无论成败都进 `finally` 收尾”**：

```java
public class TryDemo {
    public static void main(String[] args) {
        try {
            int[] arr = {10, 20};
            System.out.println(arr[5]);          // 触发下标越界，跳过后续 try 语句
            System.out.println("不会执行到这里");
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("捕获到越界：" + e.getMessage());
        } catch (Exception e) {
            System.out.println("兜底捕获其他异常：" + e.getMessage());
        } finally {
            System.out.println("finally 一定会执行（常用于关闭文件/连接）");
        }
        System.out.println("程序继续正常运行");
    }
}
```

- **多 `catch` 顺序铁律**：**子类异常必须写在前面，父类异常（如 `Exception`）写在最后**！如果把 `catch (Exception e)` 放在最前面，后面的子类 `catch` 永远执行不到，会直接编译报错。
- **`finally` 的特性**：无论 `try` 块是正常走完，还是进了 `catch`（甚至里面有 `return`），`finally` 都会执行（除非遇上 `System.exit(0)` 强制退出 JVM）。

### 5. 抛出与声明：`throw` vs `throws`

当方法内部发现不合法情况、不想在当前方法处理时，可以把异常往外抛给调用者处理：

| 关键字 | 写在哪里 | 后面跟什么 | 作用 |
| --- | --- | --- | --- |
| **`throw`** | 写在**方法体内部** | 具体的**异常对象**（`new ...Exception(...)`） | 手动制造并立刻抛出一个异常 |
| **`throws`** | 写在**方法签名小括号后面** | **异常类名**（多个用逗号隔开） | 向调用者声明“本方法可能抛出这些异常，请调用方负责处理” |

```java
static void checkAge(int age) throws IllegalArgumentException {
    if (age < 0 || age > 150) {
        throw new IllegalArgumentException("年龄不合法：" + age); // 手动抛异常
    }
    System.out.println("年龄有效：" + age);
}
```

> 一句话记死：**方法内 `throw` 抛对象，方法头 `throws` 抛类名。**

### 6. 断言（`assert`）

**断言**用于在开发调试阶段验证“程序员认为绝对应该成立的条件”，一旦不成立就抛出 `AssertionError` 立刻暴露问题：

```java
int score = -5;
assert score >= 0 : "分数不能为负数"; // 条件为 false 时抛出 AssertionError 并附带提示
```

- **开关规则**：JVM 运行时默认**关闭**断言检查；调试时需加上 `-ea` 参数（Enable Assertions，如 `java -ea Demo`）才会生效。因此**绝对不要把业务逻辑校验（如用户输入检查）写在 `assert` 里**，正式环境业务校验要用 `if` + `throw`。

---

## 常见错误

1. **多 `catch` 把 `Exception` 写在子类异常前面**：导致后续具体异常分支不可达，编译报错。
2. **混淆 `throw` 和 `throws`**：在方法签名写 `throw IOException`，或在方法体里写 `throws new Exception()`，均语法错误。
3. **误以为匿名内部类也能用 Lambda 替代**：只有函数式接口（1 个抽象方法）才能写成 Lambda；继承类或多方法接口只能用匿名内部类。
4. **局部内部类或 Lambda 修改外部局部变量**：外部局部变量必须保持 `effectively final`（赋值后不再修改），否则编译报错。
5. **用 `assert` 代替正式参数校验**：生产环境通常不加 `-ea`，`assert` 根本不会执行，必须用 `if` 配合异常校验。

## 本课小结

**内部类**（成员、静态、局部、匿名）把辅助类收拢到外部类内部实现更紧密的封装；**Lambda 只是函数式接口匿名内部类的语法糖**。**异常处理**基于 `Throwable` 体系，通过 `try-catch-finally` 就地捕获并释放资源，或通过 `throw` 抛对象、`throws` 在方法头向上声明，配合调试期 `assert` 断言，让程序具备清晰的容错能力。

## 自测题

1. 静态内部类和成员内部类在“访问外部类成员”和“创建对象语法”上有什么区别？
2. 为什么不能把继承抽象类的匿名内部类改写成 Lambda 表达式？
3. 受检异常（Checked Exception）与运行时异常（`RuntimeException`）在编译期有什么区别？各举两个常见例子。
4. 在 `try-catch-finally` 中，如果 `try` 块里没有发生异常，`finally` 还会执行吗？多 `catch` 排列顺序有什么要求？
5. 一句话区分 `throw` 与 `throws` 的位置和用法。
