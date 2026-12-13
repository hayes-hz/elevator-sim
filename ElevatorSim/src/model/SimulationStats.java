package model;

import java.io.Serializable;
import java.util.List;

/**
 * 仿真统计结果快照（不可变）。
 * <p>
 * 由 {@link #of(List, List, int)} 在任意时刻从乘客与电梯的当前状态重新计算，
 * 保证界面显示的统计值与仿真状态始终一致。
 */
public class SimulationStats implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int generated;
    private final int finished;
    private final int waiting;
    private final int riding;
    private final double avgWait;
    private final double avgRide;
    private final int maxWait;
    private final int maxRide;
    private final int totalStops;
    private final int totalTravel;

    public SimulationStats(int generated, int finished, int waiting, int riding,
                           double avgWait, double avgRide, int maxWait, int maxRide,
                           int totalStops, int totalTravel) {
        this.generated = generated;
        this.finished = finished;
        this.waiting = waiting;
        this.riding = riding;
        this.avgWait = avgWait;
        this.avgRide = avgRide;
        this.maxWait = maxWait;
        this.maxRide = maxRide;
        this.totalStops = totalStops;
        this.totalTravel = totalTravel;
    }

    public static SimulationStats of(List<Passenger> all, List<Elevator> elevators, int now) {
        int finished = 0;
        int waiting = 0;
        int riding = 0;
        int maxWait = 0;
        int maxRide = 0;
        long sumWait = 0;
        long sumRide = 0;
        int boarded = 0;

        for (Passenger p : all) {
            if (p.isFinished()) {
                finished++;
            } else if (p.isRiding()) {
                riding++;
            } else {
                waiting++;
            }
            if (p.getBoardTime() != Passenger.TIME_UNSET) {
                boarded++;
                sumWait += p.getWaitTime(now);
                sumRide += p.getRideTime(now);
                maxWait = Math.max(maxWait, p.getWaitTime(now));
                maxRide = Math.max(maxRide, p.getRideTime(now));
            }
        }

        int totalStops = 0;
        int totalTravel = 0;
        for (Elevator e : elevators) {
            totalStops += e.getTotalStops();
            totalTravel += e.getTotalTravel();
        }

        double avgWait = boarded == 0 ? 0 : (double) sumWait / boarded;
        double avgRide = boarded == 0 ? 0 : (double) sumRide / boarded;
        return new SimulationStats(all.size(), finished, waiting, riding,
                avgWait, avgRide, maxWait, maxRide, totalStops, totalTravel);
    }

    public int getGenerated() {
        return generated;
    }

    public int getFinished() {
        return finished;
    }

    public int getWaiting() {
        return waiting;
    }

    public int getRiding() {
        return riding;
    }

    public double getAvgWait() {
        return avgWait;
    }

    public double getAvgRide() {
        return avgRide;
    }

    public int getMaxWait() {
        return maxWait;
    }

    public int getMaxRide() {
        return maxRide;
    }

    public int getTotalStops() {
        return totalStops;
    }

    public int getTotalTravel() {
        return totalTravel;
    }

    /**
     * 系统运行效率指标：平均每位完成行程的乘客所消耗的电梯停靠次数。
     * 该值越接近 1，说明电梯运行越"顺路"，调度效果越好。
     */
    public double getStopPerPassenger() {
        return finished == 0 ? 0 : (double) totalStops / finished;
    }

    /** 乘客平均全程耗时（等待 + 乘梯） */
    public double getAvgTotal() {
        return avgWait + avgRide;
    }

    public String toSummary() {
        return String.format(
                "生成 %d 人 / 完成 %d 人 / 在乘 %d 人 / 等待 %d 人 | "
                        + "平均等待 %.1f s / 平均乘梯 %.1f s / 最长等待 %d s | "
                        + "总停靠 %d 次 / 总运行 %d 层",
                generated, finished, riding, waiting,
                avgWait, avgRide, maxWait, totalStops, totalTravel);
    }
}
