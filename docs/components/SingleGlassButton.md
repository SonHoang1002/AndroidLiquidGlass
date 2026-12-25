# Tài liệu Kỹ thuật Component: SingleGlassButton

## 1. Tổng quan (Overview)

`SingleGlassButton` là một thành phần ví dụ hoàn chỉnh, tự chứa (self-contained) thể hiện toàn bộ công nghệ cốt lõi của Backdrop Engine, thuật toán AGSL Runtime Shaders và cơ chế xử lý đồ họa SDF trong 1 file duy nhất. Component cho phép render hiệu ứng kính lỏng thấu kính 3D mà không phụ thuộc vào các module phức tạp khác.

---

## 2. Kiến trúc & Công nghệ Đồ họa (Architecture & Graphics Technologies)

### 2.1. Động cơ Backdrop Tự chứa (Standalone Backdrop Engine)
- **`drawBackdrop` Modifier Node**: Đăng ký quan sát nội dung vẽ qua `DrawModifierNode` và `ObserverModifierNode`, ghi nhận texture hình ảnh của `GraphicsLayer` được theo dõi bởi `rememberLayerBackdrop()`.
- **Hỗ trợ Đa dạng Hình dạng (Shape Resolution System)**: Thuật toán `cornerRadii` phân tích chính xác bán kính bo góc 4 góc (`topLeft`, `topRight`, `bottomRight`, `bottomLeft`) hỗ trợ các loại Shape trong Compose:
  - `RoundedRectangularShape` (ví dụ: `Capsule()`)
  - `AbsoluteRoundedCornerShape`
  - `CornerBasedShape`

### 2.2. Thuật toán AGSL Shader Khúc xạ Thấu kính (AGSL Refraction Shader)
- **Signed Distance Field (SDF) Chữ nhật bo góc**:
  ```glsl
  float sdRoundedRect(float2 coord, float2 halfSize, float radius) {
      float2 cornerCoord = abs(coord) - (halfSize - float2(radius));
      float outside = length(max(cornerCoord, 0.0)) - radius;
      float inside = min(max(cornerCoord.x, cornerCoord.y), 0.0);
      return outside + inside;
  }
  ```
- **Tính toán Tọa độ Texture Khúc xạ**: AGSL Shader tính đường cong bề mặt thấu kính theo SDF để bẻ cong tọa độ lấy mẫu hình ảnh `content.eval(refractedCoord)` tạo cảm giác ánh sáng đi qua thấu kính lồi 3D chân thực.

### 2.3. Vệt sáng Tương tác Chạm (Interactive Highlight AGSL Shader)
- **AGSL Highlight Shader**:
  ```glsl
  half4 main(float2 coord) {
      float dist = distance(coord, position);
      float intensity = smoothstep(radius, radius * 0.5, dist);
      return color * intensity;
  }
  ```
- Tự động di chuyển tâm phát sáng `position` theo tọa độ cử chỉ tay người dùng và hòa trộn bằng `BlendMode.Plus`.

---

## 3. Danh sách Tham số (Parameter Reference)

| Tham số | Kiểu dữ liệu | Giá trị mặc định | Mô tả |
| :--- | :--- | :--- | :--- |
| `onClick` | `() -> Unit` | *(Bắt buộc)* | Callback xử lý khi người dùng nhấn nút. |
| `backdrop` | `Backdrop` | *(Bắt buộc)* | Lớp backdrop capture nền bên dưới. |
| `modifier` | `Modifier` | `Modifier` | Modifier tùy chỉnh layout vị trí ngoài. |
| `text` | `String` | `"Glass Button"` | Văn bản hiển thị trên nút kính. |
| `tint` | `Color` | `Color.Unspecified` | Màu sắc sắc thái phủ bề mặt kính (`BlendMode.Hue`). |
| `surfaceColor` | `Color` | `Color.Unspecified` | Màu phủ đè bề mặt nút kính. |
| `isInteractive` | `Boolean` | `true` | Bật/tắt cử chỉ chạm và vệt sáng phản chiếu tương tác. |

---

## 4. Quy trình Hoạt động (Execution & Rendering Flow)

1. **Backdrop Texture Capture**: `rememberLayerBackdrop()` lưu giữ texture hiển thị của phần tử hình nền.
2. **SDF Radius Resolution**: Khi `drawBackdrop` được gọi, `shape` (`Capsule()`) được giải mã thành mảng bán kính 4 góc `FloatArray(4)`.
3. **AGSL Shader Execution**: Android `RuntimeShader` biên dịch chuỗi AGSL, nạp kích thước `size`, bán kính `cornerRadii`, độ cao khúc xạ `refractionHeight` và render kết quả lên `GraphicsLayer`.
4. **Interaction Handling**: `InteractiveHighlight` vẽ đè vệt sáng tương tác tại vị trí ngón tay chạm.

---

## 5. Mã nguồn Ví dụ (Usage Example)

```kotlin
val backdrop = rememberLayerBackdrop()

Box(modifier = Modifier.fillMaxSize()) {
    Image(
        painter = painterResource(R.drawable.wallpaper_light),
        contentDescription = "Background",
        modifier = Modifier
            .layerBackdrop(backdrop)
            .fillMaxSize()
    )

    SingleGlassButton(
        onClick = { /* Handle Click */ },
        backdrop = backdrop,
        text = "Glass Button Example",
        tint = Color.Unspecified,
        surfaceColor = Color.Unspecified
    )
}
```
