# Class 26：JavaScript 内置对象——Math 数学对象与验证码作业

> Class 23–25 学习了 `String`、`Array`、`Date` 三个内置对象。本课完成四大内置对象的最后一环——**`Math` 数学对象**（附带数字的 `toString()` / `toFixed()`），并用“四位彩色倾斜随机验证码”把 `Math.random()`、`Math.floor()` 与 DOM / CSS 串成完整案例。

## 本课目标

- 理解 `Math` 对象无需 `new` 创建、可直接调用属性与方法的特点。
- 掌握数字的 `toString()` 与 `toFixed(n)` 以及 `Math` 常用常量与 10 个核心方法。
- 分清 `Math.round()`、`Math.ceil()`、`Math.floor()` 三种取整规则，记住三角函数使用弧度制。
- 熟练运用 `Math.random()` 生成指定区间随机整数，独立写出四位随机验证码（含随机颜色与倾斜角度）。

## 一、数字常用方法与 `Math` 特点

### 1. 数字的格式化方法（`class26.html`）

```js
let x = 3.14;
let y = 9.345;
console.log(x.toString()); // "3.14"（数字转为字符串）
console.log(x.toFixed(0)); // "3"   （四舍五入保留 0 位小数，返回字符串）
console.log(y.toFixed(2)); // "9.35"（保留 2 位小数，返回字符串）
```

### 2. `Math` 对象的特点与常用常量

与 `new Date()` 不同，**`Math` 不需要用 `new` 创建对象**，直接写成 `Math.属性` 或 `Math.方法()` 即可使用。

| 常量属性 | 含义 | 近似值 |
| --- | --- | --- |
| `Math.PI` | 圆周率 π | `3.141592653589793` |
| `Math.SQRT2` | 2 的平方根 | `1.4142135623730951` |
| `Math.LN2` | 2 的自然对数 | `0.6931471805599453` |

---

## 二、`Math` 十大核心方法

| 方法 | 作用 | 示例与结果 |
| --- | --- | --- |
| `Math.round(x)` | 四舍五入为最接近整数 | `Math.round(6.8)` → `7`；`Math.round(2.3)` → `2` |
| `Math.ceil(x)` | **向上取整**（天花板） | `Math.ceil(6.4)` → `7`（注意方法名是 `ceil` 非 `ceiling`） |
| `Math.floor(x)` | **向下取整**（地板） | `Math.floor(2.7)` → `2` |
| `Math.pow(x, y)` | 计算 x 的 y 次幂 | `Math.pow(8, 2)` → `64`；`Math.pow(4, 3)` → `64` |
| `Math.sqrt(x)` | 计算平方根 | `Math.sqrt(64)` → `8` |
| `Math.abs(x)` | 返回绝对值 | `Math.abs(-4.7)` → `4.7` |
| `Math.sin(rad)` | 正弦值（参数为**弧度**） | `Math.sin(90 * Math.PI / 180)` → `1` |
| `Math.cos(rad)` | 余弦值（参数为**弧度**） | `Math.cos(0 * Math.PI / 180)` → `1` |
| `Math.min(...)` | 参数列表最小值 | `Math.min(0, 450, -300, -78)` → `-300` |
| `Math.max(...)` | 参数列表最大值 | `Math.max(0, 450, -300, -78)` → `450` |

### 课堂综合表达式实测（`class26.html`）

```js
let x = 3.14, y = 9.345; // x + y = 12.485
console.log(Math.round(x + y));                         // 12
console.log(Math.ceil(x + y));                          // 13
console.log(Math.floor(x + y));                         // 12
console.log(Math.sqrt(Math.pow(4, 3)));                 // 8（√64）
console.log(Math.abs(Math.sqrt(Math.pow(3, 2)) - 15.6));// 12.6（|3 - 15.6|）
console.log(Math.min(Math.pow(4, 3), -5, 88, Math.round(100.03))); // -5
console.log(Math.max(Math.pow(4, 3), -5, 88, Math.round(100.03))); // 100
console.log(Math.PI * Math.pow(100, 2));                // 31415.9265...
```

> **三角函数弧度提醒**：`Math.sin()` 和 `Math.cos()` 接收的是**弧度**而非角度；角度转弧度公式为 `弧度 = 角度 * Math.PI / 180`。课堂代码中直接写 `Math.sin(30)` 算的是 30 弧度（约 `-0.988`），不是 30° 的 `0.5`。

---

## 三、`Math.random()` 与随机整数公式

