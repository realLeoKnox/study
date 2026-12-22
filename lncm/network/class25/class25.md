<!-- 计算机网络 / 实验十二：OSPF 动态路由配置 -->
# 第 25 课　实践：OSPF 单区域与多区域动态路由配置

> 2026-12-22（周二）16:00 开始 · 实践课 · 实验十二 OSPF 动态路由配置（eNSP）

> **导读**  
> 本课从距离矢量协议（RIP）跨入**链路状态路由协议 OSPF（Open Shortest Path First）**。在 eNSP 上完成“四路由器串联（`R1–R2–R3–R4`）、五 `/24` 网段”两阶段实测：先完成**单区域（`Area 0`）**全网互通，通过四台同框 `display ospf lsdb` 实证“**全区域共享同一份 7 条 LSA 地图（4 Router + 3 Network）**”与 DR 选举结果；再将网络切分为 **`Area 18 — Area 0 — Area 36`**，成功在 LSDB 中观测到 ABR 递交的 **3 类 `Sum-Net` LSA**，并记录了 `undo area` 占用报错的排错全过程。

<!-- PAGE: OSPF 核心原理、工作链与核心概念 -->
## 一、为什么要引入 OSPF？核心概念与四步工作链

### 1. 从静态路由与 RIP 的痛点说起（PPT 第 2、6 页）

- **静态路由痛点**：设备一多工作量爆炸、链路断了不会自动绕行、下一跳写错一位全盘不通。
- **RIP 协议局限**：只看跳数不看带宽、最多 15 跳、依靠 180 秒老化收敛慢。
- **OSPF 对策（`Pre = 10`）**：每台路由器把自身直连链路状态泛洪给全区域，大家拼出**同一份拓扑地图（LSDB）**，再各自以自己为根跑 **SPF（最短路径优先）算法**按链路开销（Cost）算出路由，无 15 跳限制且链路变更秒级收敛。

### 2. OSPF 四步工作链与五大核心概念（PPT 关键概念 & 四步工作链）

- **四步工作链**：`① 建立邻居（Hello → 2-Way / Full）` → `② 选 DR / BDR（广播网段防全连接）` → `③ 同步数据库（泛洪 LSA 使 LSDB 一致）` → `④ 算出路由（SPF 算法写入路由表）`。

| 核心概念 | 课堂要点与工程规范 |
|---|---|
| **区域 `Area`** | 划分管理边界；单区域全进 **`Area 0`（骨干区域）**；多区域时所有非骨干区必须经 **ABR** 连到 `Area 0` |
| **`Router-ID`** | OSPF 路由器全网唯一“身份证号”（如 `1.1.1.1`），**手工指定最稳**，避免自动乱选 |
| **`network` + 反掩码** | OSPF 后跟**反掩码（通配符掩码）**：`/24` 写 **`0.0.0.255`**，`/30` 写 **`0.0.0.3`**，切勿写成 `255.255.255.0` |
| **DR / BDR** | 广播网段中选出指定路由器 DR 与备份 BDR 统一交换 LSA；接 PC 的末梢口无邻居不选 DR |
| **LSDB 与 SPF** | `LSDB` 是全区域一致的“原始地图”；每台路由器以自己为根跑 SPF，算出各自的 `NextHop` 与 `Cost` |

### 3. 三大路由选型速查对照（第 18–25 课串联）

| 协议 / 路由 | 默认优先级（小优先） | 度量依据 | `network` 宣告写法 |
|---|---|---|---|
| **静态路由** | `Static = 60` | 无（手工写死方向） | `ip route-static 网段 正掩码 下一跳` |
| **RIPv2** | `RIP = 100` | 跳数（15 跳上限） | `network 主类网络号`（不写掩码） |
| **OSPF** | **`OSPF = 10`** | **开销 Cost**（基于带宽累加） | `network 网段 反掩码`（如 `0.0.0.255`） |

<!-- PAGE: 单区域实验拓扑、反掩码与完整配置 -->
## 二、单区域 OSPF（`Area 0`）拓扑与完整配置

### 1. 四路由器串联拓扑（`192.168.1.0–5.0/24`）

![OSPF 单区域四路由器串联拓扑与 DR 分布](img/ospf-single-area-topology.svg)

