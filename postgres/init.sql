CREATE TABLE transactions (
    id SERIAL PRIMARY KEY,
    user_id UUID,
    amount DECIMAL(10, 2),
    merchant VARCHAR(255),
    location VARCHAR(255),
    ts TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert dummy data to test CDC instantly
INSERT INTO transactions (user_id, amount, merchant, location) 
VALUES ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 100.50, 'Amazon', 'New York');
