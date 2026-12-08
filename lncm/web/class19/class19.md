# Class 19：JavaScript 比较运算符、逻辑运算符与综合案例

> Class 18 学习了字符串转数值、作用域与赋值/算术运算符。本课继续学习比较运算符与逻辑运算符，并结合简易计算器和闰年判断两个案例，巩固输入转换与多条件组合。

## 本课目标

- 掌握常用比较运算符，分清 `==`（相等）与 `===`（全等）的区别。
- 掌握逻辑与 `&&`、逻辑或 `||`、逻辑非 `!` 的真假判断规则与组合写法。
- 能用 `parseFloat()` 与 `.value` 完成六则运算的简易计算器页面。
- 能用比较与逻辑运算符组合写出判断闰年的条件表达式。

## 一、比较运算符

比较运算符用来比较两个值的大小或是否相等，运算结果一定是**布尔值**（`true` 或 `false`）。

| 运算符 | 含义 | 示例 | 结果 |
| --- | --- | --- | --- |
| `>` | 大于 | `100 + 50 > 150` | `false` |
| `>=` | 大于等于 | `100 + 50 >= 150` | `true` |
| `<` | 小于 | `50 < 100` | `true` |
| `<=` | 小于等于 | `50 <= 50` | `true` |
| `==` | 相等（只比值，会隐式转换类型） | `100 == '100'` | `true` |
| `===` | 全等（值和类型都必须相同） | `100 === '100'` | `false` |
| `!=` | 不等（只比值） | `4 != 0` | `true` |
| `!==` | 不全等（值或类型不同即真） | `100 !== '100'` | `true` |

### 课堂表达式实测（`class19.html` / `class19demo.md`）

```js
let a = 100;
let b = 50;
let c = 150;

console.log(a + b > c);              // false（150 > 150 为假）
console.log(a + b >= c);             // true （150 >= 150 为真）
console.log((a - b) ** 2 == c * c);  // false（2500 == 22500 为假）
console.log((a / b) ** 2 != c % 6);  // true （4 != 0 为真）

console.log(a == "100");             // true （自动转类型后值相同）
console.log(a === "100");            // false（number 与 string 类型不同）
```

> **重点区分**：`=` 是**赋值**，`==` 是**只比值**，`===` 是**值与类型同时比较**。日常开发中判断相等推荐优先用 `===` 与 `!==`，避免隐式类型转换带来的意外。

---

## 二、逻辑运算符

逻辑运算符用来把多个条件组合成更复杂的判断，常配合 `if` 语句使用。

| 运算符 | 名称 | 判断规则 | 示例（a = 100, b = 50, c = 150） | 结果 |
| --- | --- | --- | --- | --- |
| `&&` | 逻辑与（并且） | 两边**同时为真**才返回 `true` | `a > c && a > b` | `false` |
| `\|\|` | 逻辑或（或者） | 两边**至少一边为真**就返回 `true` | `a > c \|\| a > b` | `true` |
| `!` | 逻辑非（取反） | 真变假，假变真 | `!(a > c - b)` | `true` |

```js
let a = 100;
let b = 50;
let c = 150;

console.log(a > c && a > b); // false && true → false
console.log(a > c || a > b); // false || true → true
console.log(!(a > c - b));   // !(100 > 100) → !false → true
```

- **常见优先级（由高到低）**：`()` → 算术运算符（`**` → `* / %` → `+ -`）→ 比较运算符 → `!` → `&&` → `||` → 赋值运算符。复杂条件建议直接加小括号 `()`，既清晰又防出错。

---

## 三、课堂实例一：简易计算器

`class19.html` 用两个输入框 `ipt1`、`ipt2` 接收数字，通过六个按钮触发 `+`、`-`、`*`、`/`、`%`、`**` 运算，再把结果写回第三个输入框 `ipt3`：

```html
<p>请输入数据1:<input id="ipt1" type="text"></p>
<p>请输入数据2:<input id="ipt2" type="text"></p>
<p>
  <input type="button" value="+" onclick="qiuhe()">
  <input type="button" value="-" onclick="xiangjian()">
  <input type="button" value="*" onclick="xiangcheng()">
  <input type="button" value="/" onclick="xiangchu()">
  <input type="button" value="%" onclick="quyu()">
  <input type="button" value="**" onclick="mi()">
</p>
<p>结果是：<input id="ipt3" type="text"></p>
```

