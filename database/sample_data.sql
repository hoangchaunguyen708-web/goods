.\mvnw.cmd spring-boot:ru-- =====================================================================
-- UED Market - DỮ LIỆU MẪU (chạy SAU khi đã có bảng)
-- Cách dùng: chạy file này trong pgAdmin (Query Tool) hoặc:
--   psql -U postgres -d student_goods -f database/sample_data.sql
-- Các bảng có thể tạo bằng database/create_tables.sql hoặc để ứng dụng
-- Spring Boot tự tạo (chạy ứng dụng 1 lần rồi tắt, trước khi nạp file này).
-- Mật khẩu của mọi tài khoản mẫu: 123456
-- File này không ghi đè dữ liệu: nếu đã nạp rồi thì sẽ báo lỗi và dừng.
-- =====================================================================
BEGIN;

DO $$ BEGIN
  IF EXISTS (SELECT 1 FROM users WHERE email = 'admin@ued.udn.vn') THEN
    RAISE EXCEPTION 'Dữ liệu mẫu đã tồn tại, không nạp lại.';
  END IF;
END $$;

-- Cột bổ sung ứng dụng dùng để lưu "đối tượng liên quan" của phản ánh
ALTER TABLE support_requests ADD COLUMN IF NOT EXISTS target_note VARCHAR(250);

-- ---------- Vai trò & danh mục ----------
INSERT INTO roles (role_code, role_name, description, created_at) VALUES
('STUDENT','Sinh viên','Tài khoản sinh viên sử dụng hệ thống mua, bán và thuê đồ dùng', now()),
('STAFF','Nhân viên quản lý','Kiểm duyệt tin đăng và xử lý hỗ trợ, báo cáo', now()),
('ADMIN','Quản trị viên','Quản lý tài khoản và giám sát toàn bộ hệ thống', now())
ON CONFLICT (role_code) DO NOTHING;

INSERT INTO categories (category_name, description, is_active, created_at) VALUES
('Sách & tài liệu','Giáo trình, sách tham khảo và tài liệu học tập', TRUE, now()),
('Dụng cụ học tập','Máy tính cầm tay, dụng cụ học tập và đồ dùng học tập', TRUE, now()),
('Điện tử','Laptop, máy tính bảng, tai nghe và thiết bị điện tử', TRUE, now()),
('Đồ dùng cá nhân','Balo, túi xách và các đồ dùng cá nhân khác', TRUE, now()),
('Đồ thể thao','Dụng cụ và thiết bị thể thao', TRUE, now())
ON CONFLICT (category_name) DO NOTHING;

-- ---------- Tài khoản (mật khẩu 123456, băm PBKDF2) ----------
INSERT INTO users (role_id, full_name, student_code, email, password_hash, faculty, phone, account_status, created_at, updated_at) VALUES
((SELECT role_id FROM roles WHERE role_code='STUDENT'), 'Nguyễn Minh Anh', '3150123045', 'minhanh@ued.udn.vn', '120000:pzHl/umzDoJsCcKxMOLVlQ==:7CtlkqMUS55V5LqRsyTIwHbPEk4jCZTnLqjtUS1ibA8=', 'Khoa Tin học - ĐH Sư phạm', '0905112345', 'ACTIVE', now(), now()),
((SELECT role_id FROM roles WHERE role_code='STUDENT'), 'Trần Hoàng', '3150123088', 'hoang@ued.udn.vn', '120000:pzHl/umzDoJsCcKxMOLVlQ==:7CtlkqMUS55V5LqRsyTIwHbPEk4jCZTnLqjtUS1ibA8=', 'Khoa Toán - ĐH Sư phạm', '0935678910', 'ACTIVE', now(), now()),
((SELECT role_id FROM roles WHERE role_code='STUDENT'), 'Lê Phương', '3150123102', 'phuong@ued.udn.vn', '120000:pzHl/umzDoJsCcKxMOLVlQ==:7CtlkqMUS55V5LqRsyTIwHbPEk4jCZTnLqjtUS1ibA8=', 'Khoa Ngữ văn - ĐH Sư phạm', '0914222888', 'ACTIVE', now(), now()),
((SELECT role_id FROM roles WHERE role_code='STAFF'), 'Phạm Thu Hà', 'NV-UED-012', 'staff@ued.udn.vn', '120000:pzHl/umzDoJsCcKxMOLVlQ==:7CtlkqMUS55V5LqRsyTIwHbPEk4jCZTnLqjtUS1ibA8=', 'Tổ Kiểm duyệt & Hỗ trợ Sinh viên', '02363841500', 'ACTIVE', now(), now()),
((SELECT role_id FROM roles WHERE role_code='ADMIN'), 'Quản trị viên UED', 'QT-UED-001', 'admin@ued.udn.vn', '120000:pzHl/umzDoJsCcKxMOLVlQ==:7CtlkqMUS55V5LqRsyTIwHbPEk4jCZTnLqjtUS1ibA8=', 'Phòng Công tác Sinh viên & Chuyển đổi số', NULL, 'ACTIVE', now(), now());

