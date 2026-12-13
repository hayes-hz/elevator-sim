package view;

import controller.SimulationEngine;
import model.Elevator;
import model.SimulationStats;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 右侧信息面板：包含「运行统计」「乘客列表」「运行日志」三个页签。
 */
public class StatsPanel extends JPanel {

    private final Map<String, JLabel> statValues = new LinkedHashMap<>();
    private final PassengerTableModel tableModel = new PassengerTableModel();
    private final JTextArea elevatorArea = new JTextArea(6, 20);
    private final JTextArea logArea = new JTextArea();
    private List<String> lastLogs = java.util.Collections.emptyList();

    public StatsPanel() {
        setPreferredSize(new Dimension(442, 0));
        setLayout(new BorderLayout());
        setBackground(UITheme.PANEL_BG);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("运行统计", buildStatsTab());
        tabs.addTab("乘客列表", buildPassengerTab());
        tabs.addTab("运行日志", buildLogTab());
        tabs.setToolTipTextAt(0, "12 项实时统计指标 + 各电梯当前状态（位置 / 方向 / 载客 / 累计停靠）");
        tabs.setToolTipTextAt(1, "逐位乘客的起终点、当前状态、已等待时长、乘梯时长与服务电梯");
        tabs.setToolTipTextAt(2, "按仿真时间顺序输出的事件日志：请求生成、请求分配、模式切换等");
        add(tabs, BorderLayout.CENTER);
    }

    // ------------------------------------------------------------------ 页签构建

    private JPanel buildStatsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(UITheme.PANEL_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(UITheme.PANEL_BG);
        String[] keys = {
                "仿真时间", "生成乘客", "已到达", "乘梯中", "等待中",
                "平均等待", "平均乘梯", "平均全程", "最长等待",
                "总停靠次数", "总运行层数", "停靠/完成乘客"
        };
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 0, 3, 8);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < keys.length; i++) {
            c.gridx = 0;
            c.gridy = i;
            c.weightx = 0;
            JLabel name = new JLabel(keys[i]);
            name.setFont(UITheme.font(Font.PLAIN, 12));
            name.setForeground(UITheme.TEXT_LIGHT);
            grid.add(name, c);

            c.gridx = 1;
            c.weightx = 1;
            JLabel value = new JLabel("-");
            value.setFont(UITheme.font(Font.BOLD, 13));
            value.setForeground(UITheme.PRIMARY);
            grid.add(value, c);
            statValues.put(keys[i], value);
        }

        panel.add(grid, BorderLayout.NORTH);

        elevatorArea.setEditable(false);
        elevatorArea.setFont(UITheme.font(Font.PLAIN, 12));
        elevatorArea.setBackground(new Color(250, 250, 252));
        elevatorArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("各电梯状态"),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        panel.add(elevatorArea, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildPassengerTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.PANEL_BG);

        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {54, 46, 46, 62, 58, 58, 62};
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(center);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildLogTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.PANEL_BG);

        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setFont(UITheme.font(Font.PLAIN, 12));
        logArea.setBackground(new Color(250, 250, 252));

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ------------------------------------------------------------------ 刷新

    /** 刷新统计数值与各电梯状态 */
    public void update(SimulationStats s, int tick, List<Elevator> elevators) {
        set("仿真时间", SimulationEngine.formatTime(tick));
        set("生成乘客", s.getGenerated() + " 人");
        set("已到达", s.getFinished() + " 人");
        set("乘梯中", s.getRiding() + " 人");
        set("等待中", s.getWaiting() + " 人");
        set("平均等待", String.format("%.1f s", s.getAvgWait()));
        set("平均乘梯", String.format("%.1f s", s.getAvgRide()));
        set("平均全程", String.format("%.1f s", s.getAvgTotal()));
        set("最长等待", s.getMaxWait() + " s");
        set("总停靠次数", s.getTotalStops() + " 次");
        set("总运行层数", s.getTotalTravel() + " 层");
        set("停靠/完成乘客", String.format("%.2f 次", s.getStopPerPassenger()));

        StringBuilder sb = new StringBuilder();
        for (Elevator e : elevators) {
            sb.append(String.format("电梯%d  当前 %2dF  %s  %s  载客 %d/%d  停靠 %d 次%n",
                    e.getId(), e.getCurrentFloor(), e.getDirection().getLabel(),
                    e.getState().getLabel(), e.getLoad(), e.getCapacity(), e.getTotalStops()));
        }
        elevatorArea.setText(sb.toString());
    }

    /** 刷新乘客列表 */
    public void updatePassengers(List<model.Passenger> passengers, int tick) {
        tableModel.setData(passengers, tick);
    }

    /** 刷新运行日志：正常情况下只追加新增行，日志被裁剪时整体重载 */
    public void updateLogs(List<String> logs) {
        boolean appendOnly = !lastLogs.isEmpty()
                && logs.size() >= lastLogs.size()
                && logs.get(0).equals(lastLogs.get(0));
        if (appendOnly) {
            for (int i = lastLogs.size(); i < logs.size(); i++) {
                logArea.append(logs.get(i) + "\n");
            }
        } else {
            logArea.setText(String.join("\n", logs) + (logs.isEmpty() ? "" : "\n"));
        }
        lastLogs = new java.util.ArrayList<>(logs);
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void set(String key, String value) {
        JLabel label = statValues.get(key);
        if (label != null) {
            label.setText(value);
        }
    }
}
