public class Lab02 {
    public static void main(String[] args) {

        // ---- 1) ตัวนับก่อนสร้างเครื่องแรก ----
        System.out.println("--- Class variable: ก่อนสร้าง object ---");
        System.out.println("Total created: " + AirPurifier.getTotalCreated());   // ต้องได้ 0

        // ---- 2) สร้าง 3 เครื่อง ดูว่าสถานะแยกกัน ----
        System.out.println("\n--- สร้างเครื่อง 3 เครื่อง ---");
        AirPurifier livingRoom = new AirPurifier("X100", 30.0, 10.0);
        AirPurifier bedroom = new AirPurifier("B200", 50.0, 16.0);
        AirPurifier spare = new AirPurifier("A100", 25.0, 8.0);   // เครื่องนี้ไม่แตะ fan speed ไว้เทียบทีหลัง
        System.out.println(livingRoom.getStatus());
        System.out.println(bedroom.getStatus());
        System.out.println(spare.getStatus());
        System.out.println("Total created: " + AirPurifier.getTotalCreated());   // ต้องได้ 3

        // ---- 3) เปิดเครื่อง ตั้งพัดลมไม่เท่ากัน แล้วฟอกอากาศ ----
        System.out.println("\n--- เปิดเครื่องและฟอกอากาศ ---");
        livingRoom.turnOn();
        livingRoom.setFanSpeed(2);
        bedroom.turnOn();
        bedroom.setFanSpeed(3);

        double livingChanges = livingRoom.cleanFor(1.5);
        double bedroomChanges = bedroom.cleanFor(2.0);
        System.out.printf("Living room air changes: %.2f%n", livingChanges);
        System.out.printf("Bedroom air changes: %.2f%n", bedroomChanges);
        System.out.println(livingRoom.getStatus());
        System.out.println(bedroom.getStatus());

        // ---- 4) เปลี่ยนไส้กรอง ----
        System.out.println("\n--- เปลี่ยนไส้กรองห้องนั่งเล่น ---");
        livingRoom.replaceFilter(12.0);
        System.out.println(livingRoom.getStatus());

        // ---- 5) default fan speed (class method) ----
        System.out.println("\n--- Class method: เปลี่ยน default fan speed ---");
        System.out.println("Default ก่อนเปลี่ยน: " + AirPurifier.getDefaultFanSpeed());
        AirPurifier.setDefaultFanSpeed(3);
        System.out.println("Default หลังเปลี่ยน: " + AirPurifier.getDefaultFanSpeed());

        AirPurifier office = new AirPurifier("O300", 40.0, 20.0);
        System.out.println("เครื่องใหม่ (ได้ค่า default ใหม่): " + office.getStatus());
        System.out.println("เครื่องเก่า (ไม่เปลี่ยนตาม): " + spare.getStatus());
        System.out.println("Total created: " + AirPurifier.getTotalCreated());   // ต้องได้ 4

        // ---- 6) ทดสอบกรณีผิดปกติ ----
        System.out.println("\n--- ทดสอบกรณีผิดปกติ ---");

        // พัดลมเกินช่วง
        try {
            livingRoom.setFanSpeed(5);
        } catch (IllegalArgumentException e) {
            System.out.println("Fan speed 5: " + e.getMessage());
        }

        // สร้างเครื่องด้วยค่าที่ผิด (ตัวนับต้องไม่เพิ่ม)
        try {
            new AirPurifier("Bad", -1, 10.0);
        } catch (IllegalArgumentException e) {
            System.out.println("Bad constructor: " + e.getMessage());
        }
        System.out.println("Total created (ยังเท่าเดิม): " + AirPurifier.getTotalCreated());   // ต้องได้ 4

        // ขอเวลาเป็น 0
        try {
            bedroom.cleanFor(0);
        } catch (IllegalArgumentException e) {
            System.out.println("cleanFor(0): " + e.getMessage());
        }

        // สั่งฟอกตอนเครื่องปิด
        livingRoom.turnOff();
        try {
            livingRoom.cleanFor(1.0);
        } catch (IllegalStateException e) {
            System.out.println("เครื่องปิดอยู่: " + e.getMessage());
        }

        // ---- 7) ไส้กรองหมด ----
        System.out.println("\n--- ไส้กรองหมด ---");
        AirPurifier shortLife = new AirPurifier("S400", 20.0, 0.5);
        shortLife.setFanSpeed(1);   // ตั้งเองให้ผลคำนวณไม่ขึ้นกับ default
        shortLife.turnOn();

        // ขอ 1 ชม. แต่ไส้กรองเหลือ 0.5 ชม. ก็ทำได้แค่ 0.5
        double lastRun = shortLife.cleanFor(1.0);
        System.out.printf("รอบสุดท้าย: %.2f air changes%n", lastRun);
        System.out.println(shortLife.getStatus());

        try {
            shortLife.cleanFor(1.0);
        } catch (IllegalStateException e) {
            System.out.println("ไส้กรองหมด: " + e.getMessage());
        }

        System.out.println("\nTotal created (สุดท้าย): " + AirPurifier.getTotalCreated());   // ต้องได้ 5
    }
}