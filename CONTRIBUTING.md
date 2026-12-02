# Hướng dẫn đóng góp

## Trước khi code
1. Clone repository về máy.
2. Checkout `develop` và pull bản mới nhất.
3. Tạo branch theo mẫu `feature/tvX-ten-chuc-nang` hoặc `fix/mo-ta-loi`.
4. Đọc `docs/MODULE_ASSIGNMENT.md` để tránh sửa trùng phần của thành viên khác.

## Trong khi code
- Giữ nguyên Java 21, Spring Boot, Spring MVC, Thymeleaf, Spring Data JPA và PostgreSQL.
- Theo cấu trúc package đã thống nhất.
- Không sửa file của thành viên khác nếu chưa trao đổi.
- Không commit mật khẩu, token, file cấu hình máy cá nhân hoặc dữ liệu sinh viên thật.
- Chạy kiểm tra trước khi push: `./mvnw test` (Windows: `mvnw.cmd test`).

## Commit message

Dùng dạng:

```text
feat(product): add product listing
fix(auth): validate login input
refactor(rental): separate rental service
 docs: update module assignment
```

## Pull Request
- Base branch: `develop`.
- Mô tả mã mô đun được hoàn thành.
- Nêu các file chính đã thay đổi.
- Ghi cách chạy/kiểm thử và kết quả.
- Nếu có giao diện, đính kèm ảnh chụp.
- Chờ trưởng nhóm review rồi mới merge.
