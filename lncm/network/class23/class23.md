<!-- 计算机网络 / 实验十（二）：RIPv2 与变长子网 -->
# 第 23 课　实践：RIPv2、VLSM 变长子网与 Debug 实测

> 2026-12-15（周二）16:00 开始 · 实践课 · 实验十（二）RIPv2 与变长子网（eNSP）

> **导读**  
> 本课承接第 22 课 RIPv1 的局限，将整个实验压进**单一 C 类网络 `192.168.1.0/24`**，切出 **4 个 `/27`（主机网段）+ 1 个 `/30`（路由器互联）** 的变长子网（VLSM）。在 RIPv1 下，报文不带掩码，互联口 `/30` 与主机口 `/27` 混用必猜错掩码；本课通过 **`version 2`、`undo summary`、`silent-interface` 与组播 `224.0.0.9`** 保住全部 5 条明细路由，并结合 **R1 真实 `display ip routing-table` 与 `debugging rip 1` 终端输出**，实证 RIPv2 报文携带掩码、`Nexthop 0.0.0.0`、`Tag 0` 以及静默接口“定时器到期但零发包”的底层机理。

<!-- PAGE: RIPv2 核心概念、前测与六大目标 -->
## 一、RIPv2 核心概念、课堂前测与学习目标

### 1. 为什么“一个 /24 里的两种掩码”是 RIPv1 的死穴？（PPT 第 3、7 页）

- **上节课还能凑合的原因**：阶段一在同一主类 `10.0.0.0/8` 下接口掩码碰巧同为 `/16`，v1 靠“猜”蒙对了。
- **本课彻底把 v1 逼入死角**：单一 `192.168.1.0/24` 内混切 `4 × /27 + 1 × /30`。路由器互联口是 `/30`，收到 v1 无掩码报文后拿 `/30` 去硬套 `/27`（或退回主类 `/24`），必然出错；只有 **RIPv2** 把每条路由的子网掩码直接写进报文，5 条明细才能原样送达。

| 对比维度 | RIPv1（第 22 课） | RIPv2（本课核心机制，PPT 第 1、7 页） |
|---|---|---|
| **协议类型** | 有类（Classful），报文无掩码 | **无类（Classless）**，每条路由条目携带子网掩码，支持 **VLSM** |
| **更新目的地址** | 全网广播 `255.255.255.255` | **组播 `224.0.0.9`**，普通主机直接忽略，减少无效拆包 |
| **自动汇总** | 跨主类强制汇总，**无法关闭** | 默认也做汇总，但可用 **`undo summary`** 关闭，保住明细子网 |
| **静默接口** | 未配置，向所有宣告口发更新 | **`silent-interface`** 禁止接主机的口对外发更新，防嗅探省流量 |
| **`network` 宣告** | 写主类网络地址 | **仍写主类网络地址**（如 `network 192.168.1.0`），不写子网号或掩码 |

### 2. 课堂前测与掩码速算（PPT 第 5 页 + 板书）

1. **`192.168.1.128/27` 可用主机范围 → `B. .129–.158`**：板书拆解 `/27 = 24 + 3`（借 3 位，末字节 `11100000 = 224`），剩 5 位主机位，块大小 `2^5 = 32`（`.128 ~ .159`），掐头去尾得 **`.129 ~ .158`**（30 个可用）。
2. **`192.168.1.96/30` 可用地址数 → `B. 2 个`**：掩码 `.252`，剩 2 位主机位，块大小 `2^2 = 4`（`.96 ~ .99`），仅 **`.97`、`.98`** 可用于路由器点对点互联。
3. **关闭 RIPv2 自动汇总的命令 → `A. undo summary`**（`undo shutdown` 是开接口，`version 1` 退回 v1，`reset rip 1` 是重启进程）。

### 3. 本课六条可观察的学习目标（PPT 第 4 页）

1. 按图 5-1 搭拓扑，给**四台主机、两台路由器**的接口配置正确 IP（注意与阶段一拓扑隔离，地址切勿混串）；
2. 配置 RIPv2：`version 2`、`undo summary`、`network 192.168.1.0`、`silent-interface`；
3. 用 `display` 确认六个接口 UP、邻居建立、**五条明细路由**学到；
4. 说清 `undo summary` 的作用：关掉它明细可能丢失；
5. 用 `debugging rip 1` 看出 v2 报文三大特征：**`Version 2`、组播 `224.0.0.9`、携带掩码**；
6. 理解作业二“破坏验证”的四个排查思路（汇总、掩码错误、静默接口与收敛时间）。

