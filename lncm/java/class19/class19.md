# Class 19：Java 接口与抽象类辨析

> 前几课学过继承（Class 15）、抽象类（Class 17）和泛型（Class 18）。Java 的类只能单继承，但现实里很多能力是“跨物种”的。本课学习**接口（`interface`）**——用一套统一的行为规范弥补单继承局限，厘清接口与抽象类的区别，并掌握类实现接口及 Java 8+ 的 `default`、`static` 方法（对应教材 7.1–7.2 节）。

## 本课目标

- 巩固抽象类的核心规则，理解单继承带来的设计局限。
- 理解接口的概念与“行为契约”思想，会用 `interface` 定义标准接口。
- 能从语法和设计思想两方面辨析**接口**与**抽象类**的区别，会在实际场景中合理选型。
- 熟练使用 `implements` 实现单个或多个接口，掌握接口引用实现多态的写法。
- 掌握 Java 8+ 接口中的 `default` 默认方法与 `static` 静态方法的作用和调用规则。

---

## 课前回顾：抽象类高频考点

开课前通过 5 道随堂题与 3 个前测问题，先把 Class 17 抽象类的关键点彻底踩实（2026-11-27 08:43 Asia/Shanghai）：

| 高频问题 | 正确结论 | 原因（照顾基础） |
| --- | --- | --- |
| 抽象类怎么声明？ | `abstract class 类名 {}` | `abstract` 写在 `class` 之前，顺序不能反 |
| 抽象类能直接 `new` 吗？ | **不可以** | 抽象类可能含没写完的抽象方法，不完整，无法直接实例化 |
| 抽象类里能写哪些成员？ | 成员变量、构造方法、抽象方法、普通方法都能有 | 抽象类可以没有抽象方法；构造方法供子类 `super()` 初始化用 |
| 抽象方法能用 `static` 吗？ | **不可以** | 抽象方法必须等子类重写；`static` 属于类、不能被重写，二者矛盾 |
| 一个类能继承多个抽象类吗？ | **不可以** | Java 类严格实行**单继承**，一个子类只能 `extends` 一个亲爹 |

```java
abstract class AbstractClass {
    abstract void abstractMethod();               // 抽象方法：无方法体
    void nonAbstractMethod() {                    // 普通方法：有完整实现
        System.out.println("Non - abstract method");
    }
}

class ConcreteClass extends AbstractClass {
    @Override
    void abstractMethod() {
        System.out.println("Abstract method implementation");
    }
}
// ConcreteClass obj = new ConcreteClass();
// obj.nonAbstractMethod();  // 输出：Non - abstract method（直接复用父类普通方法）
```

> 关键转折：既然一个类只能继承**一个**抽象类，如果某个事物既是一种门，又需要“报警”功能，该怎么设计？这就引出了今天的**接口**。

---

## 一、为什么需要接口（7.1.1）

### 1. 现实比喻：USB 接口与“岗位规范”

想一个日常问题：**为什么罗技的鼠标、闪迪的 U 盘、华为的手机、桌面小风扇，品牌和内部构造完全不同，却都能插进同一台电脑的 USB 口里正常工作？**

因为电脑主板只制定了一套统一的 **USB 标准规范**（长什么形状、几根针脚、哪根供电、哪根传数据）。主板根本不关心插进来的是鼠标还是风扇——只要你按这套规范做出插头，插上就能互联互通。

Java 里的**接口（Interface）**扮演的就是完全相同的角色：

- **接口的概念**：接口是一种引用类型，本质上是类的**行为契约（能力规范）**。它只规定“**你能做什么**”（对外暴露哪些方法按钮），而不关心你内部“**具体怎么做**”。
- **现实意义（高内聚、低耦合）**：调用方（比如电脑主板）只依赖接口标准，不依赖具体品牌（比如某款鼠标）。以后换新设备、加新实现类时，主程序代码不用大改，模块之间的依赖降到最低，这就是软件设计追求的**高内聚、低耦合**。

### 2. 接口的定义语法

使用 **`interface`** 关键字定义接口（写法和 `class` 很像，只是把 `class` 换成 `interface`）：

```java
public interface USB {
    // 1. 接口中的变量：默认都是 public static final（全局静态常量）
    int MAX_SPEED = 480;

    // 2. 接口中的抽象方法：默认都是 public abstract
    void connect();
    void disconnect();
    void transferData(String data);
}
```

初学者最容易忽略接口里的**三条核心规则**（前两条由编译器自动补全，称为“隐身修饰符”）：

