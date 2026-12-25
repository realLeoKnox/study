<!-- 计算机网络 / 实验十三：BGP 边界网关协议 -->
# 第 26 课　实践：BGP 边界网关协议原理与 iBGP 全网实测

> 2026-12-24（周四）08:30 开始 · 实践课 · BGP 边界网关协议（eNSP）

> **导读**  
> 本课从 AS 内部路由（RIP / OSPF）迈向支撑全球互联网的核心外部网关协议 **BGP-4（RFC 4271）**。课程围绕“**IGP 铺路、BGP 谈判**”的核心架构，在 AS 100 内用 **OSPF Area 0** 打通 `LoopBack0` 可达性，再基于 **TCP 179** 建立 **iBGP** 邻居并引入 OSPF 路由。文末结合四台路由器的 **`display bgp peer` / `verbose` / `routing-table` 与 `ping 192.168.3.4`** 实测截图，逐项验证 TCP 端口正反视角、`Active` 排错态、`14 / 21 / 21 / 14` 条数规律与 `Pre 255 vs OSPF 10` 优先级竞争。

<!-- PAGE: BGP 核心术语、OSPF 分工与六状态机 -->
## 一、BGP 核心术语、OSPF 分工与 6 状态机

### 1. 术语与 BGP 在网络里的位置（PPT 第 8–9 页）

- **BGP 定位**：**路径矢量（Path Vector）** 协议，运行在 **TCP 179** 之上，跨 **AS（自治系统）** 传递可达性并执行路由策略（`AS_PATH`、`Local_Preference`、`MED`、`Community`），稳定后仅发增量更新与 `Keepalive`。
- **关键区分**：`2 字节 AS` 范围为 `1–65535`（其中 **`64512–65534` 为私有 AS 号**），4 字节 AS 用 `23456` 过渡；同 AS 内建邻叫 **iBGP**，跨 AS 建邻叫 **eBGP**。

| 比较维度 | OSPF（IGP，内部网关协议） | BGP（EGP，外部网关协议） |
|---|---|---|
| **作用范围与目标** | AS 内部；追求**秒级收敛**，找到最快的路 | AS 之间；追求**可控路由策略**与百万级路由承载 |
| **算法与承载** | 链路状态（SPF 树）；直接封 IP（**协议号 89**） | 路径矢量（按属性逐条比）；基于 **TCP 端口 179** |
| **防环与更新** | 区域内 SPF 天然无环；组播 `224.0.0.5/6` 泛洪 | `AS_PATH`、iBGP 水平分割、Cluster_List；单播增量更新 |
| **能否互相替代** | **不能！真实组网永远是“IGP 铺路、BGP 谈判”**：BGP 下一跳必须靠 IGP 递归可达 | |

### 2. BGP 六个状态与故障定位（PPT 第 10 页）

![BGP 6 状态机与 Active 故障定位](img/bgp-fsm-states.svg)

*图 26-1　BGP 6 状态机：Active 是 TCP 179 建连失败后的重试态，并非正常进行中。*

<!-- PAGE: AS 100 拓扑规划与第一步 OSPF 铺路 -->
## 二、AS 100 拓扑规划与第一步：OSPF 铺路

### 1. 四路由器 iBGP 实验拓扑与实测概览

![AS 100 iBGP 拓扑与两层架构全览](img/bgp-ibgp-topology.svg)

*图 26-2　实验拓扑：底层 OSPF Area 0 用 0.0.0.0 精确宣告物理口与 LoopBack0，上层 iBGP 用 LoopBack0 建邻。*

| 设备 | 物理接口与连线对端 | `LoopBack0`（Router-ID） | OSPF 精确宣告（`area 0`） / iBGP 邻居 |
|---|---|---|---|
| **R1** | `G0/0/0`: `192.168.1.1/24` → R2 `G0/0/1` | `1.1.1.1/32` | OSPF `1.1.1.1`、`1.1`；iBGP 邻 `2.2.2.2` |
| **R2** | `G0/0/1`: `1.2/24` (R1) / `G0/0/0`: `2.2/24` (R3) | `2.2.2.2/32` | OSPF `2.2.2.2`、`1.2`、`2.2`；iBGP 邻 `1.1.1.1`、`3.3.3.3` |
| **R3** | `G0/0/1`: `2.3/24` (R2) / `G0/0/0`: `3.3/24` (R4) | `3.3.3.3/32` | OSPF `3.3.3.3`、`2.3`、`3.3`；iBGP 邻 `2.2.2.2`、`4.4.4.4` |
| **R4** | `G0/0/0`: `192.168.3.4/24` → R3 `G0/0/0` | `4.4.4.4/32` | OSPF `4.4.4.4`、`3.4`；iBGP 邻 `3.3.3.3` |

### 2. 第一步：OSPF 铺路脚本（PPT 第 19–20 页，`0.0.0.0` 精确匹配接口 IP）

