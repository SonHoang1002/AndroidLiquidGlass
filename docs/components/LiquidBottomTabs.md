# Tài liệu Kỹ thuật Component: LiquidBottomTabs

## 1. Tổng quan (Overview)

`LiquidBottomTabs` là thanh điều hướng bên dưới (Bottom Navigation Bar) cao cấp dạng Kính lỏng. Component sở hữu con trượt chỉ báo tab (tab indicator) di chuyển linh hoạt bằng thuật toán lò xo quán tính, hiệu ứng khúc xạ kính tán sắc khi trượt qua các tab, và khả năng biến dạng co giãn thanh container khi vuốt qua giới hạn biên.

---

## 2. Kiến trúc & Công nghệ Đồ họa (Architecture & Graphics Technologies)

### 2.1. Cấu trúc Lớp Nền Phân cấp (Multi-Layer Backdrop Architecture)
- **Container Backdrop (`backdrop`)**: Render thanh container nền tổng của toàn bộ Bottom Bar với hiệu ứng mờ kính `blur(8dp)` và khúc xạ `lens(24dp, 24dp)`.
- **Tabs Layer Backdrop (`tabsBackdrop`)**: Một lớp backdrop ẩn (`alpha(0f)`) ghi lại texture hình ảnh của các icon và text trên tab để con trượt thumb có thể bẻ cong màu sắc và hình ảnh của tab bên dưới khi trượt qua.
- **Combined Indicator Backdrop**: Con trượt sử dụng `rememberCombinedBackdrop(backdrop, tabsBackdrop)` để hòa trộn ánh sáng và khúc xạ giữa nền ứng dụng và hình ảnh tab.

### 2.2. Động lực học & Co giãn Thanh (Elastic Spring Physics)
- **Chuyển động Con trượt (`DampedDragAnimation`)**: Tính toán vị trí hiển thị con trượt dựa trên tỷ lệ `1f / tabsCount` độ rộng mỗi tab.
- **Hiệu ứng Biến dạng Lực cản Lăng kính (`panelOffset`)**: Khi vuốt qua tab đầu hoặc tab cuối, `panelOffset` tính toán độ lệch bằng hàm biến đổi phi tuyến `EaseOut.transform(abs(fraction))`, tạo cảm giác toàn bộ thanh bottom bar bị co giãn đàn hồi theo ngón tay.
- **Truyền Tỷ lệ Phóng to qua `CompositionLocalProvider`**: `LocalLiquidBottomTabScale` cung cấp tỷ lệ scale (từ `1.0f` đến `1.2f` tùy thuộc vào `pressProgress`) xuống các thành phần con `LiquidBottomTab` để tự động phóng to icon khi được tương tác.

### 2.3. Hiệu ứng Quang học Shaders (Optical & Shaders)
- **`vibrancy()` & `blur(8dp)`**: Tăng độ rực màu và làm mờ mịn màng phía sau container thanh điều hướng.
- **`lens` Khúc xạ Tán sắc (`chromaticAberration = true`)**: Nút trượt thumb tạo hiệu ứng thấu kính 3D với viền tán sắc màu sắc khi nhấn đè hoặc vuốt qua lại giữa các tab.
- **`InnerShadow` & `Shadow`**: Tạo chiều sâu 3D tách biệt giữa con trượt kính và thanh container.

---

## 3. Danh sách Tham số (Parameter Reference)

| Tham số | Kiểu dữ liệu | Giá trị mặc định | Mô tả |
| :--- | :--- | :--- | :--- |
| `selectedTabIndex` | `() -> Int` | *(Bắt buộc)* | Lambda trả về chỉ số (index) của tab đang được chọn. |
| `onTabSelected` | `(Int) -> Unit` | *(Bắt buộc)* | Callback kích hoạt khi người dùng chuyển tab mới. |
| `backdrop` | `Backdrop` | *(Bắt buộc)* | Lớp backdrop môi trường ứng dụng. |
| `tabsCount` | `Int` | *(Bắt buộc)* | Tổng số lượng tab có trong thanh điều hướng. |
| `modifier` | `Modifier` | `Modifier` | Modifier tùy chỉnh layout vị trí ngoài. |
| `content` | `@Composable RowScope.() -> Unit` | *(Bắt buộc)* | Nội dung các item tab (`LiquidBottomTab`). |

---

## 4. Quy trình Render & Tương tác (Execution Flow)

1. **Tab Width Calculation**: Dựa vào `constraints.maxWidth` và `tabsCount` để xác định độ rộng `tabWidth` của từng phần tử.
2. **Composition Local Distribution**: Truyền `LocalLiquidBottomTabScale` cho các phần tử con.
3. **Dual Row Rendering**:
   - Row 1: Render thanh container chính của Bottom Bar với bề mặt mờ kính.
   - Row 2 (Hidden Backdrop Capture): Record đồ họa màu sắc tab sang `tabsBackdrop`.
4. **Indicator Render**: Render con trượt thumb theo tọa độ `dampedDragAnimation.value * tabWidth` tích hợp bẻ cong AGSL shader thấu kính.

---

## 5. Mã nguồn Ví dụ (Usage Example)

```kotlin
var selectedTab by remember { mutableIntStateOf(0) }
val backdrop = rememberLayerBackdrop()

LiquidBottomTabs(
    selectedTabIndex = { selectedTab },
    onTabSelected = { selectedTab = it },
    backdrop = backdrop,
    tabsCount = 3
) {
    LiquidBottomTab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        icon = { Icon(Icons.Default.Home, contentDescription = null) },
        label = { Text("Home") }
    )
    LiquidBottomTab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        icon = { Icon(Icons.Default.Search, contentDescription = null) },
        label = { Text("Search") }
    )
    LiquidBottomTab(
        selected = selectedTab == 2,
        onClick = { selectedTab = 2 },
        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
        label = { Text("Settings") }
    )
}
```
