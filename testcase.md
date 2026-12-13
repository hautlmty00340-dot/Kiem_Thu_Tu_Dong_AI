# TÀI LIỆU TEST CASE

Test case được thiết kế theo `BUSINESS_RULES.md`, dùng phân vùng tương đương (EP), giá trị biên (BVA) và kiểm thử âm (NEG). Trạng thái bên dưới là kết quả chạy thực tế ngày 2026-12-13.

## 1. JUnit 5 — Unit test Service (12 test)

| Mã TC | Tình huống / loại | Class và method | Input chính | Expected | Actual / trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Không giảm giá (EP) | `DiscountServiceTest.tcJu01_priceWithoutBulkDiscountOrCoupon` | Giá 100000, SL 4, coupon rỗng | 400000 | 400000 — **Pass** |
| TC_JU_02 | Đăng nhập tài khoản active (EP) | `AuthServiceTest.tcJu02_loginReturnsActiveSeedAccounts` | `admin/Admin@123`, `sinhvien/Sv@12345` | Trả về user active đúng role | Đúng — **Pass** |
| TC_JU_03 | Từ chối thông tin đăng nhập sai/khóa (NEG) | `AuthServiceTest.tcJu03_loginRejectsBlankUnknownWrongPasswordAndLockedUser` | Trống, user lạ, sai mật khẩu, `lockeduser` | Ném exception phù hợp | Đúng — **Pass** |
| TC_JU_04 | Đăng ký username/password tại biên (BVA) | `AuthServiceTest.tcJu04_registerAcceptsUsernameAndPasswordBoundaryLengths` | Username 4/20 ký tự; password 6/20 ký tự hợp lệ | Tạo user USER active | Đúng — **Pass** |
| TC_JU_05 | Từ chối đăng ký sai/trùng (BVA/NEG) | `AuthServiceTest.tcJu05_registerRejectsInvalidBoundariesAndDuplicatesWithoutAddingUsers` | Username ngắn, email sai, password yếu, confirm lệch, username/email trùng | Từ chối, không thêm user | Đúng — **Pass** |
| TC_JU_06 | Tạo sản phẩm tại biên (BVA) | `ProductServiceTest.tcJu06_createAcceptsDocumentedBoundaryValuesAndNormalizesCode` | Tên 3/100 ký tự, giá 1/1 tỷ, SL 0/10000 | Tạo đúng, mã viết hoa | Đúng — **Pass** |
| TC_JU_07 | Từ chối dữ liệu sản phẩm sai (BVA/NEG) | `ProductServiceTest.tcJu07_createRejectsInvalidProductFieldsAndDuplicateCode` | Tên/giá/SL/mã/danh mục sai, mã trùng | Từ chối, danh sách không đổi | Đúng — **Pass** |
| TC_JU_08 | Cập nhật sản phẩm hợp lệ (EP) | `ProductServiceTest.tcJu08_updateExistingProductWithItsOwnCodeOrNewCode` | Giữ mã cũ rồi đổi sang mã mới | Cập nhật, số sản phẩm không đổi | Đúng — **Pass** |
| TC_JU_09 | Từ chối cập nhật mã trùng/ID lạ (NEG) | `ProductServiceTest.tcJu09_updateRejectsAnotherProductsCodeAndUnknownId` | Mã của sản phẩm khác, ID không tồn tại | Từ chối, dữ liệu cũ không đổi | Đúng — **Pass** |
| TC_JU_10 | Tìm kiếm sản phẩm (EP) | `ProductServiceTest.tcJu10_searchMatchesCodeNameAndCategoryWithoutCaseSensitivity` | Tìm theo mã/tên/danh mục, chữ hoa thường, keyword trống | Trả đúng kết quả; rỗng trả toàn bộ | Đúng — **Pass** |
| TC_JU_11 | Xóa sản phẩm (EP) | `ProductServiceTest.tcJu11_deleteRemovesExistingIdAndReturnsFalseForUnknownId` | ID tồn tại và ID lạ | Xóa đúng; ID lạ trả false | Đúng — **Pass** |
| TC_JU_12 | Coupon SALE10 dưới ngưỡng sau bulk (BVA/NEG) | `DiscountServiceTest.tcJu12_sale10ShouldNotApplyWhenAfterBulkIsBelowThreshold` | Giá 100000, SL 5, `SALE10` | 475000 | 427500 — **Fail**, xác nhận BUG-STATIC-03 |

## 2. TestNG — Servlet (8 test; smoke group có 5 test)

