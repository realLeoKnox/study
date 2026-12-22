# Class 26：包装类、Object 核心方法与 System 类

> 本课上半段先收尾了数学与日期时间类，随后正式进入 Java 核心基础类库：**包装类**（把 8 种基本类型穿上一件“对象新衣”，讲透自动装箱/拆箱与 `IntegerCache` 常量池）、所有类的总始祖 **`Object` 类**（重点吃透 `getClass`、`hashCode`、`equals`、`clone` 四个方法），以及系统级工具箱 **`System` 类**（课堂日期：2026-12-22 Asia/Shanghai）。

## 本课目标

- 记住 8 种基本类型对应的包装类，理解“一切皆对象”的设计初衷。
- 熟练使用 `Integer` 核心属性与转换方法（`parseInt`、`valueOf`、`toString`、`toHexString`）。
- 理解手动与自动装箱/拆箱机制，掌握 `Integer` `-128 ~ 127` 常量池原理与 `null` 拆箱坑。
- 掌握 `Object` 四个核心方法（`getClass`、`hashCode`、`equals`、`clone`）的原理与区别。
- 掌握 `System` 类的定位、`in`/`out`/`err` 三大流及常用工具方法（计时、数组拷贝）。

---

## 一、包装类：8 种基本类型的“新衣”

### 1. 前置检测：基本类型不能直接调方法

> **随堂测试**：关于基本类型与引用类型，错误的是（ ）
> A. 基本数据类型直接存储值，引用类型存储地址　　B. `int a = 10;` 中 `a` 是基本数据类型
> C. `String s = "Hello";` 中 `s` 是引用类型　　D. 基本数据类型可以直接调用方法（如 `a.toString()`）

**答案：D**。`int a = 10;` 只是栈里的一个纯数值，它没有类、没有方法，不能写 `a.toString()`。但集合（如 `List<Integer>`）和泛型（如 `Box<Integer>`）只接收对象——于是 Java 给 8 种基本类型各穿了一件“对象外衣”，这就是位于 `java.lang` 包的**包装类**：

| 基本类型 | 对应包装类 | 记忆规律 |
| --- | --- | --- |
| `byte` / `short` / `long` | `Byte` / `Short` / `Long` | 首字母大写 |
| `int` | **`Integer`** | **全称，不同于 int** |
| `char` | **`Character`** | **全称，不同于 char** |
| `float` / `double` / `boolean` | `Float` / `Double` / `Boolean` | 首字母大写 |

### 2. `Integer` 类的核心属性与常用方法

- **核心属性**：
  - `Integer.MAX_VALUE`：`int` 最大值（`2^31 - 1`，即 `2147483647`）
  - `Integer.MIN_VALUE`：`int` 最小值（`-2^31`，即 `-2147483648`）
  - `Integer.SIZE`：占多少二进制位（返回 `32`）；`Integer.TYPE`：基本类型 `int` 的 `Class` 实例。
- **常用方法**：
  - `Integer.parseInt("123")`：把字符串解析成基本类型 `int`（最常用）
  - `Integer.toString(123)`：把 `int` 转成字符串 `"123"`
  - `Integer.toHexString(255)`：转为十六进制字符串 `"ff"`
  - `Integer.compare(x, y)`：比较两个 `int` 的大小

### 3. 手动装箱/拆箱 vs 自动装箱/拆箱

- **装箱**：基本类型 → 包装类对象（`int` 装进 `Integer` 盒子里）。
- **拆箱**：包装类对象 → 基本类型（从 `Integer` 盒子里取出 `int`）。

```java
int i = 10;

// 1. 手动装箱（JDK 1.5 以前）：new Integer(i) 已过时，推荐用 Integer.valueOf(i)
Integer objManual = Integer.valueOf(i);
// 自动装箱（JDK 1.5+）：编译器自动帮你调用 Integer.valueOf(i)
Integer objAuto = i;

// 2. 手动拆箱：调用 xxxValue() 方法
int nManual = objManual.intValue();
double dManual = objManual.doubleValue();
// 自动拆箱：编译器自动帮你调用 objAuto.intValue()
int nAuto = objAuto;
```

