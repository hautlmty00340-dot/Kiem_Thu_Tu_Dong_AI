# TÀI LIỆU TEST CASE

Test case được thiết kế theo `BUSINESS_RULES.md`, áp dụng phân vùng tương đương (EP), giá trị biên (BVA) và kiểm thử âm (NEG). Trạng thái ghi nhận kết quả chạy thực tế ngày 2026-12-13.

## 1. JUnit 5 — Unit Test tầng Service

Phạm vi: `AuthService`, `ProductService`, `DiscountService`.

| Mã TC | Loại | Class/method mục tiêu | Input / tình huống | Expected Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Positive / EP | `DiscountService.calculateFinalPrice` | Giá 100000, SL 4, coupon rỗng | Giá cuối 400000 | Pass — thực tế 400000 |
| TC_JU_02 | Positive / EP | `AuthService.login` | `admin/Admin@123`, `sinhvien/Sv@12345` | Trả về user active, role đúng | Pass |
| TC_JU_03 | Negative / EP | `AuthService.login` | Thông tin trống, user không tồn tại, sai mật khẩu, user khóa | Từ chối bằng exception phù hợp | Pass |
| TC_JU_04 | Positive / BVA | `AuthService.register` | Username dài 4/20; password dài 6/20, hợp lệ | Tạo user `USER`, `active=true` | Pass |
| TC_JU_05 | Negative / BVA / NEG | `AuthService.register` | Username/email/password sai biên, confirm lệch, username/email trùng | Ném `IllegalArgumentException`; không thêm user | Pass |
| TC_JU_06 | Positive / BVA | `ProductService.create` | Tên dài 3/100; giá 1/1 tỷ; SL 0/10000; mã chữ thường | Tạo sản phẩm, chuẩn hóa mã viết hoa | Pass |
| TC_JU_07 | Negative / BVA / NEG | `ProductService.create` | Tên, giá, SL, mã, danh mục không hợp lệ hoặc mã trùng | Từ chối; danh sách không đổi | Pass |
| TC_JU_08 | Positive / EP | `ProductService.update` | Cập nhật sản phẩm, giữ mã cũ rồi đổi mã mới | Cập nhật đúng; tổng số sản phẩm không đổi | Pass |
| TC_JU_09 | Negative / EP | `ProductService.update` | Mã thuộc sản phẩm khác hoặc ID không tồn tại | Từ chối; dữ liệu cũ không đổi | Pass |
| TC_JU_10 | Positive / EP | `ProductService.search` | Tìm theo mã/tên/danh mục, hoa thường khác nhau, keyword rỗng | Trả kết quả khớp; keyword rỗng trả toàn bộ | Pass |
| TC_JU_11 | Positive + Negative / EP | `ProductService.delete` | Xóa ID có thật và ID không tồn tại | ID thật trả `true`, ID lạ trả `false` | Pass |
| TC_JU_12 | Negative / BVA | `DiscountService.calculateFinalPrice` | Giá 100000, SL 5, coupon `SALE10`; `afterBulk=475000` | Không áp coupon; giá cuối 475000 | **Fail** — thực tế 427500, xác nhận BUG-STATIC-03 |

## 2. TestNG — Servlet Test và Group `smoke`

Phạm vi: `LoginServlet`, `RegisterServlet`, `ProductServlet`; mock các đối tượng HTTP. Smoke group có 5 test.

