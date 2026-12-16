# Class 24：Java 字符串处理与正则表达式（分组专题汇总）

> 本课采用 80 分钟分组备课与上台展示形式，围绕 **Java 字符串处理与正则表达式** 共设 10 个小组主题（课堂日期：2026-12-15 Asia/Shanghai）。为方便课后统一复习，本笔记在保留课堂任务结构的基础上，把全部 10 组核心知识点、可运行代码与易错点一次串齐。

## 本课目标

- 掌握 `String` 不可变性与常用方法（`equals`、`indexOf`、`substring`、`split`）。
- 分清 `String`、`StringBuffer`、`StringBuilder` 在可变性、性能与线程安全上的差异。
- 会用 `StringTokenizer`、`StreamTokenizer` 与 `Scanner` 按分隔符切分文本或解析输入。
- 掌握正则表达式常用元字符、限定符、边界匹配符，能读懂常见校验规则。
- 会使用 `Pattern` 与 `Matcher` 完成正则匹配、查找、分组提取与替换。

---

## 课堂任务概览

80 分钟课堂流程：**规则说明（5 分钟）→ 小组备课（20 分钟）→ 10 组展示（50 分钟，每组 5 分钟）→ 互评与总结（5 分钟）**。评分看重概念准确性（25%）、源码可运行性与注释（30%）、场景与易错点（15%）、表达与时间控制（20%）、课件清晰度（10%）。AI 辅助需自己理解、跑通代码并注明。

---

## 一、`String` 类及常用方法（第 1 组）

### 1. 概述与创建方式

`String` 是 `java.lang` 包下的不可变字符序列（内部用 `final` 修饰，一旦创建，字符串内容本身不能修改；拼接或替换都会生成新对象）。

```java
String s1 = "Java";                  // 字面量创建：放入字符串常量池，相同字面量复用同一份
String s2 = new String("Java");      // new 创建：在堆中新建独立对象
```

### 2. 四大高频方法

| 方法 | 作用 | 示例与结果 |
| --- | --- | --- |
| `equals(Object)` | 比较字符串**内容**是否相同 | `"Java".equals(s2)` → `true`（`==` 比的是地址，会返回 `false`） |
| `indexOf(String)` | 查找子串首次出现的下标，找不到返回 `-1` | `"hello.java".indexOf(".")` → `5` |
| `substring(int, int)` | 截取子串（**左闭右开**：包含起点，不包含终点） | `"hello".substring(1, 4)` → `"ell"` |
| `split(String regex)` | 按正则表达式拆分字符串，返回 `String[]` | `"a,b,c".split(",")` → `["a", "b", "c"]` |

> **易错点**：`split(".")` 不会按小数点拆！因为 `.` 在正则里代表“任意字符”，必须写成转义形式 `split("\\.")`。

---

## 二、`StringBuffer` 与 `StringBuilder`（第 2、3 组）

如果要在循环里拼接上万次字符串，用 `String` + `+` 会不断产生大量临时垃圾对象。这时应该用**可变字符序列**——`StringBuffer` 或 `StringBuilder`（它们都在原容器内原地修改，不产生多余对象）。

### 1. 常用构造方法与核心方法

```java
StringBuilder sb = new StringBuilder("Hello"); // 也可 new StringBuffer("Hello")
sb.append(" Java");        // 末尾追加："Hello Java"
sb.insert(5, ",");         // 在下标 5 插入："Hello, Java"
sb.delete(5, 6);           // 删除 [5, 6)："Hello Java"
sb.reverse();              // 字符反转："avaJ olleH"
String res = sb.toString();// 转回不可变 String
```

- **链式调用**：`append`、`insert`、`delete`、`reverse` 返回的都是当前对象本身（`this`），所以可以连着写 `sb.append("A").append("B").reverse()`。

### 2. `StringBuffer` vs `StringBuilder`（必考对比）

| 对比维度 | StringBuffer（第 2 组） | StringBuilder（第 3 组） |
| --- | --- | --- |
| 引入版本 | JDK 1.0 | JDK 1.5 |
| 线程安全性 | **线程安全**（方法加了 `synchronized` 锁） | **非线程安全**（无锁） |
| 运行性能 | 稍慢（有加锁开销） | **更快** |
| 适用场景 | 多线程共享拼接同一字符串 | 单线程局部拼接（日常开发**首选**） |

---

## 三、`StringTokenizer` 与 `StreamTokenizer`（第 4、5 组）

### 1. `StringTokenizer`（第 4 组：字符串分词器）

位于 `java.util` 包，专门按指定分隔符把字符串切成一段段“词元（Token）”。

```java
import java.util.StringTokenizer;

StringTokenizer st = new StringTokenizer("Java,Python;C++", ",;");
while (st.hasMoreTokens()) {
    System.out.println(st.nextToken()); // 依次输出：Java、Python、C++
}
```