*图 25-1　实验十二单区域拓扑：五段 /24 网段串联，标注各路由器 Router-ID 及 LSDB 实测推算出的各段 DR。*

| 设备 | 接口与连线对端 | IP 地址 / 掩码 | `Router-ID` / `Area 0` 宣告 |
|---|---|---|---|
| **PC1** | `Eth0/0/1` → R1 `GE0/0/0` | `192.168.1.1/24` | 网关 `192.168.1.254` |
| **R1** | `G0/0/0`(PC1) / `G0/0/1`(R2 `G0/0/0`) | `192.168.1.254` / `192.168.2.1` | `RID 1.1.1.1`；宣告 `1.0`、`2.0`（反掩码 `0.0.0.255`） |
| **R2** | `G0/0/0`(R1) / `G0/0/1`(R3 `G0/0/0`) | `192.168.2.2` / `192.168.3.2` | `RID 2.2.2.2`；宣告 `2.0`、`3.0`（反掩码 `0.0.0.255`） |
| **R3** | `G0/0/0`(R2) / `G0/0/1`(R4 `G0/0/0`) | `192.168.3.3` / `192.168.4.3` | `RID 3.3.3.3`；宣告 `3.0`、`4.0`（反掩码 `0.0.0.255`） |
| **R4** | `G0/0/0`(R3) / `G0/0/1`(PC2) | `192.168.4.4` / `192.168.5.254` | `RID 4.4.4.4`；宣告 `4.0`、`5.0`（反掩码 `0.0.0.255`） |
| **PC2** | `Eth0/0/1` → R4 `GE0/0/1` | `192.168.5.1/24` | 网关 `192.168.5.254` |

### 2. 单区域（`Area 0`）四路由器 VRP 配置脚本（已实测跑通）

```text
# R1                                               # R2
u t m                                              u t m
system-view                                        system-view
sysname R1                                         sysname R2
int g 0/0/0                                        int g 0/0/0
 ip address 192.168.1.254 24                        ip address 192.168.2.2 24
 undo shutdown                                      undo shutdown
 quit                                               quit
int g 0/0/1                                        int g 0/0/1
 ip address 192.168.2.1 24                          ip address 192.168.3.2 24
 undo shutdown                                      undo shutdown
 quit                                               quit
ospf 1 router-id 1.1.1.1                           ospf 1 router-id 2.2.2.2
 area 0                                             area 0
  network 192.168.1.0 0.0.0.255                      network 192.168.2.0 0.0.0.255
  network 192.168.2.0 0.0.0.255                      network 192.168.3.0 0.0.0.255
  quit                                               quit
 quit                                               quit

# R3                                               # R4
u t m                                              u t m
system-view                                        system-view
sysname R3                                         sysname R4
int g 0/0/0                                        int g 0/0/0
 ip address 192.168.3.3 24                          ip address 192.168.4.4 24
 undo shutdown                                      undo shutdown
 quit                                               quit
int g 0/0/1                                        int g 0/0/1
 ip address 192.168.4.3 24                          ip address 192.168.5.254 24
 undo shutdown                                      undo shutdown
 quit                                               quit
ospf 1 router-id 3.3.3.3                           ospf 1 router-id 4.4.4.4
 area 0                                             area 0
  network 192.168.3.0 0.0.0.255                      network 192.168.4.0 0.0.0.255
  network 192.168.4.0 0.0.0.255                      network 192.168.5.0 0.0.0.255
  quit                                               quit
 quit                                               quit
```

<!-- PAGE: 单区域实测：状态机、路由表与 LSDB 解码 -->
## 三、单区域实测：邻居状态机、Cost 累加与 LSDB 一致性

### 1. 实测 1：邻居状态机与 `PC1 → PC2` 互通（`ttl=124`）

- **`display ospf peer brief` 抓到状态机活现场**：刚配完瞬间，R1↔R2 已达 **`Full`**，R2↔R3、R3↔R4 正处于 **`ExStart`**，R4 侧刚过 **`2-Way`**，数秒后全网邻居均收敛至 `Full`。
- **`PC1 ping 192.168.5.1` 实测全通**：`5/5` 收包（`0.00% packet loss`，`min/avg/max = 78/124/171 ms`），回显 **`ttl=124`**。因为本次 eNSP `PC Simulator` 初始 TTL 为 `128`，`128 - 4 = 124`，精确印证数据包经过 **`R1 → R2 → R3 → R4`** 四台路由器（区别于此前 Server 模拟器的初始 `255`）。

