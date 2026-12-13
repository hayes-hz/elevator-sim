package model;

import java.io.Serializable;

/**
 * 乘客实体类，实现 Serializable 以支持对象序列化持久化。
 * <p>
 * 时间全部以"模拟秒"为单位（1 个仿真时间步 = 1 秒），由调度引擎统一推进。
 */
public class Passenger implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 尚未分配电梯 */
    public static final int UNASSIGNED = -1;
    /** 时间字段未设置 */
    public static final int TIME_UNSET = -1;

    private final int id;
    private final int sourceFloor;
    private final int destFloor;
    private final int arriveTime;

    private int boardTime = TIME_UNSET;
    private int finishTime = TIME_UNSET;
    private int elevatorId = UNASSIGNED;

    public Passenger(int id, int sourceFloor, int destFloor, int arriveTime) {
        this.id = id;
        this.sourceFloor = sourceFloor;
        this.destFloor = destFloor;
        this.arriveTime = arriveTime;
    }

    public int getId() {
        return id;
    }

    public int getSourceFloor() {
        return sourceFloor;
    }

    public int getDestFloor() {
        return destFloor;
    }

    public int getArriveTime() {
        return arriveTime;
    }

    public int getBoardTime() {
        return boardTime;
    }

    public void setBoardTime(int boardTime) {
        this.boardTime = boardTime;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }

    public int getElevatorId() {
        return elevatorId;
    }

    public void setElevatorId(int elevatorId) {
        this.elevatorId = elevatorId;
    }

    /** 乘客期望的运行方向 */
    public Direction getDirection() {
        if (destFloor > sourceFloor) {
            return Direction.UP;
        }
        if (destFloor < sourceFloor) {
            return Direction.DOWN;
        }
        return Direction.IDLE;
    }

    public boolean isFinished() {
        return finishTime != TIME_UNSET;
    }

    public boolean isRiding() {
        return boardTime != TIME_UNSET && finishTime == TIME_UNSET;
    }

    public boolean isWaiting() {
        return boardTime == TIME_UNSET;
    }

    /** 等待时长；未上梯时按当前时刻计算 */
    public int getWaitTime(int now) {
        int end = (boardTime != TIME_UNSET) ? boardTime : now;
        return Math.max(0, end - arriveTime);
    }

    /** 乘梯时长；未到达时按当前时刻计算 */
    public int getRideTime(int now) {
        if (boardTime == TIME_UNSET) {
            return 0;
        }
        int end = (finishTime != TIME_UNSET) ? finishTime : now;
        return Math.max(0, end - boardTime);
    }

    /** 全程耗时 */
    public int getTotalTime(int now) {
        if (boardTime == TIME_UNSET) {
            return getWaitTime(now);
        }
        return getWaitTime(now) + getRideTime(now);
    }

    public String getRoute() {
        return sourceFloor + "F → " + destFloor + "F";
    }
}
