import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 报告配图生成工具：用 Java2D 绘制用例图、架构图、功能结构图、类图与流程图。
 */
public class DiagramTool {

    private static final Color LINE = new Color(44, 62, 80);
    private static final Color ACCENT = new Color(52, 152, 219);
    private static final Color TEXT = new Color(44, 62, 80);
    private static final Color OK = new Color(39, 174, 96);
    private static final Color NO = new Color(231, 76, 60);
    private static final Color WARN = new Color(230, 126, 34);
    private static final Color GREY = new Color(149, 165, 166);
    private static final String FONT = "微软雅黑";

    private static final int DIA_W = 420;
    private static final int DIA_H = 124;
    private static final int PROC_W = 460;
    private static final int PROC_H = 62;
    private static final int TERM_W = 420;
    private static final int TERM_H = 56;
    private static final int GAP = 40;

    private static File outDir;

    public static void main(String[] args) throws Exception {
        outDir = new File(args[0]);
        outDir.mkdirs();
        useCase();
        architecture();
        functionTree();
        classDiagram();
        dispatchFlow();
        elevatorFlow();
        persistenceFlow();
        System.out.println(">>> 配图生成完成");
    }

    // ================================================================== 图 2-1 用例图

    private static void useCase() throws Exception {
        int w = 1180;
        BufferedImage img = newCanvas(w, 620);
        Graphics2D g = img.createGraphics();
        setup(g);

        title(g, "图 2-1  系统用例图", w);

        g.setColor(new Color(245, 248, 252));
        g.fillRoundRect(200, 90, 700, 480, 18, 18);
        g.setColor(ACCENT);
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(200, 90, 700, 480, 18, 18);
        centered(g, "电梯调度模拟系统", 550, 122, ACCENT, 17, true);

        String[] cases = {
                "配置仿真参数", "开始/暂停仿真", "单步执行仿真",
                "手动添加乘客", "重置仿真", "查看运行动画",
                "查看统计信息", "查看乘客列表", "保存运行记录",
                "查看历史记录", "清空历史记录", "切换调度算法"
        };
        int cols = 3, ew = 196, eh = 62, gapX = 30, gapY = 46;
        int startX = 232, startY = 150;
        for (int i = 0; i < cases.length; i++) {
            int c = i % cols, r = i / cols;
            ellipse(g, startX + c * (ew + gapX), startY + r * (eh + gapY), ew, eh,
                    cases[i], new Color(234, 242, 251), ACCENT);
        }

        actor(g, 95, 300, "普通用户");
        actor(g, 1030, 300, "仿真时钟");

        for (int i = 0; i < cases.length; i++) {
            if (i % cols != 0) {
                continue;
            }
            int r = i / cols;
            int y = startY + r * (eh + gapY) + eh / 2;
            line(g, 135, 300, startX, y);
        }
        line(g, 985, 330, 900, 330);
        smallText(g, "定时驱动", 918, 320);

        g.dispose();
        save(trim(img), "fig2-1_系统用例图.png");
    }

    // ================================================================== 图 2-2 架构图

