# Quy trình đưa dự án lên GitHub và chia việc

## 1. Trưởng nhóm tạo repository

1. Tạo một repository GitHub, ví dụ `ued-student-goods`.
2. Đưa toàn bộ thư mục dự án này lên nhánh `main`.
3. Tạo nhánh `develop` từ `main` và đặt `develop` làm nhánh tích hợp.
4. Mời 4 thành viên còn lại vào repository với quyền Write.

## 2. Mỗi thành viên clone dự án

```bash
git clone <URL_REPOSITORY>
cd <TEN_THU_MUC>
git checkout develop
git pull origin develop
```

## 3. Tạo nhánh riêng

```bash
git checkout -b feature/tv1-auth
```

Tên nhánh gợi ý:
- `feature/tv1-auth-profile`
- `feature/tv2-products`
- `feature/tv3-purchases`
- `feature/tv4-rentals-contracts`
- `feature/tv5-support-admin`

## 4. Commit và push

```bash
git add .
git commit -m "feat(auth): implement registration"
git push -u origin feature/tv1-auth-profile
```

## 5. Tạo Pull Request

Trên GitHub chọn Compare & pull request:
- Base: `develop`
- Compare: nhánh feature của thành viên
- Ghi rõ mô đun đã làm, cách kiểm thử và phần còn thiếu.
- Gán trưởng nhóm làm reviewer.

Sau khi được duyệt, merge vào `develop`. Chỉ trưởng nhóm merge `develop` vào `main` khi nhóm có phiên bản ổn định.

## 6. Đồng bộ trước khi tiếp tục làm

```bash
git checkout develop
git pull origin develop
git checkout feature/ten-nhanh-cua-ban
git merge develop
```

Nếu có xung đột, thành viên đang làm nhánh đó phối hợp với người liên quan để xử lý; không tự ý xóa thay đổi của người khác.

## 7. Quy tắc tránh xung đột

- Mỗi thành viên ưu tiên làm trong package thuộc phạm vi mình phụ trách.
- Thay đổi Entity hoặc quan hệ CSDL phải thông báo nhóm trước khi commit.
- Không nhiều người cùng sửa `pom.xml`, `application.properties`, `create_tables.sql` nếu chưa thống nhất.
- Dùng migration riêng có số thứ tự, ví dụ `V001__create_users.sql`.
- Không push trực tiếp lên `main`/`develop`.
