# Class 25：数学计算类与日期时间类（分组专题汇总）

> 本课采用 12 组参与式展示形式，前半部分聚焦 **6 个常用数学与格式化类**（`Math`、`Random`、`BigInteger`、`NumberFormat`、`DecimalFormat`、`Formatter`），后半部分聚焦 **4 个日期与时间类**（`Date`、`Calendar`、`LocalDate`、`LocalDateTime`）以及新旧 API 选型对比（课堂日期：2026-12-18 Asia/Shanghai）。

## 本课目标

- 熟练使用 `Math` 静态常量与常用数学方法，知道三角函数参数是弧度而非角度。
- 会用 `Random` 生成指定区间随机整数，记住 `nextInt(n)` 左闭右开的偏移写法。
- 理解 `BigInteger` 处理超大整数的思路，会用 `NumberFormat`、`DecimalFormat`、`Formatter` 格式化数字与文本。
- 分清旧版 `Date`、`Calendar` 的常见坑点（如 `Calendar.MONTH` 从 `0` 开始）。
- 优先使用 **Java 8 新时间类（`LocalDate`、`LocalTime`、`LocalDateTime`、`DateTimeFormatter`）** 完成日常日期时间计算与格式化。

---

## 一、数学与数字格式化类（第 1–6 组）

### 1. `Math` 类：随叫随到的科学计算器（第 1 组）

`Math` 位于 `java.lang` 包，**无需 `import`，也不能 `new`**——它的所有属性和方法都是 `static`（静态）的，直接用 `Math.方法名()` 调用。

```java
double area = Math.PI * 2.5 * 2.5;          // 两个常量：Math.PI（圆周率）、Math.E
int absVal = Math.abs(-8);                  // 8：绝对值
int top = Math.max(85, Math.max(92, 78));   // 92：求最大值（min 求最小值）
double sq = Math.sqrt(16);                  // 4.0：平方根
double pw = Math.pow(2, 10);                // 1024.0：2 的 10 次幂
double rad = Math.sin(Math.toRadians(30));  // ≈0.5：三角函数用弧度，先 toRadians 转换
```

### 2. `Random` 类：课堂抽奖 / 点名神器（第 2 组）

`java.util.Random` 专门用来生成伪随机数，使用前需先 `import` 并 `new Random()`。

```java
import java.util.Random;

Random r = new Random();
int dice = r.nextInt(6) + 1;      // 掷骰子 1~6（nextInt(6) 只生成 0~5，必须 +1）
int stuNo = r.nextInt(40) + 1;    // 随机点名 1~40
double money = r.nextDouble() * 100; // [0.0, 100.0) 随机现金券
boolean luck = r.nextBoolean();   // 随机 true / false
```

> **最高频易错点**：`r.nextInt(n)` 生成的是 **`[0, n)`**（包含 `0`，不包含 `n`）！想生成 `[min, max]` 范围的整数，套用万能公式：**`r.nextInt(max - min + 1) + min`**。

### 3. `BigInteger` 类：装不下时的超大整数（第 3 组）

`long` 最大只能存约 `9.22 × 10^18`（19 位十进制数）。做大数阶乘、密码学或天文数字运算时，用 `java.math.BigInteger`，通过**字符串**传入任意长度整数，且不能用 `+`、`-`、`*`、`/` 运算符，必须调用方法：

```java
import java.math.BigInteger;

BigInteger b1 = new BigInteger("12345678901234567890");
BigInteger b2 = new BigInteger("2");
BigInteger sum = b1.add(b2);       // 加：add；减：subtract；乘：multiply；除：divide
```

### 4. `NumberFormat` 与 `DecimalFormat`：给数字“穿衣打扮”（第 4、5 组）

| 类名（包：java.text） | 定位与特点 | 典型代码与输出 |
| --- | --- | --- |
| **`NumberFormat`**（第 4 组） | 工厂方法 `getInstance()` / `getCurrencyInstance()`，自动加千分位或本地货币符号 | `NumberFormat.getInstance().format(12345.678)` → `12,345.678` |
| **`DecimalFormat`**（第 5 组） | 用模式串精确控制小数位数（`0` 强制补零，`#` 有数字才显示） | `new DecimalFormat("0.00").format(12345.678)` → `12345.68` |

### 5. `Formatter` 类：对齐输出整齐表格（第 6 组）

`java.util.Formatter` 使用类似 C 语言 `printf` 的占位符（`%s` 字符串、`%d` 整数、`%.2f` 保留两位小数、`%-8s` 左对齐占 8 格），把零散变量拼成整齐的报表文字（日常更常直接写 `String.format(...)` 或 `System.out.printf(...)`，底层就是 `Formatter`）。

### 6. 前 6 组数学类选型总图（第 11 组总结）

| 需求场景 | 首选类 | 一句话理由 |
| --- | --- | --- |
| 平方根、幂、绝对值、圆周率 | `Math` | 全静态方法，无需 `new`、无需导包 |
| 抽奖、点名、随机测试数据 | `Random` | `nextInt(n)` 配合 `+1` 控制范围 |
| 超过 `long` 范围的超大整数 | `BigInteger` | 任意精度整数，用 `add`/`multiply` 运算 |
| 千分位、货币符号 / 固定小数位 | `NumberFormat` / `DecimalFormat` | 前者偏本地化货币，后者用 `"0.00"` 精确控位 |
| 按列对齐拼出表格文本 | `Formatter` | 支持 `%-10s`、`%.2f` 格式化占位符 |

---

## 二、日期与日历类（第 7–10、12 组）

### 1. 旧版 `Date` 类：程序里的时间戳（第 7 组）

`java.util.Date` 用来表示某一瞬间的时间点，常配合 `java.text.SimpleDateFormat` 格式化输出：

