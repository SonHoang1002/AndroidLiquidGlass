# Tài liệu Kỹ thuật Component: LiquidToggle

## 1. Tổng quan (Overview)

`LiquidToggle` là thành phần công tắc chuyển đổi (Switch/Toggle) giao diện kính lỏng. Component kết hợp thanh track chứa backdrop riêng và nút trượt (thumb) dạng thấu kính lỏng di chuyển bằng hệ thống lò xo quán tính (`DampedDragAnimation`).

---

## 2. Kiến trúc & Công nghệ Đồ họa (Architecture & Graphics Technologies)

### 2.1. Backdrop Phân lớp (Combined Backdrop Pattern)
- **Track Backdrop**: Lớp thanh track sử dụng `rememberLayerBackdrop()` độc lập để ghi nhận màu sắc chuyển đổi giữa `trackColor` và `accentColor`.
- **`rememberCombinedBackdrop`**: Nút trượt thumb sử dụng kết hợp backdrop nền hệ thống (`backdrop`) và backdrop của thanh track (`trackBackdrop`), cho phép nút thumb vừa phản chiếu môi trường xung quanh vừa làm biến dạng màu sắc thanh track khi di chuyển qua.

### 2.2. Động lực học Animation (`DampedDragAnimation`)
- **Lò xo quán tính (Spring Physics)**: Điều khiển giá trị `fraction` (từ `0f` đến `1f`), tiến trình nhấn `pressProgress`, độ phóng đại `scaleX/Y` và vận tốc `velocity`.
- **Biến dạng theo vận tốc vuốt (Velocity Deformation)**: Nút thumb bị ép dẹp/kéo dài dựa trên tốc độ di chuyển ngón tay:
  $$\text{scaleX} \propto \frac{1}{1 - 0.75 \times \text{velocity}}$$

### 2.3. Quang học & Hiệu ứng 3D (Optical & Shaders)
- **Khúc xạ Tán sắc (Chromatic Aberration Lens)**: Khi nhấn giữ/kéo thumb (`pressProgress > 0`), hiệu ứng `lens` chuyển từ mờ (`blur`) sang khúc xạ bẻ cong ánh sáng có hiện tượng tán sắc màu sắc viền kính (`chromaticAberration = true`).
- **Đổ bóng & Bóng nội tại (Shadow & InnerShadow)**:
  - `Shadow`: Bóng ngoài tăng cường chiều sâu 3D cho nút thumb.
  - `InnerShadow`: Bóng đổ bên trong lòng thấu kính tăng cường khi người dùng đè ngón tay xuống.

---

## 3. Danh sách Tham số (Parameter Reference)

| Tham số | Kiểu dữ liệu | Giá trị mặc định | Mô tả |
| :--- | :--- | :--- | :--- |
| `selected` | `() -> Boolean` | *(Bắt buộc)* | Lambda trả về trạng thái Bật/Tắt hiện tại của Toggle. |
| `onSelect` | `(Boolean) -> Unit` | *(Bắt buộc)* | Callback thông báo khi người dùng thay đổi trạng thái. |
| `backdrop` | `Backdrop` | *(Bắt buộc)* | Lớp backdrop môi trường ứng dụng. |
| `modifier` | `Modifier` | `Modifier` | Modifier tùy chỉnh layout vị trí cho Toggle. |

---

## 4. Quy trình Hoạt động (Execution & Animation Flow)

1. **State Synchronization**: `snapshotFlow { selected() }` lắng nghe thay đổi trạng thái từ ViewModel hoặc State ngoài và kích hoạt `dampedDragAnimation.animateToValue()`.
2. **Gesture Processing**: Cử chỉ chạm nhấp (Tap) bật/tắt ngay lập tức, trong khi vuốt (Drag) cho phép kéo nút thumb tự do giữa `0f` và `1f` trước khi thả tay ra snap vào vị trí gần nhất.
3. **Combined Rendering**: 
   - Render lớp nền Track (`trackColor` $\rightarrow$ `accentColor`).
   - Render Nút Thumb với hiệu ứng co giãn, tán sắc AGSL thấu kính và bóng 3D.

---

## 5. Mã nguồn Ví dụ (Usage Example)

```kotlin
var isChecked by remember { mutableStateOf(true) }
val backdrop = rememberLayerBackdrop()

LiquidToggle(
    selected = { isChecked },
    onSelect = { isChecked = it },
    backdrop = backdrop
)
```
