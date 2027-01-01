# Loveable Clone

An AI app builder backend: describe an app in chat, get React code, and preview it live.

## Features
- JWT authentication with refresh tokens
- Projects, roles and email invites
- File storage on SeaweedFS (S3 API)
- AI chat with streaming (Spring AI and OpenRouter)
- Daily message limit per user
- Live preview in Docker and ZIP download

## Stack
Java 25, Spring Boot 4, PostgreSQL, Flyway, Spring AI, Docker

## Setup
1. Create a PostgreSQL database named `loveable`.
2. Set these environment variables:
    - `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `DB_SHOW_SQL`, `DB_TIMEZONE`, `DDL_AUTO`
    - `JWT_SECRET`
    - `MAIL_USERNAME`, `MAIL_PASSWORD`
    - `OPENROUTER_API_KEY`, `OPENROUTER_BASE_URL`, `AI_MODEL`
    - `STORAGE_ENDPOINT`, `STORAGE_ACCESS_KEY`, `STORAGE_SECRET_KEY`, `STORAGE_BUCKET`
    - `FRONTEND_URL`
3. Start storage: `docker compose up -d seaweedfs`
4. Pull the preview image: `docker pull node:22-alpine`
5. Run `LoveableApplication`.

## Note
Live preview runs AI-generated code and is meant for local use only.