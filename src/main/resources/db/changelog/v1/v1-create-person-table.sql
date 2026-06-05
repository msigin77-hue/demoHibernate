-- Создание таблицы PERSONS
CREATE TABLE IF NOT EXISTS persons (
    name VARCHAR(50) NOT NULL,
    surname VARCHAR(50) NOT NULL,
    age INT NOT NULL,
    phone_number VARCHAR(20),
    city_of_living VARCHAR(100),
    PRIMARY KEY (name, surname, age)
);

-- Добавление тестовых данных
INSERT INTO persons (name, surname, age, phone_number, city_of_living) VALUES
('Alexey', 'Ivanov', 30, '+79991234567', 'MOSCOW'),
('Ivan', 'Petrov', 25, '+79997654321', 'SAINT-PETERSBURG'),
('Maria', 'Sidorova', 35, '+79991112233', 'MOSCOW'),
('John', 'Smith', 28, '+79995556677', 'LONDON'),
('Elena', 'Volkova', 42, '+79998887766', 'MOSCOW'),
('Alexey', 'Smirnov', 20, '+79990001122', 'MOSCOW'),
('Dmitry', 'Ivanov', 22, '+79994445566', 'KAZAN')
ON CONFLICT (name, surname, age) DO NOTHING;