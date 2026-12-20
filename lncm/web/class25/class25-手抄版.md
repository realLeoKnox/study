# Class 25：Date 时间对象（手抄版）

## 一、创建 `Date` 对象 ★

```js
let d1 = new Date();                           // 当前本地时间
let d2 = new Date(1949, 9, 1, 16, 30, 50);     // 月份 0–11（9=10月，11=12月）
let d3 = new Date("2027-02-05 00:00:00");      // 字符串月份正常 1–12
```

★ 数字参数从后往前省略，最少传 2 个（年、月）；**只传 1 个数字会被当成毫秒数**（从 `1970-01-01` 算起）。

## 二、获取与设置方法 ★

| 获取 `get*` | 范围 / 说明 | 对应设置 `set*` |
| --- | --- | --- |
| `getFullYear()` | 四位年份 `yyyy` | `setFullYear(y[, m, d])` |
| `getMonth()` | 月份 **`0`–`11`**（显示需 `+1`） | `setMonth(m)` |
| `getDate()` | 几号 `1`–`31` | `setDate(d)` |
| `getDay()` | 星期 **`0`–`6`**（**0=周日**） | 无 `setDay()` |
| `getHours()` / `Minutes()` / `Seconds()` | `0`–`23` / `0`–`59` / `0`–`59` | `setHours` / `Minutes` / `Seconds` |
| `getMilliseconds()` | 毫秒 `0`–`999` | `setMilliseconds(ms)` |
| `getTime()` | 1970-01-01 至今的**毫秒时间戳** | `setTime(ms)` |

## 三、本地格式化方法

- `toLocaleDateString()`（仅年月日）　`toLocaleTimeString()`（仅时分秒）　`toLocaleString()`（完整日期时间）

## 四、实例：倒计时（时间戳差值 + `setInterval`）★

```js
let target = new Date("2027-02-05 0:00:00").getTime();
setInterval(function () {
  let diff = target - new Date().getTime();          // 毫秒差
  let d = Math.floor(diff / (1000 * 60 * 60 * 24));  // 天
  let h = Math.floor((diff / (1000 * 60 * 60)) % 24);// 时
  let m = Math.floor((diff / (1000 * 60)) % 60);     // 分
  let s = Math.floor((diff / 1000) % 60);            // 秒
  document.getElementById("time").innerText = `${d}天${h}时${m}分${s}秒`;
}, 1000);
```

★ 易错：`getDate` 是几号、`getDay` 是星期；月份从 0 计、周日是 0；`set*` 直接修改原对象。
