BEGIN;

-- 1. ROLES
CREATE TABLE roles (
    role_id       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    role_code     VARCHAR(30) NOT NULL UNIQUE,
    role_name     VARCHAR(100) NOT NULL UNIQUE,
    description   TEXT,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO roles (role_code, role_name, description) VALUES
('STUDENT', 'Sinh viên', 'Tài khoản sinh viên sử dụng hệ thống mua, bán và thuê đồ dùng'),
('STAFF', 'Nhân viên quản lý', 'Kiểm duyệt tin đăng và xử lý hỗ trợ, báo cáo'),
('ADMIN', 'Quản trị viên', 'Quản lý tài khoản và giám sát toàn bộ hệ thống');

-- 2. USERS
CREATE TABLE users (
    user_id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    role_id          BIGINT NOT NULL REFERENCES roles(role_id),
    full_name        VARCHAR(150) NOT NULL,
    student_code     VARCHAR(30) UNIQUE,
    email            VARCHAR(150) NOT NULL UNIQUE,
    password_hash    TEXT NOT NULL,
    faculty          VARCHAR(150),
    phone            VARCHAR(20),
    avatar_url       TEXT,
    account_status   VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
                     CHECK (account_status IN ('ACTIVE', 'LOCKED', 'PENDING')),
    created_at       TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_role ON users(role_id);
CREATE INDEX idx_users_status ON users(account_status);

-- 3. CATEGORIES
CREATE TABLE categories (
    category_id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    category_name    VARCHAR(100) NOT NULL UNIQUE,
    description      TEXT,
    is_active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO categories (category_name, description) VALUES
('Sách & tài liệu', 'Giáo trình, sách tham khảo và tài liệu học tập'),
('Dụng cụ học tập', 'Máy tính cầm tay, dụng cụ học tập và đồ dùng học tập'),
('Điện tử', 'Laptop, máy tính bảng, tai nghe và thiết bị điện tử'),
('Đồ dùng cá nhân', 'Balo, túi xách và các đồ dùng cá nhân khác'),
('Đồ thể thao', 'Dụng cụ và thiết bị thể thao');

-- 4. PRODUCTS
CREATE TABLE products (
    product_id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_id            BIGINT NOT NULL REFERENCES users(user_id),
    category_id         BIGINT NOT NULL REFERENCES categories(category_id),
    product_name        VARCHAR(200) NOT NULL,
    description         TEXT,
    transaction_type    VARCHAR(10) NOT NULL
                        CHECK (transaction_type IN ('SELL', 'RENT')),
    price               NUMERIC(14,2) NOT NULL CHECK (price >= 0),
    deposit_default     NUMERIC(14,2) NOT NULL DEFAULT 0 CHECK (deposit_default >= 0),
    quantity            INTEGER NOT NULL DEFAULT 1 CHECK (quantity >= 0),
    item_condition      VARCHAR(50),
    product_status      VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                        CHECK (product_status IN
                        ('PENDING', 'APPROVED', 'REJECTED', 'HIDDEN', 'SOLD_OUT')),
    rejection_reason    TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_products_owner ON products(owner_id);
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_products_type_status ON products(transaction_type, product_status);
CREATE INDEX idx_products_name ON products USING GIN (to_tsvector('simple', product_name));

-- 5. PRODUCT IMAGES
CREATE TABLE product_images (
    image_id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id      BIGINT NOT NULL REFERENCES products(product_id) ON DELETE CASCADE,
    image_url       TEXT NOT NULL,
    is_primary      BOOLEAN NOT NULL DEFAULT FALSE,
    display_order   INTEGER NOT NULL DEFAULT 0,
    uploaded_at     TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_product_images_product ON product_images(product_id);

-- 6. PRODUCT MODERATION LOGS
CREATE TABLE product_moderation_logs (
    moderation_id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id      BIGINT NOT NULL REFERENCES products(product_id),
    staff_id        BIGINT NOT NULL REFERENCES users(user_id),
    action          VARCHAR(20) NOT NULL
                    CHECK (action IN ('APPROVE', 'REJECT', 'HIDE', 'RESTORE')),
    reason          TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_moderation_product ON product_moderation_logs(product_id);
CREATE INDEX idx_moderation_staff ON product_moderation_logs(staff_id);

-- 7. ORDERS
-- One order belongs to one buyer, one seller and one transaction type.
CREATE TABLE orders (
    order_id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_code        VARCHAR(30) NOT NULL UNIQUE,
    buyer_id          BIGINT NOT NULL REFERENCES users(user_id),
    seller_id         BIGINT NOT NULL REFERENCES users(user_id),
    order_type        VARCHAR(10) NOT NULL CHECK (order_type IN ('BUY', 'RENT')),
    order_status      VARCHAR(25) NOT NULL DEFAULT 'PENDING'
                      CHECK (order_status IN
                      ('PENDING', 'CONFIRMED', 'REJECTED', 'IN_PROGRESS',
                       'COMPLETED', 'CANCELLED', 'DISPUTED')),
    total_amount      NUMERIC(14,2) NOT NULL DEFAULT 0 CHECK (total_amount >= 0),
    note              TEXT,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (buyer_id <> seller_id)
);

CREATE INDEX idx_orders_buyer ON orders(buyer_id);
CREATE INDEX idx_orders_seller ON orders(seller_id);
CREATE INDEX idx_orders_status ON orders(order_status);
CREATE INDEX idx_orders_type ON orders(order_type);

-- 8. ORDER ITEMS
CREATE TABLE order_items (
    order_item_id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id         BIGINT NOT NULL REFERENCES orders(order_id) ON DELETE CASCADE,
    product_id       BIGINT NOT NULL REFERENCES products(product_id),
    quantity         INTEGER NOT NULL DEFAULT 1 CHECK (quantity > 0),
    unit_price       NUMERIC(14,2) NOT NULL CHECK (unit_price >= 0),
    subtotal         NUMERIC(14,2) NOT NULL CHECK (subtotal >= 0),
    item_status      VARCHAR(25) NOT NULL DEFAULT 'PENDING'
                     CHECK (item_status IN
                     ('PENDING', 'CONFIRMED', 'HANDED_OVER', 'RETURNED',
                      'COMPLETED', 'CANCELLED', 'DISPUTED'))
);

CREATE INDEX idx_order_items_order ON order_items(order_id);
CREATE INDEX idx_order_items_product ON order_items(product_id);

-- 9. ORDER STATUS HISTORY
CREATE TABLE order_status_history (
    history_id       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id         BIGINT NOT NULL REFERENCES orders(order_id) ON DELETE CASCADE,
    changed_by       BIGINT REFERENCES users(user_id),
    old_status       VARCHAR(25),
    new_status       VARCHAR(25) NOT NULL,
    note             TEXT,
    changed_at       TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_order_history_order ON order_status_history(order_id);

-- 10. RENTAL DETAILS
-- Only order items belonging to RENT orders should have a row here.
CREATE TABLE rental_details (
    rental_detail_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_item_id    BIGINT NOT NULL UNIQUE REFERENCES order_items(order_item_id) ON DELETE CASCADE,
    start_date       DATE NOT NULL,
    end_date         DATE NOT NULL,
    daily_price      NUMERIC(14,2) NOT NULL CHECK (daily_price >= 0),
    deposit_amount   NUMERIC(14,2) NOT NULL DEFAULT 0 CHECK (deposit_amount >= 0),
    handover_place   VARCHAR(250),
    handover_at      TIMESTAMPTZ,
    returned_at      TIMESTAMPTZ,
    deposit_status   VARCHAR(20) NOT NULL DEFAULT 'NOT_PAID'
                     CHECK (deposit_status IN ('NOT_PAID', 'HELD', 'REFUNDED', 'PARTIALLY_DEDUCTED', 'FORFEITED')),
    handover_note    TEXT,
    return_note      TEXT,
    CHECK (end_date >= start_date)
);

-- 11. RENTAL CONTRACTS
CREATE TABLE rental_contracts (
    contract_id       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    contract_code     VARCHAR(40) NOT NULL UNIQUE,
    order_item_id     BIGINT NOT NULL UNIQUE REFERENCES rental_details(order_item_id),
    contract_content  TEXT NOT NULL,
    contract_status   VARCHAR(25) NOT NULL DEFAULT 'WAITING_SIGNATURE'
                      CHECK (contract_status IN
                      ('DRAFT', 'WAITING_SIGNATURE', 'EFFECTIVE',
                       'LIQUIDATED', 'CANCELLED')),
    created_at        TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    effective_at      TIMESTAMPTZ,
    liquidated_at     TIMESTAMPTZ
);

-- 12. CONTRACT SIGNATURES
CREATE TABLE contract_signatures (
    signature_id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    contract_id       BIGINT NOT NULL REFERENCES rental_contracts(contract_id) ON DELETE CASCADE,
    signer_id         BIGINT NOT NULL REFERENCES users(user_id),
    signature_image   TEXT,
    signed_at         TIMESTAMPTZ,
    signature_status  VARCHAR(15) NOT NULL DEFAULT 'WAITING'
                      CHECK (signature_status IN ('WAITING', 'SIGNED', 'DECLINED')),
    UNIQUE (contract_id, signer_id)
);

CREATE INDEX idx_contract_signatures_contract ON contract_signatures(contract_id);

-- 13. SUPPORT REQUESTS
CREATE TABLE support_requests (
    support_id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    support_code      VARCHAR(30) NOT NULL UNIQUE,
    requester_id      BIGINT NOT NULL REFERENCES users(user_id),
    assigned_staff_id BIGINT REFERENCES users(user_id),
    topic             VARCHAR(150) NOT NULL,
    related_order_id  BIGINT REFERENCES orders(order_id),
    related_product_id BIGINT REFERENCES products(product_id),
    content           TEXT NOT NULL,
    support_status    VARCHAR(20) NOT NULL DEFAULT 'WAITING'
                      CHECK (support_status IN ('WAITING', 'PROCESSING', 'RESOLVED', 'CLOSED')),
    created_at        TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_support_requester ON support_requests(requester_id);
CREATE INDEX idx_support_assignee ON support_requests(assigned_staff_id);
CREATE INDEX idx_support_status ON support_requests(support_status);

-- 14. SUPPORT REPLIES
CREATE TABLE support_replies (
    reply_id       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    support_id     BIGINT NOT NULL REFERENCES support_requests(support_id) ON DELETE CASCADE,
    sender_id      BIGINT NOT NULL REFERENCES users(user_id),
    reply_content  TEXT NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_support_replies_support ON support_replies(support_id);

-- 15. VIOLATION REPORTS
CREATE TABLE violation_reports (
    report_id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    report_code      VARCHAR(30) NOT NULL UNIQUE,
    reporter_id      BIGINT NOT NULL REFERENCES users(user_id),
    reported_user_id BIGINT REFERENCES users(user_id),
    product_id       BIGINT REFERENCES products(product_id),
    order_id         BIGINT REFERENCES orders(order_id),
    report_topic     VARCHAR(150) NOT NULL,
    report_content   TEXT NOT NULL,
    assigned_staff_id BIGINT REFERENCES users(user_id),
    report_status    VARCHAR(20) NOT NULL DEFAULT 'WAITING'
                     CHECK (report_status IN ('WAITING', 'PROCESSING', 'RESOLVED', 'REJECTED')),
    resolution_note  TEXT,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (
      (CASE WHEN reported_user_id IS NOT NULL THEN 1 ELSE 0 END) +
      (CASE WHEN product_id IS NOT NULL THEN 1 ELSE 0 END) +
      (CASE WHEN order_id IS NOT NULL THEN 1 ELSE 0 END) = 1
    )
);

CREATE INDEX idx_reports_reporter ON violation_reports(reporter_id);
CREATE INDEX idx_reports_assignee ON violation_reports(assigned_staff_id);
CREATE INDEX idx_reports_status ON violation_reports(report_status);

-- 16. REPORT ACTIONS
CREATE TABLE report_actions (
    action_id       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    report_id       BIGINT NOT NULL REFERENCES violation_reports(report_id) ON DELETE CASCADE,
    staff_id        BIGINT NOT NULL REFERENCES users(user_id),
    action_content  TEXT NOT NULL,
    old_status      VARCHAR(20),
    new_status      VARCHAR(20),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_report_actions_report ON report_actions(report_id);

-- 17. REVIEWS
-- A participant can review the other participant once per order item.
CREATE TABLE reviews (
    review_id       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_item_id   BIGINT NOT NULL REFERENCES order_items(order_item_id),
    reviewer_id     BIGINT NOT NULL REFERENCES users(user_id),
    reviewee_id     BIGINT NOT NULL REFERENCES users(user_id),
    rating          SMALLINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment         TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (reviewer_id <> reviewee_id),
    UNIQUE (order_item_id, reviewer_id)
);

CREATE INDEX idx_reviews_reviewee ON reviews(reviewee_id);

COMMIT;

