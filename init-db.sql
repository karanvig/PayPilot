-- Create databases for each microservice
CREATE DATABASE IF NOT EXISTS payment_db;
CREATE DATABASE IF NOT EXISTS notification_db;
CREATE DATABASE IF NOT EXISTS aiops_db;

-- Enable pgvector extension for AI embeddings
CREATE EXTENSION IF NOT EXISTS vector;
