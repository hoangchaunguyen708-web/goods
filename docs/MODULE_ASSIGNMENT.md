# Bảng phân công 40 mô đun

Mỗi thành viên phụ trách đúng 8 mô đun. Phạm vi dưới đây là phân công theo chức năng; tên class và API cụ thể cần được nhóm thống nhất trước khi code.

| Mã | Mô đun | Thành viên | Kết quả chính |
|---|---|---|---|
| M01 | Đăng ký tài khoản | TV1 | Người dùng tạo tài khoản hợp lệ |
| M02 | Đăng nhập | TV1 | Xác thực và tạo phiên đăng nhập |
| M03 | Đăng xuất | TV1 | Kết thúc phiên đăng nhập |
| M04 | Quản lý phiên đăng nhập | TV1 | Kiểm soát trạng thái đăng nhập |
| M05 | Xem/cập nhật hồ sơ cá nhân | TV1 | Lưu thông tin cá nhân |
| M06 | Đổi mật khẩu | TV1 | Cập nhật mật khẩu an toàn |
| M07 | Danh sách tài khoản | TV1 | Hiển thị/tìm tài khoản theo quyền |
| M08 | Vai trò và trạng thái tài khoản | TV1 | Quản lý quyền, khóa/mở tài khoản |
| M09 | Danh sách sản phẩm | TV2 | Hiển thị sản phẩm được phép công khai |
| M10 | Chi tiết sản phẩm | TV2 | Hiển thị đầy đủ thông tin sản phẩm |
| M11 | Tìm kiếm sản phẩm | TV2 | Tìm theo từ khóa |
| M12 | Lọc sản phẩm | TV2 | Lọc theo danh mục/hình thức/giá |
| M13 | Đăng sản phẩm | TV2 | Tạo tin bán hoặc cho thuê |
| M14 | Cập nhật sản phẩm | TV2 | Chủ tin sửa thông tin sản phẩm |
| M15 | Xóa/ẩn sản phẩm | TV2 | Chủ tin ẩn hoặc gỡ tin theo quy định |
| M16 | Quản lý hình ảnh | TV2 | Thêm/xóa ảnh sản phẩm |
| M17 | Tạo yêu cầu mua | TV3 | Người mua gửi yêu cầu mua sản phẩm |
| M18 | Danh sách đơn mua | TV3 | Người mua/người bán xem đơn liên quan |
| M19 | Chi tiết đơn mua | TV3 | Xem thông tin đơn mua |
| M20 | Xác nhận đơn mua | TV3 | Người bán xác nhận yêu cầu |
| M21 | Từ chối đơn mua | TV3 | Người bán từ chối yêu cầu |
| M22 | Cập nhật trạng thái đơn mua | TV3 | Theo dõi tiến trình đơn |
| M23 | Quản lý số lượng mua | TV3 | Kiểm tra số lượng khả dụng |
| M24 | Lịch sử mua | TV3 | Tra cứu giao dịch đã thực hiện |
| M25 | Tạo yêu cầu thuê | TV4 | Người thuê gửi yêu cầu thuê |
| M26 | Danh sách đơn thuê | TV4 | Hai bên xem các đơn thuê liên quan |
| M27 | Xác nhận/từ chối đơn thuê | TV4 | Chủ đồ xử lý yêu cầu thuê |
| M28 | Quản lý thời hạn thuê | TV4 | Lưu ngày bắt đầu/kết thúc |
| M29 | Tính phí thuê và đặt cọc | TV4 | Tính chi phí theo quy định |
| M30 | Tạo hợp đồng thuê | TV4 | Sinh nội dung hợp đồng từ đơn thuê |
| M31 | Xác nhận hợp đồng | TV4 | Ghi nhận xác nhận của các bên |
| M32 | Tra cứu hợp đồng | TV4 | Xem lại hợp đồng đã tạo |
| M33 | Gửi yêu cầu hỗ trợ | TV5 | Người dùng gửi yêu cầu/phản ánh |
| M34 | Tiếp nhận phản ánh | TV5 | Nhân viên xem yêu cầu mới |
| M35 | Phân công xử lý | TV5 | Giao yêu cầu cho người phụ trách |
| M36 | Xử lý yêu cầu hỗ trợ | TV5 | Cập nhật nội dung và trạng thái xử lý |
| M37 | Kiểm duyệt tin đăng | TV5 | Duyệt/từ chối tin đăng |
| M38 | Xử lý tin vi phạm | TV5 | Ẩn/gỡ tin và lưu lý do |
| M39 | Theo dõi tiến độ hỗ trợ | TV5 | Người gửi tra cứu trạng thái phản ánh |
| M40 | Thống kê và dashboard | TV5 | Tổng hợp số liệu quản trị |

## Quy tắc bàn giao

Mỗi mô đun cần có: Controller hoặc endpoint (nếu có), Service, Repository/Entity/DTO tương ứng, giao diện Thymeleaf (nếu có), kiểm tra dữ liệu, kết quả kiểm thử và ghi chú tích hợp. Không bắt buộc mỗi mô đun phải tạo một class riêng; tránh tạo class trùng lặp chỉ để đủ số lượng.

## Package đề xuất theo thành viên

| Thành viên | Package chính |
|---|---|
| TV1 | `features/auth/`, `features/users/` |
| TV2 | `features/products/` |
| TV3 | `features/purchase/` |
| TV4 | `features/rental/`, `features/contracts/` |
| TV5 | `features/support/`, `features/moderation/`, `features/dashboard/` |

Trong mỗi package chức năng, đặt class vào đúng tầng `controller`, `service`, `repository`, `entity`, `dto`. Các thành phần dùng chung đặt ở `common/`, cấu hình ở `config/`, ngoại lệ ở `exception/`.
