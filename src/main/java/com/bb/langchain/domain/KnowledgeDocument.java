package com.bb.langchain.domain;

import lombok.Data;

/**
 * 知识库文档，假设已经在 Postgres+pgvector 中建好表并插入向量
 */
@Data
public class KnowledgeDocument {

    private Long id;

    /**
     * 文档标题
     */
    private String title;

    /**
     * 文本内容（或分片后的内容）
     */
    private String content;

    /**
     * 可选：相似度分数（查询时返回）
     */
    private Double score;
}


