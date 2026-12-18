# WinX for Android

**[ดาวน์โหลด WinX Lite 0.2.2](https://github.com/shio-end/WinX/raw/refs/heads/lite-apk/WinX-Lite-0.2.2-arm64.apk)** สำหรับเปิดเกมจากไฟล์ในเครื่อง เลือกโหมดกราฟิกรายเกมได้ ติดตั้งทับ 0.2.0 และ 0.2.1 ได้ หากติดตั้งใหม่ต้องดาวน์โหลดระบบอีกประมาณ 263 MB ผ่านเน็ต [วิธีใช้และซอร์สโค้ด](https://github.com/shio-end/WinX/tree/lite)

**รุ่นเต็ม [WinX Ludashi 0.2.0-alpha](https://github.com/shio-end/WinX/tree/ludashi)** ใช้ Proton 11 ARM64EC และ FEXCore สำหรับ Android 9+ ARM64 [ดาวน์โหลด APK](https://github.com/shio-end/WinX/raw/refs/heads/ludashi-apk/WinX-Ludashi-0.2.0-alpha-arm64.apk) ติดตั้งคู่กับรุ่นเดิมได้โดยแยกเซฟภายในแอป

## รุ่นเดิม 0.1.3

WinX 0.1.3-alpha เป็นแอปรันเกม Windows บน Android 8 ขึ้นไป สำหรับเครื่อง ARM64 ที่รองรับไลบรารีแบบ 4 KB และ Vulkan ที่เข้ากันได้ แอปใช้ Wine 10.10 และ Box64 0.4.4

[แผนพัฒนาเอนจิน WinX และเกณฑ์เทียบกับ Winlator](ROADMAP.md)

## เริ่มเล่น

1. แตกโฟลเดอร์เกมทั้งหมดไว้ใต้ `Download` รวมไฟล์ข้อมูลข้าง ๆ ตัวเกม
2. เปิด WinX อนุญาตให้เข้าถึงไฟล์ แล้วรอให้ติดตั้งระบบครั้งแรก
3. กด **เลือกไฟล์ .exe** หรือ **Open .exe** แล้วเข้าโฟลเดอร์เกมบนไดรฟ์ D: แตะไอคอนเกมหรือปุ่มเล่น หากติดตั้งผ่าน setup.exe ให้เข้าไดรฟ์ C: เพื่อหาเกมที่ติดตั้ง
4. เกมออฟไลน์เปิดได้เมื่อไม่มีเน็ต ตัวอัปเดตในเกมใช้เครือข่ายมือถือหรือ Wi-Fi และต้องรองรับการทำงานผ่าน Wine เครื่องมืออัปเดตต้องเขียนไฟล์ในโฟลเดอร์เกมได้

## เกมเนื้อเรื่อง 2D

- **เกม 2D • เปิดเร็ว** ใช้ WineD3D และ VirGL ที่ 1280×720 พร้อม Box64 Intermediate, esync และแคชคำสั่งสูงสุด 256 MiB ในพื้นที่แคชของแอป การเปิดซ้ำอาจเร็วขึ้นเมื่อมีแคชที่ใช้ได้
- **เกม 2D • เน้นความเข้ากันได้** ใช้ Box64 Stability และปิด esync เหมาะสำหรับเกมที่เปิดไม่สำเร็จในโหมดเปิดเร็ว
- **ใช้ค่าของโปรไฟล์เกม** ใช้ค่าที่ตั้งไว้ในคอนเทนเนอร์

ระหว่างรอให้แตะแถบเวลาที่ด้านบนเพื่อดูขั้นตอนการเปิดเกม หรือกด Back แล้วเลือก **ข้อมูลการเปิดเกม** รายงานระบุเวลาสะสมเป็นมิลลิวินาทีตั้งแต่เปิดหน้ารันเกมจนพบหน้าต่างแอป ซึ่งอาจมาก่อนเกมพร้อมเล่น

## ทดสอบเวลาเปิดเกมและภาพ 2D ใน 0.1.3

- จากหน้าหลัก แตะ **ทดสอบภาพ 2D สัมผัส และเสียง** เลือก **Windows 64-bit (x64)** และ **เกม 2D • เปิดเร็ว** เมื่อขึ้นหน้าต่าง WinX ให้ดูแถบเคลื่อนไหวเหนือช่องสีสามช่อง แตะเพื่อเปลี่ยนพิกัด ฟังเสียงสั้น ๆ แล้วลองลากและคลิกขวา โปรแกรมทดสอบใช้ Wine และโปรไฟล์เดียวกับปุ่มเปิดไฟล์ เกมจริงอาจโหลดทรัพยากรหรือรอเครือข่ายเพิ่ม
- เปิดไฟล์เดิมสองครั้งด้วยโหมดเดิม กด Back → **ข้อมูลการเปิดเกม** เพื่อดูเวลาจนวาดหน้าต่างครั้งแรกและเทียบรอบก่อน แอปเก็บเวลาล่าสุดในเครื่อง แยกตามรหัสจากเส้นทางไฟล์ โปรไฟล์ ความละเอียด และโหมด ตัวเลขในวงเล็บคือเวลาจากเหตุการณ์ก่อนหน้า รายงานอาจมีชื่อไฟล์ในข้อความของ Wine ให้ตรวจดูก่อนคัดลอกไปส่ง
- แถบรอหายเมื่อส่งคำสั่งวาดหน้าต่างแอปครั้งแรก ซึ่งอาจเป็นหน้าต่างเริ่มต้นของเกม ตัวเลข P50 และ P99 มาจากช่วงห่างการวาด OpenGL ล่าสุดสูงสุด 600 ช่วง รวมการขยับเมาส์และช่วงที่ภาพนิ่ง ควรเปรียบเทียบระหว่างฉากเคลื่อนไหวเดียวกัน ตัวนับ FPS เดิมวัดการอัปเดตหน้าต่าง ทั้งสองค่ายังบอกเวลาที่จอแสดงผลจริงไม่ได้
- โหมดเปิดเร็วให้ Wine เรียก RpcSs เมื่อจำเป็นสำหรับโปรไฟล์ Essential และกลับไปใช้ค่าเดิมเมื่อเปลี่ยนโหมด โมดูล Java ใน `winx-core` คำนวณพื้นที่ภาพที่เปลี่ยนสำหรับบัฟเฟอร์ซอฟต์แวร์ที่รองรับ ตรวจชั้นทึบที่บังภาพเต็มจอ และเก็บสถิติการวาด แอปยังใช้โครงสร้าง Winlator, Wine และ Box64 อยู่
- ทดสอบโค้ดด้วย `./gradlew :winx-core:test :app:testReleaseUnitTest` สร้างไฟล์ทดสอบจาก `tools/winx-check/check.c` โดยใช้ `CLANG_BIN=/path/to/llvm/bin MINGW=/path/to/mingw/usr sh tools/winx-check/build.sh` กับ Clang/LLD จาก NDK 24 และ MinGW-w64 12 ในเครื่องพัฒนา โปรแกรม 64 บิตผ่านการตรวจสี แถบเลื่อน คลิกและลากบน Wine 10.10 และ 11 บน Linux ส่วนโปรแกรม 32 บิตและ Notepad 32 บิตเปิดไม่สำเร็จในสภาพแวดล้อมเดียวกัน ยังต้องทดสอบเสียงและการทำงานจริงของทั้งสองแบบบน Android

## การสัมผัสและเมาส์

แตะหนึ่งครั้งเพื่อคลิก แตะค้าง 0.35 วินาทีแล้วลากเพื่อย้ายวัตถุ แตะสองนิ้วเพื่อคลิกขวา แตะสี่นิ้วหรือกด Back เพื่อเปิดเมนู เลือก **Input Controls** เพื่อสลับการแตะตรงตำแหน่งกับทัชแพด หรือปิดลูกศร WinX เมื่อเกมวาดเมาส์ของตัวเอง โปรไฟล์ที่ปิดเมาส์หรือซ่อนตัวชี้จะยังมีผล

## ประสิทธิภาพ

ครั้งแรกที่ใช้ปุ่มเปิดไฟล์ WinX สร้างโปรไฟล์ร่วมชื่อ WinX • Performance ใช้ Box64 Performance, DXVK และตัวนับ FPS ของหน้าต่างเกม เลือก Turnip เมื่อพบ Adreno 6xx–8xx ที่ตรวจจับได้ หรือ Vortek สำหรับ GPU อื่น ปรับได้ในเมนู Edit ของโปรไฟล์

ความละเอียดเริ่มต้นคือ 854×480, 960×544 หรือ 1280×720 ตาม RAM จำนวนคอร์และรุ่น Adreno เมื่อหน่วยความจำต่ำหรือเครื่องร้อนจัดตอนเปิดเกม WinX จะลดความละเอียดเริ่มต้นชั่วคราวถ้าผู้ใช้ยังใช้ค่าเดิม ในเกม แอปขอรีเฟรชเรตสูงสุดที่ความละเอียดจอเดิมและเปลี่ยนไปขอค่าที่ใกล้ 60 Hz เมื่อร้อนจัดหรือเปิดโหมดประหยัดพลังงาน Android เป็นผู้เลือกโหมดที่ใช้จริง

ยังไม่ได้วัด FPS หรือทดสอบตัวอัปเดตกับเกมบนมือถือจริง เกมที่ใช้ DRM หรือไดรเวอร์เฉพาะอาจเปิดไม่ได้

## Build

Use JDK 17, Android SDK 35, Build Tools 34.0.0, NDK 24.0.8215888 and CMake 3.22.1. Set ANDROID_HOME to the SDK path. Run `./gradlew :app:testReleaseUnitTest :app:assembleRelease`. Sign `app/build/outputs/apk/release/app-release-unsigned.apk` with apksigner and your own key. App ID is `io.shio.winx`. Keep the Java namespace for native JNI bindings.

## Source and licensing

Based on [Winlator by Bruno Dev](https://github.com/brunodev85/winlator-app/tree/dce5d3f6486ad36981ec0d74e780f99e5a0a4530), under [LGPL 2.1](LICENSE). WinX changes include quick launch, Thai launcher text, hardware-based defaults, thermal display mode selection, network DNS updates, GPU probing and a distinct package. Bundled rootfs, container, graphics and Box64 archives have been relocated from /data/data/com.winlator to /data/data/io.shio.winx with equal-length substitutions and updated tar checksums. Third-party components retain their licenses.

## Credits and third-party apps


- GLIBC Patches by [Termux Pacman](https://github.com/termux-pacman/glibc-packages)
- Wine ([winehq.org](https://www.winehq.org/))
- Box86/Box64 by [ptitseb](https://github.com/ptitSeb)
- Mesa (Turnip/Zink/VirGL) ([mesa3d.org](https://www.mesa3d.org))
- DXVK ([github.com/doitsujin/dxvk](https://github.com/doitsujin/dxvk))
- VKD3D ([gitlab.winehq.org/wine/vkd3d](https://gitlab.winehq.org/wine/vkd3d))
- CNC DDraw ([github.com/FunkyFr3sh/cnc-ddraw](https://github.com/FunkyFr3sh/cnc-ddraw))

Special thanks to all the developers involved in these projects.<br>
Thank you to all the people who believe in this project.