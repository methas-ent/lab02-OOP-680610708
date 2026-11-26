# AirPurifier — แผนการออกแบบคลาส (Lab 02)

เอกสารนี้อธิบายการออกแบบและแผนการ implement คลาส `AirPurifier` สำหรับ Lab 02

> **สมมติฐาน:** โจทย์ไม่ได้กำหนด attribute, ชื่อเมธอด หรือสูตรการฟอกอากาศไว้แน่นอน แผนนี้จึงใช้แบบจำลองง่ายๆ สำหรับงานในคาบเรียน หากอาจารย์ให้ข้อกำหนดเพิ่มเติม ให้ยึดตามข้อกำหนดของอาจารย์เป็นหลัก

---

## ข้อ 1: คำอธิบายคลาส `AirPurifier`

`AirPurifier` แทนเครื่องฟอกอากาศ 1 เครื่อง แต่ละ object เก็บสถานะการทำงานและคุณสมบัติของตัวเอง ส่วนค่าเริ่มต้นที่ใช้ร่วมกันและจำนวน object ที่ถูกสร้างทั้งหมดเก็บไว้ในระดับคลาส

### Instance variables (ตัวแปรของแต่ละเครื่อง)

| ตัวแปร | ชนิด | ความหมาย |
|---|---|---|
| `model` | `String` | รุ่นของเครื่องฟอกอากาศ |
| `roomVolumeM3` | `double` | ปริมาตรห้องที่เครื่องให้บริการ หน่วยลูกบาศก์เมตร |
| `isOn` | `boolean` | สถานะเปิด/ปิดเครื่อง |
| `fanSpeed` | `int` | ระดับความเร็วพัดลมปัจจุบัน ตั้งแต่ 1 ถึง `MAX_FAN_SPEED` |
| `filterHoursRemaining` | `double` | จำนวนชั่วโมงใช้งานโดยประมาณที่เหลือก่อนต้องเปลี่ยนไส้กรอง |

> **หมายเหตุ:** เมื่อปิดเครื่อง (`isOn = false`) ค่า `fanSpeed` จะ **คงค่าเดิมไว้โดยตั้งใจ** เมื่อเปิดเครื่องใหม่จะกลับมาที่ความเร็วเดิม

### Instance methods (เมธอดของแต่ละเครื่อง)

| เมธอด | หน้าที่ |
|---|---|
| `AirPurifier(String model, double roomVolumeM3, double filterLifeHours)` | สร้างและกำหนดค่าเริ่มต้นให้เครื่อง 1 เครื่อง |
| `void turnOn()` | เปิดเครื่อง |
| `void turnOff()` | ปิดเครื่อง |
| `void setFanSpeed(int speed)` | ปรับความเร็วพัดลมหลังตรวจสอบค่าที่รับเข้ามา |
| `double cleanFor(double requestedHours)` | ประมาณจำนวนรอบการเปลี่ยนอากาศ (air changes) ในช่วงที่ทำงาน และลดอายุไส้กรองที่เหลือ |
| `void replaceFilter(double newFilterLifeHours)` | เปลี่ยนไส้กรองใหม่ โดยกำหนดอายุไส้กรองที่ประมาณไว้ |
| `String getStatus()` | คืนข้อความสรุปสถานะและการตั้งค่าของเครื่อง |

### Class variables (ตัวแปรที่ใช้ร่วมกันทั้งคลาส)

| ตัวแปร | ชนิด | ความหมาย |
|---|---|---|
| `totalCreated` | `static int` | นับจำนวน object เครื่องฟอกอากาศที่ถูกสร้างขึ้นทั้งหมด (เริ่มที่ `0`) |
| `defaultFanSpeed` | `static int` | ความเร็วพัดลมที่กำหนดให้เครื่องที่สร้างใหม่ (ค่าเริ่มต้น `1`) |
| `MAX_FAN_SPEED` | `static final int` | ความเร็วพัดลมสูงสุดที่รองรับ กำหนดเป็น `3` |
| `AIRFLOW_PER_LEVEL_M3_PER_HOUR` | `static final double` | อัตราการส่งอากาศต่อ 1 ระดับความเร็วพัดลม (ลูกบาศก์เมตรต่อชั่วโมง) ใช้ร่วมกันทุกเครื่อง กำหนดเป็น `100.0` |

### Class methods (เมธอดที่เรียกผ่านชื่อคลาส)

| เมธอด | หน้าที่ |
|---|---|
| `static int getTotalCreated()` | คืนจำนวนเครื่องที่ถูกสร้างขึ้นแล้วทั้งหมด |
| `static int getDefaultFanSpeed()` | คืนค่าความเร็วพัดลมเริ่มต้นปัจจุบันสำหรับเครื่องใหม่ |
| `static void setDefaultFanSpeed(int speed)` | ตรวจสอบและเปลี่ยนค่าความเร็วพัดลมเริ่มต้น มีผลกับเครื่องที่สร้างหลังจากนี้เท่านั้น |

---

## ข้อ 2: แผนการ implement

### Constructor

- **Input:** model, ปริมาตรห้อง, อายุไส้กรอง (ชั่วโมง)
- **แผน:**
  1. ปฏิเสธ model ที่ว่างเปล่า และค่าตัวเลขที่ไม่เป็นบวก (`IllegalArgumentException`)
  2. เก็บค่าที่รับเข้ามา
  3. ตั้ง `isOn` เป็น `false`
  4. กำหนด `fanSpeed` จาก `defaultFanSpeed`
  5. เพิ่มค่า `totalCreated` ขึ้น 1