- 常用构造方法：`StringTokenizer(str)`（默认按空白符拆分）、`StringTokenizer(str, delim)`（指定分隔符集合，如 `",;"` 表示逗号**或**分号都是分隔符）。
- 常用方法：`hasMoreTokens()` 判断是否还有下一段，`nextToken()` 取出下一段，`countTokens()` 查看剩余段数。

### 2. `StreamTokenizer`（第 5 组：输入流词法分析器）

位于 `java.io` 包，比 `StringTokenizer` 更进一步：能边读字符流边自动识别**单词、数字、引号字符串或行尾**。

```java
import java.io.StreamTokenizer;
import java.io.StringReader;

StreamTokenizer tok = new StreamTokenizer(new StringReader("score = 95.5"));
while (tok.nextToken() != StreamTokenizer.TT_EOF) {
    if (tok.ttype == StreamTokenizer.TT_WORD) {
        System.out.println("单词：" + tok.sval);
    } else if (tok.ttype == StreamTokenizer.TT_NUMBER) {
        System.out.println("数字：" + tok.nval);
    }
}
```

| 核心字段 / 常量 | 含义 |
| --- | --- |
| `ttype` | 当前读到的词元类型：`TT_WORD`（单词）、`TT_NUMBER`（数字）、`TT_EOF`（末尾）、`TT_EOL`（行尾） |
| `sval` | 当 `ttype == TT_WORD`（或引号串）时，存放读到的字符串 |
| `nval` | 当 `ttype == TT_NUMBER` 时，存放读到的数值（`double` 类型） |

---

## 四、`Scanner` 与字符串解析（第 6 组）

`java.util.Scanner` 不仅能读键盘 `System.in`，也能直接包裹字符串 `new Scanner("10,20,30")` 做按分隔符解析：

```java
import java.util.Scanner;

Scanner sc = new Scanner("10, 20, 30").useDelimiter("\\s*,\\s*");
while (sc.hasNextInt()) {
    System.out.println(sc.nextInt()); // 依次输出：10、20、30
}
sc.close();
```

| 方法 | 作用与核心区别 |
| --- | --- |
| `next()` vs `nextLine()` | `next()` 遇到**空格/Tab/回车**就结束；`nextLine()` 读取**整行**直到回车 |
| `nextInt()` / `nextDouble()` | 按对应类型解析输入，格式不对时抛 `InputMismatchException` |
| `hasNext()` / `hasNextInt()` | 读之前先探路判断还有没有下一个指定类型的数据，防止报错 |
| `useDelimiter(String)` | 自定义分隔符（支持正则表达式，默认为空白符） |

> **高频坑**：用 `sc.nextInt()` 读完数字后立刻接 `sc.nextLine()`，会因为缓冲区还残留一个换行符 `'\n'` 导致 `nextLine()` 读到空串；习惯上在中间多加一句 `sc.nextLine()` 清掉换行符。

---

## 五、正则表达式概念、语法与常用模式（第 7、8 组）

**正则表达式（Regex）**是一套用特殊符号描述“字符串长什么样”的规则模板，用来做格式校验、查找和替换。注意在 **Java 字符串里反斜杠 `\` 必须双写为 `\\`**（例如 `\d` 要写成 `"\\d"`）。

### 1. 常用字符类、元字符、限定符与边界（第 7 组）

| 类别 | 写法（Java 字符串中） | 含义 |
| --- | --- | --- |
| 字符类 | `[abc]` / `[^abc]` / `[a-zA-Z0-9]` | 匹配集合内任一字符 / 取反 / 字母或数字 |
| 预定义元字符 | `.` / `\\d` / `\\w` / `\\s` | 任意字符（除换行）/ 数字 `[0-9]` / 单词字符 / 空白符 |
| 限定符（次数） | `?` / `*` / `+` / `{n}` / `{n,m}` | 0或1次 / 0或多次 / 1或多次 / 恰 `n` 次 / `n` 到 `m` 次 |
| 边界匹配符 | `^` / `$` / `\\b` | 字符串开头 / 字符串结尾 / 单词边界 |

### 2. 六个工程高频正则表达式（第 8 组）

| 场景 | 常用正则（Java 字符串写法） | 规则说明 |
| --- | --- | --- |
| 手机号 | `"^1[3-9]\\d{9}$"` | `1` 开头，第 2 位 `3–9`，后接 9 位数字（共 11 位） |
| 邮箱 | `"^[\\w.-]+@[\\w-]+(\\.[a-zA-Z]{2,})+$"` | 用户名 + `@` + 域名 + 至少一级后缀 |
| 18 位身份证 | `"^\\d{17}[\\dXx]$"` | 前 17 位数字，第 18 位为数字或 `X`/`x` |
| IPv4 地址（格式） | `"^((25[0-5]\|2[0-4]\\d\|[01]?\\d\\d?)\\.){3}(25[0-5]\|2[0-4]\\d\|[01]?\\d\\d?)$"` | 每段严格限制 `0–255` |
| 强密码（8–16位含大小写数字） | `"^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[\\w!@#$%]{8,16}$"` | 正向前瞻同时校验含小写、大写与数字 |
| URL（简版） | `"^https?://[\\w.-]+(:\\d+)?(/\\S*)?$"` | 支持 `http` / `https`、可选端口与路径 |

---

## 六、`Pattern` 类与 `Matcher` 类（第 9 组）

在 `java.util.regex` 包中，`Pattern` 代表“编译后的正则模板”，`Matcher` 代表“拿模板去匹配某个具体字符串的匹配器”。如果需要反复用同一条正则，先 `Pattern.compile()` 编译一次性能更好。

```java
import java.util.regex.Matcher;
import java.util.regex.Pattern;