### 2. 实测 2：四台同框 LSDB 完全一致（7 条 LSA = 4 Router + 3 Network）

![OSPF 单区域 LSDB 与 DR 选举机制解码](img/ospf-lsdb-dr-explained.svg)

*图 25-2　R1–R4 实测 LSDB 均一致持有 4 条 Router LSA 与 3 条 Network LSA（分别由各网段 DR 产生）。*

### 3. 实测 3：完整路由表核验（`display ip routing-table`，`9 Destinations / 9 Routes`）

| 路由器 | 直连业务网段（`Direct, Pre 0`） | OSPF 学到网段（`Pre 10`）与实测 `Cost` | 下一跳 `NextHop` |
|---|---|---|---|
| **R1** | `1.0/24`、`2.0/24` | `3.0` (`Cost 2`)、`4.0` (`Cost 3`)、`5.0` (`Cost 4`) | `192.168.2.2` (`G0/0/1`) |
| **R2** | `2.0/24`、`3.0/24` | `1.0` (`Cost 2`)；`4.0` (`Cost 2`)、`5.0` (`Cost 3`) | `2.1` (`G0/0/0`)；`3.3` (`G0/0/1`) |
| **R3** | `3.0/24`、`4.0/24` | `1.0` (`Cost 3`)、`2.0` (`Cost 2`)；`5.0` (`Cost 2`) | `3.2` (`G0/0/0`)；`4.4` (`G0/0/1`) |
| **R4** | `4.0/24`、`5.0/24` | `1.0` (`Cost 4`)、`2.0` (`Cost 3`)、`3.0` (`Cost 2`) | `192.168.4.3` (`G0/0/0`) |

<!-- PAGE: 多区域改造（Area 18 / 0 / 36）与排错实录 -->
## 四、多区域 OSPF（`Area 18 — Area 0 — Area 36`）改造与实测

### 1. 多区域划分原则与 ABR 边界（PPT 多区域实验）

![OSPF 多区域划分与 3 类 Sum-Net LSA 传递](img/ospf-multi-area-sumnet.svg)

*图 25-3　多区域改造：R2 与 R3 作为 ABR 连接非骨干区（Area 18 / 36）与骨干区（Area 0），跨区靠 Sum-Net 传递。*

### 2. 课堂排错实录：为什么不能直接 `undo area 1`？

- **实操报错**：将试验用 `area 1 / 2` 改回老师 PPT 要求的 `area 18 / 36` 时，直接敲 `undo area 1` 无法删掉还包含 `network` 的旧区域，导致随后在 `area 36` 敲 `network 192.168.4.0 0.0.0.255` 时触发 VRP 报错：  
  `Error: The specified network command has been occupied by another area or process.`（新区域下 `Area: 0.0.0.18 / 0.0.0.36` 为空）。
- **彻底解法**：在旧区域内逐条 `undo network` 后再 `undo area`，或直接 **`undo ospf 1` + `y` 重建 OSPF 进程**，不仅零报错，还能立刻清光旧 `Area 0` 残留 LSA（原本 `Age` 需等 3600 s 才老化）。

### 3. 多区域（`Area 18 / 0 / 36`）洁净重建配置脚本

```text
# R1（先删旧进程再建 Area 18）                     # R2（ABR：2.0 进 Area 18，3.0 进 Area 0）
system-view                                        system-view
undo ospf 1                                        undo ospf 1
y                                                  y
ospf 1 router-id 1.1.1.1                           ospf 1 router-id 2.2.2.2
 area 18                                            area 18
  network 192.168.1.0 0.0.0.255                      network 192.168.2.0 0.0.0.255
  network 192.168.2.0 0.0.0.255                      quit
  quit                                              area 0
 quit                                                network 192.168.3.0 0.0.0.255
                                                     quit
                                                    quit

# R3（ABR：3.0 进 Area 0，4.0 进 Area 36）          # R4（先删旧进程再建 Area 36）
system-view                                        system-view
undo ospf 1                                        undo ospf 1
y                                                  y
ospf 1 router-id 3.3.3.3                           ospf 1 router-id 4.4.4.4
 area 0                                             area 36
  network 192.168.3.0 0.0.0.255                      network 192.168.4.0 0.0.0.255
  quit                                               network 192.168.5.0 0.0.0.255
 area 36                                             quit
  network 192.168.4.0 0.0.0.255                     quit
  quit
 quit
```