| Mã TC | Loại | Class/method mục tiêu | Group | Input / luồng | Expected Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_TN_01 | Positive / EP | `LoginServletTestNG.tcTn01_validLoginCreatesSessionAndRedirects` | `smoke`, `regression` | Đăng nhập `admin/Admin@123` | Lưu session và redirect `/products` | Pass |
| TC_TN_02 | Negative / EP | `LoginServletTestNG.tcTn02_invalidLoginForwardsErrorWithoutCreatingSession` | `smoke`, `regression` | Đăng nhập user khóa `lockeduser/Lock@123` | Forward lỗi; không tạo session đăng nhập | Pass |
| TC_TN_03 | Positive / EP | `RegisterServletTestNG.tcTn03_validRegistrationRedirectsToLogin` | `smoke`, `regression` | Đăng ký username/email mới hợp lệ | Tạo user và redirect `/login?registered=true` | Pass |
| TC_TN_04 | Negative / EP | `RegisterServletTestNG.tcTn04_invalidRegistrationForwardsErrorAndDoesNotAddUser` | `regression` | Đăng ký username `admin` đã tồn tại | Forward lỗi; không tăng số user | Pass |
| TC_TN_05 | Negative / NEG | `ProductServletTestNG.tcTn05_productsMustRejectUnauthenticatedGetAndPost` | `regression` | Gọi GET và POST `/products` không có session | Cả hai redirect `/login`; POST không thêm sản phẩm | **Fail** — POST thêm sản phẩm, xác nhận BUG-STATIC-01 |
| TC_TN_06 | Positive / EP | `ProductServletTestNG.tcTn06_authenticatedListSearchForwardsMatchingProducts` | `smoke`, `regression` | Đăng nhập và tìm `sp001` | Forward trang danh sách với đúng sản phẩm | Pass |
| TC_TN_07 | Positive / EP | `ProductServletTestNG.tcTn07_validProductPostCreatesProductAndForwardsSuccess` | `smoke`, `regression` | POST dữ liệu sản phẩm hợp lệ | Tạo sản phẩm và báo thành công | Pass |
| TC_TN_08 | Positive / EP | `ProductServletTestNG.tcTn08EditFormProductIdMustUpdateTheSelectedProduct` | `regression` | Form sửa gửi `productId`, giữ mã `SP001` | Cập nhật đúng sản phẩm đã chọn | **Fail** — báo mã trùng, không cập nhật; xác nhận BUG-STATIC-02 |

## 3. Selenium — E2E UI với Page Object Model

Phạm vi: đăng ký, đăng nhập và CRUD/tìm kiếm sản phẩm. Các thao tác giao diện được gom trong `RegisterPage`, `LoginPage`, `ProductPage`.

| Mã TC | Loại | Page Object / method | Input / tình huống | Expected Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Positive / EP | `RegisterPage`, `LoginPage` — `tcSe01_registerNewUserAndLogin` | Đăng ký user mới rồi đăng nhập | Chuyển sang products, hiện user vừa đăng nhập | Pass |
| TC_SE_02 | Negative / EP | `RegisterPage` — `tcSe02_registrationRejectsExistingUsername` | Đăng ký username `admin` đã tồn tại | Hiện lỗi; vẫn ở trang register | Pass |
| TC_SE_03 | Positive / EP | `LoginPage` — `tcSe03_activeAdminCanLogin` | Đăng nhập `admin/Admin@123` | Vào products, lời chào hiển thị admin | Pass |
| TC_SE_04 | Negative / EP | `LoginPage` — `tcSe04_wrongPasswordShowsLoginError` | Admin nhập sai mật khẩu | Hiện lỗi; không vào products | Pass |
| TC_SE_05 | Negative + Positive / EP | `ProductPage`, `LoginPage` — `tcSe05_unauthenticatedProductsRedirectAndAuthenticatedSearchWorks` | Chưa đăng nhập mở `/products`; sau đó đăng nhập và tìm `SP001` | Redirect login; tìm thấy đúng 1 dòng SP001 | Pass |
| TC_SE_06 | Positive / EP | `ProductPage` — `tcSe06_createProductAppearsInList` | Thêm sản phẩm có mã thử riêng | Sản phẩm xuất hiện, không có lỗi | Pass |
| TC_SE_07 | Positive / EP | `ProductPage` — `tcSe07_editProductUpdatesSelectedRow` | Sửa tên sản phẩm vừa tạo | Dòng được chọn được cập nhật | **Fail** — báo mã trùng, xác nhận BUG-STATIC-02 |
| TC_SE_08 | Positive / EP | `ProductPage` — `tcSe08_deleteProductRemovesOnlySelectedRow` | Xóa sản phẩm thử | Dòng sản phẩm bị xóa | Pass |

## 4. Tổng hợp

| Bộ kiểm thử | TC thiết kế/đã code | Đã chạy | Pass | Fail |
| :--- | ---: | ---: | ---: | ---: |
| JUnit 5 | 12 | 12 | 11 | 1 |
| TestNG | 8 | 8 | 6 | 2 |
| Selenium | 8 | 8 | 7 | 1 |
| TestNG smoke | 5 | 5 | 5 | 0 |

Các test Fail là kết quả phát hiện bug theo expected trong `BUSINESS_RULES.md`, không phải lỗi biên dịch. Chi tiết chạy nằm trong [`test-report.md`](test-report.md); bug đã xác minh nằm trong [`bug-report.md`](bug-report.md).
