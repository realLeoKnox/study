# Class 22：JavaScript 函数定义、参数与返回值

> Class 20–21 掌握了条件分支与循环结构。本课系统学习函数：如何把重复逻辑封装成独立代码块，通过参数传入数据，并用 `return` 把结果交还给调用处继续处理。

## 本课目标

- 理解函数的作用（代码重用、结构清晰），掌握函数定义与调用语法。
- 区分无参函数、带参函数与带返回值函数的写法和适用场景。
- 理解 `return` 的双重作用：返回计算结果，并立即结束当前函数执行。
- 能用函数拆分完成最大值比较、三位数含 7 检测与三数折半计算案例。

## 一、什么是函数与基本定义

**函数**是被设计为执行特定任务的代码块。把常用操作封装成函数，有两个核心好处：**代码重用**（写一次、多处调用）与**结构清晰**（把大任务拆成小步骤）。

| 函数形态 | 特点 | 课堂示例 |
| --- | --- | --- |
| 无参函数 | 不接收外部数据，直接执行固定操作 | `hello()`、`welcome()` |
| 带参函数 | 通过形参接收调用处传入的实参 | `dosum(data1, data2)`、`bijiao(data1, data2)` |
| 带返回值函数 | 用 `return` 把结果交给调用处再加工 | `f(a)`、`bijiao1(data1, data2)`、`bijiao3(d1, d2, d3)` |

### 1. 无参函数

```js
function hello() {
  console.log("Hello, world!");
}
hello(); // 调用函数

function welcome() {
  alert("Welcome!");
}
```

### 2. 带参数的函数

定义函数时括号里的变量叫**形参**，调用时传入的具体值叫**实参**：

```js
function dosum(data1, data2) {
  let rst1 = 0;
  rst1 = data1 + data2;
  console.log(rst1);
}
dosum(10, 20); // 输出：30
```

在 `class22.html` 中，`get_max()` 读取两个输入框并转成数字，再传给 `bijiao(data1, data2)` 弹窗显示最大值：

```js
function get_max() {
  let a = Number(document.getElementById("sj1").value);
  let b = Number(document.getElementById("sj2").value);
  bijiao(a, b);
}

function bijiao(data1, data2) {
  if (data1 >= data2) {
    alert("最大值是" + data1);
  } else {
    alert("最大值是" + data2);
  }
}
```

---

## 二、函数的返回值 `return`

如果函数只用 `alert()` 或 `console.log()` 把结果显示出来，调用处就拿不到这个结果做进一步计算。加上 `return` 后，函数会把结果**交还给调用处**：

```js
function f(a) {
  return a + 1;
}
console.log(f(5)); // 6
```

对比 `class22.html` 中的 `bijiao()` 与 `bijiao1()`——想把最大值再除以 `2` 作为“真正的加分值”，就必须用 `return`：

```js
function get_num() {
  let a = Number(document.getElementById("sj1").value);
  let b = Number(document.getElementById("sj2").value);
  alert("真正的加分值是" + bijiao1(a, b) / 2);
}

function bijiao1(data1, data2) {
  if (data1 >= data2) {
    return data1;
  } else {
    return data2;
  }
}
```

- **`return` 的两条规则**：① 把后面的表达式值返回给调用者；② **立即结束函数执行**，`return` 之后的代码不会再运行。如果函数没有写 `return`（或只写空的 `return;`），返回值是 `undefined`。

---

## 三、课堂综合封装练习（`class22.html`）

### 1. 练习一：三位数检测（被 7 整除或包含数字 7）

把“输入校验”和“业务判断”拆成 `start_check()` 与 `check_seven(n)` 两个函数：

```js
function start_check() {
  let val = document.getElementById("num3").value.trim();
  let num = Number(val);
  if (val === "" || isNaN(num) || !Number.isInteger(num) || num < 100 || num > 999) {
    alert("请输入一个有效的三位数（100-999）！");
    return; // 校验失败，提前退出函数
  }
  check_seven(num);
}

function check_seven(n) {
  let isDivisible = (n % 7 === 0);
  let hasSeven = String(n).includes("7");
  if (isDivisible && hasSeven) {
    alert(n + " 既能被7整除，又包含数字7！");
  } else if (isDivisible) {
    alert("情况1：" + n + " 能够被7整除");
  } else if (hasSeven) {
    alert("情况2：" + n + " 数字中包含7");
  } else {
    alert("情况3：" + n + " 不属于以上任何情况");
  }
}
```

- `val === "" || isNaN(num)` 拦住空输入与非数字，`return;` 提前结束后续逻辑；`String(n).includes("7")` 将数字转字符串后判断是否含 `'7'`。

### 2. 练习二：三个数取最大值再除以 2

```js
function bijiao3(d1, d2, d3) {
  let max = d1;
  if (d2 > max) max = d2;
  if (d3 > max) max = d3;
  return max;
}
// 调用处：let finalData = bijiao3(n1, n2, n3) / 2;
```

“假设第一个数是最大值，再依次与后面比较替换”是求多个数最大值的经典模板，最后用 `return max` 交给 `get_three_half()` 做 `/ 2` 运算。

## 常见错误

1. 只定义了 `function hello() { ... }` 却忘记调用 `hello()`，导致代码不会执行。
2. 混淆 `console.log()` / `alert()` 与 `return`：在需要继续计算（如 `/ 2`）的函数里只写了 `alert()` 没写 `return`，调用处拿到 `undefined`，参与数学运算变成 `NaN`。
3. 在 `return` 语句后面还写了其他代码，误以为会被执行；实际上函数在 `return` 处就已经退出。
4. 在 `check_seven(n)` 中把“既能被 7 整除又包含 7”的判断放在后面，导致同时满足两个条件的数（如 `147`）被前面的单条件分支截走。

## 本课小结

函数通过 `function 名称(形参) { ... }` 封装可复用任务：无参函数完成固定动作，带参函数按输入执行，带 `return` 的函数把结果返回给调用方做二次加工，并可用裸 `return;` 在输入校验不通过时提前终止。

## 与前一课相连

Class 20–21 写出的分支与循环逻辑都直接散落在 `<script>` 里；本课用函数把它们模块化封装，为接下来学习四大内置对象（字符串、数组等）的方法调用打下基础。

## 自测题

1. 对比 `bijiao(a, b)` 与 `bijiao1(a, b)`，为什么 `bijiao1(a, b) / 2` 能算出加分值，而 `bijiao(a, b) / 2` 会得到 `NaN`？
2. `check_seven(147)` 和 `check_seven(140)` 分别会命中哪一条分支？
3. 函数中单独写一行 `return;` 有什么作用？

## 重点掌握

熟练写出无参、带参、带返回值三类函数，分清 `return` 与 `alert()` / `console.log()` 的区别，并能把页面读取校验与核心计算拆成协作函数。