| Mã TC | Tình huống / group | Class và method | Input / luồng | Expected | Actual / trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_TN_01 | Login hợp lệ — smoke, regression | `LoginServletTestNG.tcTn01_validLoginCreatesSessionAndRedirects` | `admin/Admin@123` | Session và redirect `/products` | Đúng — **Pass** |
| TC_TN_02 | Login user bị khóa — smoke, regression | `LoginServletTestNG.tcTn02_invalidLoginForwardsErrorWithoutCreatingSession` | `lockeduser/Lock@123` | Báo lỗi, không tạo session | Đúng — **Pass** |
| TC_TN_03 | Đăng ký hợp lệ — smoke, regression | `RegisterServletTestNG.tcTn03_validRegistrationRedirectsToLogin` | Username/email mới | Tạo user và redirect login | Đúng — **Pass** |
| TC_TN_04 | Từ chối đăng ký trùng — regression | `RegisterServletTestNG.tcTn04_invalidRegistrationForwardsErrorAndDoesNotAddUser` | Username `admin` đã có | Báo lỗi, không thêm user | Đúng — **Pass** |
| TC_TN_05 | `/products` cần đăng nhập — regression | `ProductServletTestNG.tcTn05_productsMustRejectUnauthenticatedGetAndPost` | GET và POST không session | Cả hai redirect login, không đổi dữ liệu | POST thêm sản phẩm — **Fail**, xác nhận BUG-STATIC-01 |
| TC_TN_06 | Tìm sản phẩm khi đã đăng nhập — smoke, regression | `ProductServletTestNG.tcTn06_authenticatedListSearchForwardsMatchingProducts` | Tìm `sp001` | Forward danh sách khớp | Đúng — **Pass** |
| TC_TN_07 | Tạo sản phẩm hợp lệ — smoke, regression | `ProductServletTestNG.tcTn07_validProductPostCreatesProductAndForwardsSuccess` | Dữ liệu sản phẩm hợp lệ | Tạo sản phẩm, báo thành công | Đúng — **Pass** |
| TC_TN_08 | Sửa sản phẩm theo ID — regression | `ProductServletTestNG.tcTn08EditFormProductIdMustUpdateTheSelectedProduct` | Form gửi `productId`, giữ mã `SP001` | Cập nhật sản phẩm đã chọn | Báo mã trùng/không cập nhật — **Fail**, xác nhận BUG-STATIC-02 |

## 3. Selenium — UI E2E, Page Object Model (8 test)

| Mã TC | Luồng | Method | Expected | Actual / trạng thái |
| :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng ký user mới rồi đăng nhập | `tcSe01_registerNewUserAndLogin` | Vào products, hiển thị user | Đúng — **Pass** |
| TC_SE_02 | Từ chối username đã tồn tại | `tcSe02_registrationRejectsExistingUsername` | Hiện thông báo lỗi tại register | Đúng — **Pass** |
| TC_SE_03 | Login admin | `tcSe03_activeAdminCanLogin` | Vào products, lời chào admin | Đúng — **Pass** |
| TC_SE_04 | Login sai mật khẩu | `tcSe04_wrongPasswordShowsLoginError` | Hiện lỗi, không vào products | Đúng — **Pass** |
| TC_SE_05 | Chặn GET chưa đăng nhập và tìm kiếm | `tcSe05_unauthenticatedProductsRedirectAndAuthenticatedSearchWorks` | Redirect login; tìm `SP001` được 1 dòng | Đúng — **Pass** |
| TC_SE_06 | Tạo sản phẩm | `tcSe06_createProductAppearsInList` | Sản phẩm mới xuất hiện, không báo lỗi | Đúng — **Pass** |
| TC_SE_07 | Sửa sản phẩm | `tcSe07_editProductUpdatesSelectedRow` | Dòng sản phẩm được cập nhật | Báo mã trùng — **Fail**, xác nhận BUG-STATIC-02 |
| TC_SE_08 | Xóa sản phẩm thử | `tcSe08_deleteProductRemovesOnlySelectedRow` | Dòng sản phẩm bị xóa | Đúng — **Pass** |

## 4. Tổng hợp

- JUnit: 12 test — 11 Pass, 1 Fail (BUG-STATIC-03).
- TestNG: 8 test — 6 Pass, 2 Fail (BUG-STATIC-01, BUG-STATIC-02).
- Selenium: 8 test — 7 Pass, 1 Fail (BUG-STATIC-02).
- TestNG smoke: 5 test — 5 Pass.
- Các Fail trên là kết quả mong đợi khi test phát hiện bug; giữ Expected theo BUSINESS_RULES, không đổi Expected để làm test xanh.
