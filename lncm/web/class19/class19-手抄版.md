# Class 19：比较、逻辑运算符与案例（手抄版）

## 一、比较运算符 ★

- `>`、`>=`、`<`、`<=`、`==`、`===`、`!=`、`!==`，结果都是布尔值（`true` / `false`）。
- ★ `==` 只比值（会隐式转类型）；`===` 比**值和类型**。

```js
let a = 100, b = 50, c = 150;
a + b > c;               // false      a + b >= c;  // true
(a - b) ** 2 == c * c;   // false      (a / b) ** 2 != c % 6; // true
a == "100";              // true       a === "100"; // false
```

## 二、逻辑运算符 ★

- `&&`（与）：**全真才真**　　`||`（或）：**一真即真**　　`!`（非）：**取反**

```js
a > c && a > b;  // false && true → false
a > c || a > b;  // false || true → true
!(a > c - b);    // !(100 > 100)  → true
```

优先级：`()` > 算术 > 比较 > `!` > `&&` > `||` > 赋值。

## 三、实例一：简易计算器 ★

```js
function qiuhe() {
  let n1 = parseFloat(document.getElementById("ipt1").value);
  let n2 = parseFloat(document.getElementById("ipt2").value);
  document.getElementById("ipt3").value = n1 + n2;
}
```

- `.value` 读出来是**字符串**，加法前必用 `parseFloat()` 转数值，否则 `"1"+"2"` 变 `"12"`。
- 写回结果同样用 `.value = result`。

## 四、实例二：判断闰年 ★

```js
if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) {
  console.log(year + "是闰年");
} else {
  console.log(year + "是平年");
}
```

- 验证：`2024` 闰、`2000` 闰、`1900` 平、`2025` 平。

**两课串联：**Class 18 学完数值转换与算术运算；Class 19 补齐比较与逻辑运算，下一步直接进入 `if` / `switch` 流程控制。