### 4. 自动装箱的“小秘密”：`IntegerCache` 常量池

结合课堂 `IntegerTest.java` 实测下面这段经典面试题：

```java
Integer a = 127;
Integer b = 127;
System.out.println(a == b); // 输出：true

Integer c = 128;
Integer d = 128;
System.out.println(c == d); // 输出：false
```

- **原因**：Java 为了提高性能，对 **`-128 ~ 127`** 之间的整数提前做了缓存（`IntegerCache`）。在此范围内自动装箱时，直接返回缓存里的**同一个对象**，所以 `==` 比较地址为 `true`；超出这个范围（如 `128`），每次都会 `new` 一个新对象，地址不同，所以 `==` 返回 `false`！
- **核心结论**：**包装类对象比较内容是否相等，务必使用 `equals()`，永远不要用 `==`！**

#### 课堂 3 道易错点辨析

1. `Integer i = null; int n = i;` —— **编译通过，运行时报错！** 因为自动拆箱等价于 `i.intValue()`，对 `null` 调方法必抛 `NullPointerException`。
2. **包装类的主要作用**之一，就是让基本类型也能像对象一样放进集合（如 `ArrayList<Integer>`）或泛型中。
3. `Double d1 = 1.0; Double d2 = 1.0; d1 == d2` 结果是 **`false`**！浮点数有无穷多个，Java 没有为 `Double` / `Float` 做常量池缓存，两次装箱都会 `new` 新对象。

---

## 二、`Object` 类：Java 的万类之祖

`java.lang.Object` 是 Java 中**所有类的根父类**。如果一个类定义时没有写 `extends`，编译器会自动让它默认继承 `Object`；因此 **`Object` 类型的变量可以指向任何对象**。

`Object` 类共有 11 个方法，本课重点掌握最核心的 **4 个**：

### 1. `getClass()`：查看“出生证明”

就像去办事处出示证件，`getClass()` 会如实返回对象在**运行时**真正的类信息（`Class` 对象）：

```java
Object obj1 = new Student();
Object obj2 = new Teacher();
System.out.println(obj1.getClass()); // 输出：class Student

if (obj1.getClass() == Student.class) {
    System.out.println("这是一个学生对象");
}
```

### 2. `hashCode()`：查找“储物柜编号”

去超市存包时机器吐出一张写着“056 号柜”的小票，`hashCode()` 就是对象的整数“指纹 / 储物柜编号”。在 `HashSet`、`HashMap` 等集合中，Java 先算 `hashCode()` 快速定位到大致区域，再精准查找。内容相同的字符串算出的 `hashCode()` 相同（如 `"A".hashCode()` 为 `65`，`"Hello".hashCode()` 为 `69609650`）。

### 3. `equals()`：核对“双胞胎身份”（比灵魂，不比位置）

两台一模一样的手机放在两张不同的桌子上：`==` 比的是“是不是同一张桌子（内存地址）”，而 `equals()` 比的是“灵魂/内容是否一致”。

```java
String s1 = new String("Java");
String s2 = new String("Java");
System.out.println(s1 == s2);      // false（堆中两个不同地址）
System.out.println(s1.equals(s2)); // true（字符串内容相同）
```

> **注**：`Object` 默认的 `equals()` 内部其实也是用 `==` 比地址；`String`、`Integer` 等类是因为重写了 `equals()`，才变成了按内容比较。自定义类如果要按属性值判等，也需要自己重写 `equals()`（通常连同 `hashCode()` 一起重写）。

### 4. `clone()`：“影分身术”（浅拷贝）

鸣人使出影分身术，变出一个和自己一模一样的分身。Java 对象想要“克隆”自己，必须满足两步：**① 类实现 `Cloneable` 标记接口；② 重写 `clone()` 方法**。

```java
class User implements Cloneable {
    String name;
    User(String name) { this.name = name; }

    @Override
    protected Object clone() throws CloneNotSupportedException {
        return super.clone(); // 调用 Object.clone() 完成字段复制
    }
}
// User u2 = (User) u1.clone();
```

