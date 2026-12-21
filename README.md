# AnarchyESP (Minecraft 1.21.11 - Fabric)

Mod thuần client-side dành cho Minecraft 1.21.11 (Fabric), tối ưu để dùng trên server anarchy như 2b2t.

## Tính năng & phím tắt mặc định
- **H** — Bật/Tắt **Chest & Shulker ESP** (Chest, Trapped Chest, Ender Chest, Shulker Box, Barrel)
- **J** — Bật/Tắt **Player ESP** (người chơi khác màu đỏ; vị trí nhân vật thật màu xanh ngọc khi bật FreeCam)
- **K** — Bật/Tắt **Ore ESP** (Ancient Debris, Diamond, Emerald, Gold)
- **U** — Bật/Tắt **FreeCam** (tách camera bay xuyên tường mà nhân vật thật đứng yên; cuộn chuột để chỉnh tốc độ `0.1x` – `5.0x`, giữ `Ctrl` để bay nhanh x2)

Tất cả phím tắt có thể đổi trong **Options → Controls → Key Binds**.

## Cách build tự động bằng GitHub Actions
1. Giải nén file `.zip`, tạo một repository mới trên GitHub.
2. Đưa **toàn bộ nội dung bên trong thư mục `anarchy-esp/`** lên gốc repository (đảm bảo có cả thư mục ẩn `.github/workflows/build.yml`).
3. Mở tab **Actions** trên GitHub → chọn workflow **Build AnarchyESP Mod** (nếu chưa tự chạy thì bấm **Run workflow**).
4. Sau khi build xong (dấu tick xanh), kéo xuống mục **Artifacts** và tải `anarchy-esp-1.21.11-jar`.
5. Giải nén file artifact để lấy `anarchy-esp-1.1.0.jar`, chép cùng **Fabric API 1.21.11** (`0.141.4+1.21.11` trở lên) vào `.minecraft/mods`.

## Build trực tiếp trên máy (tùy chọn)
Yêu cầu JDK 21 và Gradle 9.2.1+:
```bash
gradle build
```
File mod đầu ra nằm tại `build/libs/anarchy-esp-1.1.0.jar`.
