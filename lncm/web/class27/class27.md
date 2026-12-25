# Class 27：window 对象——定时器、超时器与数组统计综合

> 前四课（Class 23–26）学完了 `String`、`Array`、`Date`、`Math` 四大内置对象。本课进入浏览器宿主对象 **`window` 对象**，掌握**定时器**（`setInterval` / `clearInterval`）与**超时器**（`setTimeout` / `clearTimeout`）的用法和防叠加技巧，并结合课堂代码完成动态时钟与数组统计综合复习。

## 本课目标

- 掌握定时器 `setInterval()` 与 `clearInterval()` 的语法、返回值（ID）与两种回调写法。
- 能独立实现可暂停、可继续的网页动态时钟，理解重启前先 `clearInterval` 防叠加的原理。
- 掌握超时器 `setTimeout()` 与 `clearTimeout()` 的单次延时执行特点，能与定时器准确区分。
- 巩固数组遍历求总分、平均分（`Math.round`）、最高分与最低分的综合编程套路。

## 一、定时器：`setInterval()` 与 `clearInterval()`

定时器用于**每隔指定毫秒数重复执行一次代码**（`1000` 毫秒 = `1` 秒），属于 `window` 对象的方法，调用时可省略 `window.`。

### 1. 基本语法与两种回调写法

```js
// 返回一个定时器编号（ID），用于后续清除
let timerId = setInterval(回调函数, 时间间隔毫秒);
clearInterval(timerId); // 停止指定编号的定时器

// 写法一：直接传入匿名函数（每 2 秒执行一次）
setInterval(function () {
  alert("提示信息来了！");
}, 2000);

// 写法二：传入已有函数名（注意：函数名后不加括号！）
setInterval(alertMes, 2000);
```

> **必记坑点**：写 `setInterval(clock, 1000)` 是把函数交给定时器每秒调用；若误写成 `setInterval(clock(), 1000)`，会**立刻执行一次** `clock()`，并把它的返回值（通常是 `undefined`）传给定时器，定时刷新会直接失效。

### 2. 基础控制示例：开始提示与停止提示

```html
<input type="button" value="开始提示" onclick="start()">
<input type="button" value="停止提示" onclick="stop()">
<script>
  let s1; // 定义在函数外部，让 start 和 stop 都能访问
  function start() {
    s1 = setInterval(function () {
      alert("提示信息来了！");
    }, 1000);
  }
  function stop() {
    clearInterval(s1);
  }
</script>
```

### 3. 课堂实训：网页动态时钟（暂停 / 继续与防叠加）

**方式 A（课件手动拼接年月日时分秒）**：结合 `Date` 方法拼接中文格式并写入 `innerHTML`。

```js
function shizhong() {
  let today = new Date();
  let y = today.getFullYear();
  let m = today.getMonth() + 1; // 月份 0-11，显示必 +1
  let d = today.getDate();
  let h = today.getHours();
  let mi = today.getMinutes();
  let s = today.getSeconds();
  let txt = y + "年" + m + "月" + d + "日 " + h + ":" + mi + ":" + s;
  document.getElementById("date").innerHTML = txt;
}
setInterval(shizhong, 1000);
```

**方式 B（`class27.html` 完整可暂停/继续版）**：使用 `toLocaleString()` 简化格式化，并在重新启动前**先清除旧定时器**。

```html
<p id="shizhong"></p>
<p>
  <input type="button" value="暂停" onclick="pause()">
  <input type="button" value="继续" onclick="start()">
</p>
<script>
  function pause() {
    clearInterval(s1);
  }
  function start() {
    clearInterval(s1); // 关键：先清旧定时器，防连点叠加
    s1 = setInterval(clock, 1000);
  }
  function clock() {
    let now = new Date();
    document.getElementById("shizhong").innerText = now.toLocaleString();
  }
  let s1 = setInterval(clock, 1000);
</script>
```

- **为什么要先 `clearInterval(s1)` 再重新开启？** 如果用户在时钟运行时连续点击多次「继续」，不先清除就会同时启动多个定时器，而 `s1` 只保留最后一个 ID，之前启动的定时器再也停不掉。

---

## 二、超时器：`setTimeout()` 与 `clearTimeout()`

超时器用于在**指定的毫秒数之后延迟执行一次函数**（只触发 **1 次**，不会重复）。

```js
// 2 秒后弹出一次“欢迎!”，随后自动结束
let t1 = setTimeout(function () {
  alert("欢迎!");
}, 2000);

// 若在 2 秒到达前取消，可执行：
clearTimeout(t1);
```

