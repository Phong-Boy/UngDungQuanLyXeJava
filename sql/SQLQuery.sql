USE ParkingLot;

CREATE TABLE account (
    account_id INT PRIMARY KEY IDENTITY(1,1),
    username VARCHAR(30) UNIQUE NOT NULL,      
    name VARCHAR(40) NOT NULL,            
    password VARCHAR(30) NOT NULL,            
    question VARCHAR(100),                
    answer VARCHAR(50)                    
);

INSERT INTO account (username, name, password, question, answer)
VALUES ('admin', 'admin', '123', N'What number do you like?', '1');

SELECT * FROM account;

---
CREATE TABLE customer (
    customer_id INT PRIMARY KEY IDENTITY(1,1),
    id_type VARCHAR(20),
    number VARCHAR(20),
    name VARCHAR(30),
    gender VARCHAR(15),
    country VARCHAR(20),
    address VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(40)
);

SELECT * FROM customer;

CREATE TABLE parking_slot (
    slot_id INT PRIMARY KEY IDENTITY(1,1),
    floor_number INT NOT NULL,
    area_code VARCHAR(1) NOT NULL,
    slot_number INT NOT NULL,
    is_occupied BIT DEFAULT 0,
    CONSTRAINT UQ_ParkingSlot UNIQUE (floor_number, area_code, slot_number)
);

CREATE TABLE car (
    car_id INT PRIMARY KEY IDENTITY(1,1),
    license_plate_number VARCHAR(20) UNIQUE NOT NULL,
    car_type VARCHAR(50),
    brand VARCHAR(50),
    customer_id INT,
    CONSTRAINT FK_Car_Customer FOREIGN KEY (customer_id) REFERENCES customer(customer_id)
);

CREATE TABLE parking_transaction (
    transaction_id INT PRIMARY KEY IDENTITY(1,1),
    car_id INT NOT NULL,
    customer_id INT,
    slot_id INT NOT NULL,
    check_in_time DATETIME DEFAULT GETDATE(),
    check_out_time DATETIME,
    total_cost DECIMAL(10, 2),
    CONSTRAINT FK_Transaction_Car FOREIGN KEY (car_id) REFERENCES car(car_id),
    CONSTRAINT FK_Transaction_Customer FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
    CONSTRAINT FK_Transaction_ParkingSlot FOREIGN KEY (slot_id) REFERENCES parking_slot(slot_id)
);

INSERT INTO parking_slot (floor_number, area_code, slot_number) VALUES
(1, 'A', 1), (1, 'A', 2), (1, 'A', 3), (1, 'A', 4), (1, 'A', 5),
(1, 'A', 6), (1, 'A', 7), (1, 'A', 8), (1, 'A', 9), (1, 'A', 10),
(1, 'B', 1), (1, 'B', 2), (1, 'B', 3), (1, 'B', 4), (1, 'B', 5),
(1, 'B', 6), (1, 'B', 7), (1, 'B', 8), (1, 'B', 9), (1, 'B', 10),
(1, 'C', 1), (1, 'C', 2), (1, 'C', 3), (1, 'C', 4), (1, 'C', 5),
(1, 'C', 6), (1, 'C', 7), (1, 'C', 8), (1, 'C', 9), (1, 'C', 10),
(1, 'D', 1), (1, 'D', 2), (1, 'D', 3), (1, 'D', 4), (1, 'D', 5),
(1, 'D', 6), (1, 'D', 7), (1, 'D', 8), (1, 'D', 9), (1, 'D', 10),
(1, 'E', 1), (1, 'E', 2), (1, 'E', 3), (1, 'E', 4), (1, 'E', 5),
(1, 'E', 6), (1, 'E', 7), (1, 'E', 8), (1, 'E', 9), (1, 'E', 10),
(1, 'F', 1), (1, 'F', 2), (1, 'F', 3), (1, 'F', 4), (1, 'F', 5),
(1, 'F', 6), (1, 'F', 7), (1, 'F', 8), (1, 'F', 9), (1, 'F', 10),

(2, 'A', 1), (2, 'A', 2), (2, 'A', 3), (2, 'A', 4), (2, 'A', 5),
(2, 'A', 6), (2, 'A', 7), (2, 'A', 8), (2, 'A', 9), (2, 'A', 10),
(2, 'B', 1), (2, 'B', 2), (2, 'B', 3), (2, 'B', 4), (2, 'B', 5),
(2, 'B', 6), (2, 'B', 7), (2, 'B', 8), (2, 'B', 9), (2, 'B', 10),
(2, 'C', 1), (2, 'C', 2), (2, 'C', 3), (2, 'C', 4), (2, 'C', 5),
(2, 'C', 6), (2, 'C', 7), (2, 'C', 8), (2, 'C', 9), (2, 'C', 10),
(2, 'D', 1), (2, 'D', 2), (2, 'D', 3), (2, 'D', 4), (2, 'D', 5),
(2, 'D', 6), (2, 'D', 7), (2, 'D', 8), (2, 'D', 9), (2, 'D', 10),
(2, 'E', 1), (2, 'E', 2), (2, 'E', 3), (2, 'E', 4), (2, 'E', 5),
(2, 'E', 6), (2, 'E', 7), (2, 'E', 8), (2, 'E', 9), (2, 'E', 10),
(2, 'F', 1), (2, 'F', 2), (2, 'F', 3), (2, 'F', 4), (2, 'F', 5),
(2, 'F', 6), (2, 'F', 7), (2, 'F', 8), (2, 'F', 9), (2, 'F', 10),

(3, 'A', 1), (3, 'A', 2), (3, 'A', 3), (3, 'A', 4), (3, 'A', 5),
(3, 'A', 6), (3, 'A', 7), (3, 'A', 8), (3, 'A', 9), (3, 'A', 10),
(3, 'B', 1), (3, 'B', 2), (3, 'B', 3), (3, 'B', 4), (3, 'B', 5),
(3, 'B', 6), (3, 'B', 7), (3, 'B', 8), (3, 'B', 9), (3, 'B', 10),
(3, 'C', 1), (3, 'C', 2), (3, 'C', 3), (3, 'C', 4), (3, 'C', 5),
(3, 'C', 6), (3, 'C', 7), (3, 'C', 8), (3, 'C', 9), (3, 'C', 10),
(3, 'D', 1), (3, 'D', 2), (3, 'D', 3), (3, 'D', 4), (3, 'D', 5),
(3, 'D', 6), (3, 'D', 7), (3, 'D', 8), (3, 'D', 9), (3, 'D', 10),
(3, 'E', 1), (3, 'E', 2), (3, 'E', 3), (3, 'E', 4), (3, 'E', 5),
(3, 'E', 6), (3, 'E', 7), (3, 'E', 8), (3, 'E', 9), (3, 'E', 10),
(3, 'F', 1), (3, 'F', 2), (3, 'F', 3), (3, 'F', 4), (3, 'F', 5),
(3, 'F', 6), (3, 'F', 7), (3, 'F', 8), (3, 'F', 9), (3, 'F', 10);

--SELECT * FROM parking_transaction;

--GO

--UPDATE parking_transaction
--SET check_in_time = DATEADD(day, -1, check_in_time)
--WHERE transaction_id = 5; 

DELETE FROM account;