-- ---------- Sản phẩm ----------
INSERT INTO products (owner_id, category_id, product_name, description, transaction_type, price, deposit_default, quantity, item_condition, product_status, created_at, updated_at) VALUES
((SELECT user_id FROM users WHERE email='minhanh@ued.udn.vn'), (SELECT category_id FROM categories WHERE category_name='Sách & tài liệu'), 'Giáo trình Tâm lý học Đại cương (NXB ĐHSP)', 'Sách bản in mới, không rách gáy, có highlight nhẹ các ý chính phục vụ ôn thi.', 'SELL', 45000, 0, 2, 'Mới 95%', 'APPROVED', now() - interval '10 hours', now()),
((SELECT user_id FROM users WHERE email='hoang@ued.udn.vn'), (SELECT category_id FROM categories WHERE category_name='Dụng cụ học tập'), 'Máy tính khoa học Casio fx-580VN X', 'Hàng chính hãng có tem Bitex, pin mới thay, cho thuê theo ngày thi hoặc làm đồ án.', 'RENT', 15000, 250000, 1, 'Còn tốt', 'APPROVED', now() - interval '9 hours', now()),
((SELECT user_id FROM users WHERE email='hoang@ued.udn.vn'), (SELECT category_id FROM categories WHERE category_name='Điện tử'), 'Laptop Dell Inspiron 15 (Core i5 / RAM 16GB)', 'Cài sẵn Office, SPSS, Python. Pin dùng liên tục 4 tiếng, kèm sạc zin và túi chống sốc.', 'RENT', 80000, 1500000, 0, 'Còn tốt', 'SOLD_OUT', now() - interval '8 hours', now()),
((SELECT user_id FROM users WHERE email='phuong@ued.udn.vn'), (SELECT category_id FROM categories WHERE category_name='Đồ dùng cá nhân'), 'Balo Laptop UED chống thấm nước 15.6 inch', 'Ngăn chống sốc dày dặn, khóa kéo mượt, vừa vặn laptop 15.6 inch và giáo trình.', 'SELL', 110000, 0, 1, 'Mới 95%', 'APPROVED', now() - interval '7 hours', now()),
((SELECT user_id FROM users WHERE email='minhanh@ued.udn.vn'), (SELECT category_id FROM categories WHERE category_name='Điện tử'), 'Máy tính bảng iPad Gen 9 + Bút Stylus ghi chú', 'Đã cài sẵn GoodNotes, phù hợp vẽ sơ đồ tư duy, đọc tài liệu PDF và thuyết trình.', 'RENT', 65000, 1000000, 1, 'Mới 95%', 'APPROVED', now() - interval '6 hours', now()),
((SELECT user_id FROM users WHERE email='phuong@ued.udn.vn'), (SELECT category_id FROM categories WHERE category_name='Dụng cụ học tập'), 'Bộ dụng cụ vẽ kỹ thuật & màu nước 24 màu', 'Gồm bảng pha màu, bộ cọ 6 cây, thước eke và hộp màu nước còn 90%.', 'SELL', 55000, 0, 2, 'Còn tốt', 'PENDING', now() - interval '5 hours', now()),
((SELECT user_id FROM users WHERE email='hoang@ued.udn.vn'), (SELECT category_id FROM categories WHERE category_name='Điện tử'), 'Tai nghe chống ồn học tập Sony WH-CH520', 'Pin 50 giờ, đệm tai êm ái, thích hợp ngồi thư viện tự học hoặc nghe giảng online.', 'RENT', 20000, 300000, 2, 'Mới 95%', 'PENDING', now() - interval '4 hours', now()),
((SELECT user_id FROM users WHERE email='phuong@ued.udn.vn'), (SELECT category_id FROM categories WHERE category_name='Đồ thể thao'), 'Vợt cầu lông Yonex & ống cầu tập thể chất', 'Cước căng đều, tay cầm quấn mới, phục vụ môn Giáo dục thể chất và giao lưu CLB.', 'RENT', 25000, 300000, 3, 'Còn tốt', 'APPROVED', now() - interval '3 hours', now());

