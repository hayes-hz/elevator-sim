package view;

import controller.SimulationEngine;
import model.Direction;
import model.Elevator;
import model.ElevatorState;
import model.Passenger;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * 电梯运行动画面板。
 * <p>
 * 面板不包含任何子控件，全部内容通过 {@code paintComponent} 中的 Java2D 绘制完成：
 * 左侧为楼层标尺，中部为等待乘客指示，右侧为各电梯的井道与轿厢。
 */
public class ElevatorPanel extends JPanel {

    private static final int TOP = 58;
    private static final int BOTTOM = 28;
    private static final int LEFT = 10;
    private static final int RIGHT = 16;
    private static final int LABEL_WIDTH = 46;
    private static final int QUEUE_WIDTH = 116;
    private static final int SHAFT_GAP = 20;
    private static final int MAX_SHAFT_WIDTH = 140;
    private static final int MAX_CHIPS = 3;
    /** 图例所在行与列标题所在行的纵坐标 */
    private static final int LEGEND_Y = 20;
    private static final int HEADER_Y = 43;

    private SimulationEngine engine;

    public ElevatorPanel(SimulationEngine engine) {
        this.engine = engine;
        setBackground(UITheme.BACKGROUND);
        setOpaque(true);
        setToolTipText("<html><body style='width:280px;font-family:微软雅黑;font-size:11px;color:#34495e'>"
                + "<b>蓝色标签</b>：该层有上行等待乘客，数字为目的楼层<br>"
                + "<b>橙色标签</b>：该层有下行等待乘客，数字为目的楼层<br>"
                + "<b>轿厢颜色</b>：蓝色=运行中，绿色=开门中，灰色=待机<br>"
                + "<b>井道右缘小圆点</b>：该梯当前登记的停靠点<br>"
                + "标签后方的 +N 表示该层还有 N 名乘客未显示"
                + "</body></html>");
    }

    public void setEngine(SimulationEngine engine) {
        this.engine = engine;
        repaint();
    }

    public void refresh() {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        if (engine == null) {
            g2.setColor(UITheme.TEXT_LIGHT);
            g2.setFont(UITheme.font(Font.PLAIN, 14));
            g2.drawString("仿真未初始化", width / 2 - 40, height / 2);
            g2.dispose();
            return;
        }

        int floors = engine.getFloorCount();
        int floorHeight = Math.max(18, (height - TOP - BOTTOM) / Math.max(1, floors));
        int baseline = height - BOTTOM;
        int queueX = LEFT + LABEL_WIDTH;
        int shaftStart = queueX + QUEUE_WIDTH;

        List<Elevator> elevators = engine.getController().getElevators();
        int count = Math.max(1, elevators.size());
        int available = width - RIGHT - shaftStart;
        int totalGap = SHAFT_GAP * (count - 1);
        int shaftWidth = Math.min(MAX_SHAFT_WIDTH,
                Math.max(48, (available - totalGap) / count));
        int blockWidth = shaftWidth * count + totalGap;
        int blockX = shaftStart + Math.max(0, (available - blockWidth) / 2);

        drawLegend(g2);
        drawHeaders(g2, queueX, blockX, blockX + blockWidth);
        drawFloors(g2, floors, floorHeight, baseline, width);
        drawWaiting(g2, floorHeight, baseline, queueX);

        for (int i = 0; i < elevators.size(); i++) {
            int x = blockX + i * (shaftWidth + SHAFT_GAP);
            drawShaft(g2, elevators.get(i), x, shaftWidth, floors, floorHeight, baseline);
        }

        g2.dispose();
    }

    // ------------------------------------------------------------------ 图例与列标题

    private void drawLegend(Graphics2D g2) {
        g2.setFont(UITheme.font(Font.PLAIN, 11));
        int y = LEGEND_Y;
        int x = LEFT + 2;
        x = drawLegendItem(g2, x, y, UITheme.UP_COLOR, "上行等待");
        x = drawLegendItem(g2, x + 14, y, UITheme.DOWN_COLOR, "下行等待");
        x = drawLegendItem(g2, x + 14, y, UITheme.ACCENT, "轿厢运行");
        x = drawLegendItem(g2, x + 14, y, UITheme.SUCCESS, "轿厢开门");
        x = drawLegendItem(g2, x + 14, y, UITheme.NEUTRAL, "轿厢待机");
        drawLegendItem(g2, x + 14, y, UITheme.PRIMARY, "停靠点");
    }

    private int drawLegendItem(Graphics2D g2, int x, int y, Color color, String text) {
        g2.setColor(color);
        g2.fillRoundRect(x, y - 8, 10, 10, 4, 4);
        g2.setColor(UITheme.TEXT_LIGHT);
        g2.drawString(text, x + 14, y);
        return x + 14 + g2.getFontMetrics().stringWidth(text);
    }

