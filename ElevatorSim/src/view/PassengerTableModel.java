package view;

import model.Passenger;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * 乘客列表的表格数据模型，继承 AbstractTableModel 为 JTable 提供数据支持。
 */
public class PassengerTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNS = {
            "编号", "起点", "终点", "状态", "等待(s)", "乘梯(s)", "服务电梯"
    };

    private List<Passenger> data = new ArrayList<>();
    private int now;

    /** 更新数据源；{@code now} 为当前仿真时间，用于计算未完成乘客的等待／乘梯时长 */
    public void setData(List<Passenger> passengers, int now) {
        this.data = new ArrayList<>(passengers);
        this.now = now;
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex < 0 || rowIndex >= data.size()) {
            return "";
        }
        Passenger p = data.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return String.format("P%02d", p.getId());
            case 1:
                return p.getSourceFloor() + "F";
            case 2:
                return p.getDestFloor() + "F";
            case 3:
                return statusOf(p);
            case 4:
                return p.getWaitTime(now);
            case 5:
                return p.isWaiting() ? "-" : p.getRideTime(now);
            case 6:
                return p.getElevatorId() == Passenger.UNASSIGNED
                        ? "-" : ("电梯" + p.getElevatorId());
            default:
                return "";
        }
    }

    private String statusOf(Passenger p) {
        if (p.isFinished()) {
            return "已到达";
        }
        if (p.isRiding()) {
            return "乘梯中";
        }
        return "等待中";
    }
}
