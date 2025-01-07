CREATE DATABASE ecommerce_db;


CREATE ROLE adminuser WITH LOGIN PASSWORD 'adminpassword';
GRANT ALL PRIVILEGES ON DATABASE ecommerce_db TO adminuser;