    /** 在三条纵向区域上方标注列标题，说明每一列是什么 */
    private void drawHeaders(Graphics2D g2, int queueX, int shaftStart, int shaftEnd) {
        g2.setFont(UITheme.font(Font.BOLD, 11));
        g2.setColor(UITheme.TEXT_LIGHT);

        g2.drawString("楼层", LEFT + 4, HEADER_Y);

        String queueTitle = "等待乘客（数字 = 目的楼层）";
        g2.drawString(queueTitle, queueX, HEADER_Y);

        // 井道标题右移到等待乘客标题之后，避免两段文字相互重叠
        int queueEnd = queueX + g2.getFontMetrics().stringWidth(queueTitle) + 16;
        g2.drawString("电梯井道", Math.max(shaftStart, queueEnd), HEADER_Y);

        g2.setStroke(new BasicStroke(1f));
        g2.setColor(UITheme.GRID);
        g2.drawLine(LEFT, HEADER_Y + 6, Math.max(shaftEnd, LEFT + 40), HEADER_Y + 6);
    }

    // ------------------------------------------------------------------ 楼层标尺

    private void drawFloors(Graphics2D g2, int floors, int floorHeight, int baseline, int width) {
        g2.setFont(UITheme.font(Font.PLAIN, 11));
        for (int f = 1; f <= floors; f++) {
            int y = baseline - (f - 1) * floorHeight;
            g2.setColor(UITheme.GRID);
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(LEFT, y, width - RIGHT, y);

            String label = f + "F";
            g2.setColor(UITheme.TEXT_LIGHT);
            g2.drawString(label, LEFT + 4, y + 4);
        }
    }

    // ------------------------------------------------------------------ 等待乘客

    private void drawWaiting(Graphics2D g2, int floorHeight, int baseline, int queueX) {
        List<Passenger> waiting = new ArrayList<>(engine.getController().getWaiting());
        int chipWidth = 34;
        int chipHeight = 14;

        for (int f = 1; f <= engine.getFloorCount(); f++) {
            List<Passenger> here = new ArrayList<>();
            for (Passenger p : waiting) {
                if (p.getSourceFloor() == f) {
                    here.add(p);
                }
            }
            if (here.isEmpty()) {
                continue;
            }
            int y = baseline - (f - 1) * floorHeight;
            int shown = Math.min(MAX_CHIPS, here.size());
            for (int i = 0; i < shown; i++) {
                Passenger p = here.get(i);
                int x = queueX + i * (chipWidth + 2);
                g2.setColor(p.getDirection() == Direction.DOWN ? UITheme.DOWN_COLOR : UITheme.UP_COLOR);
                g2.fillRoundRect(x, y - chipHeight + 1, chipWidth, chipHeight, 6, 6);
                g2.setColor(Color.WHITE);
                g2.setFont(UITheme.font(Font.PLAIN, 10));
                g2.drawString("→" + p.getDestFloor() + "F", x + 5, y - 2);
            }
            if (here.size() > shown) {
                g2.setColor(UITheme.TEXT_LIGHT);
                g2.setFont(UITheme.font(Font.PLAIN, 10));
                g2.drawString("+" + (here.size() - shown),
                        queueX + shown * (chipWidth + 2) + 2, y - 2);
            }
        }
    }

    // ------------------------------------------------------------------ 井道与轿厢

    private void drawShaft(Graphics2D g2, Elevator e, int x, int shaftWidth,
                           int floors, int floorHeight, int baseline) {
        int top = baseline - (floors - 1) * floorHeight - floorHeight / 2;
        int bottom = baseline + Math.min(floorHeight / 2, BOTTOM - 6);
        int shaftHeight = bottom - top;

        g2.setColor(new Color(238, 241, 246));
        g2.fillRoundRect(x, top, shaftWidth, shaftHeight, 6, 6);
        g2.setColor(UITheme.GRID);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(x, top, shaftWidth, shaftHeight, 6, 6);

        // 轿厢
        int carHeight = Math.max(22, Math.min(46, floorHeight - 10));
        int carWidth = shaftWidth - 12;
        int carX = x + 6;
        int carY = baseline - (e.getCurrentFloor() - 1) * floorHeight - carHeight / 2 - 4;

        Color carColor;
        if (e.getState() == ElevatorState.DOOR_OPEN) {
            carColor = UITheme.SUCCESS;
        } else if (e.getDirection() == Direction.IDLE) {
            carColor = UITheme.NEUTRAL;
        } else {
            carColor = UITheme.ACCENT;
        }
        g2.setColor(carColor);
        g2.fillRoundRect(carX, carY, carWidth, carHeight, 8, 8);

        // 轿厢文字：编号 + 方向 + 载客
        g2.setColor(Color.WHITE);
        int centerX = carX + carWidth / 2;
        g2.setFont(UITheme.font(Font.BOLD, 11));
        String title = "E" + e.getId() + " " + e.getDirection().getArrow();
        g2.drawString(title, centerX - g2.getFontMetrics().stringWidth(title) / 2, carY + 13);

        if (carHeight >= 30) {
            g2.setFont(UITheme.font(Font.PLAIN, 10));
            String load = e.getLoad() + "/" + e.getCapacity();
            g2.drawString(load, centerX - g2.getFontMetrics().stringWidth(load) / 2, carY + 25);
        }

        // 停靠点标记
        g2.setColor(UITheme.PRIMARY);
        for (Integer stop : e.getStops()) {
            int sy = baseline - (stop - 1) * floorHeight;
            g2.fillOval(x + shaftWidth - 7, sy - 3, 5, 5);
        }
    }
}
