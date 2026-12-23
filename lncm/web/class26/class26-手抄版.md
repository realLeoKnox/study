# Class 26：Math 数学对象与验证码（手抄版）

> 四大内置对象收官：`Math` **不需要 `new`**，直接写 `Math.方法()` / `Math.常量`。

## 一、数字方法与 `Math` 常用方法 ★

- 数字方法：`x.toString()`（转字符串）、`y.toFixed(2)`（保留 2 位小数，返回**字符串**）。
- 常量：`Math.PI`（圆周率）、`Math.SQRT2`（√2）、`Math.LN2`（ln2）。

| 方法 | 作用 | 示例与结果 |
| --- | --- | --- |
| `Math.round(x)` | 四舍五入 | `round(6.8)` → `7`；`round(2.3)` → `2` |
| `Math.ceil(x)` | **向上取整**（非 `ceiling`） | `ceil(6.4)` → `7` |
| `Math.floor(x)` | **向下取整** | `floor(2.7)` → `2` |
| `Math.pow(x, y)` / `sqrt(x)` | x 的 y 次幂 / 平方根 | `pow(4,3)` → `64`；`sqrt(64)` → `8` |
| `Math.abs(x)` | 绝对值 | `abs(-4.7)` → `4.7` |
| `Math.min(...)` / `max(...)` | 最小 / 最大值 | `min(64,-5,88)` → `-5` |
| `Math.sin(rad)` / `cos(rad)` | 正弦 / 余弦（**弧度制**） | `角度 * Math.PI / 180` 转弧度 |

## 二、`Math.random()` 与随机整数公式 ★

- `Math.random()` 返回 **`[0, 1)`** 随机小数（含 0 不含 1）。
- `0`–`9` 随机整数：`Math.floor(Math.random() * 10)`
- **`[min, max]` 闭区间公式**：`Math.floor(Math.random() * (max - min + 1)) + min`

## 三、四位彩色倾斜验证码（作业核心）★

```js
let yzm = "", yzmHtml = "";
const colors = ["#e74c3c", "#3498db", "#2ecc71", "#f39c12", "#9b59b6", "#1abc9c"];
for (let i = 0; i < 4; i++) {
  let num = Math.floor(Math.random() * 10);
  let color = colors[Math.floor(Math.random() * colors.length)];
  let angle = Math.floor(Math.random() * 51) - 25; // -25° 到 25°
  yzm += num;
  yzmHtml += `<span style="color:${color}; display:inline-block; transform:rotate(${angle}deg);">${num}</span>`;
}
document.getElementById("yzm").innerHTML = yzmHtml;
```

★ 易错：`yzm` 必须初始化为 `""`；`<span>` 加 `display:inline-block` 旋转才生效；含标签写回必用 `innerHTML`。
