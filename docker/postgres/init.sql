-- 初始化：创建 pgvector 扩展、数据库对象等
CREATE EXTENSION IF NOT EXISTS vector;

-- 会话消息表，用于对话记忆
CREATE TABLE IF NOT EXISTS chat_message
(
    id              bigserial PRIMARY KEY,
    conversation_id bigint      NOT NULL,
    role            text        NOT NULL,
    content         text        NOT NULL,
    created_at      timestamptz NOT NULL DEFAULT now()
);

-- 知识库文档表，使用 pgvector 存储向量
CREATE TABLE IF NOT EXISTS kb_document
(
    id        bigserial PRIMARY KEY,
    title     text,
    content   text,
    embedding vector(1536)
);

CREATE INDEX IF NOT EXISTS idx_kb_document_embedding
    ON kb_document
    USING ivfflat (embedding vector_cosine_ops)
    WITH (lists = 100);


