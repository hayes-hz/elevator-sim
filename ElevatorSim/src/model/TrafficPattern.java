package model;

/**
 * 客流模式枚举，用于控制乘客的产生规律。
 */
public enum TrafficPattern {

    /** 均匀分布：起始层与目的层在全楼随机 */
    UNIFORM("均匀分布"),
    /** 上班高峰：绝大多数乘客从 1 层出发前往上层 */
    UP_PEAK("上班高峰"),
    /** 下班高峰：绝大多数乘客从各层前往 1 层 */
    DOWN_PEAK("下班高峰");

    private final String label;

    TrafficPattern(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
