# Tài liệu Kỹ thuật Component: LiquidButton

## 1. Tổng quan (Overview)

`LiquidButton` là một thành phần giao diện Nút bấm (Button) hiệu ứng Kính lỏng (Liquid Glass) cao cấp được xây dựng trên Jetpack Compose và thư viện Backdrop. Nút bấm không chỉ tái hiện hiệu ứng làm mờ và khúc xạ ánh sáng 3D chân thực mà còn tích hợp mô hình vật lý co giãn (elastic scaling) và biến dạng theo cử chỉ vuốt kéo của người dùng.

---

## 2. Kiến trúc & Công nghệ Đồ họa (Architecture & Graphics Technologies)

### 2.1. Thao tác lớp nền (Backdrop Engine Integration)
- **`drawBackdrop` Modifier**: Thực hiện capture texture từ môi trường bên dưới (layer backdrop) và vẽ hiệu ứng kính theo khung hình dạng `Capsule()`.
- **Tùy chỉnh màu bề mặt (`onDrawSurface`)**: 
  - Khi chỉ định `tint`, màu tint sẽ được hòa trộn bằng `BlendMode.Hue` kết hợp lớp phủ alpha `0.75f`.
  - Khi truyền `surfaceColor`, lớp phủ màu bề mặt được vẽ đè lên hiệu ứng khúc xạ.

### 2.2. Hiệu ứng đồ họa Shaders (Shader Effects)
- **`vibrancy()`**: Tăng độ bão hòa màu và độ tương phản của nền bên dưới bề mặt nút.
- **`blur(2dp)`**: Làm mờ nhẹ nền đằng sau kính bằng Android RenderEffect Blur.
- **`lens(12dp, 24dp)`**: Áp dụng AGSL Runtime Shader bẻ cong tọa độ texture theo thuật toán SDF (Signed Distance Field) của hình dạng chữ nhật bo góc/capsule, tạo hiệu ứng khúc xạ ánh sáng thấu kính 3D.

### 2.3. Mô hình Vật lý Cử chỉ (Gesture & Physics Mechanics)
- **Giới hạn chuyển vị bằng hàm `tanh`**: Khi kéo thả nút, tọa độ dịch chuyển `translationX` và `translationY` được nắn chỉnh qua hàm tanh để tạo cảm giác lực cản vật lý:
  $$\text{translation} = \text{maxOffset} \times \tanh\left(0.05 \times \frac{\text{offset}}{\text{maxOffset}}\right)$$
- **Biến dạng tỉ lệ góc nghiêng (`scaleX`, `scaleY`)**: Sử dụng hàm lượng giác `atan2`, `cos`, `sin` dựa trên góc kéo `offsetAngle` để bóp méo hình dạng nút theo đúng hướng tay kéo của người dùng.
- **Hiệu ứng vệt sáng phản chiếu (`InteractiveHighlight`)**: Sử dụng AGSL Runtime Shader tính toán khoảng cách từ điểm chạm `distance(coord, position)` để phủ một vệt sáng mềm (`smoothstep`) di chuyển theo ngón tay (`BlendMode.Plus`).

---

## 3. Danh sách Tham số (Parameter Reference)

| Tham số | Kiểu dữ liệu | Giá trị mặc định | Mô tả |
| :--- | :--- | :--- | :--- |
| `onClick` | `() -> Unit` | *(Bắt buộc)* | Callback xử lý khi người dùng nhấn nút. |
| `backdrop` | `Backdrop` | *(Bắt buộc)* | Lớp backdrop dùng để capture và xử lý texture hình ảnh bên dưới. |
| `modifier` | `Modifier` | `Modifier` | Modifier tùy chỉnh kích thước hoặc vị trí của nút. |
| `isInteractive` | `Boolean` | `true` | Cho phép/Tắt hiệu ứng co giãn vật lý và vệt sáng tương tác. |
| `tint` | `Color` | `Color.Unspecified` | Màu sắc tint điều chỉnh sắc thái của kính (BlendMode Hue). |
| `surfaceColor` | `Color` | `Color.Unspecified` | Màu phủ lớp bề mặt của nút kính. |
| `content` | `@Composable RowScope.() -> Unit` | *(Bắt buộc)* | Nội dung layout bên trong nút (chữ, icon, vv.). |

---

## 4. Quy trình Render (Rendering Pipeline)

1. **Gesture Layer**: `inspectDragGestures` phát hiện cử chỉ chạm/kéo và cập nhật tiến trình `pressProgress` & tọa độ `offset`.
2. **Backdrop Processing Phase**: Thu thập `GraphicsLayer` nền đằng sau, thực hiện `vibrancy`, `blur` và bẻ cong AGSL `lens`.
3. **Layer Transform Block**: Tính toán `translationX/Y` và `scaleX/Y` dựa trên `tanh` và vector góc kéo.
4. **Surface Tinting**: Phủ màu `tint` / `surfaceColor` nếu được khai báo.
5. **Content Drawing**: Render biểu tượng hoặc văn bản bên trong nút.

---

## 5. Mã nguồn Ví dụ (Usage Example)

```kotlin
val backdrop = rememberLayerBackdrop()

Box(modifier = Modifier.fillMaxSize()) {
    // 1. Ghi nhận hình ảnh nền
    Image(
        painter = painterResource(R.drawable.background_wallpaper),
        contentDescription = null,
        modifier = Modifier
            .layerBackdrop(backdrop)
            .fillMaxSize()
    )

    // 2. Hiển thị LiquidButton
    LiquidButton(
        onClick = { /* Do something */ },
        backdrop = backdrop,
        tint = Color.Unspecified,
        surfaceColor = Color.Unspecified
    ) {
        Text("Click Me", color = Color.White)
    }
}
```
