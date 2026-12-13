package controller;

import model.Direction;
import model.Elevator;
import model.Passenger;

import java.util.List;

/**
 * 基于「预计到达时间（ETA）」的分配策略。
 * <p>
 * 对每一部电梯计算它把乘客接上所需的时间步数，再叠加两项惩罚：
 * <ul>
 *   <li>轿厢已满：加固定惩罚，避免请求被派给满载电梯；</li>
 *   <li>运行方向与乘客期望方向相反：加少量惩罚，体现"同向顺路优先"。</li>
 * </ul>
 * 最终选取代价最小的电梯，因此空闲且距离近的电梯会被优先使用。
 */
public class EtaDispatchStrategy implements DispatchStrategy {

    /** 满载惩罚（时间步） */
    private static final int FULL_PENALTY = 40;
    /** 逆向惩罚（时间步） */
    private static final int OPPOSITE_PENALTY = 6;

    @Override
    public String getName() {
        return "ETA 最短优先";
    }

    @Override
    public Elevator select(List<Elevator> elevators, Passenger passenger) {
        Elevator best = null;
        int bestCost = Integer.MAX_VALUE;
        for (Elevator e : elevators) {
            int cost = e.estimateArrival(passenger.getSourceFloor(), passenger.getDirection());
            if (!e.hasRoom()) {
                cost += FULL_PENALTY;
            }
            if (e.getDirection() != Direction.IDLE
                    && e.getDirection() != passenger.getDirection()) {
                cost += OPPOSITE_PENALTY;
            }
            if (cost < bestCost) {
                bestCost = cost;
                best = e;
            }
        }
        return best;
    }
}
