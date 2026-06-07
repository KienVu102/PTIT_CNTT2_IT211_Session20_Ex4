# Nền Tảng Học Trực Tuyến (E-Learning Platform) - Bảo Mật & Quản Lý Tiến Độ

## Tổng Quan

Đây là hệ thống học trực tuyến được xây dựng theo kiến trúc Monolithic bằng Spring Boot, tập trung vào:
- Xác thực người dùng bằng JWT (cấp phát, làm mới và thu hồi token)
- Theo dõi tiến độ học tập sử dụng Stream API
- Tích hợp dịch vụ cấp phát chứng chỉ giả lập qua OpenFeign

## Công Nghệ Sử Dụng

- **Spring Boot 3.3.6**
- **Spring Security** – Bảo mật và phân quyền API
- **Spring Data JPA** – Tương tác với cơ sở dữ liệu
- **OpenFeign** – Giao tiếp với dịch vụ bên ngoài
- **JWT (io.jsonwebtoken 0.11.5)** – Xác thực stateless
- **MySQL** – Cơ sở dữ liệu quan hệ
- **Java 21**

## Cấu Trúc Dự Án

```
com.example.session20_ex4/
├── client/           # OpenFeign client gọi dịch vụ cấp chứng chỉ
├── config/           # Cấu hình khởi tạo dữ liệu mẫu (DataInitializer)
├── controller/       # REST Controller xử lý các request
├── dto/              # Data Transfer Objects (LoginRequest, LoginResponse, ...)
├── entity/           # JPA Entity (Student, StudentToken, Course, Enrollment)
├── exception/        # Xử lý ngoại lệ toàn cục (GlobalExceptionHandler)
├── repository/       # JPA Repository
├── security/         # Cấu hình bảo mật, JWT Filter & Utility
└── service/          # Logic nghiệp vụ (AuthService, StudyService)
```

## Cơ Chế Thu Hồi Token (Token Revocation)

Hệ thống triển khai cơ chế thu hồi token ở tầng Filter để ngăn chặn việc tái sử dụng token sau khi đăng xuất.

### Luồng Hoạt Động

1. **Lưu trữ Token**: Khi đăng nhập thành công, refresh token được lưu vào bảng `student_tokens` với `is_revoked = false`.

2. **Kiểm Tra tại Filter**: `JwtAuthenticationFilter` chặn mọi request đến các endpoint được bảo vệ (`/api/elearning/study/**`). Với mỗi Access Token nhận được:
   - Trích xuất `studentId` từ token
   - Truy vấn database để lấy danh sách refresh token còn hiệu lực: `findByStudentIdAndIsRevokedFalseAndIsExpiredFalse(studentId)`
   - Dùng **Stream API** kiểm tra xem có ít nhất một token hợp lệ hay không
   - Nếu tồn tại → chấp nhận request; Nếu không → từ chối dù Access Token còn hạn

3. **Quá Trình Đăng Xuất**:
   - Lấy toàn bộ token còn hiệu lực của sinh viên từ database
   - Dùng **Stream API** để duyệt qua và đặt `is_revoked = true` cho tất cả
   - Xóa Security Context

4. **Đảm Bảo Bảo Mật**: Kể cả khi kẻ tấn công lấy được Access Token cũ sau khi đăng xuất, Filter sẽ:
   - Truy vấn database và phát hiện không còn session hợp lệ
   - Từ chối request với mã **401 Unauthorized**

### Các Tính Năng Bảo Mật Chính

| Tính Năng | Mô Tả |
|---|---|
| Thu hồi dựa trên Database | Trạng thái token được lưu bền vững, không bị mất khi khởi động lại server |
| Tuân thủ Stream API | Tất cả thao tác với collection đều dùng Stream API, không dùng array |
| Thu hồi toàn bộ phiên | Đăng xuất vô hiệu hóa TẤT CẢ token của sinh viên, không chỉ token hiện tại |
| Xác thực thời gian thực | Mỗi request đều kiểm tra trạng thái token từ database |

## Các API Endpoint

### Xác Thực (Authentication)

| Method | Endpoint | Mô Tả | Yêu Cầu Token |
|--------|----------|--------|---------------|
| POST | `/api/elearning/auth/login` | Đăng nhập – trả về Access Token + Refresh Token | Không |
| POST | `/api/elearning/auth/refresh` | Làm mới Access Token bằng Refresh Token | Không |
| POST | `/api/elearning/auth/logout` | Đăng xuất – thu hồi tất cả token bằng Stream API | Có |

### Học Tập – Được Bảo Vệ (Study - Protected)

| Method | Endpoint | Mô Tả |
|--------|----------|--------|
| GET | `/api/elearning/study/my-progress` | Xem tiến độ học tập (dùng Stream API) |
| POST | `/api/elearning/study/{courseId}/claim-certificate` | Nhận chứng chỉ khi hoàn thành khóa học (dùng OpenFeign) |

## Sơ Đồ Cơ Sở Dữ Liệu

| Bảng | Mô Tả |
|------|--------|
| `students` | Tài khoản người dùng |
| `student_tokens` | Refresh token với trạng thái thu hồi (`is_revoked`, `is_expired`) |
| `courses` | Thông tin khóa học |
| `enrollments` | Đăng ký khóa học và tiến độ của sinh viên |

## Cấu Hình

### Cơ Sở Dữ Liệu (`application.properties`)

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/elearning_db
spring.datasource.username=root
spring.datasource.password=your_password
```

### JWT

```properties
jwt.secret=your-secret-key
jwt.access-token-expiration=900000      # 15 phút
jwt.refresh-token-expiration=1209600000 # 14 ngày
```

### Feign Client

```properties
feign.client.certificate.url=http://localhost:8080/api/mock
```

## Hướng Dẫn Chạy Ứng Dụng

1. Đảm bảo MySQL đang chạy (database `elearning_db` sẽ được tạo tự động)
2. Cập nhật thông tin kết nối trong `application.properties`
3. Chạy lệnh:
   ```bash
   ./gradlew bootRun
   ```
4. Ứng dụng khởi động tại `http://localhost:8080`
5. Dữ liệu mẫu được tự động khởi tạo khi chạy lần đầu:
   - Tài khoản: `student@example.com` / `password123`
   - 3 khóa học: Java Spring Boot (hoàn thành), React Frontend (đang học), Database Design (hoàn thành)

## Kiểm Thử API

Sử dụng `curl` hoặc Postman để kiểm tra các endpoint theo luồng:

```bash
# 1. Đăng nhập
curl -X POST http://localhost:8080/api/elearning/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"student@example.com","password":"password123"}'

# 2. Xem tiến độ (thay <ACCESS_TOKEN> bằng token nhận được)
curl -X GET http://localhost:8080/api/elearning/study/my-progress \
  -H "Authorization: Bearer <ACCESS_TOKEN>"

# 3. Nhận chứng chỉ khóa học đã hoàn thành (courseId=1)
curl -X POST http://localhost:8080/api/elearning/study/1/claim-certificate \
  -H "Authorization: Bearer <ACCESS_TOKEN>"

# 4. Đăng xuất
curl -X POST http://localhost:8080/api/elearning/auth/logout \
  -H "Authorization: Bearer <ACCESS_TOKEN>"

# 5. Dùng lại token cũ → bị từ chối với 401 Unauthorized
curl -X GET http://localhost:8080/api/elearning/study/my-progress \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```