<!-- PAGE: VLSM 子网规划、拓扑与设备配置 -->
## 二、VLSM 子网规划与 R1 / R2 完整配置

### 1. 192.168.1.0/24 切分 `4 × /27 + 1 × /30` 拓扑全览（图 5-1）

![RIPv2 与 VLSM 五网段拓扑全览](img/ripv2-vlsm-topology.svg)

*图 23-1　阶段二拓扑：192.168.1.0/24 切分 4 × /27 与 1 × /30，最小可用地址给 PC、最大可用地址给网关。*

| 设备 | 接口与连线对端 | IP 地址 / 掩码 | 默认网关 / RIPv2 配置要点 |
|---|---|---|---|
| **PC1** | `Eth0/0/1` → R1 `GE0/0/0` | `192.168.1.33 / 255.255.255.224` (`/27`) | 网关 `192.168.1.62`（子网 `.32/27`） |
| **PC2** | `Eth0/0/1` → R1 `GE0/0/1` | `192.168.1.65 / 255.255.255.224` (`/27`) | 网关 `192.168.1.94`（子网 `.64/27`） |
| **PC3** | `Eth0/0/1` → R2 `GE0/0/0` | `192.168.1.161 / 255.255.255.224` (`/27`) | 网关 `192.168.1.190`（子网 `.160/27`） |
| **PC4** | `Eth0/0/1` → R2 `GE0/0/1` | `192.168.1.129 / 255.255.255.224` (`/27`) | 网关 `192.168.1.158`（子网 `.128/27`） |
| **R1** | `G0/0/0`(PC1) / `G0/0/1`(PC2) / `G0/0/2`(R2) | `.62/27` / `.94/27` / `.97/30` | `network 192.168.1.0`；静默 `G0/0/0`、`G0/0/1` |
| **R2** | `G0/0/0`(PC3) / `G0/0/1`(PC4) / `G0/0/2`(R1) | `.190/27` / `.158/27` / `.98/30` | `network 192.168.1.0`；静默 `G0/0/0`、`G0/0/1` |

### 2. R1 与 R2 完整 VRP 配置脚本（PPT 第 11、13 页）

```text
# R1（注意：GE0/0/2 互联口绝对不能设静默）     # R2（与 R1 对称；PC3=G0/0/0, PC4=G0/0/1 别写反）
u t m                                             u t m
system-view                                       system-view
sysname R1                                        sysname R2
int g 0/0/0                                       int g 0/0/0
 ip address 192.168.1.62 27                        ip address 192.168.1.190 27
 undo shutdown                                     undo shutdown
 quit                                              quit
int g 0/0/1                                       int g 0/0/1
 ip address 192.168.1.94 27                        ip address 192.168.1.158 27
 undo shutdown                                     undo shutdown
 quit                                              quit
int g 0/0/2                                       int g 0/0/2
 ip address 192.168.1.97 30                        ip address 192.168.1.98 30
 undo shutdown                                     undo shutdown
 quit                                              quit
rip 1                                             rip 1
 version 2                                         version 2
 undo summary                                      undo summary
 network 192.168.1.0                               network 192.168.1.0
 silent-interface GigabitEthernet 0/0/0            silent-interface GigabitEthernet 0/0/0
 silent-interface GigabitEthernet 0/0/1            silent-interface GigabitEthernet 0/0/1
 quit                                              quit
```

<!-- PAGE: RIPv2 报文、静默接口与收敛机理 -->
## 三、RIPv2 报文格式、静默接口与收敛对比

### 1. RIPv2 报文结构与组播更新（PPT 第 1、15 页）

![RIPv2 报文格式与静默接口机理](img/ripv2-packet-silent.svg)

*图 23-2　RIPv2 更新报文（4 B 报头 + N × 20 B RTE）、224.0.0.9 组播与 silent-interface 机制。*

### 2. 关键机制工程口径对照（PPT 第 7、13 页 vs VRP 实测 / RFC）

