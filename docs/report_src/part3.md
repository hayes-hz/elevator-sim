# 第三章 系统实现

## 3.1 开发环境

本系统的开发环境配置如下表所示。

表 3-1  开发环境表

| 项目 | 配置 |
| --- | --- |
| 操作系统 | Windows 11 专业版 (64 位) |
| 开发语言 | Java 21 (LTS 版本，源码按 release 21 编译) |
| 开发工具 | IntelliJ IDEA（工程位于 ElevatorSim 子目录，含 .idea 配置与 ElevatorSim.iml 模块文件） |
| GUI 框架 | Java Swing + Java2D |
| 构建方式 | IDEA 内直接编译运行，或顶层 build.bat（javac 编译 + jar 打包） |
| 编译输出 | ElevatorSim/out/production/ElevatorSim（IDEA 默认输出约定） |
| 字符编码 | UTF-8（编译参数 -encoding UTF-8） |
| 运行方式 | 双击顶层的 电梯调度模拟系统.jar，或用 run.bat 启动，或在 IDEA 中打开 ElevatorSim 工程运行 |

## 3.2 项目结构

项目的目录结构如下所示，采用按功能分包的方式组织代码。

<<CODE>>
电梯调度模拟系统/                           // 交付顶层
├── 电梯调度模拟系统.jar                    // 可执行程序
├── 电梯调度模拟系统课程设计报告.docx         // 课程设计报告
├── ElevatorSim/                           // IntelliJ IDEA 工程
│   ├── ElevatorSim.iml                    // IDEA 模块文件（src 为源码根）
│   ├── .idea/                             // IDEA 工程配置（语言级别、模块与运行配置）
│   ├── src/                               // 源码目录
│   │   ├── Main.java                      // 程序入口
│   │   ├── model/                         // 模型层
│   │   │   ├── Direction.java             // 方向枚举
│   │   │   ├── ElevatorState.java         // 运行状态枚举
│   │   │   ├── RunMode.java               // 单梯算法枚举（LOOK / SCAN）
│   │   │   ├── TrafficPattern.java        // 客流模式枚举
│   │   │   ├── Passenger.java             // 乘客实体
│   │   │   ├── Elevator.java              // 电梯实体与运行算法
│   │   │   └── SimulationStats.java       // 统计快照
│   │   ├── controller/                    // 控制层
│   │   │   ├── DispatchStrategy.java      // 分配策略接口
│   │   │   ├── EtaDispatchStrategy.java   // ETA 最短优先策略
│   │   │   ├── ElevatorController.java    // 调度控制器
│   │   │   └── SimulationEngine.java      // 仿真引擎
│   │   ├── db/                            // 数据层
│   │   │   └── DatabaseManager.java       // 数据管理器（含 UTF-8 序列化流）
│   │   └── view/                          // 视图层
│   │       ├── UITheme.java               // 界面主题、悬浮提示与圆角按钮
│   │       ├── HelpDialog.java            // 内置操作说明对话框
│   │       ├── ElevatorPanel.java         // 运行动画面板
│   │       ├── StatsPanel.java            // 统计 / 乘客 / 日志面板
│   │       ├── PassengerTableModel.java   // 表格数据模型
│   │       └── MainFrame.java             // 主界面
│   └── out/production/ElevatorSim/        // 编译输出目录（IDEA 默认约定）
├── build.bat                              // 一键编译并打包
├── run.bat                                // 一键运行
├── manifest.txt                           // jar 清单（由 build.bat 生成）
├── generate_report.py                     // 报告生成脚本
├── README.md                              // 项目说明
├── docs/                                  // 文档与配图
└── tools/                                 // 开发辅助工具（非交付运行代码）
    ├── SelfTest.java                      // 逻辑回归测试
    ├── ShotTool.java                      // 界面截图工具
    └── DiagramTool.java                   // 报告配图生成工具
<</CODE>>

项目按照 MVC 架构进行分包：model 包存放实体类与枚举，controller 包存放调度与仿真推进逻辑，db 包存放数据管理类，view 包存放界面类。这种组织方式使代码结构清晰、职责边界明确，也使各层可以独立编译与测试。

