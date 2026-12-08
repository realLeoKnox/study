# Class 21：接口设计原则、多实现与功能扩展

> 上两课认识了接口的“行为契约”本质和随堂高频考点。实际写项目时，光会写 `interface` 和 `implements` 还不够，还得知道**接口怎么拆分才合理、老接口怎么升级不翻车、多个默认方法里的重复代码怎么收口**。本课围绕“智能家电”场景，系统学习接口设计四大原则、多接口实现，以及接口的 `default`、`static`、`private` 扩展方式（课堂日期：2026-12-04 Asia/Shanghai）。

## 本课目标

- 能用大白话讲清接口设计的 **四大原则（SRP、ISP、DIP、LSP）** 与常见命名规范，避开“胖接口”等 7 个常见设计坑。
- 熟练编写“多接口实现”代码（如智能电视同时实现遥控与语音控制），体会面向接口编程的解耦优势。
- 掌握接口升级与复用的三种方式：**默认方法（`default`）**、**静态方法（`static`）**、**私有方法（`private` / `private static`）**，分清各自的调用与可见范围。
- 理解**函数式接口**的定义与 `@FunctionalInterface` 注解的作用，为下一课 Lambda 表达式打好基础。

---

## 课前回顾：接口 vs 抽象类（五维度速查）

开课前先快速复盘 Class 19–20 的必考对比，确认五个维度都记牢：

| 对比维度 | 接口（Interface） | 抽象类（Abstract Class） |
| --- | --- | --- |
| 核心语义 | `Like-a` / `Can-do`（具备某种能力） | `Is-a`（是不是某种事物） |
| 继承 / 实现数量 | 一个类可 `implements` **多个**接口 | 一个类只能 `extends` **一个**抽象类 |
| 成员变量 | 只能是 `public static final` 常量 | 可以是任意权限的普通成员变量或常量 |
| 构造方法 | **没有**构造方法，不能 `new` | **有**构造方法（供子类 `super()` 调用） |
| 方法实现与权限 | 抽象方法默认 `public abstract`；Java 8+ 可有 `default`、`static`；Java 9+ 可有 `private` | 抽象方法可为 `public`/`protected`/默认，也可包含普通具体方法 |

---

## 一、在 Java 中如何设计好一个接口

新手刚学接口时，很容易把“所有想得到的方法”全塞进一个大接口里，结果每个实现类都要被迫写一堆空方法。写好接口主要看**四条设计原则**与**两类命名规范**。

### 1. 接口设计的四大原则

| 原则 | 英文简称 | 通俗理解 | 反例与正例 |
| --- | --- | --- | --- |
| **单一职责原则** | **SRP** | 一个接口只管一类相关能力，不搞“大杂烩” | 反例：把“开机、语音、上网、制冷”全塞进 `Appliance`；正例：拆成 `Remoteable`、`VoiceControllable` |
| **接口隔离原则** | **ISP** | 不要强迫实现类去实现它根本不需要的方法 | 台灯只需遥控开关，若实现胖接口就会被迫空写 `voiceCommand()`；拆小接口后台灯只接 `Remoteable` |
| **依赖倒置原则** | **DIP** | 高层业务代码只依赖接口（抽象），不依赖具体的实现类 | 遥控器类持有 `Remoteable` 引用，而不是写死 `SmartTV`；换品牌或换空调时遥控器代码不用改 |
| **里氏替换原则** | **LSP** | 任何用父类型/接口的地方，换成具体实现类都能正常跑，且不能破坏原契约 | `Remoteable d = new SmartTV("小米");` 换成 `new SmartLamp()` 后，`d.turnOn()` 依然按约定正常开机 |

> 记忆串联：**SRP** 保证每个接口职责专一，**ISP** 保证实现类不被多余方法绑架，**DIP** 让调用方面向接口编程，**LSP** 保证多态替换安全可靠。

### 2. 接口命名规范

好的接口名一眼就能看出它是“一种能力”还是“一套业务服务”：

- **能力型接口（常用形容词或 `-able` 后缀）**：表示“能干什么”，例如 `Remoteable`（可遥控的）、`VoiceControllable`（可语音控制的）、`Comparable`（可比较的）、`Serializable`（可序列化的）。
- **业务 / 服务型接口（常用名词或 `Service`、`Repository` 后缀）**：表示“提供什么业务职责”，例如 `UserService`、`OrderService`、`PayMethod`。

### 3. 接口设计常见避坑清单（课堂 7 条）

1. **忌“胖接口 / 上帝接口”**：接口太大，导致实现类被迫写大量空实现（`{ }`）。
2. **忌在接口里放大量业务常量**：接口是行为契约，不应变成“全局常量垃圾桶”（专用常量类或枚举更合适）。
3. **忌把 `default` 方法写满复杂业务逻辑**：把接口当成抽象类用会让设计变重；需要共享状态字段和复杂骨架流程时应选抽象类。
4. **忌指望接口保存对象状态**：接口不能有普通实例字段，所有字段默认 `public static final`。
5. **忌方法名模糊、靠参数分支硬撑**：如一个 `doAction(int type)` 塞进五种毫无关系的逻辑，不如拆成明确的方法。
6. **忌实现类随意抛出接口契约之外的异常**：破坏调用方对接口行为的预期（违反里氏替换原则）。
7. **忌为了图省事直接给老接口加抽象方法**：会瞬间破坏所有历史实现类的编译，应优先考虑 `default` 方法扩展。

