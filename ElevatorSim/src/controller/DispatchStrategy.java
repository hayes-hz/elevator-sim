package controller;

import model.Elevator;
import model.Passenger;

import java.util.List;

/**
 * 电梯分配策略接口。
 * <p>
 * 当系统产生一个新的乘梯请求时，由具体策略决定把该请求交给哪一部电梯服务。
 */
public interface DispatchStrategy {

    /** 策略名称，用于界面展示 */
    String getName();

    /**
     * 从候选电梯中选出一部为指定乘客服务。
     *
     * @param elevators 全部电梯
     * @param passenger 待服务的乘客
     * @return 选中的电梯（候选列表非空时不应返回 null）
     */
    Elevator select(List<Elevator> elevators, Passenger passenger);
}
