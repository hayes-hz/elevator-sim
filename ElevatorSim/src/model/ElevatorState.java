package model;

/**
 * 电梯运行状态枚举。
 */
public enum ElevatorState {

    IDLE("待机"),
    MOVING("运行"),
    DOOR_OPEN("开关门");

    private final String label;

    ElevatorState(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