1. **成员变量自动补全 `public static final`**：也就是说，接口里**不能**存普通的可变属性（比如每台手机各自不同的品牌名），只能存公开的全局常量，所以声明时**必须立刻赋值**，命名习惯用全大写加下划线（如 `MAX_SPEED`），外部可直接通过 `USB.MAX_SPEED` 读取。
2. **抽象方法自动补全 `public abstract`**：写成 `void connect();` 等价于 `public abstract void connect();`，没有方法体，以分号 `;` 结尾。
3. **接口没有构造方法，不能直接 `new`**：就像“USB 规范文档”本身不是实体设备一样，写 `new USB()` 会直接编译报错，必须由实现类来创建对象。

---

## 二、接口与抽象类的区别（7.1.2）

很多同学刚学完抽象类和接口会犯迷糊：两个都不能直接 `new`，两个里面都能写抽象方法，到底啥时候用哪个？记住**语法看五点，思想看一句话**。

### 1. 语法上的五个不同

| 对比维度 | 接口（Interface） | 抽象类（Abstract Class） |
| --- | --- | --- |
| 继承 / 实现数量 | 一个类可同时 `implements` **多个**接口 | 一个类只能 `extends` **一个**抽象类 |
| 成员变量 | 只能是 `public static final` 常量 | 可以是任意权限的普通成员变量或常量 |
| 构造方法 | **不能有**构造方法 | **可以有**构造方法（供子类初始化父类状态） |
| 方法实现 | 默认全是抽象方法（Java 8+ 可有 `default`、`static`） | 可以同时包含抽象方法和普通具体方法 |
| 访问修饰符 | 抽象方法默认且只能是 `public` | 方法可用 `public`、`protected` 或默认权限 |

> 考题版本提示：部分老题库会按 **JDK 5/7 口径**说“接口中所有方法必须是抽象方法”；而在 **Java 8+** 中接口已支持 `default` 和 `static` 方法（Java 9+ 还支持 `private` 方法）。做题时注意看题干是否标明 JDK 版本，按老师讲授口径判断。

### 2. 设计思想上的本质不同

用一句话秒懂两者的分工：

- **抽象类体现 `Is-a` 关系（“是一个……”）**：强调**血缘与模板继承**——狗是一种动物、防盗门是一种门。子类天然共享父类的共同属性和基础行为。
- **接口体现 `Like-a` / `Can-do` 关系（“像一个…… / 具有某种能力”）**：强调**附加能力与行为契约**——防盗门会报警、烟雾传感器也会报警、汽车也会报警，它们毫无血缘关系，但都具备 `Alarm`（报警）这项能力。

```text
抽象类 Door（血缘：是什么）  ──▶  含字段 material 与 open() / close()
接口   Alarm（能力：会什么） ──▶  只规定行为规范 alarm()
        │
        ▼  class SecurityDoor extends Door implements Alarm
SecurityDoor（防盗门）       ──▶  既是 Door（继承血缘），又会 Alarm（具备能力）
```

### 3. 经典案例：门与报警

防盗门既要像普通门一样能打开、关闭（继承抽象类 `Door`），又要具备报警功能（实现接口 `Alarm`）：

```java
// 1. 门是抽象类（Is-a：防盗门本质上是一扇门，有材质属性和开关行为）
abstract class Door {
    protected String material;
    public Door(String material) { this.material = material; }
    public abstract void open();
    public abstract void close();
}

// 2. 报警是接口（Like-a / Can-do：附加能力，汽车、烟感也能实现）
interface Alarm {
    void alarm();
}

// 3. 防盗门：先 extends 继承一个类，再 implements 实现接口
class SecurityDoor extends Door implements Alarm {
    public SecurityDoor(String material) { super(material); }
    @Override public void open()  { System.out.println(material + "防盗门打开"); }
    @Override public void close() { System.out.println(material + "防盗门关闭"); }
    @Override public void alarm() { System.out.println("防盗门报警！"); }
}
```

#### 三条选型设计原则（课件重点）

1. 当多个类属于同一类事物、有**共同的属性和基础行为**时，使用**抽象类**（还能复用普通方法和字段，减少重复代码）。
2. 当多个**不相关的类**需要具备**相同的某项功能**时，使用**接口**。
3. 接口支持多实现，扩展更灵活；实际项目中经常像上面一样**抽象类打底 + 接口扩展能力**组合使用。

---

## 三、用类实现接口（7.2.1）

### 1. 基本语法与课堂实战（`USB` 与 `Phone`）