交付目录采用「顶层放交付物、子目录放工程」的两级结构：顶层直接放置可执行程序与课程设计报告，IntelliJ IDEA 工程则完整收在 ElevatorSim 子目录中。这样安排的目的在于把「交付物」与「工程源码」分开——验收者打开顶层目录即可看到可直接双击运行的程序与报告，而用 IDEA 打开 ElevatorSim 时看到的只有标准工程文件，不会被文档与辅助脚本干扰。docs、tools 以及各构建脚本属于开发与文档辅助材料，同样放在顶层，不进入工程目录。

除源码本身外，工程按 IntelliJ IDEA 的标准形态组织，使工程可以直接被 IDEA 打开而不需要任何手工配置：

（1）ElevatorSim.iml 是 IDEA 的模块描述文件，其中声明 src 为源码根目录，并通过 inherit-compiler-output 继承工程输出目录；

（2）.idea/misc.xml 声明工程的 JDK 语言级别为 JDK 21，并把编译输出目录指定为工程根目录（即 ElevatorSim 子目录）下的 out；

（3）.idea/modules.xml 登记模块文件的位置；.idea/runConfigurations/ElevatorSim.xml 内置了一个名为 ElevatorSim 的 Application 运行配置，主类为 Main，工作目录为工程根目录；

（4）由于模块继承了工程输出目录，IDEA 的实际编译产物落在 ElevatorSim/out/production/ElevatorSim 下——这一路径与顶层 build.bat 中的 OUTDIR 完全一致，因此"用 IDEA 编译"和"用脚本编译"产出的是同一份目录结构，不会出现两套互不相认的 class 文件。

## 3.3 核心代码实现

### 3.3.1 程序入口 Main.java

Main 类是程序的入口点，负责设置系统编码、安装界面主题，并在 Swing 事件分发线程中启动主窗口。核心代码如下：

<<CODE>>
public static void main(String[] args) {
    // 1) 编码层面：从根源上避免中文乱码
    System.setProperty("file.encoding", "UTF-8");
    System.setProperty("sun.jnu.encoding", "UTF-8");
    System.setProperty("sun.stdout.encoding", "UTF-8");

    // 2) 界面层面：系统外观 + 微软雅黑全局字体
    UITheme.install();

    // 3) 启动主窗口
    SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
}
<</CODE>>

主窗口的创建被放入 SwingUtilities.invokeLater 中，保证所有界面组件都在事件分发线程（EDT）中被构造与修改，这是 Swing 开发中避免线程安全问题的一条基本准则。

### 3.3.2 电梯实体 Elevator.java

Elevator 类是系统的核心模型，采用「停靠楼层集合 + 当前方向」的方式建模：stops 保存所有需要停靠的楼层，电梯每推进一步就在集合内查找当前方向上的下一个目标层。核心的 step 方法如下：

<<CODE>>
public boolean step(RunMode mode) {
    if (state == ElevatorState.DOOR_OPEN) {
        if (--doorTimer <= 0) {
            if (isIdle()) {
                direction = Direction.IDLE;
                state = ElevatorState.IDLE;
                mustLeaveFloor = false;
            } else {
                state = ElevatorState.MOVING;
                mustLeaveFloor = true;
            }
        }
        return false;
    }

    if (isIdle()) {
        direction = Direction.IDLE;
        state = ElevatorState.IDLE;
        mustLeaveFloor = false;
        return false;
    }

    if (direction == Direction.IDLE) {
        direction = chooseDirection();
    }

    // 到达需要停靠的楼层（刚服务过的楼层必须先离开再回来）
    if (stops.contains(currentFloor) && !mustLeaveFloor) {
        arrive();
        return true;
    }

    // 端点强制反向
    if (direction == Direction.UP && currentFloor >= maxFloor) {
        direction = Direction.DOWN;
        return false;
    }
    if (direction == Direction.DOWN && currentFloor <= minFloor) {
        direction = Direction.UP;
        return false;
    }

    if (mode == RunMode.LOOK) {
        // LOOK：该方向上已无请求即提前反向，不必跑到端点
        Integer next = (direction == Direction.UP)
                ? stops.ceiling(currentFloor)
                : stops.floor(currentFloor);
        if (next == null) {
            direction = direction.reverse();
            return false;
        }
    }

    // 移动一层
    int before = currentFloor;
    if (direction == Direction.UP) {
        currentFloor = Math.min(maxFloor, currentFloor + 1);
    } else if (direction == Direction.DOWN) {
        currentFloor = Math.max(minFloor, currentFloor - 1);
    }
    if (currentFloor != before) {
        totalTravel++;
        mustLeaveFloor = false;
    }
    state = ElevatorState.MOVING;
    return false;
}
<</CODE>>