- **Return:** object `AirPurifier` ที่กำหนดค่าเริ่มต้นแล้ว

### `turnOn()` และ `turnOff()`

- **Input:** ไม่มี
- **แผน:** ตั้งค่า `isOn` เป็น `true` หรือ `false` ตามลำดับ
- **Return:** ไม่มี (`void`)

### `setFanSpeed(int speed)`

- **Input:** จำนวนเต็มตั้งแต่ 1 ถึง `MAX_FAN_SPEED`
- **แผน:** ตรวจสอบช่วงของค่า ถ้าอยู่ในช่วงให้เก็บค่าใหม่ ถ้านอกช่วงให้ throw `IllegalArgumentException`
- **Return:** ไม่มี (`void`)

### `cleanFor(double requestedHours)`

- **Input:** จำนวนชั่วโมงที่ต้องการให้ทำงาน (ต้องเป็นบวก)
- **แผน:**
  1. ตรวจสอบ input: ถ้า `requestedHours` ไม่เป็นบวก → throw `IllegalArgumentException`
  2. ตรวจสอบสถานะ: ถ้าเครื่องปิดอยู่ → throw `IllegalStateException`
  3. ตรวจสอบไส้กรอง: ถ้า `filterHoursRemaining` เป็น 0 (หมดอายุ) → throw `IllegalStateException`
  4. หาเวลาทำงานจริง โดยใช้ค่าที่น้อยกว่าระหว่าง `requestedHours` กับ `filterHoursRemaining`
  5. คำนวณอัตราการส่งอากาศจากความเร็วพัดลม และจำนวนรอบการเปลี่ยนอากาศตามสูตรด้านล่าง
  6. ลบเวลาทำงานจริงออกจาก `filterHoursRemaining` (ในแบบจำลองนี้ไส้กรองเสื่อมตามเวลาที่ใช้งาน ไม่ขึ้นกับความเร็วพัดลม)
- **Return:** `double` จำนวนรอบการเปลี่ยนอากาศโดยประมาณ (ค่าไม่มีหน่วย)

**สูตรการคำนวณ**

$$Q = \text{fanSpeed} \times \text{AIRFLOW\_PER\_LEVEL\_M3\_PER\_HOUR}$$

$$\text{air changes} = \frac{Q \times t_{\text{actual}}}{V_{\text{room}}}$$

โดยที่ $Q$ คืออัตราการส่งอากาศ (ลูกบาศก์เมตรต่อชั่วโมง) และ

$$t_{\text{actual}} = \min(\text{requestedHours},\ \text{filterHoursRemaining})$$

### `replaceFilter(double newFilterLifeHours)`

- **Input:** อายุไส้กรองใหม่โดยประมาณ (ชั่วโมง ต้องเป็นบวก)
- **แผน:** ตรวจสอบค่า (ถ้าไม่เป็นบวก → `IllegalArgumentException`) แล้วกำหนดให้ `filterHoursRemaining`
- **Return:** ไม่มี (`void`)

### `getStatus()`

- **Input:** ไม่มี
- **แผน:** สร้างข้อความที่อ่านง่าย ประกอบด้วย model, สถานะเปิด/ปิด, ความเร็วพัดลม, และอายุไส้กรองที่เหลือ เช่น

  ```text
  Model: X100 | Status: ON | Fan speed: 2 | Filter remaining: 350.0 hours
  ```

- **Return:** `String` สรุปสถานะ โดยไม่เปลี่ยนสถานะของเครื่อง

### Class methods

- `getTotalCreated()` คืนค่า `totalCreated`
- `getDefaultFanSpeed()` คืนค่า `defaultFanSpeed`
- `setDefaultFanSpeed(int speed)` ตรวจสอบว่า speed อยู่ระหว่าง 1 ถึง `MAX_FAN_SPEED` แล้วเปลี่ยนค่าเริ่มต้นสำหรับเครื่องที่สร้างหลังจากนั้น ถ้าค่าไม่ถูกต้องให้ throw `IllegalArgumentException`

---

## แนวทางการสาธิตใน `Lab02`

1. สร้างเครื่องฟอกอากาศ 2 เครื่อง โดยใช้ปริมาตรห้องต่างกัน
2. พิมพ์สถานะเริ่มต้นของทั้งสองเครื่อง
3. เปิดเครื่อง ตั้งความเร็วพัดลมต่างกัน แล้วเรียก `cleanFor` พิมพ์ค่าที่ return และสถานะหลังทำงาน
4. เปลี่ยนไส้กรองของเครื่องหนึ่ง
5. สาธิต class methods: เปลี่ยน default fan speed, สร้างเครื่องใหม่ แล้วพิมพ์ `getTotalCreated()`
6. ทดสอบกรณีผิดปกติโดยใช้ `try-catch` แล้วพิมพ์ข้อความ เช่น
   - `setFanSpeed(5)` (นอกช่วง)
   - `cleanFor(...)` ขณะเครื่องปิด
   - `cleanFor(...)` เมื่อไส้กรองหมด

## วิธีคอมไพล์และรัน

```bash
javac AirPurifier.java Lab02.java
java Lab02
```