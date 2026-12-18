# WinX Lite 0.2.2

[ดาวน์โหลด APK สำหรับ Android 9 ขึ้นไป ARM64](https://github.com/shio-end/WinX/raw/refs/heads/lite-apk/WinX-Lite-0.2.2-arm64.apk) · [ซอร์สโค้ด](https://github.com/shio-end/WinX/tree/lite)

รุ่นทดลองนี้เปลี่ยนฐานจาก WinX 0.1.3 เป็น [StevenMXZ/Winlator-Ludashi 5.0](https://github.com/StevenMXZ/Winlator-Ludashi/tree/88d076dbd3c8353d7282472670b3eef088b26368) ซึ่งพัฒนาต่อจาก Winlator Bionic ของ Pipetto-crypto และ Winlator ใช้ Proton 11.0-7 ARM64EC กับ FEXCore 2611 เป็นค่าเริ่มต้นสำหรับเกม 2D

## พื้นที่และการอัปเดต

- รุ่น Lite มีไว้เปิดเกมจากไฟล์ในเครื่อง ตัดแพ็ก Steam และเทมเพลต Proton 9 x86_64 ออกจาก APK ปิดเมนูร้านค้าและการโหลดรายการ Steam, GOG และ itch.io ในคลังเกม ยังคงโค้ดส่วนที่ใช้ร่วมกันและไดรเวอร์สำรองไว้
- ติดตั้งใหม่ต้องมีอินเทอร์เน็ตในครั้งแรก ดาวน์โหลด ImageFS 150,291,380 ไบต์ และ Proton 112,607,135 ไบต์ ตรวจสอบขนาดและ SHA-256 ก่อนแตกไฟล์ ลบไฟล์ชั่วคราวเมื่อแตกสำเร็จแล้ว การติดตั้งที่ขัดข้องอาจเหลือไฟล์ที่ตรวจสอบแล้วไว้ลองใหม่
- ลดขนาด ImageFS หลังแตกไฟล์ลง 355,400,960 ไบต์ ด้วยการนำข้อมูลดีบักออกจาก 74 ไฟล์ ตรวจเทียบส่วนที่ระบบโหลดกับไฟล์เดิม พื้นที่รวมยังขึ้นกับระบบ Android โปรไฟล์ แคช และเกม
- ใช้แพ็กเกจและลายเซ็นเดิมของ 0.2.0-alpha จึงติดตั้งทับได้โดยเก็บระบบและโปรไฟล์เดิม การอัปเดตปกติจะไม่แทนที่ ImageFS เดิมด้วยรุ่นเล็ก และไม่ลบข้อมูลร้านค้าเก่าอัตโนมัติ สำรองเซฟก่อนอัปเดต โดยเฉพาะหากใช้ร้านค้าหรือโปรไฟล์รุ่นเก่า

## เลือกโหมดรายเกมใน 0.2.2

เมื่อเปิด .exe จากหน้าเลือกไฟล์ด้วย Run / Open แอปตรวจตารางนำเข้า DLL ของเกมในโหมดอัตโนมัติ ถ้าเกมระบุ d3d12.dll จะใช้ VKD3D 2.14.1 ถ้าเป็นเกม 32 บิตที่ระบุ ddraw.dll โดยไม่พบไลบรารีกราฟิกสมัยใหม่ที่ตรวจได้ จะใช้ cnc-ddraw สำหรับเกมอื่นจะใช้ค่าที่มีอยู่ การตรวจนี้อาจไม่เจอเกมที่โหลด DLL ภายหลังหรือผ่าน launcher

แตะ .exe แล้วเลือก **เลือกโหมดแล้วเล่น** (Choose mode and play) เพื่อเลือกเอง แอปจำตัวเลือกแยกตามตำแหน่งไฟล์และ Container ปิดเซสชันเกมก่อนเปลี่ยนโหมด หากต้องการยกเลิกให้เลือกอัตโนมัติหรือใช้ค่าของโปรไฟล์เดิม

| อาการหรือเกม | โหมดที่ควรลอง |
|---|---|
| เกม 2D รุ่นเก่าแบบ 32 บิตที่ใช้ DirectDraw | เกมเก่า 2D |
| จอดำหรือวาดภาพผิดเมื่อใช้ DXVK | WineD3D / OpenGL |
| ใช้ DirectX 9 ถึง 11 | DXVK 2.3.1 |
| ต้องใช้ DirectX 12 | VKD3D 2.14.1 |

ทางลัดที่เพิ่มจากหน้าไฟล์ในรุ่นนี้ใช้ตัวเลือกเดียวกัน หากใช้ทางลัดเดิมให้เปิดจากไฟล์ .exe โดยตรงเพื่อใช้ระบบใหม่ ไฟล์ข้อมูลเกมยังต้องอยู่ครบ เกมที่ต้องใช้ไดรเวอร์เฉพาะของ Windows หรือระบบป้องกันโกงระดับเคอร์เนลอาจเปิดไม่ได้

## เริ่มเล่น

1. ติดตั้ง **WinX Lite** ถ้าใช้ WinX 0.1.3 จะติดตั้งแยกกันและไม่ย้ายเซฟให้เอง
2. แตกเกมไว้ใน `Download` ให้ครบทั้งโฟลเดอร์ รวมไฟล์ข้อมูลที่เกมเรียกใช้ เปิดเฉพาะไฟล์ที่ไว้ใจได้ เพราะโปรแกรม Windows อาจเข้าถึงไฟล์ที่ให้สิทธิ์และใช้อินเทอร์เน็ตได้
3. เปิดแอป กด **ดาวน์โหลดระบบ** เมื่อใช้ Wi-Fi แล้วรอเตรียมระบบครั้งแรก กด **เริ่มใช้สำหรับเกม 2D** (Set up for 2D games) เพื่อสร้างโปรไฟล์ 1280 × 720 แล้วให้สิทธิ์เข้าถึงไฟล์ในหน้าถัดไป
4. ในหน้า **Containers** กด **เลือกไฟล์ .exe** (Open .exe) แตะไฟล์เกม แล้วเลือก **Run / Open** หากเป็นไฟล์ติดตั้ง ให้ติดตั้งก่อนและเปิดตัวเกมภายหลังจากโปรไฟล์เดิม
5. เปิด **แตะเพื่อคลิก** แล้วแตะหนึ่งนิ้วเพื่อคลิกซ้าย แตะสองนิ้วเพื่อคลิกขวา แตะค้าง 0.35 วินาทีแล้วลากเพื่อย้ายวัตถุ ใช้สี่นิ้วเพื่อเปิดเมนู วงแสดงตำแหน่งสัมผัสจะหายไปเอง ปิดสวิตช์ก่อนเปิดไฟล์เพื่อกลับไปใช้ทัชแพด

โหมดแตะโดยตรงใช้กับการเปิดไฟล์ผ่าน Run / Open เกมที่ล็อกเมาส์แบบสัมพัทธ์อาจใช้ทัชแพดแทน การเปิดไฟล์โดยตรงข้ามการค้นหารูปปกออนไลน์ เกมที่มีระบบอัปเดตยังใช้อินเทอร์เน็ตได้ตามความเข้ากันได้ของเกมและ Proton การดาวน์โหลดส่วนเสริมอาจเรียกใช้เครือข่าย

## ทดสอบเวลาโหลดบน Xiaomi Pad 7 Pro

ใช้ตัวเกมเดียวกันและความละเอียดเท่ากัน แยกการติดตั้งครั้งแรกออกจากเวลาทดสอบ จากนั้นเปิดซ้ำสามครั้งโดยปิดเกมและเซสชันก่อนเริ่มรอบใหม่ จับเวลาตั้งแต่กด Run / Open จนเมนูเกมกดได้ ตัวจับเวลาในแอปแสดงเฉพาะช่วงหน้ารอเริ่มเกม อาจสิ้นสุดก่อนเมนูพร้อมใช้งาน ยังไม่มีผลทดสอบบนแท็บเล็ตจริง

แพ็กเกจ `io.shio.winx.luda` แยกจาก WinX รุ่นก่อนและแอปต้นทาง โหมดเร่งประสิทธิภาพที่ Xiaomi อาจเปิดตามชื่อแพ็กเกจของแอปเบนช์มาร์กจึงอาจไม่ทำงาน แอปนี้เป็นรุ่นดัดแปลงของชุมชนและไม่รับประกันการรองรับทุกไฟล์ .exe

## Build

Use Linux, JDK 17, Gradle 8.14.5, Android SDK 35, Build Tools 35.0.0, NDK 29.0.14206865, CMake 3.22.1, Ninja, Python 3, curl, zstd, Rust with the aarch64-linux-android target, glslangValidator, SPIRV-Tools and Vulkan headers. Set ANDROID_HOME and VULKAN_HEADERS (the Vulkan include directory) and put the build tools on PATH.

```sh
git clone --branch lite --recurse-submodules https://github.com/shio-end/WinX.git
cd WinX
rustup target add aarch64-linux-android
gradle --no-configuration-cache :app:assembleRelease
python3 tools/verify-apk.py app/build/outputs/apk/release/app-release-unsigned.apk
python3 app/src/main/scripts/test_magnifier_pan.py
python3 app/src/test/scripts/test_locales.py
```

The APK excludes ImageFS and Proton. LitePack.java pins the runtime files to [this revision](https://github.com/shio-end/WinX/tree/8b91452ecf26ca5b8743bdad4d3468e43d4bfa3f/runtime). To test HTTPS and digest validation, compile tools/LitePackCheck.java with app/src/main/java/com/winlator/cmod/xenvironment/LitePack.java using javac -d build/check and run java -cp build/check com.winlator.cmod.xenvironment.LitePackCheck build/check. To rebuild the reduced ImageFS, run python3 tools/prepare-image.py followed by python3 tools/strip-image.py app/src/main/assets/imagefs.tar.zst image-lite.zst /path/to/ndk/llvm-strip. The exact compressed digest depends on your toolchain. Sign the unsigned APK with your own Android signing key for local installation. The downloadable build uses the WinX alpha key.

## License and changes

WinX modifications include the application ID and runtime paths, first-run preset, file picker shortcut, touch gestures and feedback, launch timer, update link, launcher artwork and translations. See [GPL-3.0](LICENSE), [third-party notices](THIRD_PARTY_NOTICES.txt) and the original [upstream documentation](UPSTREAM.md) for credits. The upstream package names, APK downloads and build variants described there belong to their respective authors.