step 方法的返回值为「本步是否到站开门」。控制器只有在返回 true 时才执行上下客逻辑，从而保证一次到站只触发一次客流交换。

其中 stops.ceiling(currentFloor) 与 stops.floor(currentFloor) 分别取出「不小于当前层的最近停靠点」与「不大于当前层的最近停靠点」，这一对查询正是 LOOK 与 SCAN 共用方向决策的基石。

### 3.3.3 乘客实体 Passenger.java

Passenger 类实现 Serializable 接口以支持对象序列化。它的时间字段全部以"模拟秒"为单位，并用 -1 表示"尚未发生"。核心代码如下：

<<CODE>>
public class Passenger implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int UNASSIGNED = -1;
    public static final int TIME_UNSET = -1;

    private final int id;
    private final int sourceFloor;
    private final int destFloor;
    private final int arriveTime;

    private int boardTime = TIME_UNSET;
    private int finishTime = TIME_UNSET;
    private int elevatorId = UNASSIGNED;

    /** 乘客期望的运行方向 */
    public Direction getDirection() {
        if (destFloor > sourceFloor) {
            return Direction.UP;
        }
        if (destFloor < sourceFloor) {
            return Direction.DOWN;
        }
        return Direction.IDLE;
    }

    public boolean isWaiting() {
        return boardTime == TIME_UNSET;
    }

    public boolean isRiding() {
        return boardTime != TIME_UNSET && finishTime == TIME_UNSET;
    }

    /** 等待时长；未上梯时按当前时刻计算 */
    public int getWaitTime(int now) {
        int end = (boardTime != TIME_UNSET) ? boardTime : now;
        return Math.max(0, end - arriveTime);
    }
}
<</CODE>>

isWaiting 与 isRiding 两个判定方法取代了显式的状态字段，使乘客状态完全由三个时间戳推导得出，避免了状态字段与时间戳之间可能出现的不一致。

### 3.3.4 调度控制器 ElevatorController.java

ElevatorController 负责两件事：把新请求分配给合适的电梯，以及在电梯到站时协调上下客。核心代码如下：

<<CODE>>
/** 接收一个新乘客：登记到等待队列并分配电梯 */
public void submit(Passenger p) {
    waiting.add(p);
    assign(p);
}

/** 按当前策略为乘客分配电梯，并把其起始层登记为该电梯的停靠点 */
public void assign(Passenger p) {
    Elevator e = strategy.select(elevators, p);
    if (e == null) {
        return;
    }
    p.setElevatorId(e.getId());
    e.addStop(p.getSourceFloor());
}

/** 到站处理：先下客，再上客，最后为未上梯的乘客重新登记停靠点 */
private void exchange(Elevator e, int now) {
    int floor = e.getCurrentFloor();

    Iterator<Passenger> riding = e.getPassengers().iterator();
    while (riding.hasNext()) {
        Passenger p = riding.next();
        if (p.getDestFloor() == floor) {
            p.setFinishTime(now);
            riding.remove();
        }
    }

    Direction dir = e.getDirection();
    boolean freeToTake = e.isIdle();

    Iterator<Passenger> it = waiting.iterator();
    while (it.hasNext()) {
        Passenger p = it.next();
        if (p.getSourceFloor() != floor || p.getElevatorId() != e.getId()) {
            continue;
        }
        if (!e.hasRoom()) {
            break;
        }
        boolean sameDirection = p.getDirection() == dir || dir == Direction.IDLE;
        boolean patient = (now - p.getArriveTime()) >= PATIENT_WAIT;
        if (freeToTake || sameDirection || patient) {
            p.setBoardTime(now);
            e.board(p);
            e.addStop(p.getDestFloor());
            it.remove();
        }
    }

    // 同层仍有本梯的乘客未能上梯 → 重新登记停靠点，待电梯折返后再服务
    for (Passenger p : waiting) {
        if (p.getSourceFloor() == floor && p.getElevatorId() == e.getId()) {
            e.addStop(floor);
            break;
        }
    }
}
<</CODE>>