类使用 **`implements`** 关键字去实现接口。**具体实现类必须重写接口里的所有抽象方法**（如果漏掉一个没写，这个类就只能声明为 `abstract` 抽象类，交给它的子类继续补全）。

```java
// 1. USB 接口（规范）
public interface USB {
    int MAX_SPEED = 480;             // 常量（默认 public static final）
    void connect();                  // 连接
    void disconnect();               // 断开
    void transferData(String data);  // 传输数据
}

// 2. Phone 类实现 USB 接口
class Phone implements USB {
    private String brand;

    public Phone(String brand) {
        this.brand = brand;
    }

    @Override
    public void connect() {          // 注意：必须显式写 public！
        System.out.println(brand + " 手机已连接");
    }

    @Override
    public void disconnect() {
        System.out.println(brand + " 手机已断开");
    }

    @Override
    public void transferData(String data) {
        System.out.println("传输数据：" + data);
    }
}
```

编写测试代码运行（同时观察接口如何触发多态）：

```java
public class UsbDemo {
    public static void main(String[] args) {
        System.out.println("USB 最高速率：" + USB.MAX_SPEED + " Mbps");
        USB device = new Phone("华为");   // 接口引用指向实现类对象（向上转型）
        device.connect();
        device.transferData("课程笔记.pdf");
        device.disconnect();
    }
}
```

运行结果：

```text
USB 最高速率：480 Mbps
华为 手机已连接
传输数据：课程笔记.pdf
华为 手机已断开
```

### 2. 实现接口时必补的五条基础规则

这些细节课上容易一笔带过，但一写代码就会撞墙，必须串起来记住：

1. **重写接口方法必须显式写 `public`**：接口里虽然可以省略 `public`（写成 `void connect();`），但它默认是 `public`。回想 Class 15 重写规则——子类/实现类重写方法时，**访问权限不能比原来更窄**；如果在 `Phone` 里偷懒漏写 `public`（变成默认包权限），编译器会立刻报错！
2. **重写时不能随便改参数类型或方法签名**：接口是强制契约，方法名和参数列表必须严格一致；改了参数类型就成了重载，编译器会认为你漏实现了原方法。
3. **一个类可以实现多个接口（用逗号隔开）**：例如 `class SmartPhone implements USB, Bluetooth, Camera { ... }`，实现类必须把这几个接口里的所有抽象方法全部重写完。
4. **`extends` 与 `implements` 同写时，必须先继承、后实现**：顺序写死为 `class 子类 extends 父类 implements 接口1, 接口2`，把 `implements` 写到 `extends` 前面会直接语法报错。
5. **接口与接口之间用 `extends`，且支持多继承**：类不能多继承，但接口之间没有状态冲突，所以允许一个子接口同时继承多个父接口，例如 `interface TypeC extends USB, FastCharge { }`。

> 衔接多态（Class 17）：`USB device = new Phone("华为");` 和之前的 `Animal a = new Dog();` 原理完全相同——**编译时看左边**（只能调 `USB` 里规定的方法），**运行时看右边**（实际插的是 `Phone` 就跑手机版，换成 `Mouse` 就跑鼠标版）。以后电脑类里只需写 `void plugin(USB u)`，就能通吃所有 USB 设备！

---

## 四、Java 8+ 接口新特性：`default` 与 `static` 方法（7.2.2）

### 1. 先想痛点：为什么要给接口加 `default` 方法？

设想一个真实工程场景：你写了一个 `Vehicle`（交通工具）接口，规定了 `start()` 方法，全公司已经有 **100 个类**（汽车、卡车、公交车……）实现了它。

一年后老板说：“给所有交通工具加一个 `stop()` 停车方法吧！”

- **Java 7 以前的灾难**：只要你在 `Vehicle` 接口里加一句抽象方法 `void stop();`，那 100 个旧类因为没实现 `stop()`，**一瞬间全部编译报错**！
- **Java 8 的解法（`default` 默认方法）**：在接口里用 `default` 关键字给 `stop()` 写一个**带方法体的默认实现**。这样 100 个旧类一行代码都不用改，直接自动继承这个兜底实现；如果某辆跑车想要自己的刹车逻辑，照样可以用 `@Override` 重写它！

### 2. 课堂案例：`Vehicle` 接口的三种方法

从 Java 8 开始，接口除了抽象方法，还可以写 **`default` 默认方法**和 **`static` 静态方法**：

