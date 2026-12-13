package model;

/**
 * 单梯运行算法枚举。
 * <p>
 * SCAN：电梯沿当前方向一直运行到楼层端点（顶层／底层）后才反向，又称"电梯算法"。
 * LOOK：电梯沿当前方向运行到该方向上最后一个请求层后立即反向，不必跑到端点，效率更高。
 */
public enum RunMode {

    LOOK("LOOK 算法"),
    SCAN("SCAN 算法");

    private final String label;

    RunMode(String label) {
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
