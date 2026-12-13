package controller;

import model.Elevator;
import model.Passenger;
import model.SimulationStats;
import model.TrafficPattern;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * 仿真引擎：负责时间推进、客流生成与日志记录。
 * <p>
 * 引擎本身不持有任何 Swing 组件，界面通过定时器周期性调用 {@link #tick()}，
 * 再读取引擎状态完成刷新，从而把"仿真逻辑"与"界面渲染"彻底解耦。
 */
public class SimulationEngine {

    /** 每部电梯的额定载客量 */
    public static final int ELEVATOR_CAPACITY = 8;
    /** 楼层数可配置区间 */
    public static final int MIN_FLOORS = 4;
    public static final int MAX_FLOORS = 20;
    /** 电梯数量可配置区间 */
    public static final int MIN_ELEVATORS = 1;
    public static final int MAX_ELEVATORS = 4;

    private static final int MAX_LOG_LINES = 400;
    private static final long RANDOM_SEED = 20261224L;

    private final Random random = new Random(RANDOM_SEED);

    private int floorCount;
    private int elevatorCount;
    private double arriveRate;
    private TrafficPattern pattern = TrafficPattern.UNIFORM;

    private ElevatorController controller;
    private final List<Passenger> allPassengers = new ArrayList<>();
    private final Deque<String> logs = new ArrayDeque<>();

    private int tick;
    private int passengerCounter;

    public SimulationEngine() {
        this(10, 3, 0.35);
    }

    public SimulationEngine(int floorCount, int elevatorCount, double arriveRate) {
        this.floorCount = clamp(floorCount, MIN_FLOORS, MAX_FLOORS);
        this.elevatorCount = clamp(elevatorCount, MIN_ELEVATORS, MAX_ELEVATORS);
        this.arriveRate = arriveRate;
        reset();
    }

    // ------------------------------------------------------------------ 配置

    public void configure(int floorCount, int elevatorCount, double arriveRate) {
        this.floorCount = clamp(floorCount, MIN_FLOORS, MAX_FLOORS);
        this.elevatorCount = clamp(elevatorCount, MIN_ELEVATORS, MAX_ELEVATORS);
        this.arriveRate = Math.max(0.05, Math.min(1.0, arriveRate));
    }

    /** 重新开始一次仿真 */
    public void reset() {
        controller = new ElevatorController(floorCount, elevatorCount, ELEVATOR_CAPACITY);
        allPassengers.clear();
        logs.clear();
        tick = 0;
        passengerCounter = 0;
        log(String.format("仿真初始化：%d 层 / %d 部电梯 / 载客 %d 人 / 客流模式 %s",
                floorCount, elevatorCount, ELEVATOR_CAPACITY, pattern.getLabel()));
        log("单梯运行算法：" + controller.getMode().getLabel()
                + "，分配策略：" + controller.getStrategy().getName());
    }

    // ------------------------------------------------------------------ 推进

    /** 推进一个仿真时间步（1 步 = 1 秒） */
    public void tick() {
        tick++;
        generatePassengers();
        for (Elevator e : controller.getElevators()) {
            controller.advance(e, tick);
        }
    }

    /** 手动投放一名乘客（用于界面上的"添加乘客"按钮） */
    public void spawnPassenger() {
        spawn();
    }

    private void generatePassengers() {
        if (random.nextDouble() < arriveRate) {
            spawn();
            if (random.nextDouble() < 0.2) {
                spawn();
            }
        }
    }

    private void spawn() {
        int source;
        int dest;
        switch (pattern) {
            case UP_PEAK:
                source = random.nextDouble() < 0.8 ? 1 : randomFloor();
                dest = randomFloorExcept(source);
                break;
            case DOWN_PEAK:
                dest = random.nextDouble() < 0.8 ? 1 : randomFloor();
                source = randomFloorExcept(dest);
                break;
            default:
                source = randomFloor();
                dest = randomFloorExcept(source);
        }

        Passenger p = new Passenger(++passengerCounter, source, dest, tick);
        allPassengers.add(p);
        controller.submit(p);
        log(String.format("P%02d  %dF→%dF  %s请求，分配 %s",
                p.getId(), source, dest, p.getDirection().getLabel(),
                controller.getElevatorById(p.getElevatorId())));
    }

    private int randomFloor() {
        return 1 + random.nextInt(floorCount);
    }

    private int randomFloorExcept(int exclude) {
        if (floorCount <= 1) {
            return exclude;
        }
        int f = randomFloor();
        while (f == exclude) {
            f = randomFloor();
        }
        return f;
    }

    // ------------------------------------------------------------------ 统计与日志

    public SimulationStats getStats() {
        return SimulationStats.of(allPassengers, controller.getElevators(), tick);
    }

    private void log(String message) {
        logs.addLast(formatTime(tick) + "  " + message);
        while (logs.size() > MAX_LOG_LINES) {
            logs.removeFirst();
        }
    }

    public static String formatTime(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }

    // ------------------------------------------------------------------ 访问器

    public ElevatorController getController() {
        return controller;
    }

    public List<Passenger> getAllPassengers() {
        return allPassengers;
    }

    public List<String> getLogs() {
        return new ArrayList<>(logs);
    }

    public int getTick() {
        return tick;
    }

    public int getFloorCount() {
        return floorCount;
    }

    public int getElevatorCount() {
        return elevatorCount;
    }

    public double getArriveRate() {
        return arriveRate;
    }

    /** 在线调整乘客到达率（无需重启仿真） */
    public void setArriveRate(double arriveRate) {
        this.arriveRate = Math.max(0.05, Math.min(1.0, arriveRate));
    }

    public TrafficPattern getPattern() {
        return pattern;
    }

    public void setPattern(TrafficPattern pattern) {
        this.pattern = pattern;
        log("客流模式切换为：" + pattern.getLabel());
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
