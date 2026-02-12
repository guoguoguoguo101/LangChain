#!/usr/bin/env bash

set -e

IMAGE_NAME=langchain-pgvector
CONTAINER_NAME=langchain-pg

# Windows 本机数据目录（挂载到 D 盘的 pgdata 目录）
# 在 Git Bash/WSL 下通常写成 /d/pgdata，如果你直接在 PowerShell 里敲 docker 命令，可以用 D:/pgdata
HOST_DATA_DIR=/d/pgdata

echo "==> 构建镜像：${IMAGE_NAME}"
docker build -t ${IMAGE_NAME} -f docker/postgres/Dockerfile docker/postgres

echo "==> 停止并删除旧容器（如果存在）：${CONTAINER_NAME}"
docker rm -f ${CONTAINER_NAME} >/dev/null 2>&1 || true

echo "==> 启动 Postgres + pgvector 容器（挂载到本机 ${HOST_DATA_DIR}）"
docker run -d \
  --name ${CONTAINER_NAME} \
  -e POSTGRES_DB=langchain \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  -v ${HOST_DATA_DIR}:/var/lib/postgresql/data \
  ${IMAGE_NAME}

echo "==> 数据库已启动，连接串：jdbc:postgresql://localhost:5432/langchain"


