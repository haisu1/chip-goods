DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  real_name VARCHAR(50) NOT NULL,
  student_id VARCHAR(30) NOT NULL UNIQUE,
  phone VARCHAR(20),
  email VARCHAR(100),
  avatar VARCHAR(255),
  role VARCHAR(20) DEFAULT 'USER',
  status INT DEFAULT 1,
  deleted INT DEFAULT 0,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS category;
CREATE TABLE category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  parent_id BIGINT DEFAULT 0,
  sort INT DEFAULT 0,
  deleted INT DEFAULT 0
);

DROP TABLE IF EXISTS goods;
CREATE TABLE goods (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  description TEXT,
  price DECIMAL(10,2) NOT NULL,
  original_price DECIMAL(10,2),
  category_id BIGINT NOT NULL,
  seller_id BIGINT NOT NULL,
  images TEXT,
  status INT DEFAULT 0,
  view_count INT DEFAULT 0,
  version INT DEFAULT 0,
  audit_status INT DEFAULT 0,
  audit_reason VARCHAR(255),
  deleted INT DEFAULT 0,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS t_order;
CREATE TABLE t_order (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(50) NOT NULL UNIQUE,
  goods_id BIGINT NOT NULL,
  buyer_id BIGINT NOT NULL,
  seller_id BIGINT NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  status INT DEFAULT 0,
  pay_time TIMESTAMP NULL,
  complete_time TIMESTAMP NULL,
  cancel_time TIMESTAMP NULL,
  cancel_reason VARCHAR(255),
  deleted INT DEFAULT 0,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS message;
CREATE TABLE message (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  sender_id BIGINT NOT NULL,
  receiver_id BIGINT NOT NULL,
  goods_id BIGINT,
  content TEXT NOT NULL,
  is_read INT DEFAULT 0,
  deleted INT DEFAULT 0,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS report;
CREATE TABLE report (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  reporter_id BIGINT NOT NULL,
  goods_id BIGINT NOT NULL,
  reason VARCHAR(255) NOT NULL,
  description TEXT,
  status INT DEFAULT 0,
  handle_result VARCHAR(255),
  deleted INT DEFAULT 0,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS browse_history;
CREATE TABLE browse_history (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  goods_id BIGINT NOT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_goods_category ON goods(category_id);
CREATE INDEX idx_goods_seller ON goods(seller_id);
CREATE INDEX idx_goods_status ON goods(status);
CREATE INDEX idx_order_buyer ON t_order(buyer_id);
CREATE INDEX idx_order_seller ON t_order(seller_id);
CREATE INDEX idx_order_goods ON t_order(goods_id);
CREATE INDEX idx_message_sender ON message(sender_id);
CREATE INDEX idx_message_receiver ON message(receiver_id);
CREATE INDEX idx_browse_user ON browse_history(user_id);
