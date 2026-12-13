package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * 界面主题工具类：集中定义配色、字体与控件工厂方法，保证全局视觉风格统一。
 */
public final class UITheme {

    /** 主色调：深蓝 */
    public static final Color PRIMARY = new Color(44, 62, 80);
    /** 强调色：天蓝 */
    public static final Color ACCENT = new Color(52, 152, 219);
    public static final Color ACCENT_DARK = new Color(41, 128, 185);
    /** 语义色（明度已按「白字／本色文字对比度 >= 3.0」校准） */
    public static final Color SUCCESS = new Color(34, 153, 84);
    public static final Color WARNING = new Color(202, 111, 30);
    public static final Color DANGER = new Color(231, 76, 60);
    public static final Color NEUTRAL = new Color(149, 165, 166);

    /** 背景与文字 */
    public static final Color BACKGROUND = new Color(245, 245, 250);
    public static final Color PANEL_BG = Color.WHITE;
    public static final Color TEXT = new Color(52, 73, 94);
    public static final Color TEXT_LIGHT = new Color(127, 140, 141);
    public static final Color GRID = new Color(222, 226, 233);

    /** 上行／下行标识色 */
    public static final Color UP_COLOR = new Color(52, 152, 219);
    public static final Color DOWN_COLOR = new Color(230, 126, 34);

    public static final String FONT_NAME = "微软雅黑";

    private UITheme() {
    }

    // ------------------------------------------------------------------ 全局设置

    /** 应用系统外观、全局字体与统一 UI 默认值 */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 字号整体上调一档，提升长时间观看时的可读性
        UIManager.put("Label.font", new FontUIResource(FONT_NAME, Font.PLAIN, 13));
        UIManager.put("Button.font", new FontUIResource(FONT_NAME, Font.PLAIN, 13));
        UIManager.put("TextField.font", new FontUIResource(FONT_NAME, Font.PLAIN, 13));
        UIManager.put("TextArea.font", new FontUIResource(FONT_NAME, Font.PLAIN, 13));
        UIManager.put("ComboBox.font", new FontUIResource(FONT_NAME, Font.PLAIN, 13));
        UIManager.put("Table.font", new FontUIResource(FONT_NAME, Font.PLAIN, 12));
        UIManager.put("TableHeader.font", new FontUIResource(FONT_NAME, Font.BOLD, 12));
        UIManager.put("TabbedPane.font", new FontUIResource(FONT_NAME, Font.PLAIN, 13));
        UIManager.put("Spinner.font", new FontUIResource(FONT_NAME, Font.PLAIN, 13));
        UIManager.put("TitledBorder.font", new FontUIResource(FONT_NAME, Font.BOLD, 12));
        UIManager.put("OptionPane.messageFont", new FontUIResource(FONT_NAME, Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", new FontUIResource(FONT_NAME, Font.PLAIN, 13));
        UIManager.put("ToolTip.font", new FontUIResource(FONT_NAME, Font.PLAIN, 12));

        // 悬浮提示稍作延迟，避免鼠标掠过时频繁弹出
        ToolTipManager.sharedInstance().setInitialDelay(280);
        ToolTipManager.sharedInstance().setDismissDelay(20000);
    }

    public static Font font(int style, int size) {
        return new Font(FONT_NAME, style, size);
    }

    // ------------------------------------------------------------------ 提示与说明

    /** 创建控件下方的辅助说明小字 */
    public static JLabel createHint(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.PLAIN, 11));
        label.setForeground(TEXT_LIGHT);
        return label;
    }

    /**
     * 统一设置控件的悬浮提示。提示内容较长时会自动换行，
     * 采用与全局一致的字体，避免默认字体显示中文时偏小。
     */
    public static void tip(JComponent comp, String text) {
        comp.setToolTipText("<html><body style='width:250px;font-family:微软雅黑;"
                + "font-size:11px;color:#34495e'>" + text + "</body></html>");
    }

    // ------------------------------------------------------------------ 控件工厂

    /** 创建一个圆角按钮；{@code filled} 为 true 时使用实心背景 */
    public static JButton createButton(String text, Color color, boolean filled) {
        return new RoundButton(text, color, filled);
    }

    /** 创建分组标题标签 */
    public static JLabel createSectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.BOLD, 13));
        label.setForeground(PRIMARY);
        label.setBorder(BorderFactory.createEmptyBorder(6, 2, 6, 2));
        return label;
    }

    /** 创建白色卡片面板 */
    public static JPanel createCard() {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GRID),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return panel;
    }

    // ------------------------------------------------------------------ 圆角按钮

    /**
     * 自定义绘制的圆角按钮：通过重写 paintComponent 实现圆角、实心／描边两种样式，
     * 突破 Swing 默认矩形外观的限制。
     */
    private static class RoundButton extends JButton {

        private static final int ARC = 12;

        private final Color baseColor;
        private final boolean filled;

        RoundButton(String text, Color color, boolean filled) {
            super(text);
            this.baseColor = color;
            this.filled = filled;

            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(font(Font.PLAIN, 13));
            setMargin(new java.awt.Insets(7, 14, 7, 14));
            // 交互状态（悬停 / 按下 / 启用）变化时同步文字颜色
            getModel().addChangeListener(e -> refreshForeground());
            refreshForeground();
        }

        /**
         * 根据当前交互状态刷新文字颜色。
         *
         * <p>规则：只要按钮呈现"实心"外观（本身是实心按钮，或描边按钮正处于悬停／按下态），
         * 文字就用白色；否则用本色。这样文字与底色始终是互补的（浅底深字／深底白字），
         * 不会出现"同色文字压在饱和同色底纹上"导致文字看不见的情况。</p>
         */
        private void refreshForeground() {
            boolean enabled = isEnabled();
            boolean active = enabled && (getModel().isRollover() || getModel().isPressed());
            if (filled) {
                setForeground(Color.WHITE);
            } else if (!enabled) {
                setForeground(NEUTRAL);
            } else if (active) {
                setForeground(Color.WHITE);
            } else {
                setForeground(baseColor);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            boolean enabled = isEnabled();
            boolean pressed = enabled && getModel().isPressed();
            boolean rollover = enabled && getModel().isRollover();

            // 实心外观：实心按钮恒为实心；描边按钮只在悬停／按下时"补上"实心底色。
            // 注意此处一律用 darker() 加深 —— 提亮底色会让白字对比度骤降。
            if (filled || pressed || rollover) {
                Color fill = baseColor;
                if (!enabled) {
                    fill = NEUTRAL;
                } else if (pressed) {
                    fill = baseColor.darker().darker();
                } else if (rollover) {
                    fill = baseColor.darker();
                }
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, w - 1, h - 1, ARC, ARC);
            } else {
                g2.setColor(enabled ? baseColor : NEUTRAL);
                g2.drawRoundRect(0, 0, w - 1, h - 1, ARC, ARC);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
