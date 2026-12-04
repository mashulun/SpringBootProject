CREATE TABLE role (
  role_id INT AUTO_INCREMENT PRIMARY KEY,
  role_name VARCHAR(50)
);

CREATE TABLE admin (
  admin_id INT AUTO_INCREMENT PRIMARY KEY,
  admin_name VARCHAR(50),
  admin_pass VARCHAR(255),
  admin_nickname VARCHAR(50),
  admin_status INT
);

CREATE TABLE admin_role (
  admin_id INT,
  role_id INT
);

CREATE TABLE permission (
  permission_id INT AUTO_INCREMENT PRIMARY KEY,
  permission_name VARCHAR(50),
  pid INT
);

CREATE TABLE role_permission (
  role_id INT,
  permission_id INT
);

CREATE TABLE operate (
  operate_id INT AUTO_INCREMENT PRIMARY KEY,
  operate_name VARCHAR(255),
  operate_url VARCHAR(255)
);

CREATE TABLE permission_operate (
  permission_id INT,
  operate_id INT
);

INSERT INTO role VALUES (1, '系统管理员');
INSERT INTO role VALUES (2, 'IT管理员');
INSERT INTO role VALUES (3, '总经理');
INSERT INTO role VALUES (4, '市场经理');

INSERT INTO admin VALUES (1, 'admin', 'hash', '管理员', 1);
INSERT INTO admin VALUES (2, 'tom', 'hash', '汤姆', 1);
INSERT INTO admin_role VALUES (2, 2);

INSERT INTO permission VALUES (1, '人事管理', NULL);
INSERT INTO permission VALUES (7, '员工管理', 1);
INSERT INTO permission VALUES (8, '角色管理', 1);

INSERT INTO role_permission VALUES (1, 1);
INSERT INTO role_permission VALUES (1, 7);
INSERT INTO role_permission VALUES (1, 8);

INSERT INTO operate VALUES (8, '角色管理', '/role/admin');
INSERT INTO permission_operate VALUES (8, 8);
