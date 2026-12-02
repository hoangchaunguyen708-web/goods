# PostgreSQL cho UED Market

1. Tạo database: `CREATE DATABASE do_dung;`
2. Kết nối vào database `do_dung` bằng pgAdmin hoặc psql.
3. Chọn **một** cách tạo schema:
   - Khuyến nghị khi phát triển: để Hibernate tự tạo/cập nhật schema (`spring.jpa.hibernate.ddl-auto=update`).
   - Hoặc chạy toàn bộ `create_tables.sql` đúng một lần trên database rỗng. Script này tạo bảng, ràng buộc, index và dữ liệu danh mục/role cơ bản.
4. Không chạy `create_tables.sql` lần thứ hai trên cùng database vì các lệnh `CREATE TABLE` không phải migration lặp an toàn.
5. Mặc định ứng dụng kết nối `jdbc:postgresql://localhost:5432/do_dung`, user `postgres`, password `web123`; hãy đổi theo PostgreSQL cục bộ của bạn.

Khi triển khai thật, chuyển mật khẩu sang biến môi trường `DB_PASSWORD`, tắt `DEMO_LOGIN`, và cân nhắc đổi `ddl-auto` thành `validate` sau khi quản lý schema bằng migration.