    private static void architecture() throws Exception {
        int w = 1180;
        BufferedImage img = newCanvas(w, 770);
        Graphics2D g = img.createGraphics();
        setup(g);

        title(g, "图 2-2  系统架构图", w);

        String[][] layers = {
                {"视图层  View", "MainFrame  ·  ElevatorPanel  ·  StatsPanel  ·  PassengerTableModel  ·  UITheme",
                        "职责：界面布局、动画绘制、事件转发"},
                {"控制层  Controller", "SimulationEngine  ·  ElevatorController  ·  DispatchStrategy / EtaDispatchStrategy",
                        "职责：时间推进、客流生成、请求分配、上下客协调"},
                {"模型层  Model", "Elevator  ·  Passenger  ·  SimulationStats  ·  Direction / ElevatorState / RunMode",
                        "职责：数据结构与状态机，不依赖任何界面组件"},
                {"数据层  DB", "DatabaseManager  ·  UTF8ObjectOutputStream / UTF8ObjectInputStream",
                        "职责：运行记录的序列化持久化与完整性校验"}
        };
        Color[] fills = {
                new Color(234, 242, 251), new Color(232, 246, 238),
                new Color(252, 243, 230), new Color(240, 237, 250)
        };
        Color[] strokes = {ACCENT, OK, WARN, new Color(142, 124, 195)};

        int x = 170, bw = 840, bh = 128, gap = 34, y = 110;
        for (int i = 0; i < layers.length; i++) {
            roundBox(g, x, y, bw, bh, fills[i], strokes[i]);
            boldText(g, layers[i][0], x + 22, y + 34, strokes[i], 17);
            normalText(g, layers[i][1], x + 22, y + 66, TEXT, 13);
            normalText(g, layers[i][2], x + 22, y + 96, new Color(127, 140, 141), 12.5f);
            if (i < layers.length - 1) {
                arrow(g, x + bw / 2, y + bh, x + bw / 2, y + bh + gap, LINE);
            }
            y += bh + gap;
        }

        roundBox(g, 20, 110, 120, 128, new Color(248, 248, 250), GREY);
        multiText(g, "用户\n操作", 80, 174, TEXT, 15, true);
        arrow(g, 142, 174, 168, 174, LINE);

        String[] notes = {"用户事件", "定时器驱动", "状态读取", "读写文件"};
        int[] ys = {174, 336, 498, 660};
        for (int i = 0; i < notes.length; i++) {
            smallText(g, notes[i], 1032, ys[i]);
        }

        g.dispose();
        save(trim(img), "fig2-2_系统架构图.png");
    }

    // ================================================================== 图 2-3 功能结构图

    private static void functionTree() throws Exception {
        int w = 1400;
        BufferedImage img = newCanvas(w, 690);
        Graphics2D g = img.createGraphics();
        setup(g);

        title(g, "图 2-3  系统功能结构图", w);

        int rootW = 300, rootH = 62, rootX = (w - rootW) / 2, rootY = 92;
        roundBox(g, rootX, rootY, rootW, rootH, LINE, LINE);
        centeredWhite(g, "电梯调度模拟系统", rootX + rootW / 2, rootY + 38, 19, true);

        String[][] branches = {
                {"仿真配置管理", "楼层数设置", "电梯数量设置", "到达率调节", "客流模式选择", "单梯算法切换", "仿真速度调节"},
                {"调度运行控制", "开始 / 暂停", "单步执行", "手动添加乘客", "重置仿真"},
                {"运行动画显示", "楼层标尺绘制", "轿厢位置绘制", "等待队列绘制", "停靠点标记"},
                {"统计与日志", "乘客统计指标", "各电梯状态", "乘客状态列表", "运行日志输出"},
                {"数据持久化", "保存运行记录", "查看历史记录", "清空历史记录", "数据完整性校验"}
        };

        int cols = branches.length;
        int slot = w / cols;
        int bw = 158, bh = 46;
        int busY = rootY + rootH + 62;

        int firstX = slot / 2, lastX = slot * (cols - 1) + slot / 2;
        line(g, rootX + rootW / 2, rootY + rootH, rootX + rootW / 2, rootY + rootH + 30);
        line(g, firstX, rootY + rootH + 30, lastX, rootY + rootH + 30);

        for (int i = 0; i < cols; i++) {
            int cx = slot * i + slot / 2;
            line(g, cx, rootY + rootH + 30, cx, busY);

            roundBox(g, cx - bw / 2, busY, bw, bh, ACCENT, ACCENT);
            centeredWhite(g, branches[i][0], cx, busY + 29, 14, true);

            int leafY = busY + bh + 26;
            for (int j = 1; j < branches[i].length; j++) {
                roundBox(g, cx - bw / 2, leafY, bw, 36,
                        new Color(240, 246, 253), new Color(174, 200, 226));
                centered(g, branches[i][j], cx, leafY + 23, TEXT, 12.5f, false);
                if (j < branches[i].length - 1) {
                    line(g, cx, leafY + 36, cx, leafY + 52);
                }
                leafY += 52;
            }
        }

        g.dispose();
        save(trim(img), "fig2-3_系统功能结构图.png");
    }

    // ================================================================== 图 2-4 类图

