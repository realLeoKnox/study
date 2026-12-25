# Class 27：Java 集合框架入门（Collection 与 Map）

> 第 26 课我们刚学完包装类（`Integer` 等）与 `Object` 的 `hashCode()`、`equals()` 方法，今天这节课就把它们全部串联起来——正式进入 Java 开发中使用频率最高的工具箱：**集合框架（Java Collections Framework）**。本课从“逛超市存商品”的生活场景出发，梳理 `Collection`（`List`、`Set`、`Queue`）与 `Map` 两大分支，重点拿下 `ArrayList`、`LinkedList`、`HashSet` 和 `HashMap` 四大核心容器（课堂日期：2026-12-25 08:33–09:45 Asia/Shanghai）。

## 本课目标

- 理解为什么有了数组还需要集合，说清数组的四大局限与集合的三大优势。
- 看懂 Java 集合框架全景图：区分单列集合 `Collection` 与双列集合 `Map`。
- 掌握 `List`（有序、可重复、有下标）的两大实现类：`ArrayList` 与 `LinkedList` 的底层结构、常用方法与性能差异。
- 掌握 `Set`（无序、不可重复）与 `HashSet` 的去重原理（关联第 26 课 `hashCode()` 与 `equals()`）。
- 掌握 `Map`（键值对映射）与 `HashMap` 的增删改查及常见遍历方式。

---

## 一、为什么需要集合：从“逛超市存商品”说起

### 1. 三种存法的生活对比

假设你在超市购物，要把买到的商品存进程序里，有三种做法：

| 方案 | 代码示例 | 生活类比 | 适用场景与局限 |
| --- | --- | --- | --- |
| 单个变量 | `String item1 = "牛奶";` | 一次只拿一件商品 | 买 50 样东西就得定义 50 个变量，无法批量管理 |
| 数组 | `String[] items = new String[10];` | 固定 10 格的储物柜 | 格子数创建时写死：放不满浪费，不够放又装不下 |
| 集合 | `ArrayList<String> cart = new ArrayList<>();` | **智能购物车** | 想加就加、想删就删，容量自动伸缩，还自带现成方法 |

### 2. 数组的“四个烦恼”，集合来解

回顾之前学过的数组，它有四个明显短板：

1. **长度固定**：`new int[5]` 一旦创建就不能变长，想扩容只能自己新建一个更大的数组再调用 `System.arraycopy()`（第 26 课刚学过）手动复制。
2. **类型单一**：普通数组只能放同一类型的数据（除非声明为 `Object[]`，但取出时又要强转）。
3. **功能简单**：数组除了一个 `.length` 属性和下标 `[i]` 访问，没有任何现成的“插入、删除、判重、查找”方法。
4. **增删不便**：想在数组中间插入或删除一个元素，必须自己写循环把后面的元素逐个往后挪或往前挪。

> **一句话记住**：数组像**固定格数的储物柜**，集合像**会自己长大的智能收纳箱**（位于 `java.util` 包下）。集合里装的都是对象——如果存 `int` 等基本类型，要写包装类如 `ArrayList<Integer>`，存入时会自动装箱（第 26 课知识串联）。

---

## 二、Java 集合框架全景：两大分支

Java 集合框架虽然类很多，但抓住主干其实只有**两大体系**：