```text
# R1                                               # R2
u t m                                              u t m
system-view                                        system-view
sysname R1                                         sysname R2
int LoopBack 0                                     int LoopBack 0
 ip address 1.1.1.1 32                              ip address 2.2.2.2 32
 quit                                               quit
int g 0/0/0                                        int g 0/0/1
 ip address 192.168.1.1 24                          ip address 192.168.1.2 24
 undo shutdown                                      undo shutdown
 quit                                               quit
ospf 1 router-id 1.1.1.1                           int g 0/0/0
 area 0                                             ip address 192.168.2.2 24
  network 1.1.1.1 0.0.0.0                           undo shutdown
  network 192.168.1.1 0.0.0.0                       quit
  quit                                             ospf 1 router-id 2.2.2.2
 quit                                               area 0
                                                     network 2.2.2.2 0.0.0.0
                                                     network 192.168.1.2 0.0.0.0
                                                     network 192.168.2.2 0.0.0.0
                                                     quit
                                                    quit

# R3                                               # R4
u t m                                              u t m
system-view                                        system-view
sysname R3                                         sysname R4
int LoopBack 0                                     int LoopBack 0
 ip address 3.3.3.3 32                              ip address 4.4.4.4 32
 quit                                               quit
int g 0/0/1                                        int g 0/0/0
 ip address 192.168.2.3 24                          ip address 192.168.3.4 24
 undo shutdown                                      undo shutdown
 quit                                               quit
int g 0/0/0                                        ospf 1 router-id 4.4.4.4
 ip address 192.168.3.3 24                          area 0
 undo shutdown                                       network 4.4.4.4 0.0.0.0
 quit                                                network 192.168.3.4 0.0.0.0
ospf 1 router-id 3.3.3.3                             quit
 area 0                                             quit
  network 3.3.3.3 0.0.0.0
  network 192.168.2.3 0.0.0.0
  network 192.168.3.3 0.0.0.0
  quit
 quit
```

<!-- PAGE: 第二步 iBGP 配置与常见坑点 -->
## 三、第二步：建立 iBGP 邻居与引入 OSPF 路由

### 1. 四台路由器 iBGP 完整配置（PPT 第 21–22 页，AS 100）

```text
# R1（仅邻 R2）                                    # R2（邻 R1、R3）
system-view                                        system-view
bgp 100                                            bgp 100
 router-id 1.1.1.1                                  router-id 2.2.2.2
 peer 2.2.2.2 as-number 100                         peer 1.1.1.1 as-number 100
 peer 2.2.2.2 connect-interface LoopBack0           peer 1.1.1.1 connect-interface LoopBack0
 ipv4-family unicast                                peer 3.3.3.3 as-number 100
  import-route ospf 1                               peer 3.3.3.3 connect-interface LoopBack0
  quit                                              ipv4-family unicast
 quit                                                import-route ospf 1
                                                     quit
                                                    quit

# R3（邻 R2、R4）                                  # R4（仅邻 R3）
system-view                                        system-view
bgp 100                                            bgp 100
 router-id 3.3.3.3                                  router-id 4.4.4.4
 peer 2.2.2.2 as-number 100                         peer 3.3.3.3 as-number 100
 peer 2.2.2.2 connect-interface LoopBack0           peer 3.3.3.3 connect-interface LoopBack0
 peer 4.4.4.4 as-number 100                         ipv4-family unicast
 peer 4.4.4.4 connect-interface LoopBack0            import-route ospf 1
 ipv4-family unicast                                 quit
  import-route ospf 1                               quit
  quit
 quit
```

### 2. 三条核心配置铁律（防踩坑必读）

1. **用 `LoopBack0` 建邻必写 `connect-interface LoopBack0`**：若漏写此句，R1 默认使用物理出接口 `192.168.1.1` 作为源 IP 发起 TCP 179，而 R2 只认 `peer 1.1.1.1`，导致源目不匹配、状态卡死在 **`Active`**。
2. **引入路由必须在 `ipv4-family unicast` 下执行**：`import-route ospf 1` 将本机直连与 OSPF 路由引入 BGP（在 BGP 表中 `Origin` 标记为 **`?`**）。
3. **纯 iBGP 为何不用 `next-hop-local`？（PPT 红字）**：本实验全部路由器同在 AS 100，引入路由的下一跳全是内部 OSPF 或直连地址，本就可递归到达；若未来跨 **eBGP → iBGP** 传递外部路由，则必须在边界设备配 `peer ... next-hop-local`。

### 3. 四条核心验证命令速查（PPT 第 16、23 页）

| 验证命令 | 重点观察字段 |
|---|---|
| `display bgp peer` | 确认 `State` 为 **`Established`**，`PrefRcv` 收到前缀数（本实验为 `7`） |
| `display bgp peer verbose` | 查看本/对端 **TCP 179** 端口、`Keepalive 60s / Hold 180s` 及 `Received active routes` |
| `display bgp routing-table` | 看前缀前 **`*>`**（`*` 有效、`>` 最优）、`NextHop`、`MED`、`LocPrf` 与 `Origin` |
| `ping` + `display ip routing-table` | 验证数据面跳数与全局转发路由表到底由谁胜出（OSPF `Pre 10` vs iBGP `Pre 255`） |