| 机制 | 课堂 PPT 口径 | RFC 2453 / 华为 VRP 实际行为 |
|---|---|---|
| **`undo summary`** | 不加的话 v2 会把四个 `/27` 汇总回 `192.168.1.0/24` 再发出去 | 严格按标准，自动汇总主要在**跨主类边界**触发；但工程与实验习惯配 `version 2` 后**一律显式补 `undo summary`** 防隐患 |
| **`silent-interface`** | 让接主机的接口“不参与 RIP 报文收发” | VRP 中静默接口**只收不发**（禁止主动发送 RIP 更新）；实测证明其 30 s 定时器照常到期，但到期后直接拦截、**零发包** |
| **故障收敛时间** | 链路物理 `down` 发 16 跳撤销；停发报文等约 180 秒超时 | 物理 `shutdown` 触发 **16 跳毒化（秒级收敛）**；若接口 UP 但对端停发，需熬过 **180 s Aging Timer**（加 120 s 垃圾回收彻底删除） |

### 3. 作业二“破坏验证”实验设计备忘（本课未执行，供课后选做）

| 验证维度 | 操作思路（每次只改一点，观察后 `undo` 还原） | 预期现象与排查意义 |
|---|---|---|
| **破坏汇总** | R1/R2 切回 `version 1`（或撤掉 `undo summary` 敲 `summary`） | `v1` 报文变回广播且无掩码，互联口 `/30` 套错 `/27` 导致跨网段通信失败 |
| **破坏掩码** | 把 R2 `GE0/0/2` 掩码故意改为 `/27`（R1 仍为 `/30`） | 两端直连网段掩码认知不一致，引发邻居/路由异常 |
| **误静默互联口** | 在 R1 误配 `silent-interface GigabitEthernet 0/0/2` | R1 停止向 R2 发更新，R2 的 `.32/27`、`.64/27` 路由老化消失 |
| **收敛对比** | R2 `shutdown` `GE0/0/0` vs R1 静默 `GE0/0/2` | 前者秒级发 `Cost 16` 毒化撤销；后者需等满 **180 秒** 才失效 |

> **课堂黑框小插曲（PPT 第 13 页）**：演示时在 R2 敲 `network 192.168.1.0` 曾出现 `Error: The specified network already exists in the process.`，表示进程里已存在该主类宣告，不影响生效，用 `display current-configuration configuration rip` 核对即可。

<!-- PAGE: R1 路由表与 Debug 实测日志解码 -->
## 四、R1 实测路由表与 `debugging rip 1` 深度解码

### 1. R1 Debug 实测交互时间线（`17:04:14 – 17:04:54`）

![R1 实测 debugging rip 1 交互时间线](img/ripv2-debug-timeline.svg)

*图 23-3　R1 实测调试时序复原：GE0/0/2 组播收发 2 RTEs，静默口 GE0/0/0 与 GE0/0/1 定时器到期零发包。*

### 2. R1 终端实测关键回显摘录（已核实原始输出）

```text
<R1>display ip routing-table
Routing Tables: Public    Destinations : 10       Routes : 10
  192.168.1.32/27   Direct  0   0   D  192.168.1.62   GigabitEthernet0/0/0
  192.168.1.64/27   Direct  0   0   D  192.168.1.94   GigabitEthernet0/0/1
  192.168.1.96/30   Direct  0   0   D  192.168.1.97   GigabitEthernet0/0/2
  192.168.1.128/27  RIP     100 1   D  192.168.1.98   GigabitEthernet0/0/2
  192.168.1.160/27  RIP     100 1   D  192.168.1.98   GigabitEthernet0/0/2

<R1>debugging rip 1
Dec 15 2026 17:04:14.870 R1 RIP/7/DBG: Periodic timer expired for interface GigabitEthernet0/0/2
Dec 15 2026 17:04:16.040 R1 RIP/7/DBG: Sending v2 response on GigabitEthernet0/0/2 from 192.168.1.97 to 224.0.0.9
  Packet: Version 2, Cmd response, Length 44
  Dest 192.168.1.32/27, Nexthop 0.0.0.0, Cost 1, Tag 0
  Dest 192.168.1.64/27, Nexthop 0.0.0.0, Cost 1, Tag 0
Dec 15 2026 17:04:24.460 R1 RIP/7/DBG: Receiving v2 response on GigabitEthernet0/0/2 from 192.168.1.98 with 2 RTEs
  Packet: Version 2, Cmd response, Length 44
  Dest 192.168.1.128/27, Nexthop 0.0.0.0, Cost 1, Tag 0
  Dest 192.168.1.160/27, Nexthop 0.0.0.0, Cost 1, Tag 0
Dec 15 2026 17:04:24.930 R1 RIP/7/DBG: Periodic timer expired for interface GigabitEthernet0/0/1
Dec 15 2026 17:04:25.930 R1 RIP/7/DBG: Periodic timer expired for interface GigabitEthernet0/0/0
Dec 15 2026 17:04:49.080 R1 RIP/7/DBG: Periodic timer expired for interface GigabitEthernet0/0/2
Dec 15 2026 17:04:50.280 R1 RIP/7/DBG: Sending v2 response on GE0/0/2 from 192.168.1.97 to 224.0.0.9 (44 B)
```

