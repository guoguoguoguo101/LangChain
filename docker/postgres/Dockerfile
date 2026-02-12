FROM pgvector/pgvector:pg16

ENV POSTGRES_DB=langchain
ENV POSTGRES_USER=postgres
ENV POSTGRES_PASSWORD=postgres

# 初始化脚本：建库 + 建表 + 安装扩展
COPY init.sql /docker-entrypoint-initdb.d/init.sql