<!-- PAGE: 四台实测解码：TCP 179、14/21/21/14 与跳数 -->
## 四、四台同框实测解码：TCP 179、`14/21/21/14` 与跳数

### 1. `display bgp peer` 与 `verbose` 实测（TCP 179 正反视角实锤）

- **全网邻居建连成功**：4 台全部进入 **`Established`**，每条会话收发均为 **`7`** 条前缀（`1.1.1.1/32`–`4.4.4.4/32` + `192.168.1.0`–`3.0`）。
- **TCP 179 连接正反视角**：实测 `R1` 显示 **`Port: Local - 179 Remote - 64177`**，而 `R2` 对应显示 **`Port: Local - 64177 Remote - 179`**——同一条 TCP 连接在两端的本/对端端口严丝合缝；`R3`（`52327 → 179`）与 `R4`（`52942 → 179`）同理。
- **计时器与活跃路由**：实测协商 **`Keepalive Time: 60 sec`、`Hold Time: 180 sec`**；四台 `Received active routes total` 均为 **`0`**（原因见下图）。

### 2. `display bgp routing-table` 实测：`14 / 21 / 21 / 14` 与 `Pre 255`

![BGP 路由表条数 14/21/21/14 与优先级解码](img/bgp-routing-table-decoded.svg)

*图 26-3　四台路由表实测解码：7 个前缀 × (1 本地引入 + k 个 iBGP 邻居) 得出 14/21/21/14，全局表由 OSPF 胜出。*

### 3. 四台同时 `ping 192.168.3.4` 实测（TTL 逐跳印证）

| 源设备 | 实测回显摘要（`5/5` 全通，`0.00% packet loss`） | TTL 推导（路由器初始 `255`） |
|---|---|---|
| **R1** | `ttl=253`, `min/avg/max = 60/70/80 ms` | `255 - 2 = 253`（经 R2、R3 两台路由器） |
| **R2** | `ttl=254`, `min/avg/max = 20/38/60 ms` | `255 - 1 = 254`（经 R3 一台路由器） |
| **R3** | `ttl=255`, `min/avg/max = 10/32/50 ms` | `255 - 0 = 255`（直连 R4，未跨路由器转发） |
| **R4** | `ttl=255`, `min/avg/max = 1/12/30 ms` | `255 - 0 = 255`（本机直连接口响应） |

<!-- PAGE: 证据边界、课堂拓展与本课小结 -->
## 五、实验完成状态与证据边界

| 实验项目 | 当前状态（均已通过 4 台同框实机截图核实） |
|---|---|
| OSPF Area 0 铺路 + AS 100 iBGP 邻居建连 | **已实测核实**（4 台 `display bgp peer` 全 **`Established`**，每邻收发 7 条） |
| `display bgp peer verbose` | **已实测核实**（TCP 179 正反端口、`Keepalive 60s / Hold 180s`、`Active=0`） |
| `display bgp routing-table` | **已实测核实**（四台条数精准为 **`14 / 21 / 21 / 14`**，本地 `*>` + 邻居 `* i`，`Origin ?`） |
| 四台同框 `ping 192.168.3.4` | **已实测核实**（全网 5/5 通达，`ttl` 依次为 `253 / 254 / 255 / 255`） |

## 六、课堂延伸：真想注册个 AS 接入公网需要什么？

1. **拿号**：向区域互联网注册机构（如 APNIC/RIPE）或通过 LIR 申请 **ASN + IP 前缀**（个人实验通常用 32 位 ASN + `/48` IPv6）。
2. **找上游**：与支持 BGP 的运营商/VPS/IXP 建立 **eBGP 会话**广播前缀（家用宽带不支持）。
3. **防伪与防泄漏**：注册 **IRR** 路由对象与 **RPKI ROA**（防路由劫持），并在出口严格做前缀过滤（防止把上游全表漏给另一上游变成“Route Leak”）。
4. **零成本练手推荐**：**DN42**（全球网络极客用 WireGuard + BGP 搭建的真实演练网络）。

## 七、本课小结

1. **架构铁律**：**“IGP 铺路、BGP 谈判”**——先用 OSPF 打通底层和 `LoopBack0`，再用 `connect-interface LoopBack0` 建稳定的 TCP 179 会话。
2. **排错直觉**：看到 **`Active`** 别以为正常，它是 **TCP 179 建连失败重试**；`Received active routes = 0` 在本实验是因为 **OSPF (`Pre 10`) 优先级高于 iBGP (`Pre 255`)**。
3. **路由表数学**：`14 / 21 / 21 / 14` = `7 个前缀 × (1 本地 import + k 个直接 iBGP 邻居)`，直观体现了 `import-route` 与 iBGP 水平分割。

核对资料 [BGP-4（RFC 4271）](https://datatracker.ietf.org/doc/html/rfc4271) · [第 25 课 OSPF 动态路由](../class25/class25.md)
