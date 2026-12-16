# Class 24：JavaScript 内置对象——Array 数组与常用方法

> Class 23 学习了四大内置对象中的 `String`。本课进入第二个核心对象 `Array` 数组：学习创建方式、基本读写与长度控制、`for` 循环遍历，以及 10 组高频数组方法（重点区分是否改变原数组）。

## 本课目标

- 掌握数组的两种创建方式（字面量与 `new Array()`）以及对象数组的写法。
- 熟练读写数组元素、获取与修改 `length`，并用 `for` 循环遍历数组。
- 掌握 `concat`、`join`、`pop`/`push`、`shift`/`unshift`、`reverse`、`slice`、`splice`、`sort`、`indexOf`/`lastIndexOf` 等方法。
- 分清哪些方法会**改变原数组**、哪些返回新结果，掌握 `sort()` 数字排序写法。

## 一、数组概念与创建方式

**数组**是一个有序的数据集合，通过数组名和从 `0` 开始的索引访问；同一数组可存放数字、字符串、`undefined`、函数返回值甚至对象：

```js
let arr1 = [1, 2, 3];
let arr2 = [1, "hi", undefined];
let arr4 = [
  { name: "wanggang", age: 18, tuanfou: true },
  { name: "ligang",   age: 18, tuanfou: true },
  { name: "zhonggang", age: 18, tuanfou: true }
];
```

### 两种创建方法

```js
// 1. 字面量方法（最常用、推荐）
let a = [1, 2, 5];

// 2. 对象构造函数方法（注意拼写是 Array）
let b = new Array(1, 2, 5);
```

> 提示：`new Array(5)` 只传单个正整数时，创建的不是 `[5]`，而是长度为 `5` 的空数组；日常练习优先使用字面量 `[]`。

---

## 二、数组基本使用与 `for` 循环遍历

### 1. 四项基本操作（读写元素与长度）

```js
let a = [1, 2, 5];
// 1) 获取指定位置的值（索引从 0 开始）
a[0];        // 1
a[1];        // 2
a[2];        // 5（原草稿误标成 a[2]//2, a[3]//5，注意最后一项索引是 length - 1）
a[3];        // undefined

// 2) 获取数组长度
a.length;    // 3（也可写 a["length"]）

// 3) 设置/追加指定位置的值
a[0] = 9;    // [9, 2, 5]
a[2] = 99;   // [9, 2, 99]
a[3] = 999;  // [9, 2, 99, 999]（越界赋值会自动扩容）

// 4) 修改 length
a.length = 6; // 变大：末尾增加 empty 空槽
a.length = 2; // 变小：从末尾截断删除元素 → [9, 2]
```

### 2. 用 `for` 循环遍历数组

遍历就是依次取出并处理数组中的每个元素：

```js
let arr = ["pingan", "leo", "robin"];
for (let i = 0; i < arr.length; i++) {
  console.log(`第${i}个元素是:${arr[i]}`); // 注意模板字符串用反引号 ` 和 ${}
}
// 第0个元素是:pingan
// 第1个元素是:leo
// 第2个元素是:robin
```

在 `class24.html` 中，还用 `for` 循环给成绩数组 `num_arr` 统一加 5 分：`for (let i = 0; i < num_arr.length; i++) { num_arr[i] += 5; }`。

---

## 三、常用数组方法（按是否改变原数组分类）

### 1. 不改变原数组的方法

| 方法 | 作用 | 返回值 | 示例与结果 |
| --- | --- | --- | --- |
| `concat(a1, ...)` | 合并多个数组或元素 | 合并后的**新数组** | `[1,2].concat([9,99])` → `[1,2,9,99]` |
| `join(sep)` | 用分隔符拼接所有元素 | **字符串**（默认 `,`） | `["a","b"].join("/")` → `"a/b"` |
| `slice(start, end)` | 截取片段（留头不留尾） | **新数组**（支持负索引） | `[1,2,3,5,6].slice(2, 3)` → `[3]` |
| `indexOf(ele, start)` | 从前往后找元素位置 | 首次索引，找不到 `-1` | `[1,2,3,2,1].indexOf(2)` → `1` |
| `lastIndexOf(ele, start)` | 从后往前找元素位置 | 末次索引，找不到 `-1` | `[1,2,3,2,1].lastIndexOf(2)` → `3` |

```js
let arr = ["pingan", "leo", "robin"];
arr.join();     // "pingan,leo,robin"（默认英文逗号）
arr.join("");   // "pinganleorobin"
arr.join(".");  // "pingan.leo.robin"