Pattern p = Pattern.compile("(\\w+)=(\\d+)"); // 带两个小括号分组
Matcher m = p.matcher("apple=5, banana=12");

while (m.find()) {                            // find()：逐个查找局部匹配
    System.out.println("整段：" + m.group(0)
        + " | 键：" + m.group(1) + " | 值：" + m.group(2));
}
System.out.println("全串是否匹配：" + m.matches());           // false（matches 要求整串匹配）
System.out.println("替换数字：" + m.replaceAll("$1=*"));     // apple=*, banana=*
```

- **`matches()` vs `find()`**：`matches()` 要求**整个字符串**从头到尾都符合正则（类似自动加了 `^...$`）；`find()` 只查找**局部子串**，每调用一次往后找下一个，常配合 `while (m.find())` 和 `group(组号)` 提取数据。
- **`replaceAll()` vs `replaceFirst()`**：分别替换所有匹配子串、仅替换第一个匹配子串。

---

## 七、字符串处理类区别总结与选型指南（第 10 组）

### 1. `String` / `StringBuffer` / `StringBuilder` 对比

| 类 | 可变性 | 线程安全 | 性能 | 适用场景 |
| --- | --- | --- | --- | --- |
| `String` | **不可变** | 安全（只读不变） | 频繁拼接最慢 | 少量固定文本、常量、Map 键 |
| `StringBuffer` | 可变 | **安全**（`synchronized`） | 较快 | 多线程共享拼接 |
| `StringBuilder` | 可变 | 不安全 | **最快** | 单线程循环拼接（日常首选） |

### 2. `StringTokenizer` vs `String.split()`

- **`StringTokenizer`**：老牌类，不支持正则表达式，直接按单字符分隔符集合切分，遍历取词不一次性生成数组；但官方新代码已不推荐作为首选。
- **`String.split()`**：支持强大的**正则表达式**，直接返回 `String[]` 数组更符合现代习惯；注意遇到 `.`、`|`、`*` 等正则元字符时要写 `\\.` 转义。

### 3. 一句话综合选型指南

- 存普通不变文本 → **`String`**；单线程频繁拼接 → **`StringBuilder`**；多线程拼接 → **`StringBuffer`**。
- 简单按固定/正则拆词 → **`String.split()`**；按类型读流或控制台 → **`Scanner`**；需要词法区分单词和数字 → **`StreamTokenizer`**。
- 复杂校验、提取分组、批量替换 → **`Pattern` + `Matcher`**。

---

## 常见错误

1. **用 `==` 比较字符串内容**：`new String("a") == "a"` 为 `false`，内容比较一律用 `equals()`。
2. **Java 字符串里正则只写单个反斜杠**：`"\d"` 会直接编译报错，必须写 `"\\d"`；`split(".")` 必须写 `split("\\.")`。
3. **混淆 `Matcher.matches()` 与 `find()`**：`matches()` 匹配整串，`find()` 查找局部子串；先调 `matches()` 失败后指针可能移动，连续复用建议 `m.reset()`。
4. **`Scanner` 混用 `nextInt()` 与 `nextLine()`**：数字后的回车留在缓冲区被 `nextLine()` 吞掉，需中间多读一次 `nextLine()`。
5. **在循环里用 `String += ...` 拼接上万次**：应改用 `StringBuilder.append()`。

## 本课小结

本课围绕 10 个专题把 Java 字符串与正则体系打通：用 **`String`** 表示不可变文本、用 **`StringBuilder`/`StringBuffer`** 做高效可变拼接；用 **`StringTokenizer`/`StreamTokenizer`/`Scanner`** 做分词与流解析；用 **正则表达式 + `Pattern`/`Matcher`** 完成格式校验、分组提取与文本替换。

## 自测题

1. 为什么循环拼接大量字符串时推荐 `StringBuilder` 而不是 `String`？单线程和多线程分别选哪个类？
2. 执行 `"abcdef".substring(1, 4)` 的结果是什么？`"a.b.c".split(".")` 为什么得不到 `["a", "b", "c"]`？
3. 在 `StreamTokenizer` 中，`ttype`、`sval` 和 `nval` 三个字段分别存放什么？
4. 在 `Matcher` 中，`matches()` 和 `find()` 有什么本质区别？`group(0)` 和 `group(1)` 分别返回什么？
5. 写出校验“11 位中国大陆手机号”的 Java 正则字符串，并解释为什么里面要写两个反斜杠 `\\d`。