`Math.random()` 返回 **`[0, 1)`** 区间（**包含 `0`，不包含 `1`**）的随机小数。配合 `Math.floor()` 可生成任意区间的随机整数：

```js
// 1. 生成 0–9 的随机整数（10 个可能值）
Math.floor(Math.random() * 10);

// 2. 通用公式：生成 [min, max] 闭区间随机整数
// Math.floor(Math.random() * (max - min + 1)) + min
Math.floor(Math.random() * 51) - 25; // 生成 -25 到 25 的随机整数（共 51 个值）
```

---

## 四、课堂实例与作业：四位随机验证码

### 1. 基础版四位数字验证码（`class26.html`）

```js
let yzm = ""; // 初始化为空字符串，保证 += 做拼接而不是数字相加
for (let i = 0; i < 4; i++) {
  yzm += Math.floor(Math.random() * 10);
}
document.getElementById("yzm").innerText = yzm;
```

### 2. 进阶作业：随机颜色 + 随机倾斜角度（`task.html`）

在保留原始课堂练习代码的基础上，为四位验证码分别加上随机颜色和 `-25°` 到 `+25°` 的随机旋转：

```js
let yzm = "";
let yzmHtml = "";
const colors = ["#e74c3c", "#3498db", "#2ecc71", "#f39c12", "#9b59b6", "#1abc9c"];

for (let i = 0; i < 4; i++) {
  let num = Math.floor(Math.random() * 10);
  yzm += num;
  let color = colors[Math.floor(Math.random() * colors.length)];
  let angle = Math.floor(Math.random() * 51) - 25;
  yzmHtml +=
    `<span style="color:${color}; display:inline-block; ` +
    `transform:rotate(${angle}deg); font-size:28px; ` +
    `font-weight:bold; margin:0 6px;">${num}</span>`;
}
document.getElementById("yzm").innerHTML = yzmHtml;
```

- **两个细节联动旧课**：① 必须用 `innerHTML` 才能解析 `<span>` 标签；② `<span>` 默认是 `inline` 行内元素，必须加上 **`display: inline-block`**，CSS 的 `transform: rotate(...)` 旋转才会生效（呼应 Class 12）。

## 常见错误

1. 写成 `new Math()` 报错 `TypeError: Math is not a constructor`；`Math` 直接用，不用 `new`。
2. 把向上取整 `Math.ceil()` 错写成 `Math.ceiling()`，导致运行时报 `not a function`。
3. 误以为 `Math.random()` 可能返回 `1`，或用 `Math.round(Math.random() * 10)` 生成 0–9 整数（实际可能取到 `10` 且首尾概率不均，应统一用 `Math.floor(Math.random() * 10)`）。
4. 把角度 `30` 直接传给 `Math.sin(30)` 以为能得到 `0.5`；必须先乘 `Math.PI / 180` 转成弧度。
5. 拼接 4 位验证码时把 `let yzm = 0;` 初始化成数字，导致 `+=` 变成 4 个数相加而不是拼成 4 位数。
6. 给 `<span>` 写 `transform: rotate(...)` 却忘了加 `display: inline-block`，导致文字不倾斜。

## 本课小结

`Math` 无需实例化即可直接使用：`round` / `ceil` / `floor` 负责三种取整，`pow` / `sqrt` / `abs` / `min` / `max` 负责常见数学运算，`sin` / `cos` 使用弧度制，`Math.random()` 配合 `Math.floor()` 生成随机整数，再结合 `innerHTML` 与 `display: inline-block` 完成彩色旋转验证码。

## 与前一课相连

至此 JavaScript 四大内置对象——`String`（Class 23）、`Array`（Class 24）、`Date`（Class 25）、`Math`（Class 26）全部学完，正好把 Class 25 倒计时中提前用过的 `Math.floor()` 也彻底补齐原理。

## 自测题

1. `Math.round(12.485)`、`Math.ceil(12.485)`、`Math.floor(12.485)` 分别返回什么？
2. 写出生成 `1` 到 `100`（含 1 和 100）随机整数的 JS 表达式。
3. 为什么四位彩色验证码作业里，包裹每个数字的 `<span>` 必须加 `display: inline-block`，且写入页面要用 `innerHTML`？

## 重点掌握

记住 `Math` 不用 `new`、三种取整方法名（尤其 `ceil`）与结果、弧度换算公式、`[min, max]` 随机整数公式，以及四位验证码的循环拼接写法。
