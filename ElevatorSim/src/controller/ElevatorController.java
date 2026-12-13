package controller;

import model.Direction;
import model.Elevator;
import model.Passenger;
import model.RunMode;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 调度控制器：把新请求分配给合适的电梯，并在电梯到站时协调上下客。
 * <p>
 * 该类只关心"某一步该做什么"，不关心时间如何流逝；推进节奏由
 * {@link SimulationEngine} 负责。
 */
public class ElevatorController {

    /** 等待超过该秒数的乘客不再挑方向，任意方向的电梯都可以上 */
    private static final int PATIENT_WAIT = 25;

    private final int floorCount;
    private final List<Elevator> elevators = new ArrayList<>();
    private final List<Passenger> waiting = new ArrayList<>();

    private DispatchStrategy strategy = new EtaDispatchStrategy();
    private RunMode mode = RunMode.LOOK;

    public ElevatorController(int floorCount, int elevatorCount, int capacity) {
        this.floorCount = floorCount;
        for (int i = 1; i <= elevatorCount; i++) {
            elevators.add(new Elevator(i, capacity, 1, floorCount, 1));
        }
    }

    // ------------------------------------------------------------------ 分配

    /** 接收一个新乘客：登记到等待队列并分配电梯 */
    public void submit(Passenger p) {
        waiting.add(p);
        assign(p);
    }

    /** 按当前策略为乘客分配电梯，并把其起始层登记为该电梯的停靠点 */
    public void assign(Passenger p) {
        Elevator e = strategy.select(elevators, p);
        if (e == null) {
            return;
        }
        p.setElevatorId(e.getId());
        e.addStop(p.getSourceFloor());
    }

    // ------------------------------------------------------------------ 推进

    /** 推进一部电梯一个时间步；若本步到站，则完成上下客 */
    public void advance(Elevator e, int now) {
        if (e.step(mode)) {
            exchange(e, now);
        }
    }

    /** 到站处理：先下客，再上客，最后为未上梯的乘客重新登记停靠点 */
    private void exchange(Elevator e, int now) {
        int floor = e.getCurrentFloor();

        Iterator<Passenger> riding = e.getPassengers().iterator();
        while (riding.hasNext()) {
            Passenger p = riding.next();
            if (p.getDestFloor() == floor) {
                p.setFinishTime(now);
                riding.remove();
            }
        }

        Direction dir = e.getDirection();
        boolean freeToTake = e.isIdle();

        Iterator<Passenger> it = waiting.iterator();
        while (it.hasNext()) {
            Passenger p = it.next();
            if (p.getSourceFloor() != floor || p.getElevatorId() != e.getId()) {
                continue;
            }
            if (!e.hasRoom()) {
                break;
            }
            boolean sameDirection = p.getDirection() == dir || dir == Direction.IDLE;
            boolean patient = (now - p.getArriveTime()) >= PATIENT_WAIT;
            if (freeToTake || sameDirection || patient) {
                p.setBoardTime(now);
                e.board(p);
                e.addStop(p.getDestFloor());
                it.remove();
            }
        }

        // 同层仍有本梯的乘客未能上梯 → 重新登记停靠点，待电梯折返后再服务
        for (Passenger p : waiting) {
            if (p.getSourceFloor() == floor && p.getElevatorId() == e.getId()) {
                e.addStop(floor);
                break;
            }
        }
    }

    // ------------------------------------------------------------------ 访问器

    public List<Elevator> getElevators() {
        return elevators;
    }

    public List<Passenger> getWaiting() {
        return waiting;
    }

    public Elevator getElevatorById(int id) {
        for (Elevator e : elevators) {
            if (e.getId() == id) {
                return e;
            }
        }
        return null;
    }

    public int getFloorCount() {
        return floorCount;
    }

    public RunMode getMode() {
        return mode;
    }

    public void setMode(RunMode mode) {
        this.mode = mode;
    }

    public DispatchStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(DispatchStrategy strategy) {
        this.strategy = strategy;
    }
}