```java
import java.util.Date;
import java.text.SimpleDateFormat;

Date now = new Date();                   // 获取“此刻”
long ms = now.getTime();                 // 从 1970-01-01 至今的毫秒数（时间戳）
SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
String text = sdf.format(now);           // 如：2026-12-18 08:39:13
```

- **核心字母**：`yyyy` 年、`MM` 月（大写）、`dd` 日、`HH` 24小时制、`mm` 分（小写）、`ss` 秒。
- **老类短板**：月份设计反直觉（从 0 开始）、`SimpleDateFormat` 非线程安全，如今新项目已不推荐。

### 2. 旧版 `Calendar` 类：能加减的日历本（第 8 组）

`java.util.Calendar` 是抽象类，通过 `Calendar.getInstance()` 获取当前日历对象，适合读取年/月/日或对日期做加减：

```java
import java.util.Calendar;

Calendar cal = Calendar.getInstance();
int year = cal.get(Calendar.YEAR);
int month = cal.get(Calendar.MONTH) + 1; // 最大的坑：MONTH 是 0~11，必须 +1！
int day = cal.get(Calendar.DAY_OF_MONTH);

cal.add(Calendar.DAY_OF_MONTH, 7);       // 7 天后（自动跨月/跨年）
cal.set(Calendar.HOUR_OF_DAY, 8);        // 把小时设成 8 点
```

### 3. Java 8 新时间类：把老坑全填平（第 9、10 组）

从 Java 8 起引入 `java.time` 包，设计极其清晰，分为四大常用类：

| 类名 | 职责定位 | 示例内容 |
| --- | --- | --- |
| **`LocalDate`**（第 9 组） | 只有日期（生日、入职日期） | `2026-12-18` |
| **`LocalTime`** | 只有时间（闹钟、打卡时间） | `08:39:13` |
| **`LocalDateTime`**（第 10 组） | 日期 + 时间的合体（最常用） | `2026-12-18 08:39:13` |
| **`ZonedDateTime`** | 带时区的完整时间（跨国业务） | `2026-12-18T08:39:13+08:00[Asia/Shanghai]` |

结合课堂 `LocalDateTimeDemo.java` 与 `TemporalAdjusters` 的完整用法：

```java
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

public class LocalDateTimeDemo {
    public static void main(String[] args) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime custom = LocalDateTime.of(2026, 12, 18, 8, 39, 13);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        System.out.println("当前时间：" + now.format(fmt));
        System.out.println("手动创建：" + custom.format(fmt));
        System.out.println("30 分钟后：" + now.plusMinutes(30).format(fmt));
        System.out.println("日期：" + now.toLocalDate());
        System.out.println("时间：" + now.toLocalTime());

        // 一行求本月最后一天，不用再自己数 28/29/30/31
        LocalDate last = LocalDate.now().with(TemporalAdjusters.lastDayOfMonth());
        System.out.println("本月最后一天：" + last);
    }
}
```

### 4. 旧版 API vs Java 8 新时间类（第 12 组总结）

| 对比维度 | 旧版（Date + Calendar + SimpleDateFormat） | Java 8 新版（java.time.*） |
| --- | --- | --- |
| 月份范围 | `0~11`（极易忘记 `+1`） | **`1~12`**（符合直觉，1 月就是 1） |
| 不可变与线程安全 | 可变，**非线程安全** | **不可变对象，天然线程安全** |
| 运算便利性 | 算月底、差几天写起来繁琐 | 自带 `plusMinutes`、`with(lastDayOfMonth)`、`ChronoUnit` |
| 选型建议 | 看懂老项目代码即可 | **新项目无脑首选 `java.time` 新时间类** |

---

## 常见错误

1. **`Random.nextInt(6)` 当作 `1~6`**：`nextInt(6)` 只生成 `0~5`，想得到 `1~6` 必须 `+1`。
2. **`Math.sin(30)` 直接传角度**：`Math` 三角函数接收**弧度**，角度需先用 `Math.toRadians(30)` 转换。
3. **`Calendar.MONTH` 忘记 `+1`**：`Calendar.JANUARY` 的值是 `0`，直接输出 12 月会变成 `11`。
4. **`SimpleDateFormat` 把大小写写反**：`MM` 是月份、`mm` 是分钟；`HH` 是 24 小时制、`hh` 是 12 小时制。
5. **大整数直接用加号或乘号运算**：`BigInteger` 是包装对象，不能用 `+`、`*` 等算术运算符，必须调用 `.add()`、`.multiply()`。

## 本课小结

数学类围绕 `Math`（全静态计算）、`Random`（范围随机）、`BigInteger`（大数）与 `NumberFormat`/`DecimalFormat`/`Formatter`（格式化输出）分工协作；日期时间类牢记旧版 `Date`/`Calendar` 的坑点（月份从 `0` 开始、非线程安全），新开发一律优先用 Java 8 `LocalDate`、`LocalDateTime` 与 `DateTimeFormatter`。

## 自测题

1. 想用 `Random r = new Random();` 随机生成 `10~20`（含两端）的整数，表达式该怎么写？
2. 为什么 `Math` 类不用 `new` 就能直接写 `Math.sqrt(16)`？计算 30 度的正弦值时需要注意什么？
3. 在 `Calendar` 中获取当前月份为什么要 `+ 1`？Java 8 的 `LocalDate` 修复了这个问题吗？
4. `SimpleDateFormat("yyyy-MM-dd hh:mm:ss")` 和 `("yyyy-MM-dd HH:mm:ss")` 有什么区别？
5. 新建一个代表 `2026-12-18 08:39:13` 的 `LocalDateTime` 对象并向后推算 30 分钟，应该调用哪两个方法？
