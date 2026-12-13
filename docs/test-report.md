# BÁO CÁO KIỂM THỬ

## 1. Thông tin chạy

| Thuộc tính | Giá trị |
| :--- | :--- |
| Project | `mini-shop-servlet` |
| Ngày chạy | 2026-12-13 |
| Java | 17 |
| Ứng dụng UI | Embedded Tomcat, `http://localhost:8080` |
| Nguồn yêu cầu | [`BUSINESS_RULES.md`](../BUSINESS_RULES.md) |
| Danh sách testcase | [`testcase.md`](../testcase.md) |

## 2. Tóm tắt kết quả

| Bộ kiểm thử | Đã chạy | Pass | Fail | Kết quả |
| :--- | ---: | ---: | ---: | :--- |
| JUnit 5 | 12 | 11 | 1 | TC_JU_12 xác nhận BUG-STATIC-03 |
| TestNG | 8 | 6 | 2 | TC_TN_05 và TC_TN_08 xác nhận BUG-STATIC-01/02 |
| TestNG smoke | 5 | 5 | 0 | Build Success |
| Selenium E2E | 8 | 7 | 1 | TC_SE_07 xác nhận BUG-STATIC-02 |
| **Tổng testcase duy nhất** | **28** | **24** | **4** | 3 bug được tái hiện runtime |

Các test Fail phản ánh lỗi hiện tại của ứng dụng và giữ nguyên expected theo đặc tả. Chúng không phải lỗi biên dịch hay lỗi khởi chạy test.

## 3. Kết quả theo framework

### JUnit 5

Lệnh: `mvn -Pjunit test`

- 12 test chạy: 11 Pass, 1 Fail.
- TC_JU_12 gửi `unitPrice=100000`, `quantity=5`, `SALE10`; expected `475000`, actual `427500`.
- Kết quả xác nhận BUG-STATIC-03: điều kiện coupon đang kiểm tra `subtotal` thay vì `afterBulk`.
- Maven kết thúc `BUILD FAILURE` do assertion của testcase phát hiện bug.

### TestNG

Lệnh: `mvn -Ptestng test`

- 8 test chạy: 6 Pass, 2 Fail.
- TC_TN_05: POST `/products` không đăng nhập thêm được một sản phẩm (BUG-STATIC-01).
- TC_TN_08: form gửi `productId`, servlet đọc `id`, nên sản phẩm không cập nhật và báo mã trùng (BUG-STATIC-02).
- Maven kết thúc `BUILD FAILURE` do hai assertion phát hiện bug.

Smoke: `mvn -Ptestng -Dgroups=smoke test` — 5 test, 5 Pass, 0 Fail.

### Selenium E2E

Lệnh: `mvn -Pselenium test` (Embedded Tomcat đã chạy tại `localhost:8080`).

- 8 test chạy: 7 Pass, 1 Fail.
- TC_SE_07 thất bại khi sửa sản phẩm: ứng dụng báo mã trùng thay vì cập nhật, xác nhận BUG-STATIC-02.
- Selenium 4.27 ghi cảnh báo CDP vì Chrome 158 chưa có CDP module tương ứng; các test vẫn chạy, warning này không gây thêm lỗi test.
- Maven kết thúc `BUILD FAILURE` do assertion của TC_SE_07.

## 4. Report Maven

Surefire và TestNG tạo report trong `target/surefire-reports/`, gồm:

- `com.demo.junit.AuthServiceTest.txt`
- `com.demo.junit.ProductServiceTest.txt`
- `com.demo.junit.DiscountServiceTest.txt`
- `TestSuite.txt` và `emailable-report.html` (TestNG)
- `com.demo.selenium.tests.MiniShopSeleniumTest.txt`
- Các file XML `TEST-*.xml`

Chạy một profile sẽ cập nhật report tương ứng trong thư mục này. Vì những testcase phát hiện lỗi đang Fail, exit code của profile JUnit/TestNG/Selenium là khác 0 dù các test đã được thực thi.

## 5. Lệnh chạy lại

```bash
mvn -Pjunit test
mvn -Ptestng test
mvn -Ptestng -Dgroups=smoke test
mvn -Pselenium test
```

Trước Selenium cần khởi động app và giữ server chạy:

```bash
mvn compile exec:java
```

## 6. Ghi chú

- BUG-STATIC-01, BUG-STATIC-02 và BUG-STATIC-03 đang được ghi `Open (đã xác minh runtime)` trong [`bug-report.md`](bug-report.md).
- TestNG và Selenium dùng riêng TestNG provider; JUnit được giới hạn trong profile JUnit để tránh Surefire chọn nhầm provider.
- Không sửa mã DEV hoặc expected của testcase trong quá trình kiểm tra.
- Selenium chạy trên server localhost đang hoạt động; testcase đăng ký tạo một tài khoản QA ngẫu nhiên trong bộ nhớ. Khởi động lại Embedded Tomcat sẽ nạp lại dữ liệu CSV mẫu. Các sản phẩm thử do Selenium tạo được dọn sau từng test.