-- Ảnh sản phẩm (ảnh mẫu nằm trong src/main/resources/static/images/seed/)
INSERT INTO product_images (product_id, image_url, is_primary, display_order, uploaded_at) VALUES
((SELECT product_id FROM products WHERE product_name='Giáo trình Tâm lý học Đại cương (NXB ĐHSP)'), '/images/seed/book.svg', TRUE, 0, now()),
((SELECT product_id FROM products WHERE product_name='Máy tính khoa học Casio fx-580VN X'), '/images/seed/casio.svg', TRUE, 0, now()),
((SELECT product_id FROM products WHERE product_name='Laptop Dell Inspiron 15 (Core i5 / RAM 16GB)'), '/images/seed/laptop.svg', TRUE, 0, now()),
((SELECT product_id FROM products WHERE product_name='Balo Laptop UED chống thấm nước 15.6 inch'), '/images/seed/backpack.svg', TRUE, 0, now()),
((SELECT product_id FROM products WHERE product_name='Máy tính bảng iPad Gen 9 + Bút Stylus ghi chú'), '/images/seed/tablet.svg', TRUE, 0, now()),
((SELECT product_id FROM products WHERE product_name='Bộ dụng cụ vẽ kỹ thuật & màu nước 24 màu'), '/images/seed/artkit.svg', TRUE, 0, now()),
((SELECT product_id FROM products WHERE product_name='Tai nghe chống ồn học tập Sony WH-CH520'), '/images/seed/headphone.svg', TRUE, 0, now()),
((SELECT product_id FROM products WHERE product_name='Vợt cầu lông Yonex & ống cầu tập thể chất'), '/images/seed/sport.svg', TRUE, 0, now());

-- Nhật ký kiểm duyệt (các tin đã được duyệt)
INSERT INTO product_moderation_logs (product_id, staff_id, action, reason, created_at) VALUES
((SELECT product_id FROM products WHERE product_name='Giáo trình Tâm lý học Đại cương (NXB ĐHSP)'), (SELECT user_id FROM users WHERE email='staff@ued.udn.vn'), 'APPROVE', NULL, now()),
((SELECT product_id FROM products WHERE product_name='Máy tính khoa học Casio fx-580VN X'), (SELECT user_id FROM users WHERE email='staff@ued.udn.vn'), 'APPROVE', NULL, now()),
((SELECT product_id FROM products WHERE product_name='Laptop Dell Inspiron 15 (Core i5 / RAM 16GB)'), (SELECT user_id FROM users WHERE email='staff@ued.udn.vn'), 'APPROVE', NULL, now()),
((SELECT product_id FROM products WHERE product_name='Balo Laptop UED chống thấm nước 15.6 inch'), (SELECT user_id FROM users WHERE email='staff@ued.udn.vn'), 'APPROVE', NULL, now()),
((SELECT product_id FROM products WHERE product_name='Máy tính bảng iPad Gen 9 + Bút Stylus ghi chú'), (SELECT user_id FROM users WHERE email='staff@ued.udn.vn'), 'APPROVE', NULL, now()),
((SELECT product_id FROM products WHERE product_name='Vợt cầu lông Yonex & ống cầu tập thể chất'), (SELECT user_id FROM users WHERE email='staff@ued.udn.vn'), 'APPROVE', NULL, now());