```text
Java 集合框架 (java.util)
 ├── Collection（单列集合：一次存“一个个独立元素”）
 │    ├── List（列表：有序、可重复、有下标）
 │    │    ├── ArrayList   [★ 本课重点：底层连续数组]
 │    │    ├── LinkedList  [★ 本课重点：底层双向链表]
 │    │    └── Vector / Stack（了解：早期线程安全类，已较少使用）
 │    ├── Set（集：无序、不可重复、无下标）
 │    │    ├── HashSet     [★ 本课重点：哈希表，去重极快]
 │    │    ├── LinkedHashSet（了解：保留插入顺序的 HashSet）
 │    │    └── TreeSet     （SortedSet → NavigableSet：可按规则排序）
 │    └── Queue / Deque（队列 / 双端队列：先进先出 FIFO）
 │         ├── PriorityQueue（优先队列）
 │         ├── ArrayDeque  （数组双端队列）
 │         └── LinkedList  （同时实现了 List 和 Deque）
 │
 └── Map（双列集合：独立体系，一次存“一对键值对 Key → Value”）
      ├── HashMap          [★ 本课重点：键唯一、值可重复]
      ├── LinkedHashMap    （了解：保留插入顺序）
      ├── TreeMap          （SortedMap → NavigableMap：按键排序）
      └── Hashtable / Properties（了解：历史遗留类，Properties 常用于配置文件）
```

> **怎么读这张全景图？**
> 记住一句话：**接口规定“能做什么”，实现类决定“怎么做”**（第 19 课接口思想的应用）。先按业务特性选接口（要不要重复？要不要有序？是不是键值对？），再按性能需求选实现类。

### `Collection` 三个子接口的性格对比

| 子接口 | 核心特征 | 是否有下标 | 生活类比 | 典型场景 |
| --- | --- | --- | --- | --- |
| `List` | **有序、可重复** | 有（从 `0` 开始） | 排队点名册、购物车清单 | 商品列表、聊天记录、成绩单 |
| `Set` | **无序、不可重复** | 无 | 班级花名册、抽奖箱 | 唯一用户名、去重统计、标签集合 |
| `Queue` | **先进先出（FIFO）** | 无（只操作队头/队尾） | 食堂排队打饭 | 消息队列、任务调度缓冲 |

> **注意**：`Collection` 接口继承自 `Iterable`（可迭代根接口），这意味着所有 `List`、`Set`、`Queue` 都支持用增强 `for` 循环（`for-each`）遍历；而 `Map` 是独立体系，不继承 `Collection`。

---

## 三、`List` 接口：有序、可重复的“点名册”

“有序”指**存入顺序和取出顺序一致**（按放入的先后排好队），因此 `List` 支持按**下标**精确操作——这是它区别于 `Set` 最鲜明的特征。

### 1. `List` 常用方法速查

| 方法签名 | 作用 | 说明 |
| --- | --- | --- |
| `add(E e)` | 在列表末尾追加元素 | 泛型 `E` 决定允许存入的元素类型 |
| `add(int index, E e)` | 在指定下标插入元素 | 该位置及之后的元素整体后移一位 |
| `get(int index)` | 按下标获取元素 | **`List` 独有**，下标越界抛 `IndexOutOfBoundsException` |
| `set(int index, E e)` | 修改指定下标的元素 | 替换原位置内容，返回被替换的旧元素 |
| `remove(int index)` | 删除指定下标的元素 | 后续元素整体前移一位 |
| `remove(Object o)` | 按内容删除第一次出现的匹配元素 | 内部依赖 `equals()` 比较内容 |
| `size()` / `contains(Object o)` | 返回元素个数 / 判断是否包含某元素 | 数组用 `.length`，集合统一用 `.size()` |

### 2. `ArrayList` 实战：购物车增删改查

```java
import java.util.ArrayList;

public class ArrayListDemo {
    public static void main(String[] args) {
        ArrayList<String> cart = new ArrayList<>(); // 尖括号用类型推断
        cart.add("牛奶");
        cart.add("面包");
        cart.add(1, "苹果"); // 在下标 1 插入，"面包"自动后移到下标 2

        System.out.println("数量:" + cart.size());      // 输出：3
        System.out.println("第2件:" + cart.get(1));     // 输出：苹果

        cart.remove("面包"); // 按内容删除，后续元素前移
        System.out.println(cart);                       // 输出：[牛奶, 苹果]
    }
}
```

