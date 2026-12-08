# Class 21：三目、switch 与循环结构（手抄版）

## 一、字符串拼接与三目运算符

```js
console.log("Tom" + "and" + "Jerry");          // TomandJerry
console.log(name_two == "moouse" ? "yes" : "no"); // 条件 ? 真值 : 假值
```

## 二、`switch` 语句 ★

```js
switch (key) {
  case "你好": alert("欢迎您访问本站！"); break;
  case "再见": alert("欢迎您在来！");     break;
  case "密码": alert("初始密码是：888888!"); break;
  default:     alert("请输入正确的关键词");
}
```

- 按 **`===` 严格匹配**；`break` 虽可选，但漏写会向下**穿透**继续执行后续 `case`。
- 区间判断用 `if...else if`，固定离散值匹配用 `switch`。

## 三、三种循环结构（高斯求和 = 5050）★

| 结构 | 判断时机 | 最少执行 | 写法示例 |
| --- | --- | --- | --- |
| `for` | 先判后做 | 0 次 | `for (let i = 0; i < 101; i++) sum += i;` |
| `while` | 先判后做 | 0 次 | `while (k < 101) { sum += k; k++; }` |
| `do...while` | **先做后判** | **1 次** | `do { sum += j; j++; } while (j < 101);` |

★ `while` / `do...while` 别忘更新循环变量，防止死循环；1 加到 100 条件是 `<= 100` 或 `< 101`。

## 四、`break` 与 `continue` ★

- **`break`**：**彻底终止**整个循环（圆面积 `s = 3.14 * r * r`，`s > 100` 时 `break`，仅输出 `r = 1..5`）。
- **`continue`**：**跳过本次**剩余语句，进入下一轮循环：

```js
for (let n = 0; n <= 100; n++) {
  if (n !== 0 && n % 7 === 0) continue; // 跳过 7 及 7 的倍数（0 保留）
  console.log(n);
}
```

**两课串联：**Class 20 学完 `if` 分支；Class 21 补齐三目、`switch` 与三大循环，顺序/选择/循环全部闭环。