<!-- PAGE: 多区域 LSDB 实证、证据边界与本课小结 -->
## 五、多区域实测：`Sum-Net`（3 类 LSA）与路由表全核验

| 路由器 | 实测 `display ospf lsdb` 所属区域与条数 | 3 类 `Sum-Net` LSA 详情（跨区汇总） | `display ip routing-table` |
|---|---|---|---|
| **R1** | 仅 `Area: 0.0.0.18`（2 Router + 1 Network + **3 Sum-Net**） | `5.0`(M=3)、`4.0`(M=2)、`3.0`(M=1)，均 `AdvRouter 2.2.2.2` | `9 Destinations / 9 Routes`（全 `Pre 10`） |
| **R2 (ABR)** | `Area: 0.0.0.0`（含 4 Sum-Net）+ `Area: 0.0.0.18`（含 3 Sum-Net） | 负责在 `Area 18` 与 `Area 0` 之间双向转告 `Sum-Net` | `9 Destinations / 9 Routes`（全 `Pre 10`） |
| **R3 (ABR)** | `Area: 0.0.0.0`（含 4 Sum-Net）+ `Area: 0.0.0.36`（含 3 Sum-Net） | 负责在 `Area 0` 与 `Area 36` 之间双向转告 `Sum-Net` | `9 Destinations / 9 Routes`（全 `Pre 10`） |
| **R4** | 仅 `Area: 0.0.0.36`（2 Router + 1 Network + **3 Sum-Net**） | `3.0`(M=1)、`2.0`(M=2)、`1.0`(M=3)，均 `AdvRouter 3.3.3.3` | `9 Destinations / 9 Routes`（全 `Pre 10`） |

> **小知识**：思科设备在路由表中会把区域间路由标成 `O IA`，而华为 VRP `display ip routing-table` 仍统一显示为 `OSPF`（`Pre 10`），是否跨区域要进 `display ospf lsdb` 看有没有 **`Sum-Net`（3 类 LSA）**。

## 六、实验完成状态与证据边界

| 实验项目 | 当前状态（均已通过实机截图核实） |
|---|---|
| 单区域 `display ospf peer brief` & `PC1 ping 192.168.5.1` | **已实测核实**（邻居 `2-Way/ExStart → Full`，`5/5` 全通、`ttl=124`） |
| 单区域 4 台 `display ospf lsdb` & `display ip routing-table` | **已实测核实**（7 条 LSA 完全一致，各 9 条路由 `Pre 10`，Cost 2/3/4） |
| 多区域（`Area 18 / 0 / 36`）4 台 `display ospf lsdb` | **已实测核实**（零残留旧区，清晰出现 `0.0.0.18`/`0.0.0.0`/`0.0.0.36` 与 `Sum-Net`） |
| 多区域 4 台 `display ip routing-table` | **已实测核实**（四台均 `9 Destinations / 9 Routes`，`Pre 10` 全网可达） |

## 七、本课小结

1. **OSPF 核心三要素**：手工写死唯一 **`router-id`**、单区域全进 **`area 0`**、`network` 后必须跟**反掩码**（`0.0.0.255`）。
2. **LSDB 读图口诀**：单区域只有 **1 类 `Router`** 与 **2 类 `Network`**（`LinkState ID` 是 DR 接口 IP）；多区域后由 **ABR** 生成 **3 类 `Sum-Net`** 跨区传递路由。
3. **排错技巧**：挪动网段归属区域时若遇 `occupied` 报错，直接 **`undo ospf 1` 重建进程**最干净。

核对资料 [OSPFv2（RFC 2328）](https://datatracker.ietf.org/doc/html/rfc2328) · [第 24 课 RIPv2 与静态协同](../class24/class24.md)