-- ---------- Đơn mua / thuê ----------
INSERT INTO orders (order_code, buyer_id, seller_id, order_type, order_status, total_amount, note, created_at, updated_at) VALUES
('MH261130001', (SELECT user_id FROM users WHERE email='hoang@ued.udn.vn'), (SELECT user_id FROM users WHERE email='minhanh@ued.udn.vn'), 'BUY', 'PENDING', 45000, 'Mình cần giáo trình để ôn thi cuối kỳ.', now() - interval '5 hours', now() - interval '5 hours'),
('MH261130002', (SELECT user_id FROM users WHERE email='minhanh@ued.udn.vn'), (SELECT user_id FROM users WHERE email='phuong@ued.udn.vn'), 'BUY', 'CONFIRMED', 110000, NULL, now() - interval '4 hours', now() - interval '3 hours'),
('TH261130001', (SELECT user_id FROM users WHERE email='minhanh@ued.udn.vn'), (SELECT user_id FROM users WHERE email='hoang@ued.udn.vn'), 'RENT', 'PENDING', 45000, 'Dùng cho kỳ thi giữa kỳ.', now() - interval '3 hours', now() - interval '3 hours'),
('TH261130002', (SELECT user_id FROM users WHERE email='minhanh@ued.udn.vn'), (SELECT user_id FROM users WHERE email='hoang@ued.udn.vn'), 'RENT', 'IN_PROGRESS', 400000, 'Làm đồ án môn Lập trình web.', now() - interval '2 hours', now() - interval '1 hour');
INSERT INTO order_items (order_id, product_id, quantity, unit_price, subtotal, item_status) VALUES
((SELECT order_id FROM orders WHERE order_code='MH261130001'), (SELECT product_id FROM products WHERE product_name='Giáo trình Tâm lý học Đại cương (NXB ĐHSP)'), 1, 45000, 45000, 'PENDING'),
((SELECT order_id FROM orders WHERE order_code='MH261130002'), (SELECT product_id FROM products WHERE product_name='Balo Laptop UED chống thấm nước 15.6 inch'), 1, 110000, 110000, 'CONFIRMED'),
((SELECT order_id FROM orders WHERE order_code='TH261130001'), (SELECT product_id FROM products WHERE product_name='Máy tính khoa học Casio fx-580VN X'), 1, 15000, 45000, 'PENDING'),
((SELECT order_id FROM orders WHERE order_code='TH261130002'), (SELECT product_id FROM products WHERE product_name='Laptop Dell Inspiron 15 (Core i5 / RAM 16GB)'), 1, 80000, 400000, 'HANDED_OVER');
INSERT INTO order_status_history (order_id, changed_by, old_status, new_status, note, changed_at) VALUES
((SELECT order_id FROM orders WHERE order_code='MH261130001'), (SELECT user_id FROM users WHERE email='hoang@ued.udn.vn'), NULL, 'PENDING', 'Người mua gửi yêu cầu mua 1 sản phẩm', now() - interval '5 hours'),
((SELECT order_id FROM orders WHERE order_code='MH261130002'), (SELECT user_id FROM users WHERE email='minhanh@ued.udn.vn'), NULL, 'PENDING', 'Người mua gửi yêu cầu mua 1 sản phẩm', now() - interval '4 hours'),
((SELECT order_id FROM orders WHERE order_code='MH261130002'), (SELECT user_id FROM users WHERE email='phuong@ued.udn.vn'), 'PENDING', 'CONFIRMED', 'Người bán xác nhận đơn', now() - interval '3 hours'),
((SELECT order_id FROM orders WHERE order_code='TH261130001'), (SELECT user_id FROM users WHERE email='minhanh@ued.udn.vn'), NULL, 'PENDING', 'Người thuê gửi yêu cầu thuê 3 ngày', now() - interval '3 hours'),
((SELECT order_id FROM orders WHERE order_code='TH261130002'), (SELECT user_id FROM users WHERE email='minhanh@ued.udn.vn'), NULL, 'PENDING', 'Người thuê gửi yêu cầu thuê 5 ngày', now() - interval '2 hours'),
((SELECT order_id FROM orders WHERE order_code='TH261130002'), (SELECT user_id FROM users WHERE email='hoang@ued.udn.vn'), 'PENDING', 'CONFIRMED', 'Chủ đồ xác nhận cho thuê, hợp đồng điện tử được khởi tạo', now() - interval '90 minutes'),
((SELECT order_id FROM orders WHERE order_code='TH261130002'), (SELECT user_id FROM users WHERE email='hoang@ued.udn.vn'), 'CONFIRMED', 'IN_PROGRESS', 'Đã bàn giao tài sản và nhận tiền cọc', now() - interval '1 hour');
INSERT INTO rental_details (order_item_id, start_date, end_date, daily_price, deposit_amount, handover_place, handover_at, deposit_status, handover_note) VALUES
((SELECT i.order_item_id FROM order_items i JOIN orders o ON o.order_id=i.order_id WHERE o.order_code='TH261130001'), CURRENT_DATE + 1, CURRENT_DATE + 3, 15000, 250000, 'Sảnh Thư viện ĐH Sư phạm - 459 Tôn Đức Thắng', NULL, 'NOT_PAID', NULL),
((SELECT i.order_item_id FROM order_items i JOIN orders o ON o.order_id=i.order_id WHERE o.order_code='TH261130002'), CURRENT_DATE, CURRENT_DATE + 4, 80000, 1500000, 'Thư viện Trường ĐH Sư phạm - ĐH Đà Nẵng (459 Tôn Đức Thắng)', now() - interval '1 hour', 'HELD', 'Đã kiểm tra màn hình, sạc và túi chống sốc.');

