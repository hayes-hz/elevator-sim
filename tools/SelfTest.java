import controller.SimulationEngine;
import db.DatabaseManager;
import model.Elevator;
import model.Passenger;
import model.RunMode;
import model.SimulationStats;
import model.TrafficPattern;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 无界面自测：验证调度不变式与数据持久化的中文往返。
 */
public class SelfTest {

    private static int failures = 0;

    public static void main(String[] args) {
        run("LOOK / 10层3梯 / 均匀", RunMode.LOOK, 10, 3, 0.35, TrafficPattern.UNIFORM, 1200);
        run("SCAN / 10层3梯 / 均匀", RunMode.SCAN, 10, 3, 0.35, TrafficPattern.UNIFORM, 1200);
        run("LOOK / 8层1梯 / 上班高峰", RunMode.LOOK, 8, 1, 0.25, TrafficPattern.UP_PEAK, 1200);
        run("SCAN / 20层4梯 / 下班高峰", RunMode.SCAN, 20, 4, 0.60, TrafficPattern.DOWN_PEAK, 1200);
        run("LOOK / 4层1梯 / 满载压力", RunMode.LOOK, 4, 1, 1.00, TrafficPattern.UNIFORM, 2000);
        databaseRoundTrip();
        System.out.println(failures == 0 ? ">>> ALL TESTS PASSED" : (">>> FAILURES: " + failures));
        if (failures > 0) {
            System.exit(1);
        }
    }

    private static void run(String name, RunMode mode, int floors, int lifts,
                            double rate, TrafficPattern pattern, int ticks) {
        SimulationEngine engine = new SimulationEngine(floors, lifts, rate);
        engine.setPattern(pattern);
        engine.reset();
        engine.getController().setMode(mode);

        try {
            for (int i = 0; i < ticks; i++) {
                engine.tick();
                checkInvariants(engine, floors, lifts, name);
            }
        } catch (Exception e) {
            fail(name + " 运行抛出异常: " + e);
            e.printStackTrace();
            return;
        }

        SimulationStats s = engine.getStats();
        if (s.getGenerated() == 0) {
            fail(name + " 未生成任何乘客");
        }
        if (s.getFinished() == 0) {
            fail(name + " 无乘客完成行程");
        }
        if (s.getAvgWait() < 0 || s.getAvgRide() < 0) {
            fail(name + " 统计出现负值");
        }
        System.out.printf("[OK] %-28s 生成%4d 完成%4d 等待%3d 平均等待%6.1fs 平均乘梯%6.1fs 停靠%4d 运行%4d层%n",
                name, s.getGenerated(), s.getFinished(), s.getWaiting(),
                s.getAvgWait(), s.getAvgRide(), s.getTotalStops(), s.getTotalTravel());
    }

    private static void checkInvariants(SimulationEngine engine, int floors, int lifts, String name) {
        if (engine.getController().getElevators().size() != lifts) {
            fail(name + " 电梯数量不符");
        }
        for (Elevator e : engine.getController().getElevators()) {
            if (e.getCurrentFloor() < 1 || e.getCurrentFloor() > floors) {
                fail(name + " 电梯" + e.getId() + " 越界: " + e.getCurrentFloor());
            }
            if (e.getLoad() > e.getCapacity()) {
                fail(name + " 电梯" + e.getId() + " 超载: " + e.getLoad());
            }
            for (Passenger p : e.getPassengers()) {
                if (p.getDestFloor() < 1 || p.getDestFloor() > floors) {
                    fail(name + " 乘客目的层越界: " + p.getDestFloor());
                }
            }
        }
        for (Passenger p : engine.getAllPassengers()) {
            if (p.getSourceFloor() < 1 || p.getSourceFloor() > floors
                    || p.getDestFloor() < 1 || p.getDestFloor() > floors) {
                fail(name + " 乘客起终点越界");
            }
            if (p.getSourceFloor() == p.getDestFloor()) {
                fail(name + " 乘客起终点相同");
            }
            if (p.isFinished()) {
                if (p.getBoardTime() < p.getArriveTime()) {
                    fail(name + " 上梯时间早于到达时间");
                }
                if (p.getFinishTime() < p.getBoardTime()) {
                    fail(name + " 到达时间早于上梯时间");
                }
            }
            if (p.isWaiting() && p.getWaitTime(engine.getTick()) < 0) {
                fail(name + " 等待时长为负");
            }
        }
    }

    private static void databaseRoundTrip() {
        File tmp = new File(System.getProperty("java.io.tmpdir"),
                "elevator_selftest_" + System.currentTimeMillis() + ".dat");
        try {
            DatabaseManager db = new DatabaseManager(tmp);
            List<String> empty = db.loadHistory();
            if (!empty.isEmpty()) {
                fail("空数据文件应返回空列表");
            }

            SimulationStats stats = new SimulationStats(20, 18, 2, 3,
                    6.5, 12.25, 21, 30, 44, 260);
            db.saveRun("LOOK 算法", "上班高峰", 10, 3, 600, stats, new ArrayList<Passenger>());
            db.saveRun("SCAN 算法", "下班高峰", 20, 4, 900, stats, new ArrayList<Passenger>());

            List<String> history = db.loadHistory();
            if (history.size() != 2) {
                fail("历史记录条数应为 2，实际 " + history.size());
            }
            String first = history.get(0);
            if (!first.contains("LOOK 算法") || !first.contains("上班高峰") || !first.contains("10层×3梯")) {
                fail("中文序列化往返异常: " + first);
            }
            System.out.println("[OK] 数据持久化中文往返正常，样例: " + first);

            if (!db.clearHistory() || tmp.exists()) {
                fail("清空历史记录失败");
            }
        } catch (Exception e) {
            fail("数据持久化测试异常: " + e);
            e.printStackTrace();
        } finally {
            if (tmp.exists() && !tmp.delete()) {
                System.out.println("提示: 临时测试文件未删除 -> " + tmp);
            }
        }
    }

    private static void fail(String message) {
        failures++;
        System.out.println("[FAIL] " + message);
    }
}
