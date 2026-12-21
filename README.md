# 电梯调度模拟系统 — Elevator Dispatch Simulation System

[![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0-red.svg)](https://github.com/the-shop/mitnc/blob/main/LICENSE)

## 项目简介

本项目是一个基于 **Java SE + Swing** 的电梯调度模拟系统，采用 **MVC 四层架构**（View / Controller / Model / DB），
通过 **离散时间仿真**（1 时间步 = 1 秒）复现多部电梯在随机客流下的协同运行过程。

系统支持：

- **参数配置**：楼层数 4~20、电梯数量 1~4、乘客到达率 5%~100%、仿真速度可调
- **客流模式**：均匀分布 / 上班高峰 / 下班高峰
- **单梯调度算法**：LOOK 与 SCAN 在线切换
- **多梯分配策略**：基于预计到达时间（ETA）的代价模型，叠加满载惩罚与逆向惩罚
- **运行控制**：开始 / 暂停 / 单步执行 / 重置 / 手动投放乘客
- **运行动画**：Java2D 自绘井道、轿厢、等待队列、停靠点与运行方向，固定绘制图例与列标题
- **统计指标**：12 项实时指标 + 乘客状态列表 + 运行日志
- **数据持久化**：运行记录序列化保存、历史查看、清空，含数据完整性校验
- **内置操作说明**：按 F1 或点击「操作说明」按钮随时唤出，无需翻阅外部文档

---

## 一、如何运行

### 方式 A：直接运行（推荐）

双击顶层的 **`电梯调度模拟系统.jar`**，或双击 **`run.bat`**。

### 方式 B：重新编译后运行

双击顶层的 **`build.bat`**。脚本会：

1. 编译 `ElevatorSim\src\` 下的全部源码，输出到 `ElevatorSim\out\production\ElevatorSim\`；
2. 生成 `manifest.txt`；
3. 在顶层打包出 `电梯调度模拟系统.jar`（**jar 名自动取自当前目录名**，目录改名后 jar 名随之变化）。

随后按方式 A 运行即可。

### 方式 C：命令行运行

在**顶层目录**下执行：

```
javac --release 21 -encoding UTF-8 -d ElevatorSim\out\production\ElevatorSim ^
      ElevatorSim\src\Main.java ElevatorSim\src\model\*.java ElevatorSim\src\controller\*.java ^
      ElevatorSim\src\db\*.java ElevatorSim\src\view\*.java
jar --create --file 电梯调度模拟系统.jar --manifest manifest.txt -C ElevatorSim\out\production\ElevatorSim .
java -jar 电梯调度模拟系统.jar
```

### 方式 D：用 IntelliJ IDEA 打开

工程已按 IDEA 标准形态组织（`ElevatorSim\` 内含 `.idea\` 与 `ElevatorSim.iml`），可直接打开：

1. IDEA → `File` → `Open`，选择 **`ElevatorSim`** 子目录（这才是工程根，不是顶层目录）；
2. 若提示 JDK 未配置，在 `File` → `Project Structure` 中把 SDK 指到 **JDK 21**（本机为 `D:\System\JDK21`）；
3. 选择运行配置 **ElevatorSim**（已内置：主类 `Main`，工作目录为工程根目录），点击运行即可。

> 工程约定：`src` 为源码根，编译输出目录为 `out\production\ElevatorSim`（IDEA 默认输出约定）。
> 该路径与 `build.bat` 中的 `OUTDIR` 完全一致，因此「IDEA 编译」与「脚本编译」产出同一份目录。

---

## 二、操作说明

> 程序内已内置完整的《操作说明》，运行后按 **F1** 或点击右上角「操作说明 (F1)」按钮即可查看。
> 下面是最短上手路径。

### 三步完成一次仿真

| 步骤 | 操作 | 位置 | 你会看到什么 |
|---|---|---|---|
| **1. 设置参数** | 设置楼层数、电梯数量、到达率、客流模式与单梯算法（可直接用默认的 10 层 3 梯） | 左侧「① 仿真参数」 | 到达率标签实时显示当前百分比；底部状态栏同步显示参数摘要 |
| **2. 开始仿真** | 点击「开始仿真」或按 **F5** | 左侧「② 运行控制」 | 按钮变为「暂停仿真」，状态栏显示「仿真运行中…」，中部画面开始动画 |
| **3. 查看结果** | 在右侧切换页签查看统计指标、乘客列表与运行日志；需要留档时点击「保存记录」 | 右侧统计信息区 / 左侧「③ 数据管理」 | 12 项指标实时刷新；保存后弹出成功提示并生成数据文件 |

### 界面区域

| 区域 | 位置 | 内容 |
|---|---|---|
| 参数与运行控制 | 左侧栏 | 快速上手、① 仿真参数、② 运行控制、③ 数据管理 |
| 运行动画 | 中部 | 图例、列标题、楼层标尺、等待乘客标签、各电梯井道与轿厢 |
| 统计信息 | 右侧栏 | 运行统计 / 乘客列表 / 运行日志 三个页签 |
| 状态栏 | 底部 | 当前运行状态、参数摘要、数据文件路径 |

### 参数说明

| 参数 | 取值范围 | 说明 |
|---|---|---|
| 楼层数 | 4 ~ 20 | 楼宇总层数。**修改后需点击「重置仿真」才会生效** |
| 电梯数量 | 1 ~ 4 | 井道数量。**修改后需点击「重置仿真」才会生效** |
| 到达率 | 5% ~ 100% | 每个时间步生成乘客的概率，**运行中可实时调整** |
| 客流模式 | 均匀分布 / 上班高峰 / 下班高峰 | 上班高峰约八成乘客从 1 层出发；下班高峰约八成返回 1 层 |
| 单梯算法 | LOOK / SCAN | LOOK 运行到当前方向上最后一个请求层即折返；SCAN 必须运行到端点才折返 |
| 仿真速度 | 0.5× ~ 8× | **仅影响动画播放速度，不影响调度结果与统计数值** |

### 画面图例

| 视觉元素 | 含义 |
|---|---|
| 蓝色标签（如 →7F） | 该层有**上行**等待乘客，数字为目的楼层 |
| 橙色标签（如 →2F） | 该层有**下行**等待乘客，数字为目的楼层 |
| 蓝色轿厢 | 电梯正在运行 |
| 绿色轿厢 | 电梯正在开门上下客 |
| 灰色轿厢 | 电梯待机 |
| 井道右缘的深色小圆点 | 该梯当前登记的**停靠点** |
| 标签后方的 +N | 该层还有 N 名乘客未显示 |

### 快捷键

| 按键 | 功能 |
|---|---|
| **F1** | 打开 / 关闭操作说明 |
| **F5** | 开始仿真 / 暂停仿真 |
| **F6** | 单步执行（暂停状态下有效） |
| **F7** | 重置仿真 |
| **F8** | 添加一名乘客 |

---

## 三、文件结构

本项目采用「**顶层放交付物、子目录放 IDEA 工程**」的两级结构：

```
电梯调度模拟系统\                        ← 交付顶层
├─ 电梯调度模拟系统.jar                  ← ★ 可执行程序（双击运行）
├─ 电梯调度模拟系统课程设计报告.docx       ← ★ 课程设计报告
├─ ElevatorSim\                          ← ★ IntelliJ IDEA 工程（标准 MVC 分包）
│  ├─ ElevatorSim.iml                    ← 模块文件：src 为源码根
│  ├─ .idea\                             ← 工程配置（JDK 21 语言级别、模块注册、运行配置）
│  │  ├─ misc.xml / modules.xml / vcs.xml / workspace.xml / .gitignore
│  │  └─ runConfigurations\ElevatorSim.xml
│  ├─ src\                               ← 源码
│  │  ├─ Main.java                       ← 程序入口
│  │  ├─ model\                          ← 模型层：Elevator / Passenger / SimulationStats + 4 个枚举
│  │  ├─ controller\                     ← 控制层：SimulationEngine / ElevatorController / 分配策略
│  │  ├─ db\                             ← 数据层：DatabaseManager（含 UTF-8 序列化流）
│  │  └─ view\                           ← 视图层：MainFrame / ElevatorPanel / StatsPanel / UITheme / HelpDialog
│  └─ out\production\ElevatorSim\        ← 编译产物（IDEA 默认约定，与 build.bat 一致）
├─ build.bat                             ← 一键编译并打包
├─ run.bat                               ← 一键运行
├─ manifest.txt                          ← jar 清单（由 build.bat 生成）
├─ generate_report.py                    ← 由 Markdown 源与配图生成报告 DOCX
├─ README.md                             ← 本文件
├─ docs\images\                          ← 报告配图（13 张）
├─ docs\report_src\                      ← 报告 Markdown 源（part1 ~ part4）
└─ tools\                                ← 开发辅助工具（SelfTest / ShotTool / DiagramTool）
```

**说明**：`docs\`、`tools\` 与各脚本属于**开发与文档辅助材料**，不是工程源码的一部分，因此与 jar、报告一起放在顶层，
不进入 `ElevatorSim\` 工程目录——这样用 IDEA 打开工程时看到的只有标准工程文件。

---

## 四、运行环境

- JDK 21 及以上（源码按 `--release 21` 编译，class 主版本号 65；jar 由 Oracle JDK 21.0.12.1 构建）
- Windows 操作系统（图形界面依赖 AWT/Swing）
- 无需任何第三方依赖库
- 生成报告 DOCX 另需 Python 3 + `python-docx`

---

## 五、技术要点

- **LOOK / SCAN 差异收敛**：两者共享到站判定与开关门逻辑，仅在「当前方向无请求」时分支——LOOK 立即反向，SCAN 运行至端点后反向
- **ETA 代价模型**：空闲距离 + 顺路直达 + 折返代价，满载惩罚 40 步、逆向惩罚 6 步
- **「先离开本层」约束**：`mustLeaveFloor` 标志位消除满载时「到站—开门—登记停靠点—再开门」的无限循环
- **方向过滤 + 超时放行**：同向乘客优先上梯，等待超过 25 秒可登任意方向电梯，保证系统活性
- **仿真与渲染解耦**：`SimulationEngine` 不持有任何 Swing 组件，可在无界面环境下逐时间步校验
- **可复现随机客流**：固定随机种子，相同参数下客流序列完全一致，支撑算法对照实验
- **严格 UTF-8 序列化**：自定义 `UTF8ObjectOutputStream` / `UTF8ObjectInputStream`，配合乱码特征检测实现数据完整性校验
- **内嵌操作说明**：`HelpDialog` 用 `JEditorPane` 渲染 HTML 说明，内容面板通过 `createContent` 公开，使报告配图与真实界面共用同一份代码
- **面向新手的界面引导**：分区按操作顺序编号、参数范围写入标签、动画区固定图例与列标题、状态栏常驻参数摘要、全控件悬浮提示

---

## 六、回归测试

`tools/SelfTest.java` 覆盖 5 组参数配置、累计约 6800 个仿真时间步，全部通过：

```
javac --release 21 -encoding UTF-8 -cp ElevatorSim\out\production\ElevatorSim -d tools-out tools\SelfTest.java
java -cp "ElevatorSim\out\production\ElevatorSim;tools-out" SelfTest
```

| 参数配置 | 算法 | 生成 | 完成 | 平均等待(s) | 平均乘梯(s) | 总停靠 | 总运行层数 |
|---|---|---|---|---|---|---|---|
| 10 层 3 梯 均匀客流 | LOOK | 486 | 471 | 25.6 | 12.3 | 719 | 1249 |
| 10 层 3 梯 均匀客流 | SCAN | 486 | 470 | 27.1 | 12.5 | 718 | 1284 |
| 8 层 1 梯 上班高峰 | LOOK | 328 | 265 | 176.9 | 13.8 | 240 | 418 |
| 20 层 4 梯 下班高峰 | SCAN | 858 | 355 | 150.7 | 81.5 | 1078 | 1487 |
| 4 层 1 梯 满载压力 | LOOK | 2396 | 1563 | 342.7 | 10.0 | 462 | 462 |

> 数据由 `SelfTest` 于 JDK 21.0.12.1 下实测输出，与课程设计报告表 4-4 一致。
