# BÁO CÁO LỖI

> Cả ba lỗi dưới đây đã được tái hiện runtime. BUG-STATIC-02 được xác minh khi lưu form sửa và ứng dụng báo mã sản phẩm đã tồn tại.

## 1. Bảng tổng hợp

| Mã lỗi | Tiêu đề | Quy tắc vi phạm | Mức độ đề xuất | Bằng chứng / testcase liên quan | Trạng thái |
| :--- | :--- | :--- | :---: | :--- |:------|
| BUG-STATIC-01 | POST `/products` không kiểm tra session đăng nhập | BR-PROD-01 | Cao | Console POST không cookie và TestNG `TC_TN_05`: sản phẩm được tạo | Open (đã xác minh runtime) |
| BUG-STATIC-02 | Form sửa sản phẩm gửi `productId` nhưng servlet đọc `id` | BR-PROD-02 (cập nhật sản phẩm theo ID) | Cao | TestNG `TC_TN_08`, Selenium `TC_SE_07`: báo mã trùng, không cập nhật | Open (đã xác minh runtime) |
| BUG-STATIC-03 | Điều kiện coupon dùng `subtotal`, không dùng `afterBulk` | BR-DISC-03 | Trung bình | JUnit `DiscountServiceTest.tcJu12...`: mong đợi `475000`, thực tế `427500` | Open (đã xác minh runtime) |

Mức độ là phân loại đề xuất theo ảnh hưởng nghiệp vụ. `Open` nghĩa là lỗi đã được xác minh và đang chờ sửa.

## 2. Chi tiết phát hiện

### BUG-STATIC-01 — POST sản phẩm chưa kiểm tra xác thực

- **Quy tắc liên quan:** BR-PROD-01 yêu cầu mọi thao tác `/products` bằng GET và POST phải có `currentUser` trong session; nếu chưa có, chuyển hướng về `/login`.
- **Vị trí source:** `src/main/java/com/demo/servlet/ProductServlet.java`, method `doPost` (đầu method xử lý request, phân tích input và gọi create/update mà không gọi `isAuthenticated`). `isAuthenticated` hiện được gọi ở `doGet`.
- **Cách xác minh:** đăng xuất rồi gửi POST `/products` không kèm cookie với dữ liệu sản phẩm hợp lệ.
- **Expected:** redirect `/login`; không forward products JSP; không thêm/cập nhật sản phẩm.
- **Actual runtime:** Console trả status `200`, URL cuối `/products`, và phần HTML phản hồi có mã `BUG01-TEST-20261213`; request chưa đăng nhập đã tạo sản phẩm.
- **Trạng thái:** Open (đã xác minh runtime; TC_TN_05 Fail theo expected).

### BUG-STATIC-02 — Tên tham số ID của form sửa không khớp servlet

- **Quy tắc liên quan:** BR-PROD-02 quy định cập nhật sản phẩm; cần cập nhật bản ghi được chọn.
- **Vị trí source:** `src/main/webapp/WEB-INF/views/products.jsp`, hidden input `id="product-id" name="productId"`; `src/main/java/com/demo/servlet/ProductServlet.java`, `doPost` đọc `req.getParameter("id")` để quyết định create hay update.
- **Cách tái hiện:** đăng nhập, bấm sửa một sản phẩm, giữ nguyên mã và lưu thay đổi.
- **Expected:** cập nhật sản phẩm có ID đã chọn, không tạo bản ghi mới.
- **Actual runtime:** ứng dụng báo mã sản phẩm đã tồn tại thay vì cập nhật sản phẩm. Form gửi `productId`, nhưng servlet đọc `id`, nhận giá trị null và chạy nhánh tạo mới với mã đã tồn tại.
- **Trạng thái:** Open (đã xác minh runtime; TC_TN_08 và TC_SE_07 Fail theo expected).

### BUG-STATIC-03 — Coupon so ngưỡng trên subtotal thay vì afterBulk

- **Quy tắc liên quan:** BR-DISC-03 quy định ngưỡng `SALE10`/`VIP50K` xét trên số tiền sau giảm theo số lượng (`afterBulk`).
- **Vị trí source:** `src/main/java/com/demo/service/DiscountService.java`, phần tính `couponDiscount`; điều kiện hiện dùng `subtotal >= MIN_ORDER_FOR_COUPON` trong cả hai nhánh coupon.
- **Cách tái hiện:** chạy JUnit với `unitPrice=100000`, `quantity=5`, coupon `SALE10`; subtotal bằng 500.000 nhưng afterBulk bằng 475.000.
- **Expected:** không áp thêm coupon vì `afterBulk < 500.000`; kết quả là 475.000.
- **Actual runtime:** JUnit in ra `Giá thực tế: 427500.0` và assertion thất bại (`expected: 475000.0`). Coupon đã được áp dụng dù `afterBulk` thấp hơn ngưỡng.
- **Trạng thái:** Open (đã xác minh runtime; TC_JU_12 Fail theo expected).

## 3. Giới hạn xác minh

BUG-STATIC-01, BUG-STATIC-02 và BUG-STATIC-03 đều đã được tái hiện runtime bằng trình duyệt/JUnit/TestNG/Selenium như mô tả ở trên. Surefire, TestNG và Selenium report nằm trong `target/surefire-reports/`. Theo yêu cầu, không đính kèm ảnh minh họa trong báo cáo này.