上客环节采用「同向优先 + 超时放行」的规则：只有当乘客期望方向与电梯当前方向一致（或电梯已无其他任务）时才允许上梯，这符合真实电梯的使用习惯；同时设置 25 秒的等待阈值，等待超过该时长的乘客可以登上任意方向的电梯，从而保证系统不会出现个别乘客永久得不到服务的情况。

### 3.3.5 分配策略 EtaDispatchStrategy.java

分配策略被抽象为 DispatchStrategy 接口，目前提供了基于预计到达时间的实现。核心代码如下：

<<CODE>>
public class EtaDispatchStrategy implements DispatchStrategy {

    /** 满载惩罚（时间步） */
    private static final int FULL_PENALTY = 40;
    /** 逆向惩罚（时间步） */
    private static final int OPPOSITE_PENALTY = 6;

    @Override
    public Elevator select(List<Elevator> elevators, Passenger passenger) {
        Elevator best = null;
        int bestCost = Integer.MAX_VALUE;
        for (Elevator e : elevators) {
            int cost = e.estimateArrival(passenger.getSourceFloor(),
                                         passenger.getDirection());
            if (!e.hasRoom()) {
                cost += FULL_PENALTY;
            }
            if (e.getDirection() != Direction.IDLE
                    && e.getDirection() != passenger.getDirection()) {
                cost += OPPOSITE_PENALTY;
            }
            if (cost < bestCost) {
                bestCost = cost;
                best = e;
            }
        }
        return best;
    }
}
<</CODE>>

策略模式的使用使得更换分配算法只需新增一个 DispatchStrategy 实现并在控制器中切换，无需改动控制器的任何其他代码。

### 3.3.6 仿真引擎 SimulationEngine.java

SimulationEngine 负责时间推进、客流生成与日志记录，它不持有任何 Swing 组件。核心代码如下：

<<CODE>>
/** 推进一个仿真时间步（1 步 = 1 秒） */
public void tick() {
    tick++;
    generatePassengers();
    for (Elevator e : controller.getElevators()) {
        controller.advance(e, tick);
    }
}

private void generatePassengers() {
    if (random.nextDouble() < arriveRate) {
        spawn();
        if (random.nextDouble() < 0.2) {
            spawn();
        }
    }
}

private void spawn() {
    int source;
    int dest;
    switch (pattern) {
        case UP_PEAK:
            source = random.nextDouble() < 0.8 ? 1 : randomFloor();
            dest = randomFloorExcept(source);
            break;
        case DOWN_PEAK:
            dest = random.nextDouble() < 0.8 ? 1 : randomFloor();
            source = randomFloorExcept(dest);
            break;
        default:
            source = randomFloor();
            dest = randomFloorExcept(source);
    }

    Passenger p = new Passenger(++passengerCounter, source, dest, tick);
    allPassengers.add(p);
    controller.submit(p);
    log(String.format("P%02d  %dF→%dF  %s请求，分配 %s",
            p.getId(), source, dest, p.getDirection().getLabel(),
            controller.getElevatorById(p.getElevatorId())));
}
<</CODE>>

随机数使用固定种子（RANDOM_SEED = 20261224L），因此在相同的参数配置下，每次运行生成的客流序列完全一致，这为第四节的算法对比测试提供了可复现的前提。

### 3.3.7 动画面板 ElevatorPanel.java

ElevatorPanel 不含任何子控件，全部图形由 paintComponent 方法借助 Java2D 绘制。轿厢与井道的绘制代码如下：

