# Class 23：JavaScript 内置对象——String 字符串

> 基础语法（变量、运算符、分支、循环、函数）已告一段落。从本课起进入 JavaScript 的**四大内置对象**，首先系统学习 `String` 字符串对象的属性与 10 个高频方法。

## 本课目标

- 理解字符串 `length` 属性的作用与计数方式。
- 掌握 `charAt`、`indexOf`、`lastIndexOf`、`concat`、`split`、`slice`、`replace`、`toUpperCase`、`toLowerCase`、`trim` 十个常用方法。
- 理解字符串**不可变性**（方法返回新值，不改原字符串）与 `slice` 的“留头不留尾”规则。
- 能结合 `replace()` 与 `innerHTML` 完成敏感词标红展示案例。

## 一、字符串基础与 `length` 属性

```js
let a = "hello";   // 单引号、双引号均可
typeof a;          // "string"（注意实际返回值是小写 "string"）
```

> **口径提示**：虽然课堂笔记把 `String` 归在四大对象下讲，但字面量 `'hello'` 用 `typeof` 检测返回的是小写 `"string"`；在它上面调用 `.length` 或方法时，JS 引擎会自动临时包装为 `String` 对象。

### `length` 属性

`str.length` 表示字符串中**字符的个数**（中文、英文、数字、空格和标点都各算 1 个字符）。注意 `length` 是**属性**，后面**不加括号 `()`**。

```js
let s = "好好学习 天天向上";
console.log(s.length); // 9（含中间 1 个空格）
```

---

## 二、`String` 对象十大核心方法

以下示例均以课堂测试字符串 `let str = "好好学习 天天向上";` 或英文句子为例：

| 方法 | 作用 | 核心规则 / 返回值 | 示例与结果 |
| --- | --- | --- | --- |
| `charAt(index)` | 按索引取单个字符 | 索引从 `0` 起；`< 0` 或越界返回 `""`；不传默认 `0` | `str.charAt(3)` → `"习"` |
| `indexOf(sub)` | 从前往后找首次位置 | 返回首次出现的索引；**找不到返回 `-1`** | `str.indexOf("好")` → `0` |
| `lastIndexOf(sub)` | 从后往前找末次位置 | 返回最后一次出现的索引；**找不到返回 `-1`** | `str.lastIndexOf("好")` → `1` |
| `concat(s1, ...)` | 连接多个字符串 | 接收任意个参数，返回新字符串（等价 `+`） | `str.concat(":欢迎您")` |
| `split(sep, limit)` | 按分隔符拆成数组 | 返回**字符串数组**；`limit` 可选，限制份数 | `"a b c".split(" ")[2]` → `"c"` |
| `slice(start, end)` | 截取字符串片段 | **留头不留尾** `[start, end)`，支持负索引 | `str.slice(2, 6)` → `"学习 天"` |
| `replace(old, new)` | 替换指定内容 | 默认**只替换第一个**匹配项，返回新字符串 | 见下方敏感词案例 |
| `toUpperCase()` | 转为全大写 | 仅转换英文字母，返回新字符串 | `"Hello".toUpperCase()` → `"HELLO"` |
| `toLowerCase()` | 转为全小写 | 仅转换英文字母，返回新字符串 | `"Hello".toLowerCase()` → `"hello"` |
| `trim()` | 去除两端空白符 | 只删首尾空格/换行，**保留中间空格** | `"  hi  ".trim()` → `"hi"` |

### 重点方法细节补充

1. **`split(separator[, limit])`**：接收最多两个**参数**（分隔符与可选的最大返回项数）。如果传 `""`（空字符串），会把每个字符拆成单独一项。
2. **`slice(start[, end])`**：只传 `start` 时一直截取到末尾；传 `start` 和 `end` 时包含 `start`、**不包含 `end`**（如 `slice(2, 6)` 取索引 `2, 3, 4, 5` 共 4 个字符）。
3. **不修改原字符串**：上述所有方法都不会改动原来的 `str`，必须用变量接收返回值或直接输出。

---

## 三、课堂实例：`class23.html` 与敏感词高亮

`class23.html` 通过 1 个输入框 `<input id="str">`、1 个结果位 `<span id="rst"></span>` 和 11 个按钮逐一演示了 `length` 与全部 10 个方法，其中**敏感词高亮**最典型：

```html
<p>请输入信息:<input type="text" id="str"> <span id="rst"></span></p>
<p><input type="button" value="展示敏感词" onclick="get_mgc()"></p>
```

```js
function get_mgc() {
  let str = document.getElementById("str").value;
  let mgc = "好好";
  let rst = str.replace(mgc, '<b style="color: red">' + mgc + "</b>");
  document.getElementById("rst").innerHTML = rst;
}
```

- `str.replace(mgc, ...)` 把匹配到的 `"好好"` 包进带红色样式的 `<b>` 标签中。
- 写入页面时用的是 **`innerHTML`**（会解析 HTML 标签并渲染红色加粗）；如果换成 Class 17 见过的 `innerText`，标签代码会原样显示成纯文字而不会变红。

## 常见错误

1. 把 `str.length` 错写成方法调用 `str.length()`，导致运行时报错 `TypeError`。
2. 忘记 `slice(2, 6)` 是**留头不留尾**，误以为会包含索引 `6` 上的字符。
3. 忘记 `indexOf()` / `lastIndexOf()` 找不到时返回 **`-1`**（非 `0` 或 `false`）；索引 `0` 表示开头找到！
4. 以为 `str.trim()` 或 `str.toUpperCase()` 会直接修改原变量 `str`；实际必须写 `str = str.trim()` 才会更新原变量。
5. 以为 `trim()` 会删掉字符串中间的空格；它只删除首尾两侧的空白符。
6. 高亮 HTML 标签时错用 `innerText` 而不是 `innerHTML`，导致页面直接打出 `<b style=...>` 源码。

## 本课小结

`String` 用 `length` 查长度，用 `charAt` / `indexOf` / `lastIndexOf` 定位，用 `concat` / `split` / `slice` / `replace` 拼接拆分截取替换，用 `toUpperCase` / `toLowerCase` / `trim` 规范格式；所有方法都不修改原字符串。

## 与前一课相连

Class 22 学会了自己封装函数；本课开始直接调用 JS 内置对象（`String`）现成的方法来处理用户输入，下一课进入第二个高频内置对象——`Array` 数组。

## 自测题

1. 设 `let s = "好好学习 天天向上";`，写出 `s.length`、`s.charAt(3)`、`s.indexOf("好")`、`s.lastIndexOf("好")`、`s.slice(2, 6)` 的值。
2. 为什么判断字符串里“有没有包含某字”时要写 `str.indexOf("好") !== -1`，而不是 `if (str.indexOf("好"))`？
3. `"  a b  ".trim()` 的结果是什么？中间的空格会被删掉吗？

## 重点掌握

记住 `length`（无括号）与 10 个 `String` 方法的名称、参数和返回值特征，尤其熟练 `indexOf` 判 `-1`、`slice` 留头不留尾、`split` 返回数组和 `replace` + `innerHTML` 高亮写法。
