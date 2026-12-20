CREATE TABLE clothes (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    name VARCHAR(100) NOT NULL,
    material VARCHAR(100),
    brand VARCHAR(100),
    size VARCHAR(20),
    gender VARCHAR(20),
    price NUMERIC(10, 2),
    has_hood BOOLEAN,
    sleeve_length INTEGER,
    length NUMERIC(6, 2),
    quantity INTEGER NOT NULL CHECK (quantity > 0)
);