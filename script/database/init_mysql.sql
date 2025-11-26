-- ERP 데이터베이스 생성
CREATE DATABASE IF NOT EXISTS erp;
USE erp;

-- employees 테이블 생성
CREATE TABLE IF NOT EXISTS employees (
                                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                         name VARCHAR(100) NOT NULL,
    department VARCHAR(100) NOT NULL,
    position VARCHAR(100) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
    );

-- 테스트용 샘플 데이터 삽입
INSERT INTO employees (name, department, position) VALUES
                                                       ('Kim Minsoo', 'HR', 'Manager'),
                                                       ('Lee Jiyoung', 'Finance', 'Director'),
                                                       ('Park Junho', 'IT', 'Developer'),
                                                       ('Choi Soyeon', 'HR', 'Staff'),
                                                       ('Jung Hyunwoo', 'Finance', 'Manager'),
                                                       ('Kang Minji', 'IT', 'Senior Developer'),
                                                       ('Yoon Seungho', 'Sales', 'Manager');

-- 데이터 확인
SELECT * FROM employees;