---

## 二、多接口实现与面向接口编程（智能家电场景）

把“智能家电”拆成两个小而专的能力接口：`Remoteable`（可遥控）和 `VoiceControllable`（可语音控制）。

- **普通台灯**：只具备遥控开关能力 → 只实现 `Remoteable`。
- **智能电视（`SmartTV`）**：既能遥控，又能语音控制 → 用逗号同时实现两个接口。

```java
// 1. 能力契约一：可遥控
interface Remoteable {
    void turnOn();
    void turnOff();
}

// 2. 能力契约二：可语音控制
interface VoiceControllable {
    void voiceCommand(String command);
}

// 3. 智能电视：同时具备两种能力，通过逗号实现多个接口
class SmartTV implements Remoteable, VoiceControllable {
    private String brand;

    public SmartTV(String brand) {
        this.brand = brand;
    }

    @Override
    public void turnOn() {
        System.out.println(brand + " 电视已通过遥控开机");
    }

    @Override
    public void turnOff() {
        System.out.println(brand + " 电视已通过遥控关机");
    }

    @Override
    public void voiceCommand(String command) {
        System.out.println(brand + " 电视识别到语音指令：" + command);
    }
}
```

在调用端面向接口编程（只关心它贴了什么能力标签，不关心具体品牌）：

```java
public class SmartHomeDemo {
    public static void main(String[] args) {
        Remoteable remoteDevice = new SmartTV("小米");
        remoteDevice.turnOn();

        VoiceControllable voiceDevice = new SmartTV("索尼");
        voiceDevice.voiceCommand("调高音量");
    }
}
```

运行结果：

```text
小米 电视已通过遥控开机
索尼 电视识别到语音指令：调高音量
```

> 关键点：`remoteDevice` 的编译期类型是 `Remoteable`，所以只能调用 `turnOn()` / `turnOff()`，不能直接调 `voiceCommand()`；这正是面向接口编程的“隔离视角”。

---

## 三、接口的功能扩展：`default`、`static` 与 `private`

接口发布之后，需求往往会不断增加。Java 8 和 Java 9 陆续为接口增加了三种带方法体的成员，用于**平滑升级**和**代码复用**。

### 1. 默认方法 `default`（7.5.1）

**痛点**：`Remoteable` 接口已经被电视、空调、风扇等几十个类实现了。现在想新增一个“定时关机”功能，如果直接加抽象方法 `void scheduleOff(int minutes);`，所有旧设备类都会瞬间编译报错！

**解法**：用 **`default`** 在接口里直接写出默认实现。旧实现类一行不改就能直接继承使用；有特殊需求的设备也可以按需 `@Override` 重写。

```java
interface Remoteable2 {
    void remoteOn();
    void remoteOff();

    // 默认方法：接口直接提供通用实现，旧设备不用改代码就拥有该功能
    default void scheduleOff(int minutes) {
        System.out.println("遥控器：已设置 " + minutes + " 分钟后自动关机");
        remoteOff(); // 默认方法里可以直接调用本接口的抽象方法
    }
}

class TV implements Remoteable2 {
    @Override
    public void remoteOn() { System.out.println("遥控器：电视机开机"); }

    @Override
    public void remoteOff() { System.out.println("遥控器：电视机关机"); }
    // 未重写 scheduleOff()，自动继承接口默认实现
}
```

> **多接口默认方法冲突规则（必知）**：如果一个类同时实现了接口 A 和接口 B，且 A、B 里恰好有**同名同参的 `default` 方法**，编译器会报错要求实现类必须亲自 `@Override` 重写该方法；重写体里若想借用某一方的默认逻辑，可写 `接口名.super.方法名();`。

### 2. 静态方法 `static`（7.5.2）

在接口中用 **`static`** 定义与该接口强相关的工具方法（例如参数校验、工厂方法），无需为了几个工具函数专门再建一个 `RemoteUtils` 辅助类。

```java
interface Remoteable3 {
    static boolean isValidMinutes(int minutes) {
        return minutes > 0 && minutes <= 720;
    }
}
// 调用方式：只能通过 接口名.方法名()
// boolean ok = Remoteable3.isValidMinutes(30);
```

- **铁律**：接口的 `static` 方法**只属于接口本身**，实现类既不能继承它，也不能通过实现类对象去调用（`tv.isValidMinutes(30)` 编译报错）。

### 3. 私有方法 `private` / `private static`（7.5.3，Java 9+）

**痛点**：一个接口里如果写了多个 `default` 方法或 `static` 方法，它们之间经常有重复的辅助步骤（例如都要打印操作日志、都要检查参数）。如果抽成新的 `default` 方法，就会暴露给外部和实现类；抽成 **私有方法** 则完美解决内部复用与封装。