    private static void classDiagram() throws Exception {
        int w = 1460;
        BufferedImage img = newCanvas(w, 1035);
        Graphics2D g = img.createGraphics();
        setup(g);

        title(g, "图 2-4  系统 UML 类图", w);

        int boxW = 330, boxH = 236;

        classBox(g, 60, 100, boxW, 150, "Main", new String[]{},
                new String[]{"+ main(String[] args)"});
        classBox(g, 470, 100, boxW, boxH, "SimulationEngine",
                new String[]{"- int floorCount", "- int elevatorCount", "- double arriveRate",
                        "- ElevatorController controller"},
                new String[]{"+ void reset()", "+ void tick()", "+ void spawnPassenger()",
                        "+ SimulationStats getStats()"});
        classBox(g, 880, 100, boxW, boxH, "ElevatorController",
                new String[]{"- List<Elevator> elevators", "- List<Passenger> waiting",
                        "- DispatchStrategy strategy", "- RunMode mode"},
                new String[]{"+ void submit(Passenger)", "+ void assign(Passenger)",
                        "+ void advance(Elevator, int)"});

        classBox(g, 60, 420, boxW, boxH, "DispatchStrategy  «interface»",
                new String[]{"（策略接口）"},
                new String[]{"+ String getName()",
                        "+ Elevator select(List, Passenger)"});
        classBox(g, 470, 420, boxW, boxH, "EtaDispatchStrategy",
                new String[]{"- int FULL_PENALTY", "- int OPPOSITE_PENALTY"},
                new String[]{"+ String getName()",
                        "+ Elevator select(List, Passenger)"});
        classBox(g, 880, 420, boxW, boxH, "Elevator",
                new String[]{"- int currentFloor", "- Direction direction",
                        "- TreeSet<Integer> stops", "- List<Passenger> passengers"},
                new String[]{"+ void addStop(int)", "+ boolean step(RunMode)",
                        "+ int estimateArrival(int, Direction)", "+ void arrive()"});

        classBox(g, 60, 740, boxW, boxH, "Passenger",
                new String[]{"- int id", "- int sourceFloor", "- int destFloor",
                        "- int arriveTime / boardTime / finishTime"},
                new String[]{"+ Direction getDirection()", "+ int getWaitTime(int)",
                        "+ boolean isFinished()"});
        classBox(g, 470, 740, boxW, boxH, "SimulationStats",
                new String[]{"- int generated / finished", "- double avgWait / avgRide",
                        "- int totalStops / totalTravel"},
                new String[]{"+ static SimulationStats of(...)",
                        "+ double getStopPerPassenger()"});
        classBox(g, 880, 740, boxW, boxH, "DatabaseManager",
                new String[]{"- File file", "- int MAX_RECORDS"},
                new String[]{"+ boolean saveRun(...)", "+ List<String> loadHistory()",
                        "+ boolean clearHistory()"});

        arrowText(g, 390, 200, 468, 260, LINE, "驱动");
        arrowText(g, 800, 260, 878, 260, LINE, "持有");
        dashArrow(g, 880, 300, 392, 470, LINE, "实现");
        dashArrow(g, 800, 520, 878, 520, LINE, "使用");
        dashArrow(g, 225, 740, 225, 656, LINE, "产生");
        dashArrow(g, 635, 740, 635, 660, LINE, "聚合");
        dashArrow(g, 1045, 740, 1045, 660, LINE, "持久化");

        g.dispose();
        save(trim(img), "fig2-4_系统类图.png");
    }

    // ================================================================== 图 2-5 分配流程图

    private static void dispatchFlow() throws Exception {
        int w = 1240;
        BufferedImage img = newCanvas(w, 1240);
        Graphics2D g = img.createGraphics();
        setup(g);

        title(g, "图 2-5  乘梯请求分配流程图", w);

        int cx = w / 2;
        int y = 108;
        y = terminator(g, cx, y, "开始：产生新的乘梯请求");
        y = process(g, cx, y, "读取请求的起始层与目标层");
        int loopTargetY = y + PROC_H / 2;
        y = process(g, cx, y, "遍历系统中的每一部电梯");
        y = process(g, cx, y, "按当前方向与停靠集合预估到达时间 ETA");

        int d1 = y;
        y = decision(g, cx, y, "轿厢是否已满？");
        sideBranch(g, cx, d1, +1, new Color(252, 243, 230), WARN,
                "ETA 加上满载惩罚值", "是", OK);

        y = process(g, cx, y, "方向相反时再加上逆向惩罚值");

        int d2 = y;
        y = decision(g, cx, y, "是否还有未评估的电梯？");
        loopBack(g, cx, d2, loopTargetY, "是");

        y = process(g, cx, y, "选取代价最小的电梯执行分配");
        y = process(g, cx, y, "把乘客起始层登记到该梯停靠集合");
        y = terminator(g, cx, y, "结束：请求进入等待队列");

        g.dispose();
        save(trim(img), "fig2-5_乘梯请求分配流程图.png");
    }