> **原理动画脑补（中间插入发生了什么？）**：
> 把 `ArrayList` 想象成**电影院的一排连排座位** `[A, B, C, D, E]`。如果想在下标 2 插入一个新同学 `X`，后面的 `C、D、E` 必须全员往后挪一个座位。
> - **按下标查询极快 `O(1)`**：直接按首地址 + 下标算出座位号，一步到位。
> - **中间插入/删除较慢 `O(n)`**：要搬动后续大量元素。
> - **底层扩容提示**：`ArrayList` 底层是动态 `Object[]` 数组，默认初始容量为 10，存满后自动扩容为原来的 **1.5 倍**（底层靠 `Arrays.copyOf` 复制搬家）。所以它最适合**“查得多、中间改得少”**的场景。

### 3. `LinkedList` 实战：队首队尾轻松增删

`LinkedList` 同样实现了 `List` 接口，但底层是**双向链表**——像**寻宝线索链**，每个节点记住自己的上一个和下一个节点在哪里。同时它还实现了 `Deque`（双端队列），自带一组直接操作首尾的便捷方法：

| 特有方法 | 作用 | 生活场景 |
| --- | --- | --- |
| `addFirst(E e)` / `addLast(E e)` | 在队首 / 队尾插入元素 | 紧急任务插队到最前面 / 普通排队到最后 |
| `getFirst()` / `getLast()` | 获取队首 / 队尾元素 | 查看当前排第一 / 最后的人是谁 |
| `removeFirst()` / `removeLast()` | 删除并返回队首 / 队尾元素 | 队首办完业务离开 / 队尾取消排队 |

对照课堂手敲代码（`LinkedListDemo.java`）：

```java
import java.util.LinkedList;

public class LinkedListDemo {
    public static void main(String[] args) {
        LinkedList<String> link = new LinkedList<>();
        link.add("D");          // 链表：[D]
        link.addFirst("A");     // 插到队首：[A, D]
        link.addFirst("C");     // 再插到队首：[C, A, D]
        System.out.println(link);

        link.removeFirst();     // 删除队首 "C"
        System.out.println("删除队首后:" + link); // 输出：[A, D]
    }
}
```

> **提示**：在课件演示代码里依次调用的是 `add("B")`、`addFirst("A")`、`addLast("C")`，结果是 `[A, B, C]`；而课堂实操文件 `LinkedListDemo.java` 中连续用了两次 `addFirst`，所以输出 `[C, A, D]`，删队首后剩 `[A, D]`。两者都是合法演示，关键是分清 `addFirst`（头插）与 `addLast`（尾插）的方向。

### 4. `ArrayList` vs `LinkedList` 选型对照

| 对比维度 | `ArrayList` | `LinkedList` |
| --- | --- | --- |
| 底层数据结构 | 连续动态数组 | 双向链表 |
| 按下标随机访问 `get(i)` | **极快 `O(1)`**（直接定位） | **较慢 `O(n)`**（顺着链条逐个找） |
| 中间插入 / 删除 | 较慢 `O(n)`（需搬移后续元素） | 定位后只需改 1–2 根指针（但定位下标本身仍需 `O(n)`） |
| 头部增删 `addFirst` / `removeFirst` | 较慢 `O(n)`（全员移动） | **极快 `O(1)`**（只改头指针） |
| 内存占用 | 紧凑（但可能预留闲置扩容空间） | 每个节点额外存前后两个引用 |
| 首选场景 | **绝大多数日常列表（查多改少）** | **实现队列、栈，或频繁在首尾增删** |

---

## 四、`Set` 接口与 `HashSet`：不能重复的“班级花名册”

### 1. `Set` 的核心特性

- **不可重复**：往里面放相同的元素会被自动忽略，`add()` 返回 `false`。
- **无序（针对 `HashSet`）**：不保证按插入顺序存放，因此**没有下标**，不能写 `set.get(0)`！
- **常用方法**：`add(e)`、`remove(o)`、`contains(o)`、`size()`、`isEmpty()`。
- **常用实现类**：`HashSet`（最常用，哈希表实现，查询去重极快）、`TreeSet`（可自动排序）。