-- ---------- Hợp đồng điện tử ----------
INSERT INTO rental_contracts (contract_code, order_item_id, contract_content, contract_status, created_at, effective_at) VALUES
('HD-UED-2026-001', (SELECT i.order_item_id FROM order_items i JOIN orders o ON o.order_id=i.order_id WHERE o.order_code='TH261130002'), 'Điều 1. Đối tượng và thời hạn thuê
Bên A đồng ý cho Bên B thuê tài sản: Laptop Dell Inspiron 15 (Core i5 / RAM 16GB) (số lượng 1), tình trạng khi bàn giao: Còn tốt. Thời hạn thuê từ ' || to_char(CURRENT_DATE,'DD/MM/YYYY') || ' đến ' || to_char(CURRENT_DATE + 4,'DD/MM/YYYY') || ' (5 ngày), đơn giá 80.000đ/ngày, tổng tiền thuê 400.000đ.

Điều 2. Tiền đặt cọc
Bên B đặt cọc 1.500.000đ khi nhận tài sản. Bên A hoàn trả 100% tiền cọc ngay sau khi nghiệm thu tài sản nguyên vẹn; trường hợp hư hỏng hoặc mất phụ kiện, hai bên thỏa thuận khấu trừ tương ứng thiệt hại thực tế.

Điều 3. Giao nhận tài sản
Địa điểm giao nhận: Thư viện Trường ĐH Sư phạm - ĐH Đà Nẵng (459 Tôn Đức Thắng). Hai bên cùng kiểm tra tình trạng tài sản tại thời điểm giao và thời điểm trả.

Điều 4. Quyền và nghĩa vụ
1. Bên A bàn giao đúng chủng loại, đúng thời hạn và bảo đảm tài sản hoạt động như mô tả.
2. Bên B sử dụng đúng mục đích học tập, không cho bên thứ ba thuê lại; bồi thường nếu làm hư hỏng, mất mát hoặc trả trễ quá 24 giờ mà không báo trước.

Điều 5. Hiệu lực và giải quyết tranh chấp
Hợp đồng điện tử được xác thực bằng tài khoản sinh viên UED của hai bên và có hiệu lực khi cả hai bên đã ký. Tranh chấp được ưu tiên thương lượng; nếu không thành, hai bên gửi phản ánh tới Ban quản trị UED Market để được hỗ trợ.', 'EFFECTIVE', now() - interval '90 minutes', now() - interval '80 minutes');
INSERT INTO contract_signatures (contract_id, signer_id, signature_image, signed_at, signature_status) VALUES
((SELECT contract_id FROM rental_contracts WHERE contract_code='HD-UED-2026-001'), (SELECT user_id FROM users WHERE email='hoang@ued.udn.vn'), NULL, now() - interval '90 minutes', 'SIGNED'),
((SELECT contract_id FROM rental_contracts WHERE contract_code='HD-UED-2026-001'), (SELECT user_id FROM users WHERE email='minhanh@ued.udn.vn'), NULL, now() - interval '80 minutes', 'SIGNED');

-- ---------- Yêu cầu hỗ trợ / phản ánh ----------
INSERT INTO support_requests (support_code, requester_id, assigned_staff_id, topic, related_order_id, related_product_id, target_note, content, support_status, created_at, updated_at) VALUES
('PH001', (SELECT user_id FROM users WHERE email='minhanh@ued.udn.vn'), (SELECT user_id FROM users WHERE email='staff@ued.udn.vn'), 'Tranh chấp bàn giao / hoàn cọc', (SELECT order_id FROM orders WHERE order_code='TH261130002'), NULL, 'Đơn thuê TH261130002', 'Nhờ hỗ trợ kiểm tra khung giờ mở cửa khu tự học thư viện để bàn giao laptop và đối chiếu biên bản nhận đồ.', 'PROCESSING', now() - interval '60 minutes', now() - interval '30 minutes'),
('PH002', (SELECT user_id FROM users WHERE email='hoang@ued.udn.vn'), NULL, 'Vấn đề sản phẩm đăng bán', NULL, (SELECT product_id FROM products WHERE product_name='Balo Laptop UED chống thấm nước 15.6 inch'), 'Tin đăng Balo Laptop UED', 'Đề nghị kiểm tra lại mô tả tình trạng khóa kéo của sản phẩm để đảm bảo minh bạch cho người mua.', 'WAITING', now() - interval '50 minutes', now() - interval '50 minutes'),
('PH003', (SELECT user_id FROM users WHERE email='phuong@ued.udn.vn'), (SELECT user_id FROM users WHERE email='staff@ued.udn.vn'), 'Hỗ trợ hợp đồng thuê', NULL, NULL, 'HD-UED-2026-001', 'Hỏi cách xuất bản sao hợp đồng điện tử có đầy đủ thông tin ký xác nhận để lưu hồ sơ.', 'RESOLVED', now() - interval '45 minutes', now() - interval '20 minutes'),
('PH004', (SELECT user_id FROM users WHERE email='minhanh@ued.udn.vn'), NULL, 'Báo cáo tin đăng hoặc người dùng vi phạm', NULL, (SELECT product_id FROM products WHERE product_name='Tai nghe chống ồn học tập Sony WH-CH520'), 'Tin đăng Tai nghe Sony WH-CH520', 'Đề nghị kiểm tra thêm hình ảnh chụp thực tế phần đệm tai nghe để người thuê dễ đối chiếu trước khi nhận đồ.', 'WAITING', now() - interval '40 minutes', now() - interval '40 minutes');
INSERT INTO support_replies (support_id, sender_id, reply_content, created_at) VALUES
((SELECT support_id FROM support_requests WHERE support_code='PH001'), (SELECT user_id FROM users WHERE email='staff@ued.udn.vn'), 'Đã liên hệ bộ phận trực thư viện xác nhận mở cửa đến 21h00; đang xác nhận lại lịch hẹn với hai bên.', now() - interval '30 minutes'),
((SELECT support_id FROM support_requests WHERE support_code='PH003'), (SELECT user_id FROM users WHERE email='staff@ued.udn.vn'), 'Đã hướng dẫn mở mục Hợp đồng thuê, bấm "In / Xuất PDF" để lưu tệp.', now() - interval '20 minutes');

COMMIT;

-- Kiểm tra nhanh:
-- SELECT product_id, product_name, transaction_type, price, quantity, product_status FROM products ORDER BY product_id;