    // ================================================================== 图 2-6 单梯流程图

    private static void elevatorFlow() throws Exception {
        int w = 1240;
        BufferedImage img = newCanvas(w, 1065);
        Graphics2D g = img.createGraphics();
        setup(g);

        title(g, "图 2-6  单梯 LOOK / SCAN 调度流程图", w);

        int cx = w / 2;
        int y = 108;
        y = terminator(g, cx, y, "开始：推进一个时间步");

        int d1 = y;
        y = decision(g, cx, y, "当前处于开关门状态？");
        sideBranch(g, cx, d1, +1, new Color(232, 246, 238), OK,
                "开门计时递减一个时间步", "是", OK);

        int d2 = y;
        y = decision(g, cx, y, "停靠集合与轿厢是否均为空？");
        sideBranch(g, cx, d2, -1, new Color(245, 245, 250), GREY,
                "运行方向置为空闲", "是", OK);

        int d3 = y;
        y = decision(g, cx, y, "当前层是否为需停靠楼层？");
        sideBranch(g, cx, d3, +1, new Color(232, 246, 238), OK,
                "开门并完成上下客，本层停靠点出队", "是", OK);

        int d4 = y;
        y = decision(g, cx, y, "当前方向前方是否还有请求？");
        sideBranch(g, cx, d4, -1, new Color(252, 243, 230), WARN,
                "运行方向取反", "否", NO);

        y = process(g, cx, y, "沿当前方向移动一层");
        y = terminator(g, cx, y, "结束：等待下一个时间步");

        g.dispose();
        save(trim(img), "fig2-6_单梯调度流程图.png");
    }

    // ================================================================== 图 2-7 持久化流程

    private static void persistenceFlow() throws Exception {
        int w = 1500;
        BufferedImage img = newCanvas(w, 660);
        Graphics2D g = img.createGraphics();
        setup(g);

        title(g, "图 2-7  运行记录持久化流程图", w);

        int leftCx = 330, rightCx = 1170;
        normalText(g, "【保存流程】", leftCx - 200, 100, ACCENT, 15);

        int y = 120;
        y = process2(g, leftCx, y, "收集当前仿真统计与已完成乘客明细");
        y = process2(g, leftCx, y, "读取数据文件中已有的历史记录");
        y = process2(g, leftCx, y, "把新记录追加到列表尾部并裁剪超限记录");
        y = process2(g, leftCx, y, "以 UTF-8 对象序列化流写入 elevator_data_v1.dat");
        y = terminator2(g, leftCx, y, "保存完成");

        normalText(g, "【加载流程】", rightCx - 200, 100, ACCENT, 15);
        int y2 = 120;
        y2 = terminator2(g, rightCx, y2, "开始：读取历史记录");
        y2 += 34;
        y2 = process2(g, rightCx, y2, "反序列化读取记录列表");

        int d = y2;
        y2 = decision2(g, rightCx, y2, "中文完整性校验是否通过？");
        sideBranch2(g, rightCx, d, -1, new Color(252, 232, 230), NO,
                "删除损坏的文件并重建", "否", NO);

        y2 = process2(g, rightCx, y2, "返回历史记录并刷新界面");
        y2 = terminator2(g, rightCx, y2, "加载完成");

        g.dispose();
        save(trim(img), "fig2-7_运行记录持久化流程图.png");
    }

    // ================================================================== 流程图基元

    private static int terminator(Graphics2D g, int cx, int y, String text) {
        roundBox(g, cx - TERM_W / 2, y, TERM_W, TERM_H, LINE, LINE);
        centeredWhite(g, text, cx, y + TERM_H / 2 + 6, 15, true);
        int next = y + TERM_H;
        if (!text.startsWith("结束")) {
            arrow(g, cx, next, cx, next + GAP, LINE);
            return next + GAP;
        }
        return next;
    }