<<CODE>>
private void drawShaft(Graphics2D g2, Elevator e, int x, int shaftWidth,
                       int floors, int floorHeight, int baseline) {
    int top = baseline - (floors - 1) * floorHeight - floorHeight / 2;
    int bottom = baseline + Math.min(floorHeight / 2, BOTTOM - 6);

    g2.setColor(new Color(238, 241, 246));
    g2.fillRoundRect(x, top, shaftWidth, bottom - top, 6, 6);
    g2.setColor(UITheme.GRID);
    g2.setStroke(new BasicStroke(1.2f));
    g2.drawRoundRect(x, top, shaftWidth, bottom - top, 6, 6);

    int carHeight = Math.max(22, Math.min(46, floorHeight - 10));
    int carWidth = shaftWidth - 12;
    int carX = x + 6;
    int carY = baseline - (e.getCurrentFloor() - 1) * floorHeight
             - carHeight / 2 - 4;

    Color carColor;
    if (e.getState() == ElevatorState.DOOR_OPEN) {
        carColor = UITheme.SUCCESS;      // 开门：绿色
    } else if (e.getDirection() == Direction.IDLE) {
        carColor = UITheme.NEUTRAL;      // 待机：灰色
    } else {
        carColor = UITheme.ACCENT;       // 运行：天蓝色
    }
    g2.setColor(carColor);
    g2.fillRoundRect(carX, carY, carWidth, carHeight, 8, 8);

    g2.setColor(Color.WHITE);
    int centerX = carX + carWidth / 2;
    g2.setFont(UITheme.font(Font.BOLD, 11));
    String title = "E" + e.getId() + " " + e.getDirection().getArrow();
    g2.drawString(title, centerX - g2.getFontMetrics().stringWidth(title) / 2,
                  carY + 13);

    // 停靠点标记
    g2.setColor(UITheme.PRIMARY);
    for (Integer stop : e.getStops()) {
        int sy = baseline - (stop - 1) * floorHeight;
        g2.fillOval(x + shaftWidth - 7, sy - 3, 5, 5);
    }
}
<</CODE>>

由于面板在每次刷新时都从电梯对象读取当前楼层与状态重新绘制，画面上呈现的位移必然与后台算法计算出的状态一致，不存在"动画与逻辑不同步"的问题。

### 3.3.8 数据管理 DatabaseManager.java

DatabaseManager 负责运行记录的序列化读写。核心代码如下：

<<CODE>>
/** 保存一次仿真记录，追加到历史列表尾部 */
public synchronized boolean saveRun(String algorithm, String pattern, int floors,
                                    int elevators, int seconds,
                                    SimulationStats stats, List<Passenger> finished) {
    List<Map<String, Object>> records = readRecords();

    Map<String, Object> record = new LinkedHashMap<>();
    record.put("savedAt", LocalDateTime.now().format(TIME_FORMAT));
    record.put("algorithm", algorithm);
    record.put("pattern", pattern);
    record.put("floors", floors);
    record.put("elevators", elevators);
    record.put("seconds", seconds);
    record.put("avgWait", round1(stats.getAvgWait()));
    record.put("avgRide", round1(stats.getAvgRide()));
    record.put("totalStops", stats.getTotalStops());
    record.put("detail", new ArrayList<>(finished));

    records.add(record);
    while (records.size() > MAX_RECORDS) {
        records.remove(0);
    }
    return writeRecords(records);
}
<</CODE>>

为保证中文在任何平台上都不乱码，系统自定义了一对 UTF-8 序列化流：

<<CODE>>
/** 以严格 UTF-8 编码写出字符串的 ObjectOutputStream */
static class UTF8ObjectOutputStream extends ObjectOutputStream {

    UTF8ObjectOutputStream(OutputStream out) throws IOException {
        super(out);
    }

    @Override
    public void writeUTF(String str) throws IOException {
        byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
        writeShort(bytes.length);
        write(bytes);
    }
}

/** 与 UTF8ObjectOutputStream 配对的读取流 */
static class UTF8ObjectInputStream extends ObjectInputStream {

    UTF8ObjectInputStream(InputStream in) throws IOException {
        super(in);
    }

