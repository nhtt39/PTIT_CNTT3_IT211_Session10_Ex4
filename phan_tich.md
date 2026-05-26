# Phân tích kỹ thuật: Global Exception Handler & Multi-Profile Logging

### 1. Tại sao phải dùng Global Exception Handler (@RestControllerAdvice)?
- **Bảo mật:** Trả về Stack Trace HTML của Spring Boot khi có lỗi 500 sẽ để lộ tên thư viện, phiên bản framework, cấu trúc package, và đôi khi cả câu lệnh SQL. Đây là "mỏ vàng" cho hacker.
- **Trải nghiệm người dùng & Frontend:** Frontend cần một định dạng JSON thống nhất (ví dụ luôn có trường `status`, `message`) để parse và hiển thị thông báo. Nếu lúc trả JSON, lúc trả HTML, code Frontend sẽ bị crash.
- **DRY (Don't Repeat Yourself):** Thay vì phải `try-catch` ở hàng chục Controller khác nhau, `@RestControllerAdvice` tạo ra một "mạng lưới an toàn" (safety net) bao trùm toàn bộ hệ thống. Bất cứ Exception nào lọt ra khỏi Controller đều bị tóm lại tại đây để xử lý.

### 2. Ý nghĩa của Multi-Profile Logging
- **Môi trường Dev:** Lập trình viên cần nhìn lỗi ngay trên màn hình IDE (Console) với mức độ chi tiết cao (DEBUG) để sửa bug nhanh chóng. Ghi ra file lúc này là thừa thãi.
- **Môi trường Prod:** Hệ thống chạy ngầm trên Server không có ai ngồi nhìn màn hình Console. Do đó, phải tắt Console (để tiết kiệm CPU/RAM) và bắt buộc ghi ra File ở mức INFO hoặc ERROR. Cấu hình cắt file 100MB giúp ổ cứng Server không bao giờ bị quá tải.