    private static int process(Graphics2D g, int cx, int y, String text) {
        roundBox(g, cx - PROC_W / 2, y, PROC_W, PROC_H, new Color(234, 242, 251), ACCENT);
        centered(g, text, cx, y + PROC_H / 2 + 6, TEXT, 14, false);
        int next = y + PROC_H;
        arrow(g, cx, next, cx, next + GAP, LINE);
        return next + GAP;
    }

    private static int decision(Graphics2D g, int cx, int y, String text) {
        diamond(g, cx, y, DIA_W, DIA_H);
        centered(g, text, cx, y + DIA_H / 2 + 6, TEXT, 13.5f, false);
        int next = y + DIA_H;
        arrow(g, cx, next, cx, next + GAP, LINE);
        return next + GAP;
    }

    private static void diamond(Graphics2D g, int cx, int y, int w, int h) {
        int[] xs = {cx, cx + w / 2, cx, cx - w / 2};
        int[] ys = {y, y + h / 2, y + h, y + h / 2};
        g.setColor(new Color(252, 243, 230));
        g.fillPolygon(new Polygon(xs, ys, 4));
        g.setColor(WARN);
        g.setStroke(new BasicStroke(1.6f));
        g.drawPolygon(new Polygon(xs, ys, 4));
    }

    /**
     * 从菱形侧顶点引出的旁路分支：侧框与主干并行，并在主干下游重新汇合，
     * 避免回流箭头指向空白处。
     */
    private static void sideBranch(Graphics2D g, int cx, int diamondTop, int side,
                                   Color fill, Color stroke, String text, String label,
                                   Color labelColor) {
        int boxW = 320, boxH = 52;
        int boxCenterX = cx + side * (DIA_W / 2 + 40 + boxW / 2);
        int cyv = diamondTop + DIA_H / 2;
        int boxX = boxCenterX - boxW / 2;
        int boxY = cyv - boxH / 2;

        line(g, cx + side * (DIA_W / 2), cyv, side > 0 ? boxX : boxX + boxW, cyv);
        roundBox(g, boxX, boxY, boxW, boxH, fill, stroke);
        centered(g, text, boxCenterX, cyv + 5, TEXT, 12.5f, false);
        normalText(g, label, cx + side * (DIA_W / 2) + (side > 0 ? 10 : -30), cyv - 12,
                labelColor, 13);

        int joinY = diamondTop + DIA_H + GAP / 2;
        line(g, boxCenterX, boxY + boxH, boxCenterX, joinY);
        arrow(g, boxCenterX, joinY, cx + side * 12, joinY, LINE);
    }

    /** 从菱形侧顶点引出并绕回到上游某个节点左侧的循环分支 */
    private static void loopBack(Graphics2D g, int cx, int diamondTop, int targetY, String label) {
        int cyv = diamondTop + DIA_H / 2;
        int lx = cx - DIA_W / 2 - 60;
        line(g, cx - DIA_W / 2, cyv, lx, cyv);
        line(g, lx, cyv, lx, targetY);
        arrow(g, lx, targetY, cx - PROC_W / 2 - 6, targetY, LINE);
        normalText(g, label, cx - DIA_W / 2 - 34, cyv - 12, OK, 13);
    }

    /** 双栏版本使用的旁路分支 */
    private static void sideBranch2(Graphics2D g, int cx, int diamondTop, int side,
                                    Color fill, Color stroke, String text, String label,
                                    Color labelColor) {
        int diaW = 340, diaH = 118;
        int boxW = 300, boxH = 52;
        int boxCenterX = cx + side * (diaW / 2 + 40 + boxW / 2);
        int cyv = diamondTop + diaH / 2;
        int boxX = boxCenterX - boxW / 2;
        int boxY = cyv - boxH / 2;

        line(g, cx + side * (diaW / 2), cyv, side > 0 ? boxX : boxX + boxW, cyv);
        roundBox(g, boxX, boxY, boxW, boxH, fill, stroke);
        centered(g, text, boxCenterX, cyv + 5, TEXT, 12.5f, false);
        normalText(g, label, cx + side * (diaW / 2) + (side > 0 ? 10 : -30), cyv - 12,
                labelColor, 13);

        int joinY = diamondTop + diaH + 17;
        line(g, boxCenterX, boxY + boxH, boxCenterX, joinY);
        arrow(g, boxCenterX, joinY, cx + side * 12, joinY, LINE);
    }