### 3. 实测日志四重验证结论

1. **无类与 VLSM 铁证**：R1 路由表保留 `3 条直连 + 2 条 RIP 明细`（`.128/27`、`.160/27`，`Pre 100, Cost 1`），Debug 报文中清楚显示 **`Version 2`、`to 224.0.0.9`、`Dest 192.168.1.x/27`、`Nexthop 0.0.0.0, Tag 0`**，长度 `4 + 2×20 = 44 B`。
2. **水平分割有效**：`17:04:16` R1 从 `GE0/0/2` 仅发送本地直连 `.32/27` 与 `.64/27`（2 RTEs），不回灌从 R2 学来的路由。
3. **`silent-interface` 底层行为实证**：`17:04:24.930`（`GE0/0/1`）和 `17:04:25.930`（`GE0/0/0`）周期定时器虽照常触发，但**未创建 `Job Periodic Update` 且零发包**，与 `GE0/0/2` 形成鲜明对照。
4. **周期防同步抖动**：`GE0/0/2` 两次周期触发相距约 **35 秒**（`17:04:14.87` → `17:04:49.08`），符合 RIP 30 秒基准加随机抖动的设计。

<!-- PAGE: 证据边界、v1/v2 对比与本课小结 -->
## 五、实验完成状态与证据边界

| 实验项目 | 当前状态（严格按已见实测记录） |
|---|---|
| 拓扑规划与 R1 / R2 RIPv2 配置 | **已核对**（严格对齐 PPT 图 5-1、第 11/13 页） |
| R1 `display ip routing-table` | **已实测核实**（`10 Routes`：3 直连子网 + 2 RIP 明细 + 环回/接口 `/32`） |
| R1 `debugging rip 1` 完整日志 | **已实测核实**（`17:04:14–17:04:54`，验证组播、掩码、水平分割与静默口） |
| R2 路由表与 PC1–PC4 端到端 `ping` | **未提供截屏**（R1 已收到 R2 发来的 `.128/27`、`.160/27`，但 R2 路由表与主机 `ping` 报告需补实测截图） |
| 作业二“破坏验证”四项测试 | **课堂未执行**（保留正常配置；排查方案已整理至第三节备忘） |

## 六、RIPv1 与 RIPv2 核心差异总表（第 22–23 课串联）

| 比较项 | RIPv1（实验十·一） | RIPv2（实验十·二） |
|---|---|---|
| **协议类别与掩码** | 有类路由，报文中**无掩码**，跨主类必汇总 | **无类路由**，每条 RTE 携带 **32 位子网掩码** |
| **VLSM / 不连续子网** | **不支持**（同主类不同掩码必猜错） | **支持**（如 `/27` 与 `/30` 同在 `/24` 内共存） |
| **更新地址** | 广播 `255.255.255.255` | **组播 `224.0.0.9`** |
| **自动汇总控制** | 强制开启，不可关闭 | 默认开启，可用 **`undo summary`** 手动关闭 |
| **附加字段与防冗余** | `Tag` / `Mask` / `NextHop` 全 `0` | 启用 **`Tag`、`Mask`、`NextHop`**，配合 **`silent-interface`** 抑制主机口发包 |

## 七、本课小结

1. **VLSM 破局核心**：同在一个 `192.168.1.0/24` 中混切 `4 × /27 + 1 × /30`，必须依靠 **RIPv2 在报文中携带掩码**，才能让 5 条明细路由准确送达。
2. **三句核心配置缺一不可**：`version 2` 启用无类与组播，`undo summary` 防止自动汇总吞掉子网，`silent-interface` 放在接 PC 的口上抑制无效更新（**互联口切勿静默**）。
3. **Debug 实证要点**：实测日志同时验证了 `Version 2`、`224.0.0.9`、`Dest .../27`、`Nexthop 0.0.0.0, Tag 0`、水平分割，以及静默接口“**定时器到期但零发包**”的真实行为。

核对资料 [RIPv2（RFC 2453）](https://datatracker.ietf.org/doc/html/rfc2453) · [第 22 课 RIPv1 笔记](../class22/class22.md)
