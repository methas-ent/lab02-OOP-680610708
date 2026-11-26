public class AirPurifier {

    // ---------- ของแต่ละเครื่อง (instance variables) ----------
    private final String model;
    private final double roomVolumeM3;       // ปริมาตรห้อง (ลบ.ม.)
    private boolean isOn;
    private int fanSpeed;
    private double filterHoursRemaining;     // ชั่วโมงที่ไส้กรองใช้ได้อีก

    // ---------- ของทุกเครื่องใช้ร่วมกัน (class variables) ----------
    public static final int MAX_FAN_SPEED = 3;
    public static final double AIRFLOW_PER_LEVEL_M3_PER_HOUR = 100.0;  // ลมต่อ 1 ระดับพัดลม
    private static int totalCreated = 0;     // นับว่าสร้างไปกี่เครื่อง
    private static int defaultFanSpeed = 1;  // ความเร็วเริ่มต้นของเครื่องใหม่

    // ---------- constructor ----------
    public AirPurifier(String model, double roomVolumeM3, double filterLifeHours) {
        // เช็กค่าก่อน ถ้าผิดจะหลุดตรงนี้เลย ตัวนับเลยไม่เพิ่ม
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Model must not be blank.");
        }
        requirePositive(roomVolumeM3, "Room volume");
        requirePositive(filterLifeHours, "Filter life");

        this.model = model.trim();
        this.roomVolumeM3 = roomVolumeM3;
        this.filterHoursRemaining = filterLifeHours;
        this.isOn = false;                   // เครื่องใหม่เริ่มแบบปิดไว้ก่อน
        this.fanSpeed = defaultFanSpeed;
        totalCreated++;
    }

    // ---------- instance methods ----------
    public void turnOn() {
        isOn = true;
    }

    public void turnOff() {
        isOn = false;    // fanSpeed ไม่แตะ เปิดใหม่จะได้กลับมาเท่าเดิม
    }

    public void setFanSpeed(int speed) {
        if (!isValidSpeed(speed)) {
            throw new IllegalArgumentException(
                    "Fan speed must be between 1 and " + MAX_FAN_SPEED + ".");
        }
        fanSpeed = speed;
    }

    // คืนค่าจำนวนรอบที่อากาศในห้องถูกเปลี่ยน (air changes)
    public double cleanFor(double requestedHours) {
        requirePositive(requestedHours, "Requested hours");
        if (!isOn) {
            throw new IllegalStateException("The purifier must be on to clean air.");
        }
        if (filterHoursRemaining <= 0) {
            throw new IllegalStateException("The filter has no remaining life.");
        }

        // ไส้กรองเหลือน้อยกว่าที่ขอ ก็ทำงานได้เท่าที่เหลือ
        double actualHours = Math.min(requestedHours, filterHoursRemaining);
        double airflow = fanSpeed * AIRFLOW_PER_LEVEL_M3_PER_HOUR;

        filterHoursRemaining -= actualHours;
        return airflow * actualHours / roomVolumeM3;
    }

    public void replaceFilter(double newFilterLifeHours) {
        requirePositive(newFilterLifeHours, "New filter life");
        filterHoursRemaining = newFilterLifeHours;
    }

    public String getStatus() {
        return String.format(java.util.Locale.US,
                "Model: %s | Status: %s | Fan speed: %d | Filter remaining: %.1f hours",
                model, isOn ? "ON" : "OFF", fanSpeed, filterHoursRemaining);
    }

    // ---------- class methods (เรียกผ่านชื่อคลาสได้เลย) ----------
    public static int getTotalCreated() {
        return totalCreated;
    }

    public static int getDefaultFanSpeed() {
        return defaultFanSpeed;
    }

    // เปลี่ยนแค่ค่าเริ่มต้น เครื่องที่สร้างไปแล้วไม่โดนเปลี่ยนตาม
    public static void setDefaultFanSpeed(int speed) {
        if (!isValidSpeed(speed)) {
            throw new IllegalArgumentException(
                    "Default fan speed must be between 1 and " + MAX_FAN_SPEED + ".");
        }
        defaultFanSpeed = speed;
    }

    // ---------- เมธอดช่วย (ใช้ในคลาสเท่านั้น) ----------
    private static boolean isValidSpeed(int speed) {
        return speed >= 1 && speed <= MAX_FAN_SPEED;
    }

    // เขียน !(value > 0) เพื่อให้ NaN ไม่ผ่านด้วย
    private static void requirePositive(double value, String name) {
        if (!(value > 0)) {
            throw new IllegalArgumentException(name + " must be a positive number.");
        }
    }
}