    @Override
    public String readUTF() throws IOException {
        int length = readShort();
        byte[] bytes = new byte[length];
        readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
<</CODE>>

Java 默认的 writeUTF 方法使用 modified UTF-8 编码，在跨平台读写组合下容易出现中文异常；这里统一改写为严格 UTF-8，并用 isGarbled 方法检测字符区间是否落入 0x80~0xBF 的异常范围，从而实现数据完整性校验。

### 3.3.9 内置操作说明 HelpDialog.java

HelpDialog 负责把操作说明呈现给使用者。说明正文较长且需要分节、列表与表格，因此采用 HTML 作为描述语言，交给 JEditorPane 渲染，正文本身用 Java 文本块（text block）书写，保证在源码中依然保持可读的缩进与换行。核心代码如下：

<<CODE>>
/** 以模态方式展示操作说明 */
public static void show(Component parent) {
    Window owner = parent == null ? null
            : SwingUtilities.getWindowAncestor(parent);
    JDialog dialog = new JDialog(owner, TITLE,
            JDialog.ModalityType.APPLICATION_MODAL);
    dialog.setContentPane(createContent(dialog::dispose));

    // Esc 关闭
    dialog.getRootPane().registerKeyboardAction(
            e -> dialog.dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW);

    dialog.setSize(new Dimension(880, 680));
    dialog.setLocationRelativeTo(parent);
    dialog.setVisible(true);
}

/** 构建完整的说明内容面板，便于截图工具在不弹窗的前提下复用 */
public static JPanel createContent(Runnable onClose) {
    JPanel root = new JPanel(new BorderLayout());
    root.setBackground(UITheme.BACKGROUND);
    root.add(buildHeader(), BorderLayout.NORTH);
    root.add(buildBody(), BorderLayout.CENTER);
    root.add(buildFooter(onClose), BorderLayout.SOUTH);
    return root;
}
<</CODE>>

这里有一处刻意的设计：说明内容面板不是写死在对话框内部，而是通过公开的 createContent 方法暴露出来。这样报告配图工具可以直接把该面板放进一个离屏窗口渲染成 PNG（见 3.6 节图 3-6），无需真的弹出对话框再截屏，既避免了截图时窗口遮挡的干扰，也让"界面配图"与"真实界面"共用同一份代码，杜绝两者不一致。

## 3.4 界面设计

系统的主界面采用三栏式布局设计，从左到右依次为参数与运行控制区、运行动画区和统计信息区。为了让使用者在没有说明文档的情况下也能快速上手，界面在信息层级上做了三点处理：**按操作顺序编号分组、为每个控件补充悬浮提示、把操作说明直接做进程序**。

（1）左侧参数与运行控制区：宽度 292 像素，自上而下依次为「快速上手」「① 仿真参数」「② 运行控制」「③ 数据管理」四张卡片。卡片编号本身就构成了操作顺序——先设参数、再运行、最后存数据。其中：

- 「快速上手」卡片用三行文字给出最短操作路径（① 设置参数 → ② 点击开始仿真 → ③ 右侧查看结果），并提供「查看操作说明」按钮；
- 「① 仿真参数」卡片包含楼层数、电梯数量、到达率滑块、客流模式、单梯算法与仿真速度六项，参数取值范围直接写在标签中（如「楼层数 (4~20)」），到达率标签会实时显示当前百分比，关键项下方另有一行灰色说明小字；
- 「② 运行控制」卡片包含开始／暂停、单步执行、添加乘客与重置仿真四个按钮，按钮文字上直接标注了对应快捷键；
- 「③ 数据管理」卡片包含保存记录、历史记录与清空记录三个按钮。

整个左侧栏被放入一个垂直滚动容器，当窗口高度不足以容纳全部卡片时可以滚动查看，避免按钮被挤出可视区域。

（2）中部运行动画区：由 ElevatorPanel 自绘完成，并在顶部固定绘制两行辅助信息。第一行是**图例**，用色块说明「上行等待／下行等待／轿厢运行／轿厢开门／轿厢待机／停靠点」六种视觉元素的含义；第二行是**列标题**，把画面明确划分为「楼层」「等待乘客（数字 = 目的楼层）」「电梯井道」三条纵向区域。左侧为楼层标尺，中部以彩色标签显示各楼层的等待乘客及其目的楼层（蓝色代表上行等待、橙色代表下行等待），右侧为各电梯的井道与轿厢，轿厢上显示电梯编号、运行方向与载客量，井道右缘的小圆点表示该梯当前的停靠点。把鼠标停留在动画区上，还会弹出完整的图形释义提示。

（3）右侧统计信息区：宽度 442 像素，包含「运行统计」「乘客列表」「运行日志」三个页签，每个页签都配有说明其内容的悬浮提示。运行统计页签展示 12 项统计指标与各电梯的实时状态；乘客列表页签以表格形式展示乘客的起终点、状态与耗时；运行日志页签按仿真时间输出事件日志。

（4）底部状态栏：左侧以强调色显示当前运行状态（如「仿真运行中…」「已单步执行至 01:30」），中部给出当前参数摘要（如「10 层 × 3 梯　|　到达率 35%　|　均匀分布　|　LOOK 算法」），右侧给出数据文件的完整路径。使用者无需回忆刚才设置了什么，状态栏随时可以核对。

界面整体采用蓝灰色调，主色调为 RGB(44,62,80) 的深蓝色，强调色为 RGB(52,152,219) 的天蓝色，背景色为 RGB(245,245,250) 的浅灰蓝色，配合自定义绘制的圆角按钮，视觉效果现代而统一。系统主界面运行效果如下图所示。

<<FIG:fig3-1_系统主界面运行效果图.png|图 3-1  系统主界面运行效果图>>

下图为仿真运行较长时间后的画面：可以看到多部电梯分别处于不同的运行方向与载客状态，各楼层的等待队列逐渐累积，左侧统计面板中的各项指标同步刷新。

<<FIG:fig3-2_多梯协同调度过程.png|图 3-2  多梯协同调度过程>>

「乘客列表」页签以表格形式给出每一位乘客的完整行程信息，包括编号、起始楼层、目标楼层、当前状态、已等待时长、乘梯时长以及服务电梯，便于核对调度结果是否符合预期。

<<FIG:fig3-3_乘客状态列表.png|图 3-3  乘客状态列表页签>>

「运行日志」页签按仿真时间顺序输出事件日志，包括每次请求的产生与分配结果、客流模式切换记录以及仿真初始化信息。

<<FIG:fig3-4_运行日志.png|图 3-4  运行日志页签>>

## 3.5 关键技术点

### 3.5.1 LOOK 与 SCAN 算法的差异实现

两种算法的复用度很高，差异仅体现在"当前方向上已无请求"时的处理方式上。实现中把这一差异收敛到 step 方法的一段分支里：LOOK 在 stops.ceiling / stops.floor 返回 null 时立即反向；SCAN 则忽略该条件，仅在真正到达楼层端点时才反向。这样两种算法共享了到站判定、开关门计时与上下客的全部逻辑，代码量增加极少，也便于后续扩展 LOOK-2、FCFS 等其他策略。

### 3.5.2 多梯协同的 ETA 代价模型

多梯场景的关键是让"顺路"的电梯优先承接新请求。系统把每部电梯的预计到达时间作为基础代价，再对满载与逆向请求分别叠加 40 与 6 个时间步的惩罚。惩罚值的选取依据是：满载惩罚应当大于一次完整的往返时间，使得满载电梯几乎不会被选中；逆向惩罚则只需让顺路电梯略占优势即可，因此取值较小。由于代价函数的输入只有电梯的当前楼层、方向与停靠集合，其计算复杂度为 O(log n)，可以安全地在每个请求到来时执行。

### 3.5.3 "先离开本层"约束与死循环规避

这是开发过程中实际遇到并修复的一个关键缺陷。最初的实现中，到站处理完成后会清除该层的停靠标记；如果本层仍有未上梯的乘客（典型情况是轿厢已满），就把本层重新登记为停靠点。但电梯此时仍停在本层，下一步又立即满足"当前层需要停靠"的条件，于是再次开门、再次登记，陷入"到站—开门—登记—到站"的无限循环。自动化回归测试立刻暴露了这一问题：单部电梯运行 1200 个时间步后累计停靠 397 次却只运行了 8 层，平均乘梯时间高达 920 秒，明显不符合物理常识。

修复方式是引入 mustLeaveFloor 标志位：轿厢关门后置为 true，表示"必须先离开本层才能再次停靠"；只有真正移动了一层（即 currentFloor 发生了变化）才清零。配套地，在原 LOOK 分支之外补充了端点强制反向的判断，避免电梯在端点楼层既不移动又无法停靠而彻底卡死。修复后同样的测试场景下，单梯累计运行层数从 8 层提升到 418 层，平均乘梯时间从 920 秒降到 13.8 秒。

### 3.5.4 仿真逻辑与动画渲染解耦

系统把仿真推进放在 SimulationEngine 中，界面只通过一个 Swing Timer 周期性地调用 engine.tick()，然后读取引擎状态完成重绘。这种设计的直接好处是：仿真逻辑完全不依赖 Swing，可以在没有图形界面的环境下用自动化测试逐时间步地校验；同时动画的刷新频率（由「仿真速度」下拉框控制）与算法的推进逻辑相互独立，调整播放速度不会影响调度结果。

### 3.5.5 中文编码与数据完整性

中文编码问题在 Java 桌面程序中尤为常见。系统从三个层面加以处理：编译期统一使用 -encoding UTF-8 参数；运行期在 Main 中设置 file.encoding 与 sun.jnu.encoding；界面层通过 UIManager 为全部组件设置「微软雅黑」字体，保证中文正确渲染。在数据层，readRecords 方法在反序列化后会调用 isHealthy 逐条检查记录的文本字段，一旦发现替换字符或异常区间字符占比过高，就判定文件损坏并删除重建，避免把乱码数据继续展示给用户。

## 3.6 系统操作说明

一个功能完整的仿真程序如果缺少使用说明，使用者往往需要反复试错才能理解各个控件的作用。为此，系统把《操作说明》直接内置到程序内部，而不是放在外部文档中：使用者无需翻阅任何附加文件，随时可以就地查阅。

操作说明共有三个入口，覆盖不同使用习惯：

（1）顶部标题栏右侧的「操作说明 (F1)」按钮——位置固定，一眼可见；

（2）左侧「快速上手」卡片中的「查看操作说明」按钮——处于操作动线上，设置参数时顺手可点；

（3）键盘快捷键 **F1**——在任何时刻都能唤出，按 Esc 关闭。

打开后是一个可滚动的说明窗口，内容分为八节：快速上手、界面区域划分、参数说明、按钮说明、画面图例、统计指标含义、快捷键、常见问题。前四节解决"怎么操作"，后四节解决"画面在说什么"和"数字代表什么"。

### 3.6.1 界面区域与操作动线

系统的四个功能区域及其对应关系如下图所示。把这张图与主界面截图对照，可以快速定位"我要做的事情在哪个区域"。

<<FIG:fig3-5_界面区域标注图.png|图 3-5  系统界面区域标注图>>

一次完整的仿真操作可以归纳为三步，如下表所示。

表 3-2  基本操作流程

| 步骤 | 操作 | 位置 | 预期反馈 |
| --- | --- | --- | --- |
| 1 | 设置楼层数、电梯数量、到达率、客流模式与单梯算法 | 左侧「① 仿真参数」 | 到达率标签实时显示百分比；状态栏中部同步更新参数摘要 |
| 2 | 点击「开始仿真」或按 F5 | 左侧「② 运行控制」 | 按钮变为「暂停仿真」，状态栏显示「仿真运行中…」，中部画面开始动画 |
| 3 | 查看统计指标、乘客列表与运行日志；必要时点击「保存记录」 | 右侧统计信息区、左侧「③ 数据管理」 | 12 项指标实时刷新；保存后弹出成功提示并在程序目录生成数据文件 |

### 3.6.2 内置操作说明的内容组织

下图是内置操作说明对话框的实际界面，可以看到快速上手的三个步骤、界面区域划分表与参数说明表。

<<FIG:fig3-6_操作说明对话框.png|图 3-6  内置操作说明对话框>>

操作说明中最常被查阅的两部分是「参数说明」与「画面图例」。参数说明把六个参数的范围、生效时机与语义逐条列出，其中特别注明了两条容易踩坑的规则：楼层数与电梯数量的修改需要点击「重置仿真」才会生效，而仿真速度只影响动画播放速度、不影响调度结果与统计数值。画面图例则把动画区中每一种颜色、每一个标记的含义都做了对照说明，例如蓝色标签代表上行等待、绿色轿厢代表正在开门上下客、井道右缘的小圆点代表该梯当前登记的停靠点。

### 3.6.3 快捷键

除鼠标操作外，系统为主干操作配置了功能键，便于连续观察与反复对照实验。快捷键如下表所示，同时标注在对应按钮的文字上，使用者无需记忆即可发现。

表 3-3  快捷键一览

| 按键 | 功能 | 等价操作 |
| --- | --- | --- |
| F1 | 打开操作说明 | 点击「操作说明 (F1)」按钮 |
| F5 | 开始仿真 / 暂停仿真 | 点击「开始仿真 (F5)」按钮 |
| F6 | 单步执行（暂停状态下有效） | 点击「单步执行 (F6)」按钮 |
| F7 | 重置仿真 | 点击「重置仿真 (F7)」按钮 |
| F8 | 添加一名乘客 | 点击「添加乘客 (F8)」按钮 |

快捷键通过 Swing 的 InputMap / ActionMap 机制注册在根窗格的 WHEN_IN_FOCUSED_WINDOW 输入映射上，因此无论焦点位于哪个控件，功能键都能被正确响应。

<<PAGEBREAK>>
