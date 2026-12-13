import view.MainFrame;
import view.UITheme;

import javax.swing.SwingUtilities;

/**
 * 程序入口。
 * <p>
 * 在启动界面之前依次完成三件事：强制 UTF-8 编码、安装系统外观与全局中文字体、
 * 在 Swing 事件分发线程中创建主窗口。
 */
public class Main {

    public static void main(String[] args) {
        // 1) 编码层面：从根源上避免中文乱码
        System.setProperty("file.encoding", "UTF-8");
        System.setProperty("sun.jnu.encoding", "UTF-8");
        System.setProperty("sun.stdout.encoding", "UTF-8");

        // 2) 界面层面：系统外观 + 微软雅黑全局字体
        UITheme.install();

        // 3) 启动主窗口
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