    // --- 双栏版本（用于图 2-7） ---

    private static int process2(Graphics2D g, int cx, int y, String text) {
        int w = 420, h = 60;
        roundBox(g, cx - w / 2, y, w, h, new Color(234, 242, 251), ACCENT);
        centered(g, text, cx, y + h / 2 + 6, TEXT, 13, false);
        int next = y + h;
        arrow(g, cx, next, cx, next + 34, LINE);
        return next + 34;
    }

    private static int terminator2(Graphics2D g, int cx, int y, String text) {
        int w = 420, h = 54;
        roundBox(g, cx - w / 2, y, w, h, LINE, LINE);
        centeredWhite(g, text, cx, y + h / 2 + 6, 14, true);
        return y + h;
    }

    private static int decision2(Graphics2D g, int cx, int y, String text) {
        int w = 340, h = 118;
        int[] xs = {cx, cx + w / 2, cx, cx - w / 2};
        int[] ys = {y, y + h / 2, y + h, y + h / 2};
        g.setColor(new Color(252, 243, 230));
        g.fillPolygon(new Polygon(xs, ys, 4));
        g.setColor(WARN);
        g.setStroke(new BasicStroke(1.6f));
        g.drawPolygon(new Polygon(xs, ys, 4));
        centered(g, text, cx, y + h / 2 + 6, TEXT, 13, false);
        int next = y + h;
        arrow(g, cx, next, cx, next + 34, LINE);
        return next + 34;
    }

    // ================================================================== 绘图基元