### 2. `HashSet` 实战：重复元素存得进去吗？

```java
import java.util.HashSet;

public class HashSetDemo {
    public static void main(String[] args) {
        HashSet<String> set = new HashSet<>();
        set.add("张三");
        set.add("李四");
        set.add("张三"); // 重复元素，不会存入
        set.add("王五");

        System.out.println("元素个数:" + set.size());         // 输出：3
        System.out.println("包含张三吗?" + set.contains("张三")); // 输出：true
        System.out.println("全部元素:" + set); // 顺序不固定，如 [李四, 张三, 王五]
    }
}
```

### 3. 教学难点：`HashSet` 凭什么知道“这个元素已经有了”？

如果每次 `add` 都要把集合里所有元素逐个比一遍，100 万条数据就会慢到崩溃。`HashSet` 用了**“快递柜按尾号分格”**的聪明办法，分三步走：

1. **计算哈希码（`hashCode()`）**：先调用新元素的 `hashCode()` 算出一个整数编号（比如 `"张三"` 算出 `3`）。
2. **定位桶（格号）**：直接跳到 `3 号格` 看一眼。如果格子是空的，直接放进去，一步完成！
3. **`equals()` 核对**：如果 `3 号格` 里已经有元素了（可能是同一个元素，也可能是不同元素算出了相同的格号，称为**哈希冲突**），就在这一个格子里用 `equals()` 逐个比对：
   - 如果 `equals()` 返回 `true` → **判定为重复元素，拒绝存入**。
   - 如果 `equals()` 返回 `false` → **挂在同一个格子的链表/红黑树里共存**。

> **重要进阶提醒（串联第 26 课 `Object` 核心方法）**：
> `String`、`Integer` 等系统类已经写好了 `hashCode()` 和 `equals()`，所以能自动按内容去重。如果你自己定义了一个 `Student` 类放进 `HashSet`，**必须同时重写 `hashCode()` 和 `equals()`**；否则它会沿用 `Object` 的默认规则（按内存地址判重），导致两个姓名、学号完全相同的 `Student` 对象也被当成不同元素放进去！

---

## 五、`Map` 接口与 `HashMap`：按“唯一钥匙”找信息

### 1. `Map` 是什么？

生活中有很多**一对一映射**的数据：学号 → 姓名、商品编号 → 价格、身份证号 → 个人档案。只要需求是**“根据一个唯一标识查找对应信息”**，几乎都用 `Map`。

- **双列集合**：每个元素由一对 `Key`（键）和 `Value`（值）组成。
- **键不可重复，值可以重复**：同一个 `Key` 再次 `put`，不会新增，而是**用新 `Value` 覆盖旧 `Value`**。

### 2. `HashMap` 基础操作：存、取、判、改

```java
import java.util.HashMap;

public class MapDemo {
    public static void main(String[] args) {
        HashMap<String, String> map = new HashMap<>();
        map.put("202501", "张三");
        map.put("202502", "李四");
        map.put("202501", "张三丰"); // 键 "202501" 已存在，覆盖旧值 "张三"

        System.out.println("键值对数量:" + map.size());           // 输出：2
        System.out.println("202501 对应:" + map.get("202501"));   // 输出：张三丰
        System.out.println("有 202502 吗?" + map.containsKey("202502")); // true
    }
}
```

### 3. `Map` 常用方法与遍历补充

| 方法签名 | 作用 | 注意点 |
| --- | --- | --- |
| `put(K key, V value)` | 存入键值对 | 键不存在则新增；键已存在则覆盖旧值并返回旧值 |
| `get(Object key)` | 按键取值 | 找不到对应的键时返回 `null` |
| `containsKey(K)` / `containsValue(V)` | 判断是否包含某键 / 某值 | 按键查找极快 `O(1)`，按值查找较慢 `O(n)` |
| `remove(Object key)` | 按键删除整对映射 | 返回被删除的旧值 |
| `size()` | 返回键值对个数 | — |
| `keySet()` / `entrySet()` | 获取所有键的 `Set` / 所有键值对的 `Set` | **遍历 `Map` 的核心方法** |

