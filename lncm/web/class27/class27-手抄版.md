# Class 27：window 对象——定时器与超时器（手抄版）

> `window` 定时控制：时间单位均为**毫秒**（`1000` ms = `1` s），传函数名**不加括号 `()`**。

## 一、定时器 vs 超时器 ★

| 对比项 | 定时器 `setInterval` | 超时器 `setTimeout` |
| --- | --- | --- |
| 执行方式 | 每隔指定毫秒**重复执行** | 延迟指定毫秒后**只执行 1 次** |
| 取消方法 | `clearInterval(id)` | `clearTimeout(id)` |
| 常用场景 | 动态时钟、倒计时、轮播 | 延迟欢迎弹窗、定时跳转 |

- 两种回调写法：`setInterval(function(){ ... }, 1000)` 或 `setInterval(clock, 1000)`。

## 二、动态时钟（暂停 / 继续 + 防叠加）★

```js
function pause() { clearInterval(s1); }
function start() {
  clearInterval(s1);              // 先清旧定时器，防连点叠加！
  s1 = setInterval(clock, 1000);  // 只写函数名 clock，不加 ()
}
function clock() {
  let now = new Date();
  document.getElementById("shizhong").innerText = now.toLocaleString();
}
let s1 = setInterval(clock, 1000);
```

- 超时器示例：`setTimeout(function () { alert("欢迎!"); }, 2000);`（2 秒后弹一次）。

## 三、数组统计综合回顾（总分 / 均分 / 最值）★

```js
let arr = [87, 66, 53, 92, 71, 36, 8, 19, 98, 41];
let sum = 0, max = arr[0], min = arr[0];
for (let i = 0; i < arr.length; i++) {
  sum += arr[i];
  if (arr[i] > max) max = arr[i];
  if (arr[i] < min) min = arr[i];
}
let avg = Math.round(sum / arr.length); // sum=571, avg=57, max=98, min=8
```

★ 易错：① `setInterval(clock(), 1000)` 加括号会立即执行且失效；② `s1` 要定义在函数外，重启前先 `clearInterval(s1)`；③ 求最小值初值必须取 `arr[0]` 不能取 `0`。
