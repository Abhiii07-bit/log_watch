-- LogWatch Database Initialization
CREATE DATABASE IF NOT EXISTS logwatch_db;
USE logwatch_db;

-- Tables will be auto-created by Hibernate (spring.jpa.hibernate.ddl-auto=update)
-- This file is just for any seed data you want on first start

-- Optional: Sample seed logs (remove if not needed)
-- INSERT INTO logs (service_name, level, message, host, timestamp)
-- VALUES ('system', 'INFO', 'LogWatch database initialized', 'init', NOW());
