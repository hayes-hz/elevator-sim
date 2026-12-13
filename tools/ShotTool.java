import controller.SimulationEngine;
import view.HelpDialog;
import view.MainFrame;
import view.UITheme;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 界面截图工具：启动真实主窗口（移动到屏幕外），推进仿真到指定状态后
 * 把内容面板渲染为 PNG，用于课程设计报告的界面效果图。
 * <p>
 * 共输出 6 张配图：界面区域标注图、主界面运行效果图、多梯协同调度过程、
 * 乘客状态列表、运行日志，以及内置操作说明对话框。
 */
public class ShotTool {

    private static MainFrame frame;
    private static File outDir;

    public static void main(String[] args) throws Exception {
        outDir = new File(args[0]);
        if (!outDir.exists() && !outDir.mkdirs()) {
            throw new IllegalStateException("无法创建输出目录: " + outDir);
        }
        UITheme.install();

        SwingUtilities.invokeAndWait(() -> {
            frame = new MainFrame();
            frame.setLocation(-4000, -4000);
            frame.setVisible(true);
        });
        Thread.sleep(1000);

        SimulationEngine engine = frame.getEngine();

        stepTo(engine, 150);
        shot("fig3-1_系统主界面运行效果图.png");
        shotAnnotatedRegions("fig3-5_界面区域标注图.png");

        stepTo(engine, 320);
        shot("fig3-2_多梯协同调度过程.png");

        JTabbedPane tabs = findTabs(frame.getContentPane());
        if (tabs != null) {
            final JTabbedPane t = tabs;
            SwingUtilities.invokeAndWait(() -> t.setSelectedIndex(1));
            Thread.sleep(300);
            shot("fig3-3_乘客状态列表.png");

            SwingUtilities.invokeAndWait(() -> t.setSelectedIndex(2));
            Thread.sleep(300);
            shot("fig3-4_运行日志.png");
        }

        SwingUtilities.invokeAndWait(() -> frame.dispose());

        shotHelpDialog("fig3-6_操作说明对话框.png");

        System.out.println(">>> 截图完成，输出目录: " + outDir.getAbsolutePath());
    }

    private static void stepTo(SimulationEngine engine, int target) {
        while (engine.getTick() < target) {
            engine.tick();
        }
    }

    private static JTabbedPane findTabs(Component c) {
        if (c instanceof JTabbedPane) {
            return (JTabbedPane) c;
        }
        if (c instanceof Container) {
            for (Component child : ((Container) c).getComponents()) {
                JTabbedPane found = findTabs(child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /** 把容器渲染为图像（在当前 EDT 内调用） */
    private static BufferedImage capture(Container content) {
        BufferedImage img = new BufferedImage(content.getWidth(), content.getHeight(),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        content.paint(g);
        g.dispose();
        return img;
    }

    private static void shot(String name) throws Exception {
        final BufferedImage[] holder = new BufferedImage[1];
        SwingUtilities.invokeAndWait(() -> {
            frame.refresh();
            frame.validate();
            holder[0] = capture(frame.getContentPane());
        });
        write(holder[0], name);
    }

    /** 在主界面截图上叠加四个功能区的边框与标签，便于报告读者快速定位 */
    private static void shotAnnotatedRegions(String name) throws Exception {
        final BufferedImage[] holder = new BufferedImage[1];
        SwingUtilities.invokeAndWait(() -> {
            frame.refresh();
            frame.validate();
            Container content = frame.getContentPane();
            BufferedImage img = capture(content);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            BorderLayout bl = (BorderLayout) content.getLayout();
            mark(g, bl.getLayoutComponent(BorderLayout.WEST),
                    "左侧 · 参数与运行控制", new Color(41, 128, 185), false);
            mark(g, bl.getLayoutComponent(BorderLayout.CENTER),
                    "中部 · 运行动画", new Color(39, 174, 96), false);
            mark(g, bl.getLayoutComponent(BorderLayout.EAST),
                    "右侧 · 统计信息", new Color(142, 68, 173), true);
            mark(g, bl.getLayoutComponent(BorderLayout.SOUTH),
                    "底部 · 状态栏", new Color(211, 84, 0), false);
            g.dispose();
            holder[0] = img;
        });
        write(holder[0], name);
    }

    private static void mark(Graphics2D g, Component comp, String label, Color color,
                             boolean atBottom) {
        if (comp == null) {
            return;
        }
        Rectangle r = comp.getBounds();
        g.setColor(color);
        g.setStroke(new BasicStroke(3f));
        g.drawRoundRect(r.x + 2, r.y + 2, r.width - 5, r.height - 5, 12, 12);

        g.setFont(UITheme.font(Font.BOLD, 13));
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(label) + 20;
        int h = fm.getHeight() + 8;
        int lx = r.x + 10;
        // 右侧栏顶部是页签文字，标签改放左下角以免遮挡
        int ly = atBottom ? r.y + r.height - h - 10 : r.y + 10;
        g.setColor(color);
        g.fillRoundRect(lx, ly, w, h, 12, 12);
        g.setColor(Color.WHITE);
        g.drawString(label, lx + 10, ly + fm.getAscent() + 4);
    }

    /** 渲染内置操作说明对话框的内容面板（不弹出窗口） */
    private static void shotHelpDialog(String name) throws Exception {
        final JFrame holder = new JFrame();
        SwingUtilities.invokeAndWait(() -> {
            holder.setUndecorated(true);
            holder.setContentPane(HelpDialog.createContent(() -> { }));
            holder.setSize(880, 680);
            holder.setLocation(-4000, -4000);
            holder.setVisible(true);
        });
        Thread.sleep(1200);   // 等待 HTML 文本完成渲染

        final BufferedImage[] img = new BufferedImage[1];
        SwingUtilities.invokeAndWait(() -> img[0] = capture(holder.getContentPane()));
        write(img[0], name);

        SwingUtilities.invokeAndWait(holder::dispose);
    }

    private static void write(BufferedImage img, String name) throws Exception {
        File file = new File(outDir, name);
        ImageIO.write(img, "png", file);
        System.out.println("saved " + name + "  " + img.getWidth() + "x" + img.getHeight()
                + "  " + file.length() + " bytes");
    }
}