let nums = [1, 2, 3, 5, 6];
nums.slice(2);    // [3, 5, 6]（省略 end 截取到末尾）
nums.slice(2, 3); // [3]（不含索引 3）
```

### 2. 改变原数组的方法（原地修改）

| 方法 | 操作位置 / 作用 | 返回值 | 记忆口诀 |
| --- | --- | --- | --- |
| `pop()` | 删除末尾 1 个元素 | **被删除的元素** | 尾删 |
| `push(x, ...)` | 向末尾添加 1 或多个元素 | **新数组长度** | 尾添 |
| `shift()` | 删除头部 1 个元素 | **被删除的元素** | 头删 |
| `unshift(x, ...)` | 向头部添加 1 或多个元素 | **新数组长度** | 头添 |
| `reverse()` | 反转数组元素顺序 | 反转后的原数组 | 倒序 |
| `splice(idx, num, ...)` | 删除并/或插入元素 | **被删元素组成的新数组** | 万能增删改 |
| `sort([compareFn])` | 按规则排序 | 排序后的原数组 | 默认按编码排 |

```js
// 尾部操作：pop / push
let a1 = ["pingan", "leo"];
let del1 = a1.pop();                  // del1 = "leo"，a1 = ["pingan"]
let len1 = a1.push("robin", "hi");    // len1 = 3，a1 = ["pingan", "robin", "hi"]

// 头部操作：shift / unshift
let a2 = ["pingan", "leo"];
let del2 = a2.shift();                // del2 = "pingan"，a2 = ["leo"]
let len2 = a2.unshift("robin", "hi"); // len2 = 3，a2 = ["robin", "hi", "leo"]

// reverse / splice
let r = [1, 2, 3, 4];
r.reverse();                          // [4, 3, 2, 1]

let sp = [10, 20, 30, 40];
sp.splice(1, 2, 77, 66);              // 从索引 1 删 2 项并插入 77, 66 → sp = [10, 77, 66, 40]
```

### 重点易错：`sort()` 排序与 `indexOf()` 起始位

```js
// 1) sort() 默认按字符串 Unicode 编码排序！
["Banana", "Orange", "Apple", "Mango"].sort(); // ["Apple", "Banana", "Mango", "Orange"]
[10, 2, 1].sort();                             // [1, 10, 2]（数字直接 sort 会出错！）
[10, 2, 1].sort((a, b) => a - b);              // [1, 2, 10]（数字升序标准写法）
// 中文按拼音排序：arr.sort((a, b) => a.localeCompare(b, "zh"))

// 2) indexOf / lastIndexOf 可指定查找起始索引
let seq = [1, 2, 3, 2, 1];
seq.indexOf(2, 2); // 3（从索引 2 开始向后找，跳过索引 1）
seq.indexOf(9);    // -1（找不到）
```

> **代码回看提醒**：课堂文件 `class24.html` 中有几处修改的是 `num_arr`（如 `num_arr[3] = 99`、`num_arr.length = 5`）但随后的 `console.log` 打印的是 `name_arr`，以及 `num_arr[8]` 越界输出 `undefined`，复盘控制台输出时注意对应变量名。

## 常见错误

1. 把 `new Array()` 拼成 `new Arry()`，或把索引从 `1` 开始数（如把 `[1, 2, 5]` 的 `2` 当成 `a[2]`）。
2. 模板字符串漏用反引号（键盘左上角）或把 `${i}` 错写成 `$[i]`，导致变量没有插值而是原样打印。
3. 误以为 `push()` / `unshift()` 返回修改后的数组；它们实际返回的是**新的数组长度**。
4. 直接对数字数组调用 `arr.sort()` 而不传比较函数 `(a, b) => a - b`，导致 `10` 排在 `2` 前面。
5. 混淆 `slice()`（**不改原数组**，截取片段）与 `splice()`（**改变原数组**，删除/插入元素）。
6. 忘记 `join()` 不传参数时默认用英文逗号 `,` 连接，想无缝拼接必须传空字符串 `join("")`。

## 本课小结

数组通过字面量 `[]` 创建、通过 `0..length-1` 索引和 `for` 循环操作；常用方法按“是否改变原数组”分为两阵营：`concat`/`join`/`slice`/`indexOf`/`lastIndexOf` 不改原数组，`pop`/`push`/`shift`/`unshift`/`reverse`/`splice`/`sort` 会原地修改原数组。

## 与前一课相连

Class 23 学习的 `String` 与本课的 `Array` 共享许多同名高频方法（`length`、`concat`、`slice`、`indexOf`、`lastIndexOf`），而且 `String.split()` 和 `Array.join()` 恰好互为逆操作（字符串 ⇄ 数组）。

## 自测题

1. 执行 `let arr = ["a", "b"]; let x = arr.push("c", "d");` 后，`x` 和 `arr` 分别是什么？
2. 为什么 `[10, 2, 1].sort()` 的结果是 `[1, 10, 2]`？改成升序与降序分别怎么写？
3. `slice(1, 3)` 和 `splice(1, 3)` 在参数含义、返回值和是否修改原数组上有什么区别？
4. 如何把字符串 `"a-b-c"` 先拆成数组再倒序拼回 `"c/b/a"`？

## 重点掌握

熟记两类数组方法（改原数组 vs 不改原数组）的返回值与操作位置，能手写 `for` 遍历、`splice` 增删改以及 `sort((a, b) => a - b)` 数字排序。
