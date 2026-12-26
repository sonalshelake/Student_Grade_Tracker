CREATE DATABASE IF NOT EXISTS grade_tracker;
USE grade_tracker;
CREATE TABLE IF NOT EXISTS students (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  roll_no VARCHAR(30) NOT NULL,
  subject VARCHAR(100) NOT NULL,
  marks DOUBLE NOT NULL CHECK (marks BETWEEN 0 AND 100),
  UNIQUE (roll_no, subject)
);
INSERT IGNORE INTO students (name, roll_no, subject, marks) VALUES
('Aarav Sharma','CS101','Java',92), ('Priya Patel','CS102','Java',81),
('Rahul Verma','CS103','DBMS',67), ('Sneha Iyer','CS104','DBMS',74),
('Imran Khan','CS105','Maths',38), ('Anita Das','CS106','Maths',55);
