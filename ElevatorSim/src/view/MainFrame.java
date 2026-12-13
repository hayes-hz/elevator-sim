package view;

import controller.SimulationEngine;
import db.DatabaseManager;
import model.Passenger;
import model.RunMode;
import model.SimulationStats;
import model.TrafficPattern;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 系统主界面。
 * <p>
 * 采用「左侧参数与运行控制 + 中部运行画面 + 右侧统计信息」的三栏式布局；
 * 界面本身不实现任何调度逻辑，只负责把用户在控件上的操作翻译为对
 * {@link SimulationEngine} 的调用，并定时把引擎状态渲染到画面上。
 * <p>
 * 为便于上手，界面在可读性上做了以下处理：
 * <ul>
 *   <li>左侧三张卡片按「① 参数 → ② 运行 → ③ 数据」编号，形成操作顺序</li>
 *   <li>每个控件都配有悬浮提示，关键控件下方还有一行说明小字</li>
 *   <li>顶部与「快速上手」卡片均提供「操作说明」入口（快捷键 F1）</li>
 *   <li>底部状态栏显示当前运行状态、参数摘要与数据文件路径</li>
 * </ul>
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String[] SPEED_LABELS = {"0.5×", "1×", "2×", "4×", "8×"};
    private static final int[] SPEED_DELAYS = {2000, 1000, 500, 250, 125};
    /** 乘客列表最多显示的行数，避免长时间运行后表格过大 */
    private static final int MAX_TABLE_ROWS = 200;

    private final SimulationEngine engine = new SimulationEngine();
    private final DatabaseManager database = new DatabaseManager();

    private final ElevatorPanel elevatorPanel = new ElevatorPanel(engine);
    private final StatsPanel statsPanel = new StatsPanel();

    private final JSpinner floorSpinner =
            new JSpinner(new SpinnerNumberModel(10, SimulationEngine.MIN_FLOORS,
                    SimulationEngine.MAX_FLOORS, 1));
    private final JSpinner elevatorSpinner =
            new JSpinner(new SpinnerNumberModel(3, SimulationEngine.MIN_ELEVATORS,
                    SimulationEngine.MAX_ELEVATORS, 1));
    private final JSlider rateSlider = new JSlider(5, 100, 35);
    private final JComboBox<TrafficPattern> patternCombo =
            new JComboBox<>(TrafficPattern.values());
    private final JComboBox<RunMode> modeCombo = new JComboBox<>(RunMode.values());
    private final JComboBox<String> speedCombo = new JComboBox<>(SPEED_LABELS);

    private final JButton helpButton = UITheme.createButton("操作说明 (F1)", UITheme.ACCENT, true);
    private final JButton startButton = UITheme.createButton("开始仿真 (F5)", UITheme.SUCCESS, true);
    private final JButton stepButton = UITheme.createButton("单步执行 (F6)", UITheme.ACCENT, false);
    private final JButton addButton = UITheme.createButton("添加乘客 (F8)", UITheme.ACCENT, false);
    private final JButton resetButton = UITheme.createButton("重置仿真 (F7)", UITheme.WARNING, false);
    private final JButton saveButton = UITheme.createButton("保存记录", UITheme.PRIMARY, false);
    private final JButton historyButton = UITheme.createButton("历史记录", UITheme.PRIMARY, false);
    private final JButton clearButton = UITheme.createButton("清空记录", UITheme.DANGER, false);

    private final JLabel statusLabel = new JLabel("就绪");
    private final JLabel configLabel = new JLabel();
    /** 「到达率」标签，文本中直接带上当前百分比，省去单独一行数值 */
    private JLabel rateLabel;

    private Timer timer;
    private boolean running;

    public MainFrame() {
        super("电梯调度模拟系统");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1440, 960);
        setMinimumSize(new Dimension(1280, 820));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BACKGROUND);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildControlScroll(), BorderLayout.WEST);
        add(elevatorPanel, BorderLayout.CENTER);
        add(statsPanel, BorderLayout.EAST);
        add(buildStatusBar(), BorderLayout.SOUTH);

        bindActions();
        installShortcuts();
        installTooltips();
        syncControlsFromEngine();
        refresh();
    }

    // ------------------------------------------------------------------ 顶部标题

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("电梯调度模拟系统");
        title.setFont(UITheme.font(Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Elevator Dispatch Simulation System  ·  多梯协同分配 + LOOK / SCAN 单梯调度"
                + "　|　首次使用请点击右侧「操作说明」");
        subtitle.setFont(UITheme.font(Font.PLAIN, 12));
        subtitle.setForeground(new Color(189, 195, 199));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        texts.add(title);
        texts.add(Box.createVerticalStrut(4));
        texts.add(subtitle);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
        right.add(helpButton);

        header.add(texts, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    // ------------------------------------------------------------------ 左侧控制面板

    /**
     * 左侧栏放入滚动容器：当窗口高度不足以容纳全部卡片时（例如在小屏笔记本上），
     * 可以滚动查看「③ 数据管理」，避免按钮被挤出可视区域。
     */
    private JScrollPane buildControlScroll() {
        JScrollPane scroll = new JScrollPane(buildControlPanel(),
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setPreferredSize(new Dimension(302, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    private JPanel buildControlPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(UITheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 6));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.add(buildQuickStartCard());
        panel.add(Box.createVerticalStrut(8));

        JPanel params = UITheme.createCard();
        params.setLayout(new GridBagLayout());
        int r = 0;
        addFullRow(params, UITheme.createSectionTitle("① 仿真参数"), r++);
        addPair(params, label("楼层数 (4~20)"), floorSpinner, r++);
        addPair(params, label("电梯数量 (1~4)"), elevatorSpinner, r++);
        rateLabel = label("到达率 35%");
        addPair(params, rateLabel, rateSlider, r++);
        addFullRow(params, UITheme.createHint("每步生成乘客的概率，运行中可实时调整"), r++);
        addPair(params, label("客流模式"), patternCombo, r++);
        addPair(params, label("单梯算法"), modeCombo, r++);
        addPair(params, label("仿真速度"), speedCombo, r++);
        addFullRow(params, UITheme.createHint("仅改变播放速度，不影响调度结果"), r++);
        panel.add(params);
        panel.add(Box.createVerticalStrut(8));

        JPanel controls = UITheme.createCard();
        controls.setLayout(new GridBagLayout());
        addFullRow(controls, UITheme.createSectionTitle("② 运行控制"), 0);
        addFullRow(controls, startButton, 1);
        addFullRow(controls, stepButton, 2);
        addFullRow(controls, addButton, 3);
        addFullRow(controls, resetButton, 4);
        panel.add(controls);
        panel.add(Box.createVerticalStrut(8));

        JPanel data = UITheme.createCard();
        data.setLayout(new GridBagLayout());
        addFullRow(data, UITheme.createSectionTitle("③ 数据管理"), 0);
        addFullRow(data, saveButton, 1);
        addFullRow(data, historyButton, 2);
        addFullRow(data, clearButton, 3);
        panel.add(data);

        for (Component comp : panel.getComponents()) {
            if (comp instanceof JPanel) {
                JPanel card = (JPanel) comp;
                card.setAlignmentX(Component.LEFT_ALIGNMENT);
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                        card.getPreferredSize().height));
            }
        }
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    /** 「快速上手」卡片：用三步说明把操作顺序讲清楚 */
    private JPanel buildQuickStartCard() {
        JPanel card = UITheme.createCard();
        card.setLayout(new GridBagLayout());
        int r = 0;
        addFullRow(card, UITheme.createSectionTitle("快速上手"), r++);
        addFullRow(card, UITheme.createHint("① 设置左侧参数（可用默认值）"), r++);
        addFullRow(card, UITheme.createHint("② 点击「开始仿真」"), r++);
        addFullRow(card, UITheme.createHint("③ 右侧查看统计 / 乘客 / 日志"), r++);
        addFullRow(card, Box.createVerticalStrut(4), r++);
        JButton quickHelp = UITheme.createButton("查看操作说明 (F1)", UITheme.ACCENT, false);
        quickHelp.addActionListener(e -> HelpDialog.show(this));
        UITheme.tip(quickHelp, "打开内置操作说明，含参数、按钮、图例与指标释义（快捷键 F1）");
        addFullRow(card, quickHelp, r++);
        return card;
    }

    /** 在 GridBagLayout 中占满一行 */
    private void addFullRow(JPanel target, Component comp, int row) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = 2;
        c.weightx = 1;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(1, 2, 1, 2);
        target.add(comp, c);
    }

    /** 在 GridBagLayout 中放置「名称 + 控件」一行 */
    private void addPair(JPanel target, Component left, Component right, int row) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(2, 2, 2, 6);
        target.add(left, c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(2, 0, 2, 2);
        target.add(right, c);
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.font(Font.PLAIN, 13));
        l.setForeground(UITheme.TEXT);
        return l;
    }

    // ------------------------------------------------------------------ 底部状态栏

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.GRID),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        statusLabel.setFont(UITheme.font(Font.BOLD, 12));
        statusLabel.setForeground(UITheme.ACCENT_DARK);
        bar.add(statusLabel, BorderLayout.WEST);

        configLabel.setFont(UITheme.font(Font.PLAIN, 12));
        configLabel.setForeground(UITheme.TEXT_LIGHT);
        bar.add(configLabel, BorderLayout.CENTER);

        JLabel fileLabel = new JLabel("数据文件：" + database.getFile().getAbsolutePath());
        fileLabel.setFont(UITheme.font(Font.PLAIN, 11));
        fileLabel.setForeground(UITheme.TEXT_LIGHT);
        bar.add(fileLabel, BorderLayout.EAST);
        return bar;
    }

    // ------------------------------------------------------------------ 事件绑定

    private void bindActions() {
        timer = new Timer(SPEED_DELAYS[1], e -> {
            engine.tick();
            refresh();
        });

        helpButton.addActionListener(e -> HelpDialog.show(this));
        startButton.addActionListener(e -> toggleRunning());
        stepButton.addActionListener(e -> doStep());
        addButton.addActionListener(e -> doAddPassenger());
        resetButton.addActionListener(e -> resetSimulation());

        speedCombo.addActionListener(e -> {
            timer.setDelay(SPEED_DELAYS[speedCombo.getSelectedIndex()]);
            statusLabel.setText("仿真速度已设为 " + speedCombo.getSelectedItem());
        });
        rateSlider.addChangeListener(e -> {
            engine.setArriveRate(rateSlider.getValue() / 100.0);
            rateLabel.setText(String.format("到达率 %.0f%%", rateSlider.getValue() / 100.0 * 100));
            refreshConfig();
        });
        modeCombo.addActionListener(e -> {
            engine.getController().setMode((RunMode) modeCombo.getSelectedItem());
            statusLabel.setText("单梯算法已切换为 " + modeCombo.getSelectedItem());
            refreshConfig();
        });
        patternCombo.addActionListener(e -> {
            engine.setPattern((TrafficPattern) patternCombo.getSelectedItem());
            refreshConfig();
            refresh();
        });

        saveButton.addActionListener(e -> saveRecord());
        historyButton.addActionListener(e -> showHistory());
        clearButton.addActionListener(e -> clearHistory());
    }

    /** 注册功能键快捷键，并把提示写到按钮文字上 */
    private void installShortcuts() {
        JComponent root = getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();
        bind(im, am, KeyEvent.VK_F1, "actHelp", e -> HelpDialog.show(this));
        bind(im, am, KeyEvent.VK_F5, "actStart", e -> toggleRunning());
        bind(im, am, KeyEvent.VK_F6, "actStep", e -> doStep());
        bind(im, am, KeyEvent.VK_F7, "actReset", e -> resetSimulation());
        bind(im, am, KeyEvent.VK_F8, "actAdd", e -> doAddPassenger());
    }

    private void bind(InputMap im, ActionMap am, int keyCode, String name,
                      Consumer<ActionEvent> action) {
        im.put(KeyStroke.getKeyStroke(keyCode, 0), name);
        am.put(name, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                action.accept(e);
            }
        });
    }

    /** 为所有控件补上悬浮提示，降低"这个按钮是干什么的"的认知成本 */
    private void installTooltips() {
        UITheme.tip(helpButton, "打开内置操作说明，含快速上手、参数与按钮含义、画面图例、指标释义与快捷键（F1）");
        UITheme.tip(floorSpinner, "楼宇总层数，范围 4~20。修改后需点击「重置仿真」才会生效。");
        UITheme.tip(elevatorSpinner, "电梯（井道）数量，范围 1~4。修改后需点击「重置仿真」才会生效。");
        UITheme.tip(rateSlider, "每个仿真时间步生成乘客的概率，范围 5%~100%。运行中调整立即生效，无需重置。");
        UITheme.tip(patternCombo, "均匀分布：乘客在全楼随机分布；"
                + "上班高峰：约八成乘客从 1 层出发；下班高峰：约八成乘客返回 1 层。");
        UITheme.tip(modeCombo, "LOOK：运行到当前方向上最后一个请求层即折返；"
                + "SCAN：必须运行到楼层端点（顶层或底层）才折返。切换后立即生效。");
        UITheme.tip(speedCombo, "动画播放速度，仅影响观感，不影响调度结果与统计数值。");
        UITheme.tip(startButton, "启动 / 暂停仿真时钟。暂停后按钮变为「继续仿真」。（F5）");
        UITheme.tip(stepButton, "在暂停状态下推进 1 个仿真时间步（1 秒），便于逐步观察电梯状态变化。（F6）");
        UITheme.tip(addButton, "立即手动投放 1 名随机乘客，用于观察单个请求被分配与服务的全过程。（F8）");
        UITheme.tip(resetButton, "清空乘客、日志与统计，并按当前参数重新构建楼宇与电梯。（F7）");
        UITheme.tip(saveButton, "把本次统计结果与已完成乘客明细写入数据文件，最多保留最近 20 条记录。");
        UITheme.tip(historyButton, "查看已保存的历史运行记录摘要。");
        UITheme.tip(clearButton, "删除数据文件中的全部历史记录，该操作不可撤销。");
    }

    private void toggleRunning() {
        running = !running;
        if (running) {
            timer.start();
            startButton.setText("暂停仿真 (F5)");
            statusLabel.setText("仿真运行中…");
        } else {
            timer.stop();
            startButton.setText("继续仿真 (F5)");
            statusLabel.setText("仿真已暂停");
        }
    }

    private void doStep() {
        engine.tick();
        refresh();
        statusLabel.setText("已单步执行至 " + SimulationEngine.formatTime(engine.getTick()));
    }

    private void doAddPassenger() {
        engine.spawnPassenger();
        refresh();
        statusLabel.setText("已手动添加 1 名乘客，当前等待 " + engine.getStats().getWaiting() + " 人");
    }

    private void resetSimulation() {
        if (running) {
            toggleRunning();
        }
        engine.configure((Integer) floorSpinner.getValue(),
                (Integer) elevatorSpinner.getValue(),
                rateSlider.getValue() / 100.0);
        engine.setPattern((TrafficPattern) patternCombo.getSelectedItem());
        engine.reset();
        engine.getController().setMode((RunMode) modeCombo.getSelectedItem());
        startButton.setText("开始仿真 (F5)");
        refresh();
        statusLabel.setText("仿真已重置");
    }

    private void saveRecord() {
        SimulationStats stats = engine.getStats();
        List<Passenger> finished = new ArrayList<>();
        for (Passenger p : engine.getAllPassengers()) {
            if (p.isFinished()) {
                finished.add(p);
            }
        }
        boolean ok = database.saveRun(
                engine.getController().getMode().getLabel(),
                engine.getPattern().getLabel(),
                engine.getFloorCount(),
                engine.getElevatorCount(),
                engine.getTick(),
                stats,
                finished);
        if (ok) {
            JOptionPane.showMessageDialog(this,
                    "已保存本次仿真记录。\n" + stats.toSummary(),
                    "保存成功", JOptionPane.INFORMATION_MESSAGE);
            statusLabel.setText("仿真记录已保存到 " + database.getFile().getName());
        } else {
            JOptionPane.showMessageDialog(this,
                    "保存失败，请检查程序目录是否可写。",
                    "保存失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showHistory() {
        List<String> history = database.loadHistory();
        if (history.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "暂无历史记录。\n\n请先运行仿真，再点击「保存记录」。",
                    "历史记录", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JTextArea area = new JTextArea(String.join("\n", history), 16, 76);
        area.setEditable(false);
        area.setFont(UITheme.font(Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "历史记录（共 " + history.size() + " 条）", JOptionPane.PLAIN_MESSAGE);
    }

    private void clearHistory() {
        int option = JOptionPane.showConfirmDialog(this,
                "确定要删除全部历史仿真记录吗？该操作不可撤销。",
                "清空记录", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (option == JOptionPane.YES_OPTION) {
            database.clearHistory();
            statusLabel.setText("历史记录已清空");
        }
    }

    // ------------------------------------------------------------------ 刷新

    private void syncControlsFromEngine() {
        floorSpinner.setValue(engine.getFloorCount());
        elevatorSpinner.setValue(engine.getElevatorCount());
        rateSlider.setValue((int) Math.round(engine.getArriveRate() * 100));
        if (rateLabel != null) {
            rateLabel.setText(String.format("到达率 %.0f%%", engine.getArriveRate() * 100));
        }
        patternCombo.setSelectedItem(engine.getPattern());
        modeCombo.setSelectedItem(engine.getController().getMode());
        speedCombo.setSelectedIndex(1);
    }

    /** 更新状态栏中部的参数摘要，使当前配置一目了然 */
    private void refreshConfig() {
        configLabel.setText(String.format("%d 层 × %d 梯　|　到达率 %.0f%%　|　%s　|　%s",
                engine.getFloorCount(),
                engine.getElevatorCount(),
                engine.getArriveRate() * 100,
                engine.getPattern().getLabel(),
                engine.getController().getMode().getLabel()));
    }

    /** 把引擎当前状态渲染到画面 */
    public void refresh() {
        SimulationStats stats = engine.getStats();
        int tick = engine.getTick();

        elevatorPanel.refresh();
        statsPanel.update(stats, tick, engine.getController().getElevators());

        List<Passenger> all = engine.getAllPassengers();
        List<Passenger> shown = all.size() <= MAX_TABLE_ROWS
                ? all : all.subList(all.size() - MAX_TABLE_ROWS, all.size());
        statsPanel.updatePassengers(shown, tick);
        statsPanel.updateLogs(engine.getLogs());
        refreshConfig();
    }

    /** 供外部（如截图工具）访问核心对象的入口 */
    public SimulationEngine getEngine() {
        return engine;
    }
}