    private static BufferedImage newCanvas(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, h);
        g.dispose();
        return img;
    }

    /** 只裁掉底部纯白留白（保留画布宽度，避免居中标题偏移） */
    private static BufferedImage trim(BufferedImage img) {
        int w = img.getWidth(), h = img.getHeight();
        int maxY = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if ((img.getRGB(x, y) & 0xFFFFFF) != 0xFFFFFF) {
                    maxY = y;
                    break;
                }
            }
        }
        int newH = Math.min(h, maxY + 46);
        if (newH >= h) {
            return img;
        }
        BufferedImage out = new BufferedImage(w, newH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, newH);
        g.drawImage(img, 0, 0, null);
        g.dispose();
        return out;
    }

    private static void setup(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(1.6f));
    }

    private static void title(Graphics2D g, String s, int w) {
        g.setFont(new Font(FONT, Font.BOLD, 20));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(TEXT);
        g.drawString(s, (w - fm.stringWidth(s)) / 2, 52);
    }

    private static void roundBox(Graphics2D g, int x, int y, int w, int h,
                                 Color fill, Color stroke) {
        g.setColor(fill);
        g.fillRoundRect(x, y, w, h, 14, 14);
        g.setColor(stroke);
        g.setStroke(new BasicStroke(1.6f));
        g.drawRoundRect(x, y, w, h, 14, 14);
    }

    private static void ellipse(Graphics2D g, int x, int y, int w, int h, String text,
                                Color fill, Color stroke) {
        g.setColor(fill);
        g.fillOval(x, y, w, h);
        g.setColor(stroke);
        g.setStroke(new BasicStroke(1.4f));
        g.drawOval(x, y, w, h);
        centered(g, text, x + w / 2, y + h / 2 + 6, TEXT, 13, false);
    }

    private static void classBox(Graphics2D g, int x, int y, int w, int h, String name,
                                 String[] fields, String[] methods) {
        roundBox(g, x, y, w, h, new Color(250, 252, 255), ACCENT);
        g.setColor(new Color(222, 234, 246));
        g.fillRoundRect(x + 1, y + 1, w - 2, 38, 12, 12);
        centered(g, name, x + w / 2, y + 26, new Color(41, 128, 185), 14, true);

        int ty = y + 62;
        g.setFont(new Font(FONT, Font.PLAIN, 12));
        g.setColor(TEXT);
        for (String f : fields) {
            g.drawString(f, x + 14, ty);
            ty += 21;
        }
        ty += 4;
        g.setColor(new Color(210, 216, 224));
        g.drawLine(x + 10, ty - 8, x + w - 10, ty - 8);
        g.setColor(new Color(52, 73, 94));
        for (String m : methods) {
            g.drawString(m, x + 14, ty);
            ty += 21;
        }
    }

    private static void line(Graphics2D g, int x1, int y1, int x2, int y2) {
        g.setColor(LINE);
        g.setStroke(new BasicStroke(1.6f));
        g.drawLine(x1, y1, x2, y2);
    }

    private static void arrow(Graphics2D g, int x1, int y1, int x2, int y2, Color color) {
        g.setColor(color);
        g.setStroke(new BasicStroke(1.6f));
        g.drawLine(x1, y1, x2, y2);
        double angle = Math.atan2(y2 - y1, x2 - x1);
        int len = 11;
        int[] xs = {x2, (int) (x2 - len * Math.cos(angle - 0.4)),
                (int) (x2 - len * Math.cos(angle + 0.4))};
        int[] ys = {y2, (int) (y2 - len * Math.sin(angle - 0.4)),
                (int) (y2 - len * Math.sin(angle + 0.4))};
        g.fillPolygon(new Polygon(xs, ys, 3));
    }

    private static void dashArrow(Graphics2D g, int x1, int y1, int x2, int y2,
                                  Color color, String label) {
        g.setColor(color);
        g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                new float[]{7f, 5f}, 0f));
        g.drawLine(x1, y1, x2, y2);
        arrow(g, (x1 + x2) / 2, (y1 + y2) / 2, x2, y2, color);
        if (label != null) {
            normalText(g, label, (x1 + x2) / 2 - 30, (y1 + y2) / 2 - 8, color, 12.5f);
        }
    }

    private static void arrowText(Graphics2D g, int x1, int y1, int x2, int y2,
                                  Color color, String label) {
        arrow(g, x1, y1, x2, y2, color);
        if (label != null) {
            normalText(g, label, Math.min(x1, x2) + 8, Math.min(y1, y2) - 8, color, 12.5f);
        }
    }

    private static void actor(Graphics2D g, int cx, int cy, String name) {
        g.setColor(LINE);
        g.setStroke(new BasicStroke(1.8f));
        g.drawOval(cx - 16, cy - 62, 32, 32);
        g.drawLine(cx, cy - 30, cx, cy + 22);
        g.drawLine(cx - 28, cy - 6, cx + 28, cy - 6);
        g.drawLine(cx, cy + 22, cx - 22, cy + 62);
        g.drawLine(cx, cy + 22, cx + 22, cy + 62);
        centered(g, name, cx, cy + 88, TEXT, 14, true);
    }

    private static void centered(Graphics2D g, String s, int cx, int baseline, Color color,
                                 float size, boolean bold) {
        g.setFont(new Font(FONT, bold ? Font.BOLD : Font.PLAIN, (int) size));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(color);
        g.drawString(s, cx - fm.stringWidth(s) / 2, baseline);
    }

    private static void centeredWhite(Graphics2D g, String s, int cx, int baseline,
                                      float size, boolean bold) {
        centered(g, s, cx, baseline, Color.WHITE, size, bold);
    }

    private static void boldText(Graphics2D g, String s, int x, int y, Color c, float size) {
        g.setFont(new Font(FONT, Font.BOLD, (int) size));
        g.setColor(c);
        g.drawString(s, x, y);
    }

    private static void normalText(Graphics2D g, String s, int x, int y, Color c, float size) {
        g.setFont(new Font(FONT, Font.PLAIN, (int) size));
        g.setColor(c);
        g.drawString(s, x, y);
    }

    private static void smallText(Graphics2D g, String s, int x, int y) {
        normalText(g, s, x, y, new Color(127, 140, 141), 12);
    }

    private static void multiText(Graphics2D g, String s, int cx, int cy, Color c,
                                  float size, boolean bold) {
        String[] lines = s.split("\n");
        g.setFont(new Font(FONT, bold ? Font.BOLD : Font.PLAIN, (int) size));
        FontMetrics fm = g.getFontMetrics();
        int lh = fm.getHeight();
        int y = cy - (lines.length * lh) / 2 + fm.getAscent();
        for (String line : lines) {
            g.setColor(c);
            g.drawString(line, cx - fm.stringWidth(line) / 2, y);
            y += lh;
        }
    }

    private static void save(BufferedImage img, String name) throws Exception {
        File f = new File(outDir, name);
        ImageIO.write(img, "png", f);
        System.out.println("saved " + name + "  " + img.getWidth() + "x" + img.getHeight());
    }
}
