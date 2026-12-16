# Class 23：String 字符串对象（手抄版）

> 基础语法结束，进入四大内置对象；本课学习 `String` 字符串。

## 一、基础与 `length` 属性 ★

- `typeof "hello"` → `"string"`（小写）。
- `str.length`：字符个数（中英文、空格各算 1 个），**是属性不加 `()`**。

## 二、十大常用方法（均不改原字符串）★

| 方法 | 作用 | 关键要点 / 示例（`s = "好好学习 天天向上"`） |
| --- | --- | --- |
| `charAt(i)` | 取索引 `i` 处字符 | 越界或 `<0` 得 `""`；`s.charAt(3)` → `"习"` |
| `indexOf(sub)` | 从前往后找位置 | 找不到返回 **`-1`**；`s.indexOf("好")` → `0` |
| `lastIndexOf(sub)` | 从后往前找位置 | 找不到返回 **`-1`**；`s.lastIndexOf("好")` → `1` |
| `concat(...)` | 拼接字符串 | 等价 `+`；`s.concat(":欢迎您")` |
| `split(sep, n)` | 按分隔符拆成**数组** | `"a b c".split(" ")[2]` → `"c"` |
| `slice(start, end)` | 截取片段 | **留头不留尾**；`s.slice(2, 6)` → `"学习 天"` |
| `replace(a, b)` | 替换匹配内容 | 默认只换第一个匹配项 |
| `toUpperCase()` | 英文转大写 | `"Hi".toUpperCase()` → `"HI"` |
| `toLowerCase()` | 英文转小写 | `"Hi".toLowerCase()` → `"hi"` |
| `trim()` | 去**两端**空白符 | 不删中间空格；`" a b ".trim()` → `"a b"` |

## 三、敏感词高亮案例

```js
let rst = str.replace("好好", '<b style="color: red">好好</b>');
document.getElementById("rst").innerHTML = rst; // 需解析标签用 innerHTML
```

★ 易错：`indexOf` 判存在必须写 `!== -1`（索引 `0` 是假值但表示找到了）；方法返回值要重新接收。

**两课串联：**Class 22 学会自定义函数；Class 23 开始调用内置 `String` 方法，下一课学习 `Array` 数组对象。
