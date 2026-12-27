CREATE TABLE staff_directory (
    id UUID PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    store VARCHAR(150) NOT NULL,
    position VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