遍历 `HashMap` 的两种常用写法（课堂补充，考试/实战高频）：

```java
// 方式一：先拿所有键 keySet()，再逐个 get(key)
for (String id : map.keySet()) {
    System.out.println(id + " -> " + map.get(id));
}

// 方式二：直接拿键值对 entrySet()（推荐，少一次哈希查找）
for (var entry : map.entrySet()) {
    System.out.println(entry.getKey() + " -> " + entry.getValue());
}
```

---

## 六、常见易错点与避坑清单

1. **集合泛型不能写基本数据类型**：`ArrayList<int>` 会直接编译报错，必须写包装类 `ArrayList<Integer>`。
2. **遍历 `List` 时不要一边用 `for-each` 一边 `remove`**：增强 `for` 循环中直接调用集合自身的 `list.remove(...)` 会触发并发修改异常 `ConcurrentModificationException`；需要边遍历边删除时，改用迭代器 `Iterator` 的 `it.remove()` 或倒序下标循环。
3. **分清数组的 `.length`、字符串的 `.length()` 和集合的 `.size()`**：
   - 数组求长度：`arr.length`（属性，无括号）
   - `String` 求长度：`str.length()`（方法，有括号）
   - 集合求元素个数：`list.size()` / `set.size()` / `map.size()`
4. **对 `Set` 调用 `get(0)`**：`Set` 无下标，根本没有 `get(int index)` 方法，遍历请用增强 `for` 循环。
5. **自定义对象进 `HashSet` 或作 `HashMap` 的键**：务必同时重写 `hashCode()` 与 `equals()`。

---

## 七、本课四大核心容器总结

| 容器类 | 所属接口 | 底层结构 | 是否有序 | 是否允许重复 | 最适合的场景 |
| --- | --- | --- | --- | --- | --- |
| `ArrayList` | `List` | 动态数组 | 有序（按插入） | 允许 | 日常列表、按序号频繁查询 |
| `LinkedList` | `List` / `Deque` | 双向链表 | 有序（按插入） | 允许 | 队列/栈、频繁在首尾增删 |
| `HashSet` | `Set` | 哈希表 | 无序 | **不允许** | 数据去重、快速判重 |
| `HashMap` | `Map` | 哈希表 | 无序（键） | **键不允许，值允许** | 按唯一 Key 快速查 Value |

> **Java 25 小贴士**：课堂实操代码中使用了 `static void main(String[] args)`（省略了 `public`），这是 JDK 25 支持的简化入口写法；在标准项目或考试手写代码题中，仍建议写出完整的 `public static void main(String[] args)`。

---

## 八、课后自测题（检验理解）

1. 如果要开发一个“文章标签去重”功能，要求同一个标签只能存一次，且不关心顺序，应优先选择哪个集合类？为什么？
2. 往一个空的 `HashMap<String, String>` 中依次执行 `put("A", "1")`、`put("B", "2")`、`put("A", "3")`，此时 `map.size()` 和 `map.get("A")` 分别是多少？
3. 为什么往 `HashSet<Student>` 中存入两个 `new Student("101", "小明")` 对象，集合里却出现了两条一模一样的数据？应该怎么解决？

**参考答案：**

1. 优先选择 `HashSet<String>`，因为 `Set` 天然不允许重复元素，且 `HashSet` 基于哈希表实现，判重和插入效率极高。
2. `map.size()` 是 `2`，`map.get("A")` 是 `"3"`（键 `"A"` 重复，`put` 会用新值覆盖旧值）。
3. 因为 `Student` 类没有重写 `hashCode()` 和 `equals()`，默认继承自 `Object` 按内存地址判重，两个 `new` 出来的对象地址不同。解决方法是在 `Student` 类中同时重写 `hashCode()` 和 `equals()`（可用 IDEA 快捷键自动生成）。