### 定时器与超时器核心对比

| 对比维度 | 定时器 setInterval | 超时器 setTimeout |
| --- | --- | --- |
| 执行次数 | 按时间间隔**循环重复执行** | 延迟到点后**仅执行 1 次** |
| 取消方法 | `clearInterval(id)` | `clearTimeout(id)` |
| 单位 | 毫秒（`1000` ms = `1` s） | 毫秒（`1000` ms = `1` s） |
| 典型场景 | 动态时钟、倒计时刷新、轮播图 | 延迟欢迎弹窗、定时跳转、防抖延时 |

---

## 三、课堂综合回顾：数组总分、平均分与最值

本课后半段（`class27.html`）结合 `Array`、`for` 循环与 `Math.round()`，串联复习了期末高频的数组统计写法：

```js
let score_arr = [87, 66, 53, 92, 71, 36, 8, 19, 98, 41];

// 1. 求总分与四舍五入平均分
let sum = 0;
for (let i = 0; i < score_arr.length; i++) {
  sum += score_arr[i];
}
console.log("总分：" + sum); // 571
console.log("平均分：" + Math.round(sum / score_arr.length)); // 57

// 2. 求最高分（非负成绩可初值 0，更通用写法为 score_arr[0]）
let bz = 0;
for (let i = 0; i < score_arr.length; i++) {
  if (score_arr[i] > bz) bz = score_arr[i];
}
console.log("最高分：" + bz); // 98

// 3. 求最低分（初值必须取首元素 score_arr[0]，不能取 0！）
let zd = score_arr[0];
for (let i = 1; i < score_arr.length; i++) {
  if (score_arr[i] < zd) zd = score_arr[i];
}
console.log("最低分：" + zd); // 8
```

> **求最小值初值要点**：如果把最低分初值错写成 `let zd = 0`，由于数组所有成绩都大于 `0`，`score_arr[i] < zd` 永远为 `false`，最终会错输出 `0`。**无论求最大还是最小，初始化为 `arr[0]` 并从 `i = 1` 开始比较最稳妥**（负数数组也完全适用）。

## 常见错误

1. 把 `setInterval(clock, 1000)` 错写成 `setInterval(clock(), 1000)`，导致函数立刻执行一次且不再定时触发。
2. 重复点击「开始/继续」按钮前没有先调用 `clearInterval(s1)`，造成多个定时器叠加、点击「暂停」关不掉。
3. 把 `let s1` 声明在 `start()` 函数内部（局部变量），导致 `stop()` 函数里找不到 `s1` 报错 `ReferenceError`。
4. 混淆时间单位，把 2 秒写成 `2` 而不是 `2000`（毫秒）。
5. 混淆 `setInterval`（循环执行）与 `setTimeout`（只执行一次），或把 `clearInterval` 与 `clearTimeout` 混用。
6. 数组求最低分时把初始值写成 `0` 而不是 `arr[0]`，导致结果恒为 `0`。

## 本课小结

`window` 对象的定时器 `setInterval(fn, ms)` 用于周期循环执行（配 `clearInterval(id)` 停止，重启前先清旧 ID 防叠加），超时器 `setTimeout(fn, ms)` 用于延迟单次执行（配 `clearTimeout(id)` 取消）；二者传已有函数时均只写函数名不加括号。数组统计求最值应优先用 `arr[0]` 作初值。

## 与前一课相连

本课把 Class 24（`Array` 遍历）、Class 25（`Date` 动态时间）与 Class 26（`Math.round` 取整）全部融进了动态时钟与成绩统计两个综合练习里，也补齐了 Class 25 倒计时想要每秒自动刷新所需的 `setInterval()` 能力。

## 自测题

1. `setInterval(clock, 1000)` 与 `setInterval(clock(), 1000)` 在执行效果上有什么区别？
2. 为什么在动态时钟的 `start()` 函数里要先写 `clearInterval(s1)`，再写 `s1 = setInterval(clock, 1000)`？
3. 若数组为 `[87, 66, 53, 92, 71, 36, 8, 19, 98, 41]`，求总分、四舍五入平均分与最低分时，最低分变量为什么不能初始化为 `0`？

## 重点掌握

记住 `setInterval` / `clearInterval` 与 `setTimeout` / `clearTimeout` 的区别、回调传函数名不加括号、重启前先清除防叠加，以及数组求和/平均/最值（初值 `arr[0]`）的标准循环模板。
