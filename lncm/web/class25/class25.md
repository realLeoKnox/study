# Class 25：JavaScript 内置对象——Date 时间对象

> Class 23–24 学习了四大内置对象中的 `String` 与 `Array`。本课学习第三个核心对象 `Date` 时间对象：掌握三种创建方式、获取与设置日期时间的方法、本地化格式化输出，以及时间戳倒计时实例。

## 本课目标

- 掌握 `Date` 对象的三种创建方式，牢记月份从 `0` 开始计数的规则。
- 熟练使用 `getFullYear`、`getMonth`、`getDate`、`getDay`、`getTime` 等 9 个获取方法。
- 掌握 `setFullYear`、`setMonth`、`setDate` 等设置方法与本地格式化方法。
- 能用 `getTime()` 差值换算天/时/分/秒，配合 `setInterval()` 完成春节倒计时页面。

## 一、创建 `Date` 对象的三种方式

`Date` 对象通过 `new Date(...)` 构造函数创建：

| 创建方式 | 语法示例 | 说明与易错点 |
| --- | --- | --- |
| 当前时间 | `new Date()` | 使用浏览器当前时区与系统时间 |
| 指定数字参数 | `new Date(1949, 9, 1, 16, 30, 50)` | 最多 7 个数字：年、月、日、时、分、秒、毫秒；**月份是 `0`–`11`** |
| 日期字符串 | `new Date("2018-12-20 11:30:30")` | 字符串中月份按正常的 `1`–`12` 书写；建议月/日补零 |

```js
// 1. 当前日期时间（默认转成完整英文时间字符串）
let d1 = new Date();
console.log(d1.toLocaleString());

// 2. 数字参数：年、月(0-11)、日、时、分、秒、毫秒
// 注意：9 代表 10 月，11 代表 12 月！
let d2 = new Date(1949, 9, 1, 16, 30, 50); // 1949年10月1日 16:30:50
let d_xmas = new Date(2018, 11, 24, 10, 33, 30, 0); // 2018年12月24日

// 3. 日期字符串（"年月日 时分秒" 或 "月 日, 年 时:分:秒"）
let d3 = new Date("2027-02-05 0:00:00");
```

- **参数缩减规则**：数字参数可从后向前依次省略（6 个省略毫秒，2 个只传年和月），但**不能只传 1 个数字**——如果只传 1 个数字（如 `new Date(2026)`），JS 会把它当成自 `1970-01-01` 起的**毫秒数**，而不是年份。

---

## 二、获取日期时间方法（`get*`）

获取方法用于读取 `Date` 对象中的各个组成部分：

| 方法 | 作用与返回值范围 | 以 d2（1949-10-01 16:30:50）为例 |
| --- | --- | --- |
| `getFullYear()` | 获取四位年份（`yyyy`） | `1949` |
| `getMonth()` | 获取月份（**`0`–`11`**，0 为一月） | `9`（显示时需 `+ 1`） |
| `getDate()` | 获取日（`1`–`31`） | `1` |
| `getDay()` | 获取星期几（**`0`–`6`**，0 为**星期日**） | `6`（星期六） |
| `getHours()` | 获取小时（`0`–`23`） | `16` |
| `getMinutes()` | 获取分钟（`0`–`59`） | `30` |
| `getSeconds()` | 获取秒（`0`–`59`） | `50` |
| `getMilliseconds()` | 获取毫秒（`0`–`999`） | `0` |
| `getTime()` | 获取时间戳（自 1970-01-01 起的毫秒数） | 如 `d1.getTime()` |

```js
let d2 = new Date(1949, 9, 1, 16, 30, 50);
console.log(d2.getFullYear()); // 1949
console.log(d2.getMonth());    // 9（代表 10 月）
console.log(d2.getDate());     // 1
console.log(d2.getDay());      // 6（星期六；星期日为 0）
console.log(d2.getHours());    // 16
console.log(d2.getMinutes());  // 30
console.log(d2.getSeconds());  // 50
console.log(d2.getTime());     // 时间戳（毫秒）
```

> **高频区分**：`getDate()` 取**几号**（`1–31`），`getDay()` 取**星期几**（`0–6`，周日是 `0`）；`getMonth()` 返回 `0–11`，拼接中文日期时记得写 `d.getMonth() + 1`。

---

## 三、设置日期时间（`set*`）与格式化输出

### 1. 设置日期时间方法（直接修改原 `Date` 对象）