接口私有方法分为两种格式：

| 特性 | 普通私有方法 | 静态私有方法 |
| --- | --- | --- |
| 语法格式 | `private 返回值 方法名(参数) { }` | `private static 返回值 方法名(参数) { }` |
| 谁能调用它 | 只能被本接口中的 **`default` 方法**（或其他普通私有方法）调用 | 可被本接口中的 **`static` 方法**和 **`default` 方法**调用 |
| 能否调接口抽象方法 | **可以** | **不可以**（静态上下文无实例） |
| 外部 / 实现类可见性 | 完全不可见，不能被重写 | 完全不可见，不能被重写 |

> 一句话记死调用权限：**`static` 方法里只能调 `private static`；`default` 方法里普通私有和静态私有都能调。**

```java
interface SmartLogger {
    default void logInfo(String msg) {
        writeLog("INFO", msg);      // default 调用普通私有方法
    }

    default void logWarn(String msg) {
        writeLog("WARN", msg);
    }

    static void printSpec() {
        formatHeader();             // static 只能调用静态私有方法
        System.out.println("支持统一日志规范");
    }

    private void writeLog(String level, String msg) {
        formatHeader();             // 普通私有方法也可以调用静态私有方法
        System.out.println("[" + level + "] " + msg);
    }

    private static void formatHeader() {
        System.out.print("[SmartHome] ");
    }
}
```

### 三种扩展方式总对照

| 扩展方式 | 核心作用 | 访问方式 | 能否被重写 |
| --- | --- | --- | --- |
| `default` 默认方法 | 为接口平滑升级提供默认实现 | 实现类对象调用 | **可以** |
| `static` 静态方法 | 封装与接口相关的工具/工厂逻辑 | 仅 `接口名.方法名()` | **不能** |
| `private` / `private static` | 抽取多个默认/静态方法的公共逻辑 | 仅限当前接口内部 | **不能**（对外不可见） |

---

## 四、预告：函数式接口（衔接 Class 22）

在上面写接口时，我们注意到有些接口非常精简，**整个接口里只有唯一一个需要实现的抽象方法**——例如：

```java
@FunctionalInterface
interface VoiceTrigger {
    void onCommand(String cmd);
}
```

- **函数式接口的定义**：有且只有一个抽象方法的接口（可以包含 `default`、`static`、`private` 方法，也不计算从 `Object` 继承来的方法）。
- **`@FunctionalInterface` 注解**：加在接口上方，相当于请编译器当“质检员”——一旦你手误多写了第二个抽象方法，或者少写了抽象方法，编译器会立刻红线报错。
- **为什么单独强调它**：只有满足“函数式接口”门槛的接口，下一课才能用极其简洁的 **Lambda 表达式** 来替代冗长的匿名内部类！

---

## 常见错误

1. **设计“胖接口”**：把毫无关联的方法全塞进同一个接口，导致实现类写满空方法体，违背单一职责（SRP）与接口隔离（ISP）。
2. **用对象或实现类名调用接口 `static` 方法**：接口静态方法不继承给实现类，必须写成 `接口名.方法名()`。
3. **在接口 `static` 方法里调用普通 `private` 方法**：静态上下文没有 `this`，只能调用 `private static` 方法。
4. **多实现遇到同名 `default` 方法不重写**：同时实现两个含相同签名 `default` 方法的接口时，编译报错，必须手动重写消歧。
5. **误以为接口中写了 `default` 就不再是函数式接口**：只要抽象方法**有且只有一个**，哪怕带了多个 `default` / `static` 方法，依然是函数式接口。

## 本课小结

设计接口要遵循 **SRP、ISP、DIP、LSP** 四原则，能力型多用 `-able` 形容词、业务型多用名词，避开胖接口与状态字段坑；多实现突破了单继承限制，配合接口引用实现高内聚、低耦合；面对接口演进与内部复用，分别用 **`default`（平滑升级）**、**`static`（接口工具）** 和 **`private`/`private static`（内部复用）** 处理；只有一个抽象方法的**函数式接口**则是下一课 Lambda 表达式的入口。

## 自测题

1. 为什么说“台灯只需要遥控能力、电视需要遥控+语音能力”能同时体现单一职责原则（SRP）和接口隔离原则（ISP）？
2. 当我们需要给已经投入使用的 `Remoteable` 接口增加一个 `scheduleOff(int minutes)` 功能时，为什么优先用 `default` 方法而不是直接加抽象方法？
3. 在接口内部，普通 `private` 方法和 `private static` 方法分别能被谁调用？`static` 方法能调用普通 `private` 方法吗？
4. 如果一个类同时实现了 `A`、`B` 两个接口，且两个接口都定义了 `default void show()`，会发生什么？如何解决？
5. 请看下面的 `Worker` 接口，它能否加上 `@FunctionalInterface` 注解？为什么？

```java
interface Worker {
    void work();
    default void rest() { System.out.println("休息"); }
    static void tip() { System.out.println("注意安全"); }
}
```