核心脚本（以加法 `qiuhe()` 与求幂 `mi()` 为例，其余四则仅运算符不同）：

```js
function qiuhe() {
  let n1 = parseFloat(document.getElementById("ipt1").value);
  let n2 = parseFloat(document.getElementById("ipt2").value);
  let result = n1 + n2;
  document.getElementById("ipt3").value = result;
}

function mi() {
  let n1 = parseFloat(document.getElementById("ipt1").value);
  let n2 = parseFloat(document.getElementById("ipt2").value);
  let result = n1 ** n2;
  document.getElementById("ipt3").value = result;
}
```

两个关键要点：

1. **为什么必须用 `parseFloat()`**：输入框的 `.value` 永远是**字符串**。如果不转成数字，`n1 + n2` 会执行**字符串拼接**（如 `"10" + "20"` 得到 `"1020"` 而非 `30`）；使用 `parseFloat()` 可以同时兼容整数与小数。
2. **读写输入框都用 `.value`**：`document.getElementById("ipt1").value` 是读取输入，`document.getElementById("ipt3").value = result` 是把计算结果写回输入框显示。

---

## 四、课堂实例二：判断闰年

公历闰年的判定规则是：**能被 4 整除且不能被 100 整除**，**或者能被 400 整除**。正好把 `%`、`==`、`!=`、`&&`、`||` 全部串在一起：

```js
let year = 2000;

function pan() {
  if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) {
    console.log(year + "是闰年");
  } else {
    console.log(year + "是平年");
  }
}
pan(); // 输出：2000是闰年
```

| 测试年份 | year % 4 == 0 && year % 100 != 0 | year % 400 == 0 | 最终结果 |
| --- | --- | --- | --- |
| `2024` | `true`（普通闰年） | `false` | 闰年 |
| `2000` | `false`（能被 100 整除） | `true`（世纪闰年） | 闰年 |
| `1900` | `false` | `false` | 平年 |
| `2025` | `false` | `false` | 平年 |

## 常见错误

1. 把比较运算符 `==` / `===` 误写成赋值运算符 `=`，导致条件永远变成赋值结果。
2. 混淆 `==` 与 `===`，以为 `100 === "100"` 也是 `true`。
3. 写计算器加法时忘记对 `.value` 调用 `parseFloat()` 或 `Number()`，导致 `"1" + "2"` 变成 `"12"`。
4. 判断闰年时漏写 `year % 100 != 0`，把 `1900` 这类世纪平年误判为闰年。
5. 逻辑与写成单个 `&`、逻辑或写成单个 `|`（单个是位运算符，逻辑运算必须写 `&&` 和 `||`）。

## 本课小结

比较运算符（尤其是 `==` 与 `===`）产生布尔结果，逻辑运算符（`&&`、`||`、`!`）负责组合或取反条件。简易计算器练熟了“读取 `.value` → `parseFloat()` 转数值 → 计算 → 写回 `.value`”的完整链路，闰年案例则展示了复合逻辑条件的典型写法。

## 与前一课相连

Class 18 学会了 `parseFloat()`、赋值与算术运算符；本课用比较与逻辑运算符补全了条件判断所需的表达式，为下一课系统学习流程控制（`if` / `switch`）打好基础。

## 自测题

1. 已知 `let a = 100, b = 50, c = 150;`，写出 `a == "100"`、`a === "100"`、`a > c || a > b`、`!(a > c - b)` 的结果。
2. 简易计算器中，如果不写 `parseFloat()`，点击 `+` 和点击 `-` 分别会出现什么现象？
3. 用一行 JS 表达式写出 `year` 为闰年的判断条件，并用 `1900` 和 `2000` 验证。

## 重点掌握

分清 `=`、`==`、`===`，熟记 `&&` / `||` / `!` 规则与闰年判断公式，能独立写出带六个运算按钮的简易计算器页面。
