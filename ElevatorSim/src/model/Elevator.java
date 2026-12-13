package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * 电梯实体类。
 * <p>
 * 采用「停靠楼层集合 + 当前方向」的建模方式：{@code stops} 保存所有需要停靠的楼层，
 * 电梯每推进一步就在集合内查找当前方向上的下一个目标层，若不存在则按算法规则反向。
 */
public class Elevator implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 到站后开关门并上下客所占用的时间步数 */
    public static final int DOOR_TICKS = 2;

    private final int id;
    private final int capacity;
    private final int minFloor;
    private final int maxFloor;

    private int currentFloor;
    private Direction direction = Direction.IDLE;
    private ElevatorState state = ElevatorState.IDLE;
    private int doorTimer = 0;

    /** 需要停靠的楼层，升序 */
    private final TreeSet<Integer> stops = new TreeSet<>();
    /** 轿厢内乘客 */
    private final List<Passenger> passengers = new ArrayList<>();
    /**
     * 关门后必须"先离开本层"才能再次在本层停靠。
     * <p>
     * 如果没有这个约束，当本层仍有未上梯的乘客时（例如轿厢已满），停靠点会被重新登记，
     * 电梯就会在同一个楼层无限重复"到站—开门—再登记停靠点"的循环。
     */
    private boolean mustLeaveFloor = false;

    private int totalStops = 0;
    private int totalTravel = 0;

    public Elevator(int id, int capacity, int minFloor, int maxFloor, int startFloor) {
        this.id = id;
        this.capacity = capacity;
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
        this.currentFloor = Math.max(minFloor, Math.min(maxFloor, startFloor));
    }

    // ------------------------------------------------------------------ 请求

    /** 登记一个停靠请求 */
    public void addStop(int floor) {
        if (floor >= minFloor && floor <= maxFloor) {
            stops.add(floor);
        }
    }

    public void removeStop(int floor) {
        stops.remove(floor);
    }

    public boolean hasStopAt(int floor) {
        return stops.contains(floor);
    }

    public int getStopCount() {
        return stops.size();
    }

    public TreeSet<Integer> getStops() {
        return stops;
    }

    /** 电梯是否已无事可做 */
    public boolean isIdle() {
        return stops.isEmpty() && passengers.isEmpty();
    }

    /** 当前方向上最远的一个请求层；无请求时返回当前层 */
    public int farthestInDirection(Direction dir) {
        if (stops.isEmpty()) {
            return currentFloor;
        }
        if (dir == Direction.UP) {
            return stops.last();
        }
        if (dir == Direction.DOWN) {
            return stops.first();
        }
        return currentFloor;
    }

    /**
     * 预估电梯到达指定楼层所需的时间步数，供调度策略计算代价使用。
     * 若请求位于电梯行进方向前方且方向一致，则直达；否则需要先运行到折返点再回来。
     */
    public int estimateArrival(int floor, Direction reqDir) {
        if (isIdle()) {
            return Math.abs(currentFloor - floor);
        }
        boolean sameDirection = direction == reqDir && reqDir != Direction.IDLE;
        boolean ahead = (direction == Direction.UP && floor >= currentFloor)
                || (direction == Direction.DOWN && floor <= currentFloor);
        if (sameDirection && ahead) {
            // 请求位于行进方向前方，直达
            return Math.abs(currentFloor - floor);
        }
        // 需要先运行到当前方向的折返点，再折返到请求层
        int turnPoint = farthestInDirection(direction);
        return Math.abs(turnPoint - currentFloor) + Math.abs(turnPoint - floor);
    }

    // ------------------------------------------------------------------ 运行

    /**
     * 推进一个时间步。
     *
     * @return 本步是否"到站开门"（true 表示刚刚停下，调用方应处理上下客）
     */
    public boolean step(RunMode mode) {
        if (state == ElevatorState.DOOR_OPEN) {
            if (--doorTimer <= 0) {
                if (isIdle()) {
                    direction = Direction.IDLE;
                    state = ElevatorState.IDLE;
                    mustLeaveFloor = false;
                } else {
                    state = ElevatorState.MOVING;
                    mustLeaveFloor = true;
                }
            }
            return false;
        }

        if (isIdle()) {
            direction = Direction.IDLE;
            state = ElevatorState.IDLE;
            mustLeaveFloor = false;
            return false;
        }

        if (direction == Direction.IDLE) {
            direction = chooseDirection();
        }
        if (direction == Direction.IDLE) {
            return false;
        }

        // 到达需要停靠的楼层（刚服务过的楼层必须先离开再回来）
        if (stops.contains(currentFloor) && !mustLeaveFloor) {
            arrive();
            return true;
        }

        // 端点强制反向：SCAN 必须运行到端点才反向，LOOK 到达端点后也必然反向
        if (direction == Direction.UP && currentFloor >= maxFloor) {
            direction = Direction.DOWN;
            return false;
        }
        if (direction == Direction.DOWN && currentFloor <= minFloor) {
            direction = Direction.UP;
            return false;
        }

        if (mode == RunMode.LOOK) {
            // LOOK：该方向上已无请求即提前反向，不必跑到端点
            Integer next = (direction == Direction.UP)
                    ? stops.ceiling(currentFloor)
                    : stops.floor(currentFloor);
            if (next == null) {
                direction = direction.reverse();
                return false;
            }
        }

        // 移动一层
        int before = currentFloor;
        if (direction == Direction.UP) {
            currentFloor = Math.min(maxFloor, currentFloor + 1);
        } else if (direction == Direction.DOWN) {
            currentFloor = Math.max(minFloor, currentFloor - 1);
        }
        if (currentFloor != before) {
            totalTravel++;
            mustLeaveFloor = false;
        }
        state = ElevatorState.MOVING;
        return false;
    }

    /** 选择最初的运行方向：优先停靠距离最近的请求层 */
    private Direction chooseDirection() {
        Integer up = stops.ceiling(currentFloor);
        Integer down = stops.floor(currentFloor);
        if (up != null && down != null) {
            return (up - currentFloor) <= (currentFloor - down) ? Direction.UP : Direction.DOWN;
        }
        if (up != null) {
            return Direction.UP;
        }
        if (down != null) {
            return Direction.DOWN;
        }
        return Direction.IDLE;
    }

    /** 到站：清除停靠点、开门并开始计时 */
    public void arrive() {
        stops.remove(currentFloor);
        state = ElevatorState.DOOR_OPEN;
        doorTimer = DOOR_TICKS;
        totalStops++;
    }

    // ------------------------------------------------------------------ 上下客

    public boolean hasRoom() {
        return passengers.size() < capacity;
    }

    public void board(Passenger p) {
        passengers.add(p);
    }

    public void alight(Passenger p) {
        passengers.remove(p);
    }

    // ------------------------------------------------------------------ 访问器

    public int getId() {
        return id;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getLoad() {
        return passengers.size();
    }

    public List<Passenger> getPassengers() {
        return passengers;
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public int getMinFloor() {
        return minFloor;
    }

    public int getMaxFloor() {
        return maxFloor;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public ElevatorState getState() {
        return state;
    }

    public int getTotalStops() {
        return totalStops;
    }

    public int getTotalTravel() {
        return totalTravel;
    }

    public double getLoadRate() {
        return capacity == 0 ? 0 : (double) passengers.size() / capacity;
    }

    @Override
    public String toString() {
        return "电梯" + id;
    }
}
