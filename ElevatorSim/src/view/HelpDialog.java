package view;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * 内置操作说明对话框。
 * <p>
 * 把「怎么用」直接做进程序：按 F1 或点击顶部「操作说明」按钮即可打开。
 * 内容覆盖快速上手步骤、界面区域划分、参数与按钮含义、画面图例、统计指标与快捷键，
 * 使使用者无需阅读外部文档即可上手。
 * <p>
 * 内容面板通过 {@link #createContent(Runnable)} 暴露，便于截图工具在不弹出窗口的前提下
 * 渲染为报告配图。
 */
public final class HelpDialog {

    /** 对话框标题 */
    public static final String TITLE = "操作说明 — 电梯调度模拟系统";

    private HelpDialog() {
    }

    /** 以模态方式展示操作说明 */
    public static void show(Component parent) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        final JDialog dialog = new JDialog(owner, TITLE, JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setContentPane(createContent(dialog::dispose));

        // Esc 关闭
        dialog.getRootPane().registerKeyboardAction(
                (ActionEvent e) -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.setSize(new Dimension(880, 680));
        dialog.setMinimumSize(new Dimension(700, 520));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    /**
     * 构建完整的操作说明内容面板。
     *
     * @param onClose 点击「知道了」按钮时执行的动作；截图场景可传入空动作
     */
    public static JPanel createContent(Runnable onClose) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        root.add(buildFooter(onClose), BorderLayout.SOUTH);
        return root;
    }

    private static JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel("操作说明");
        title.setFont(UITheme.font(Font.BOLD, 19));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("按「一、快速上手」三步即可完成一次仿真；其余章节为参数、按钮、图例与指标释义");
        sub.setFont(UITheme.font(Font.PLAIN, 12));
        sub.setForeground(new Color(189, 195, 199));

        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        texts.add(title);
        texts.add(Box.createVerticalStrut(4));
        texts.add(sub);
        header.add(texts, BorderLayout.WEST);
        return header;
    }

    private static JScrollPane buildBody() {
        JEditorPane pane = new JEditorPane("text/html", CONTENT);
        pane.setEditable(false);
        pane.setBackground(Color.WHITE);
        pane.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        pane.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(pane);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    private static JPanel buildFooter(Runnable onClose) {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 10));
        footer.setBackground(UITheme.BACKGROUND);
        footer.add(UITheme.createHint("按 Esc 或点击右侧按钮关闭本说明"));
        JButton close = UITheme.createButton("知道了，开始使用", UITheme.SUCCESS, true);
        close.addActionListener(e -> {
            if (onClose != null) {
                onClose.run();
            }
        });
        footer.add(close);
        return footer;
    }

    private static final String CONTENT = """
            <html><head><style type="text/css">
            body { font-family: '微软雅黑'; font-size: 10pt; color: #34495e; }
            h2 { font-family: '微软雅黑'; font-size: 13pt; color: #2c3e50; margin-top: 16px; margin-bottom: 6px; }
            p  { font-family: '微软雅黑'; font-size: 10pt; color: #34495e; margin-top: 4px; margin-bottom: 4px; }
            li { font-family: '微软雅黑'; font-size: 10pt; color: #34495e; margin-bottom: 3px; }
            td, th { font-family: '微软雅黑'; font-size: 10pt; padding: 4px 9px; border: 1px solid #dee2e9; }
            th { background-color: #eef2f7; color: #2c3e50; }
            .k { color: #2980b9; font-weight: bold; }
            .n { color: #c0392b; font-weight: bold; }
            </style></head><body>

            <h2>一、快速上手（三步完成一次仿真）</h2>
            <p><span class="n">第 1 步 · 设置参数</span>　在左侧「① 仿真参数」中设置楼层数、电梯数量与到达率。
            默认 10 层 3 梯、到达率 35%，可直接使用。</p>
            <p><span class="n">第 2 步 · 开始仿真</span>　点击左侧「开始仿真」按钮（或按 <span class="k">F5</span>），
            中部画面即开始动画：轿厢上下移动、各层等待队列实时变化。</p>
            <p><span class="n">第 3 步 · 查看结果</span>　在右侧「运行统计」页签查看 12 项指标；
            切换「乘客列表」可逐人核对行程，切换「运行日志」可看到每一步事件。
            点击「保存记录」即可把本次结果写入数据文件。</p>
            <p>提示：想对比 LOOK 与 SCAN 两种算法的差异，只需在「单梯算法」中切换后重新开始；
            系统使用固定随机种子，相同参数下客流序列完全一致，两组结果可直接比较。</p>

            <h2>二、界面区域划分</h2>
            <table cellspacing="0">
              <tr><th>区域</th><th>位置</th><th>内容</th></tr>
              <tr><td>参数与运行控制</td><td>左侧栏</td><td>快速上手、① 仿真参数、② 运行控制、③ 数据管理</td></tr>
              <tr><td>运行动画</td><td>中部</td><td>楼层标尺、等待乘客标签、各电梯井道与轿厢</td></tr>
              <tr><td>统计信息</td><td>右侧栏</td><td>运行统计 / 乘客列表 / 运行日志 三个页签</td></tr>
              <tr><td>状态栏</td><td>底部</td><td>当前运行状态、参数摘要与数据文件路径</td></tr>
            </table>

            <h2>三、参数说明（左侧「① 仿真参数」）</h2>
            <table cellspacing="0">
              <tr><th>参数</th><th>取值范围</th><th>说明</th></tr>
              <tr><td>楼层数</td><td>4 ~ 20</td><td>楼宇总层数。修改后需点击「重置仿真」才会生效。</td></tr>
              <tr><td>电梯数量</td><td>1 ~ 4</td><td>井道数量。修改后需点击「重置仿真」才会生效。</td></tr>
              <tr><td>到达率</td><td>5% ~ 100%</td><td>每个仿真时间步生成乘客的概率。<b>运行中可实时调整</b>，无需重置。</td></tr>
              <tr><td>客流模式</td><td>三种</td><td>均匀分布 / 上班高峰（约八成乘客从 1 层出发）/ 下班高峰（约八成乘客返回 1 层）。</td></tr>
              <tr><td>单梯算法</td><td>两种</td><td>LOOK：运行到当前方向上最后一个请求层即折返；SCAN：必须运行到楼层端点才折返。</td></tr>
              <tr><td>仿真速度</td><td>0.5× ~ 8×</td><td>仅改变动画播放速度，<b>不影响调度结果与统计数值</b>。</td></tr>
            </table>

            <h2>四、按钮说明</h2>
            <table cellspacing="0">
              <tr><th>分组</th><th>按钮</th><th>作用</th></tr>
              <tr><td>② 运行控制</td><td>开始仿真 / 暂停仿真</td><td>启动或暂停仿真时钟。暂停后按钮变为「继续仿真」。</td></tr>
              <tr><td>② 运行控制</td><td>单步执行</td><td>暂停状态下推进 1 个仿真时间步（即 1 秒），便于逐步观察。</td></tr>
              <tr><td>② 运行控制</td><td>添加乘客</td><td>立即手动投放 1 名随机乘客，用于观察单个请求的全过程。</td></tr>
              <tr><td>② 运行控制</td><td>重置仿真</td><td>清空乘客、日志与统计，并按当前参数重新构建楼宇与电梯。</td></tr>
              <tr><td>③ 数据管理</td><td>保存记录</td><td>把本次统计结果与已完成乘客明细写入数据文件（最多保留 20 条）。</td></tr>
              <tr><td>③ 数据管理</td><td>历史记录</td><td>弹窗列出已保存的全部历史运行记录摘要。</td></tr>
              <tr><td>③ 数据管理</td><td>清空记录</td><td>删除数据文件中的全部历史记录，该操作不可撤销。</td></tr>
            </table>

            <h2>五、运行动画怎么看（画面图例）</h2>
            <table cellspacing="0">
              <tr><th>视觉元素</th><th>含义</th></tr>
              <tr><td>蓝色标签（如 →7F）</td><td>该层有<b>上行</b>等待乘客，数字为其目的楼层。</td></tr>
              <tr><td>橙色标签（如 →2F）</td><td>该层有<b>下行</b>等待乘客，数字为其目的楼层。</td></tr>
              <tr><td>蓝色轿厢</td><td>电梯正在运行（上行 ↑ 或下行 ↓）。</td></tr>
              <tr><td>绿色轿厢</td><td>电梯正在开门上下客。</td></tr>
              <tr><td>灰色轿厢</td><td>电梯待机（当前无任何停靠请求）。</td></tr>
              <tr><td>轿厢内文字 E2 ↓ 5/8</td><td>电梯编号 2、当前方向下行、轿厢内 5 人 / 额定 8 人。</td></tr>
              <tr><td>井道右缘的深色小圆点</td><td>该电梯当前登记的<b>停靠点</b>（即将前往的楼层）。</td></tr>
              <tr><td>标签后方的 +N</td><td>该层等待乘客较多，除已显示的 3 个标签外还有 N 人。</td></tr>
            </table>

            <h2>六、统计指标含义（右侧「运行统计」）</h2>
            <table cellspacing="0">
              <tr><th>指标</th><th>含义</th></tr>
              <tr><td>仿真时间</td><td>已推进的时间步数，格式 分:秒（1 步 = 1 秒）。</td></tr>
              <tr><td>生成乘客 / 已到达</td><td>系统累计生成的乘客总数 / 已完成行程的人数。</td></tr>
              <tr><td>乘梯中 / 等待中</td><td>当前在轿厢内的人数 / 仍在等待队列中的人数。</td></tr>
              <tr><td>平均等待</td><td>乘客从进入系统到登上电梯的平均耗时，衡量「接人」效率。</td></tr>
              <tr><td>平均乘梯</td><td>乘客从进入轿厢到抵达目标层的平均耗时。</td></tr>
              <tr><td>平均全程</td><td>从进入系统到抵达目标层的平均总耗时，等于等待与乘梯之和。</td></tr>
              <tr><td>最长等待</td><td>当前仍在等待的乘客中最长的等待时长，用于发现个别乘客被长期忽略。</td></tr>
              <tr><td>总停靠次数 / 总运行层数</td><td>全部电梯累计的开门次数 / 移动的楼层数，反映能耗水平。</td></tr>
              <tr><td>停靠/完成乘客</td><td>平均每完成 1 名乘客所需的停靠次数，数值越小说明调度越高效。</td></tr>
            </table>

            <h2>七、快捷键</h2>
            <table cellspacing="0">
              <tr><th>按键</th><th>功能</th></tr>
              <tr><td class="k">F1</td><td>打开 / 关闭本操作说明</td></tr>
              <tr><td class="k">F5</td><td>开始仿真 / 暂停仿真</td></tr>
              <tr><td class="k">F6</td><td>单步执行（暂停状态下有效）</td></tr>
              <tr><td class="k">F7</td><td>重置仿真</td></tr>
              <tr><td class="k">F8</td><td>添加一名乘客</td></tr>
            </table>

            <h2>八、常见问题</h2>
            <p><b>Q：改了楼层数或电梯数量，画面没有变化？</b><br>
            这两个参数在点击「重置仿真」后才会生效，运行中修改不会立即重建楼宇。</p>
            <p><b>Q：单部电梯时等待时间很长，是程序有问题吗？</b><br>
            不是。单梯运力有限，客流持续到达时等待队列会不断累积，
            此时「平均等待」远大于「平均乘梯」属于正常的运力瓶颈现象，而非调度缺陷。</p>
            <p><b>Q：怎么比较两种算法？</b><br>
            保持楼层、电梯数量、到达率与客流模式完全一致，只切换「单梯算法」，
            分别运行相同时间后点击「保存记录」，再通过「历史记录」对照两组指标。</p>
            <p><b>Q：数据文件在哪里？</b><br>
            状态栏右侧显示了数据文件的完整路径，默认为程序运行目录下的
            <span class="k">elevator_data_v1.dat</span>。</p>

            </body></html>
            """;
}
