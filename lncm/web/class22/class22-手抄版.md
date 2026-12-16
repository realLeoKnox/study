# Class 22：函数定义、参数与返回值（手抄版）

## 一、函数的作用与三种形态 ★

函数是执行特定任务的代码块，优点：**代码重用、结构清晰**。

| 形态 | 示例 | 说明 |
| --- | --- | --- |
| 无参函数 | `function hello() { console.log("Hi"); }` | 执行固定任务 |
| 带参函数 | `function dosum(a, b) { console.log(a + b); }` | 形参接数据，实参传值 |
| 带返回值 | `function f(a) { return a + 1; }` | 把结果交还调用处 |

## 二、`return` 的两个核心作用 ★

```js
function bijiao1(d1, d2) {
  return d1 >= d2 ? d1 : d2;
}
alert("加分值：" + bijiao1(a, b) / 2); // 拿到返回值继续运算
```

1. **返回结果**：给调用处做二次加工；不写 `return` 默认返回 `undefined`。
2. **立即结束函数**：输入校验失败时可用 `return;` 提前退出。

★ `alert()` / `console.log()` 只是显示，**不能代替 `return`**；无返回值函数拿去 `/ 2` 会得到 `NaN`。

## 三、课堂两个封装模板

- **三位数判 7**：`n % 7 === 0`（整除）与 `String(n).includes("7")`（含 7），**两者同时满足的分支必须放最前面**（如 `147`）。
- **三数求最大值再折半**：

```js
function bijiao3(d1, d2, d3) {
  let max = d1;
  if (d2 > max) max = d2;
  if (d3 > max) max = d3;
  return max;
}
```

**两课串联：**Class 20–21 学完分支与循环；Class 22 用函数封装逻辑，下一课开始学习四大内置对象（先学 `String`）。