> **浅拷贝提醒**：如果本体手里拿着“唯一一张存折”（引用类型字段），默认 `super.clone()` 只会复制存折的地址给分身（**浅拷贝**）——分身把存折里的钱花了，本体的钱也就没了。

---

## 三、`System` 类：系统级“工具箱”（9.7）

`public final class System` 是 `java.lang` 包下的终极类：**不能被继承，也不能被 `new System()` 实例化**，所有成员和方法全是 **`static`**。

### 1. 三大静态流成员变量

| 成员声明 | 名称与默认目标 | 特点 |
| --- | --- | --- |
| `public final static InputStream in` | 标准输入流（键盘） | 常交给 `new Scanner(System.in)` 读取输入 |
| `public final static PrintStream out` | 标准输出流（显示器） | 日常普通打印，带输出缓冲 |
| `public final static PrintStream err` | 标准错误输出流（显示器） | **无缓冲、优先显示**，IDE 中通常显示为红色 |

结合课堂 `IntegerTest.java` 与 `SystemErrDemo` 的异常处理演示：

```java
try {
    int result = 10 / 0;                      // 故意制造除零异常
} catch (ArithmeticException e) {
    System.err.println("发生数学运算异常：");  // 错误信息用 err 输出
    e.printStackTrace();                      // 异常栈默认也是输出到 System.err
    System.out.println("程序尝试恢复执行...");
}
```

> 课堂 `IntegerTest.java` 注记：文件中写的是 `static void main(String[] args)`（JDK 21+ 实例/简写 main 特性允许省略 `public`），但传统考试或 JDK 8/17 环境下，主方法规范仍应写全 `public static void main(String[] args)`。

### 2. 常用系统工具方法

| 方法 | 作用与说明 |
| --- | --- |
| `System.currentTimeMillis()` | 返回当前毫秒时间戳，常用于 `end - start` 计算代码运行耗时 |
| `System.arraycopy(src, srcPos, dest, destPos, len)` | 底层原生高速数组拷贝 |
| `System.getProperty("java.version")` / `System.getenv("PATH")` | 获取 JVM 系统属性 / 操作系统环境变量 |
| `System.exit(0)` | 强制终止当前正在运行的 JVM（`0` 表示正常退出） |

---

## 常见错误

1. **用 `==` 比较两个 `Integer` 或 `Double`**：`127 == 127` 碰巧命中缓存为 `true`，换成 `128` 或 `Double` 就变 `false`；包装类判等一律用 `equals()`。
2. **对 `null` 包装类变量做自动拆箱**：`Integer i = null; int n = i;` 会在运行时抛出 `NullPointerException`。
3. **写 `new System()` 或试图重写 `clone()` 却不实现 `Cloneable`**：`System` 构造器私有不能实例化；未实现 `Cloneable` 直接调 `clone()` 会抛出 `CloneNotSupportedException`。
4. **把 `System.err` 与 `System.out` 的输出顺序当成绝对固定**：由于 `err` 无缓冲而 `out` 有缓冲，控制台打印时红字和白字位置可能穿插交错。

## 本课小结

**包装类**让 8 种基本类型拥有了对象身份（记住 `Integer`、`Character` 全拼与 `-128~127` 缓存）；**`Object`** 作为万类之祖，用 `getClass` 查真实类型、用 `hashCode`/`equals` 定位和比较内容、用 `clone` 做对象拷贝；**`System`** 则提供标准输入输出（`in`/`out`/`err`）以及时间戳、数组拷贝等系统级静态工具。

## 自测题

1. 8 种基本数据类型中，哪两个的包装类名称不是“单纯首字母大写”？
2. 为什么 `Integer a = 127, b = 127; a == b` 输出 `true`，而 `Integer c = 128, d = 128; c == d` 输出 `false`？`Double` 有这个缓存吗？
3. 执行 `Integer x = null; int y = x + 1;` 在编译期和运行期分别会发生什么？
4. 在 `Object` 类中，`==` 与重写后的 `equals()` 有什么区别？自定义类调用 `super.clone()` 需要实现哪个接口？
5. `System.out` 和 `System.err` 分别代表什么流？为什么不能写出 `System s = new System();`？
