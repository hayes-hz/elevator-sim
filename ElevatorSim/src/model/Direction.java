package model;

/**
 * 运行方向枚举。
 */
public enum Direction {

    UP("上行"),
    DOWN("下行"),
    IDLE("空闲");

    private final String label;

    Direction(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** 界面显示用的方向符号 */
    public String getArrow() {
        if (this == UP) {
            return "▲";
        }
        if (this == DOWN) {
            return "▼";
        }
        return "—";
    }

    /** 反方向 */
    public Direction reverse() {
        if (this == UP) {
            return DOWN;
        }
        if (this == DOWN) {
            return UP;
        }
        return IDLE;
    }
}