```java
public interface Vehicle {
    // 1. 抽象方法：强制每个实现类自己写启动方式
    void start();

    // 2. default 默认方法：提供兜底实现，实现类可直接用，也可按需重写
    default void stop() {
        System.out.println("车辆停止");
    }

    // 3. static 静态方法：属于接口本身的工具方法，只能通过接口名调用
    static void checkSpeed(int speed) {
        if (speed > 120) {
            System.out.println("超速警告！");
        }
    }
}

class Car implements Vehicle {
    @Override
    public void start() {
        System.out.println("汽车点火启动");
    }
    // 没有重写 stop()，将直接使用接口提供的默认版本
}
```

测试调用这三种方法（重点盯住 `checkSpeed` 的调用方式）：

```java
public class VehicleDemo {
    public static void main(String[] args) {
        Vehicle v = new Car();
        v.start();                  // 输出：汽车点火启动（实现类重写）
        v.stop();                   // 输出：车辆停止（继承自 default 默认方法）
        Vehicle.checkSpeed(130);    // 输出：超速警告！（用接口名直接调用）
        // v.checkSpeed(130);       // ✗ 编译报错！接口静态方法不能通过对象调用
        // Car.checkSpeed(130);     // ✗ 编译报错！实现类不会继承接口的静态方法
    }
}
```

### 3. 四种接口方法一眼分清

| 方法类型 | 引入版本 | 有没有方法体 | 实现类必须重写吗 | 调用方式 |
| --- | --- | --- | --- | --- |
| 抽象方法 | Java 1.0 | 无 | **必须**（除非是抽象类） | 实现类对象调用 |
| `default` 默认方法 | Java 8 | 有 | 可选（不写就用默认版） | 实现类对象调用 |
| `static` 静态方法 | Java 8 | 有 | **不能**重写 | **只能**用 `接口名.方法名()` |
| `private` 私有方法 | Java 9 | 有 | 不可见，不能重写 | 仅在接口内部被复用 |

> 拓展小坑（了解）：（1）如果一个类同时实现了两个接口 `A` 和 `B`，恰好两个接口里都定义了**同名同参的 `default` 方法**，编译器不知道该听谁的，会强制要求实现类自己重写该方法（方法内可用 `A.super.方法名()` 指明调用哪一方）。（2）Java 9 新增的 `private` 方法用来给接口内部多个 `default` 或 `static` 方法抽取公共辅助逻辑，避免重复代码且不对外暴露。

---

## 常见错误

1. **实现类重写接口方法时漏写 `public`**：接口抽象方法默认是 `public`，实现类不写访问修饰符会变成默认包权限，缩小了可见性，直接编译报错。
2. **以为接口有构造方法，或试图 `new USB()`**：接口没有构造方法，不能直接实例化；必须 `new` 它的具体实现类（如 `USB u = new Phone("华为");`）。
3. **试图修改接口里的变量，或声明时不赋值**：接口变量默认是 `public static final` 常量，必须初始化且不能再修改。
4. **试图用实现类或对象去调用接口的 `static` 方法**：接口的 `static` 方法只属于接口本身，不会被实现类继承，只能写 `Vehicle.checkSpeed(130)`。
5. **把 `extends` 和 `implements` 顺序写反**：必须先写 `extends 父类`，再写 `implements 接口1, 接口2`。
6. **以为接口可以实现类，或实现类能随便改方法参数类型**：接口不能实现类（只能用 `extends` 继承其他接口）；实现类重写方法时必须保持签名一致。

## 本课小结

接口是一套**行为契约**，用 `interface` 定义、由类通过 `implements` 实现，弥补了 Java 单继承的局限，实现高内聚、低耦合。记住：**抽象类管血缘（`Is-a`），接口管能力（`Like-a / Can-do`）**；接口字段默认 `public static final`、抽象方法默认 `public abstract`，实现类重写必须带 `public`；Java 8+ 的 `default` 方法解决接口平滑升级，`static` 方法通过 `接口名.方法名()` 提供工具能力。

## 自测题

1. 抽象类和接口都不能直接 `new`，请从**语法**和**设计思想**两个角度说出它们最核心的区别。
2. 在 `interface USB { void connect(); }` 中，`connect()` 前面没写任何修饰符；为什么实现类 `Phone` 里写成 `void connect() { ... }` 会编译报错？
3. 一个类能否同时继承两个抽象类？能否同时实现两个接口？如果既要继承类又要实现接口，关键字先后顺序怎么写？
4. Java 8 为什么要在接口里新增 `default` 默认方法？接口里的 `static` 方法能否用实现类对象调用？
5. 如果让你设计一套支付系统，有“微信支付”“支付宝支付”“银行卡支付”三种毫无血缘关系的支付方式，但都有 `pay(double amount)` 功能，你会优先用抽象类还是接口？为什么？