| 方法 | 描述 | 示例 |
| --- | --- | --- |
| `setFullYear(y[, m, d])` | 设置年（可选同时设月和日，月仍为 `0`–`11`） | `d.setFullYear(2018, 11, 20)` |
| `setMonth(m)` | 设置月（`0`–`11`） | `d3.setMonth(5)`（设为 6 月） |
| `setDate(d)` | 设置日（`1`–`31`） | `d3.setDate(5)` |
| `setHours(h)` | 设置小时（`0`–`23`） | `d2.setHours(8)` |
| `setMinutes(m)` | 设置分钟（`0`–`59`） | `d2.setMinutes(15)` |
| `setSeconds(s)` | 设置秒（`0`–`59`） | `d2.setSeconds(15)` |
| `setMilliseconds(ms)` | 设置毫秒（`0`–`999`） | `d2.setMilliseconds(500)` |
| `setTime(ms)` | 按时间戳（自 1970-01-01 起的毫秒数）设置时间 | `d.setTime(0)` |

```js
let d3 = new Date("2027-02-05 0:00:00");
d3.setFullYear(2028);
d3.setMonth(5);   // 6 月
d3.setDate(5);
console.log(d3.toLocaleString());     // 2028/6/5 00:00:00（随地区格式略有差异）

d2.setHours(8);
d2.setMinutes(15);
d2.setSeconds(15);
console.log(d2.toLocaleTimeString()); // 08:15:15
```

- 注意没有 `setDay()` 方法，因为星期几由年、月、日自动决定。

### 2. 常见本地格式化方法

- `toLocaleDateString()`：按本地习惯仅显示**年、月、日**。
- `toLocaleTimeString()`：按本地习惯仅显示**时、分、秒**。
- `toLocaleString()`：按本地习惯显示**完整的日期与时间**。

---

## 四、课堂实例：2027 年春节倒计时

`class25.html` 利用 `getTime()` 计算目标时间与当前时间的毫秒差，再用 `setInterval()` 每秒刷新页面 `<div id="time">`：

```html
<div id="time"></div>
<script>
  let target = new Date("2027-02-05 0:00:00").getTime();
  setInterval(function () {
    let diff = target - new Date().getTime();
    let d = Math.floor(diff / (1000 * 60 * 60 * 24));
    let h = Math.floor((diff / (1000 * 60 * 60)) % 24);
    let m = Math.floor((diff / (1000 * 60)) % 60);
    let s = Math.floor((diff / 1000) % 60);
    document.getElementById("time").innerText =
      "距离2027年春节还有：" + d + "天" + h + "小时" + m + "分" + s + "秒";
  }, 1000);
</script>
```

### 毫秒差换算公式拆解

1. `1 秒 = 1000 毫秒`，`1 分 = 60 秒`，`1 小时 = 60 分`，`1 天 = 24 小时`。
2. `diff / (1000 * 60 * 60 * 24)` 得总天数，用 `Math.floor()` 向下取整；小时对 `24` 取余，分、秒对 `60` 取余，分别提取整天之外剩余的时、分、秒。
3. `setInterval(函数, 1000)` 表示每隔 `1000` 毫秒（1 秒）重复执行一次函数，实现倒计时自动走动。

## 常见错误

1. 用数字建日期或调用 `setMonth()` 时忘了月份从 **`0`** 起算，把 12 月错写成 `12`（会顺延到次年 1 月）。
2. 把 `getDate()`（几号）和 `getDay()`（星期几）搞混，或以为 `getDay()` 返回 `1` 是星期日（实际 **`0`** 是星期日）。
3. 写成 `new Date(2026)` 想表示 2026 年，结果只传 1 个数字会被当作 `2026` 毫秒（即 1970-01-01 加 2.026 秒）。
4. 拼写日期字符串时遗漏补零（如 `"2027-02-5"` 在部分浏览器或严格解析环境下可能产生兼容性问题），建议统一写成 `"2027-02-05 00:00:00"`。
5. 做倒计时时把总小时数直接输出而忘了 `% 24`（分、秒忘了 `% 60`），或忘了用 `Math.floor()` 取整导致出现长小数。

## 本课小结

`Date` 对象通过无参、多数字参数（月份 `0–11`）或日期字符串创建；`get*` 与 `set*` 负责读取和修改各时间分量（重点区分 `getDate` / `getDay` 与 `getMonth` 从 0 起算）；`toLocale*String()` 负责本地化输出；`getTime()` 时间戳相减配合 `Math.floor()` 与 `setInterval()` 是制作倒计时的标准套路。

## 与前一课相连

至此已学完四大内置对象中的 `String`（Class 23）、`Array`（Class 24）和 `Date`（Class 25）；本课倒计时中出现的 `Math.floor()` 也提前引出了第四个内置对象 `Math`。

## 自测题

1. `new Date(2026, 11, 25)` 表示哪一天？`new Date(2026)` 又表示什么？
2. 若今天是星期日，调用 `new Date().getDay()` 和 `new Date().getMonth()`（假设在 12 月）分别返回什么数字？
3. 已知两个时间的时间戳相差 `diff` 毫秒，写出换算剩余“天、小时、分、秒”的四条表达式。

## 重点掌握

背熟月份 `0–11` 与星期 `0–6` 两条核心规则、常用 `get*` / `set*` / `toLocale*String()` 方法，以及利用 `getTime()` 差值写倒计时的完整代码。
