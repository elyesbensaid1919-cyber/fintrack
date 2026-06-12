-- Create one database per service (single Postgres instance for local dev)
CREATE DATABASE fintrack_users;
CREATE DATABASE fintrack_transactions;
CREATE DATABASE fintrack_budgets;

-- Grant the shared user access
GRANT ALL PRIVILEGES ON DATABASE fintrack_users TO fintrack;
GRANT ALL PRIVILEGES ON DATABASE fintrack_transactions TO fintrack;
GRANT ALL PRIVILEGES ON DATABASE fintrack_budgets TO fintrack;
