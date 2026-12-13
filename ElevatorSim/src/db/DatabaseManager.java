package db;

import model.Passenger;
import model.SimulationStats;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据管理类：负责仿真运行记录的持久化存储与加载。
 * <p>
 * 系统不使用传统关系型数据库，而是把每一次仿真结束后的统计结果与乘客明细
 * 封装为 {@code List<Map<String,Object>>}，通过 Java 对象序列化写入本地
 * {@code elevator_data_v1.dat}。为保证中文在任何平台上都不乱码，读写统一使用
 * 自定义的 UTF-8 序列化流；同时提供数据完整性检测，文件损坏时自动重建。
 */
public class DatabaseManager {

    /** 数据文件名 */
    public static final String DATA_FILE = "elevator_data_v1.dat";
    /** 最多保留的历史记录条数 */
    private static final int MAX_RECORDS = 20;

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final File file;

    public DatabaseManager() {
        this(defaultFile());
    }

    /**
     * 默认数据文件与程序本体放在同一目录：
     * 以 jar 包（或编译输出目录）所在位置为基准，避免因启动方式不同
     * 导致数据文件散落到工作目录之外。
     */
    private static File defaultFile() {
        try {
            File code = new File(DatabaseManager.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            File dir = code.isFile() ? code.getParentFile() : code;
            if (dir != null && dir.isDirectory()) {
                return new File(dir, DATA_FILE);
            }
        } catch (Exception ignored) {
            // 取不到时退回相对路径
        }
        return new File(DATA_FILE);
    }

    public DatabaseManager(File file) {
        this.file = file;
    }

    public File getFile() {
        return file;
    }

    // ------------------------------------------------------------------ 写入

    /** 保存一次仿真记录，追加到历史列表尾部 */
    public synchronized boolean saveRun(String algorithm, String pattern, int floors, int elevators,
                                        int seconds, SimulationStats stats, List<Passenger> finished) {
        List<Map<String, Object>> records = readRecords();

        Map<String, Object> record = new LinkedHashMap<>();
        record.put("savedAt", LocalDateTime.now().format(TIME_FORMAT));
        record.put("algorithm", algorithm);
        record.put("pattern", pattern);
        record.put("floors", floors);
        record.put("elevators", elevators);
        record.put("seconds", seconds);
        record.put("generated", stats.getGenerated());
        record.put("finishedCount", stats.getFinished());
        record.put("avgWait", round1(stats.getAvgWait()));
        record.put("avgRide", round1(stats.getAvgRide()));
        record.put("maxWait", stats.getMaxWait());
        record.put("totalStops", stats.getTotalStops());
        record.put("totalTravel", stats.getTotalTravel());
        record.put("detail", new ArrayList<>(finished));

        records.add(record);
        while (records.size() > MAX_RECORDS) {
            records.remove(0);
        }
        return writeRecords(records);
    }

    // ------------------------------------------------------------------ 读取

    /** 读取历史记录摘要，每条记录一行文本 */
    public synchronized List<String> loadHistory() {
        List<String> lines = new ArrayList<>();
        for (Map<String, Object> r : readRecords()) {
            lines.add(String.format("%s  %s / %s  %s层×%s梯 运行%s  |  完成 %s 人，平均等待 %s s，总停靠 %s 次",
                    r.get("savedAt"), r.get("algorithm"), r.get("pattern"),
                    r.get("floors"), r.get("elevators"), formatTime(asInt(r.get("seconds"))),
                    r.get("finishedCount"), r.get("avgWait"), r.get("totalStops")));
        }
        return lines;
    }

    /** 删除数据文件，清空全部历史记录 */
    public synchronized boolean clearHistory() {
        return !file.exists() || file.delete();
    }

    // ------------------------------------------------------------------ 内部实现

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> readRecords() {
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try (ObjectInputStream in = new UTF8ObjectInputStream(new FileInputStream(file))) {
            Object obj = in.readObject();
            if (obj instanceof List) {
                List<Map<String, Object>> list = (List<Map<String, Object>>) obj;
                if (isHealthy(list)) {
                    return list;
                }
                System.err.println("检测到记录内容异常，数据文件将被重建");
            }
        } catch (Exception e) {
            System.err.println("读取仿真记录失败，数据文件将被重建: " + e.getMessage());
        }
        file.delete();
        return new ArrayList<>();
    }

    private boolean writeRecords(List<Map<String, Object>> records) {
        try (ObjectOutputStream out = new UTF8ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(new ArrayList<>(records));
            return true;
        } catch (IOException e) {
            System.err.println("保存仿真记录失败: " + e.getMessage());
            return false;
        }
    }

    /** 数据完整性检测：逐条检查文本字段是否出现乱码特征 */
    @SuppressWarnings("unchecked")
    private boolean isHealthy(List<Map<String, Object>> records) {
        for (Map<String, Object> record : records) {
            for (Map.Entry<String, Object> entry : record.entrySet()) {
                Object value = entry.getValue();
                if (value instanceof String && isGarbled((String) value)) {
                    return false;
                }
                if (value instanceof List) {
                    for (Object item : (List<Object>) value) {
                        if (item instanceof Passenger
                                && isGarbled(((Passenger) item).getRoute())) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    /** 判断字符串是否为乱码：替换字符、异常区间字符占比过高即视为损坏 */
    private boolean isGarbled(String s) {
        if (s == null || s.isEmpty()) {
            return false;
        }
        if (s.indexOf('\uFFFD') >= 0) {
            return true;
        }
        int bad = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 0x80 && c <= 0xBF) {
                bad++;
            }
        }
        return bad > s.length() * 0.4;
    }

    private static int asInt(Object o) {
        return o instanceof Number ? ((Number) o).intValue() : 0;
    }

    private static double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }

    private static String formatTime(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }

    // ------------------------------------------------------------------ 自定义 UTF-8 序列化流

    /**
     * 以 UTF-8 编码写出字符串的 ObjectOutputStream。
     * <p>
     * Java 默认的 {@code writeUTF} 使用 modified UTF-8，在跨平台读写组合下
     * 容易出现中文异常，这里统一改写为严格 UTF-8。
     */
    static class UTF8ObjectOutputStream extends ObjectOutputStream {

        UTF8ObjectOutputStream(OutputStream out) throws IOException {
            super(out);
        }

        @Override
        public void writeUTF(String str) throws IOException {
            byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
            writeShort(bytes.length);
            write(bytes);
        }
    }

    /** 与 {@link UTF8ObjectOutputStream} 配对的读取流 */
    static class UTF8ObjectInputStream extends ObjectInputStream {

        UTF8ObjectInputStream(InputStream in) throws IOException {
            super(in);
        }

        @Override
        public String readUTF() throws IOException {
            int length = readShort();
            byte[] bytes = new byte[length];
            readFully(bytes);
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }
}
