# Tài liệu Kỹ thuật Component: LiquidSlider

## 1. Tổng quan (Overview)

`LiquidSlider` là thanh trượt chọn giá trị (Slider) hiệu ứng Kính lỏng. Component cho phép điều chỉnh khoảng giá trị liên tục với nút trượt thấu kính lỏng bám dính chuyển động lò xo, phản ứng linh hoạt với cử chỉ chạm trực tiếp lên thanh hoặc vuốt trượt ngón tay.

---

## 2. Kiến trúc & Công nghệ Đồ họa (Architecture & Graphics Technologies)

### 2.1. Thanh Track & Tiến trình Fill Dạng Lớp
- **`trackBackdrop`**: Đổ bóng và ghi nhận texture của thanh track trượt (`rememberLayerBackdrop()`).
- **Phần trăm Fill Linh hoạt**: Sử dụng Custom Layout Modifier `.layout` để tính toán độ rộng chính xác của vạch màu active (`accentColor`) theo tiến trình `dampedDragAnimation.progress` mà không làm thay đổi kích thước tổng thể.

### 2.2. Xử lý Cử chỉ & Mô hình Vật lý (`DampedDragAnimation`)
- **Cử chỉ Chạm (`detectTapGestures`)**: Click vào bất kỳ tọa độ nào trên thanh trượt sẽ tính toán giá trị tương ứng và kích hoạt animation di chuyển mượt nút thumb đến tọa độ đó.
- **Cử chỉ Vuốt Kéo (`inspectDragGestures`)**: Theo dõi sự thay đổi tọa độ `dragAmount.x` để biến đổi giá trị `targetValue` theo tỷ lệ độ rộng `trackWidth`.
- **Biến dạng theo Vận tốc Vuốt**: Nút trượt thumb thay đổi tỷ lệ `scaleX` và `scaleY` phụ thuộc vào tốc độ di chuyển ngón tay `velocity / 10f`.

### 2.3. Hiệu ứng Khúc xạ Kính 3D (Refraction & Shader Effects)
- **Combined Backdrop**: Kết hợp lớp nền tổng (`backdrop`) và lớp nền thanh trượt (`trackBackdrop`).
- **Dynamic AGSL Refraction**: Chuyển đổi giữa làm mờ (`blur`) khi ở trạng thái tĩnh và khúc xạ tán sắc thấu kính (`lens` với `chromaticAberration = true`) khi nhấn/kéo.
- **`InnerShadow` & `Highlight`**: Tạo chiều sâu kính lỏng dày lên khi người dùng nhấn giữ thumb.

---

## 3. Danh sách Tham số (Parameter Reference)

| Tham số | Kiểu dữ liệu | Giá trị mặc định | Mô tả |
| :--- | :--- | :--- | :--- |
| `value` | `() -> Float` | *(Bắt buộc)* | Lambda trả về giá trị số hiện tại của Slider. |
| `onValueChange` | `(Float) -> Unit` | *(Bắt buộc)* | Callback thông báo giá trị mới khi người dùng kéo/chạm Slider. |
| `valueRange` | `ClosedFloatingPointRange<Float>` | *(Bắt buộc)* | Khoảng giá trị giới hạn của Slider (ví dụ: `0f..1f`). |
| `visibilityThreshold` | `Float` | *(Bắt buộc)* | Ngưỡng biến thiên tối thiểu để dừng animation lò xo. |
| `backdrop` | `Backdrop` | *(Bắt buộc)* | Lớp backdrop môi trường ứng dụng. |
| `modifier` | `Modifier` | `Modifier` | Modifier tùy chỉnh vị trí/kích thước ngoài. |

---

## 4. Quy trình Render & Cập nhật Trạng thái (Pipeline & State Dynamics)

1. **Measurement & Layout**: `BoxWithConstraints` xác định độ rộng tối đa `trackWidth`.
2. **Gesture Interaction**: Khi vuốt hoặc chạm, `dampedDragAnimation` cập nhật `progress` và gửi sự kiện qua `onValueChange`.
3. **Progress Clip**: Vạch màu đại diện tiến trình `accentColor` được clip bằng `Capsule()` và thay đổi độ rộng theo `dampedDragAnimation.progress`.
4. **Thumb Rendering**: Nút kính thumb cập nhật vị trí `translationX`, hiệu ứng khúc xạ kính tán sắc và bóng đổ 3D.

---

## 5. Mã nguồn Ví dụ (Usage Example)

```kotlin
var sliderValue by remember { mutableFloatStateOf(0.5f) }
val backdrop = rememberLayerBackdrop()

LiquidSlider(
    value = { sliderValue },
    onValueChange = { sliderValue = it },
    valueRange = 0f..1f,
    visibilityThreshold = 0.001f,
    backdrop = backdrop
)
```
