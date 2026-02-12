package com.bb.langchain.service;

import com.bb.langchain.domain.KnowledgeDocument;
import com.bb.langchain.mapper.KnowledgeDocumentMapper;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class KnowledgeService {

    private final KnowledgeDocumentMapper knowledgeDocumentMapper;

    public KnowledgeService(KnowledgeDocumentMapper knowledgeDocumentMapper) {
        this.knowledgeDocumentMapper = knowledgeDocumentMapper;
    }

    /**
     * 根据问题向量检索 TopN 相似文档。
     * 向量的生成需要你在接入本地 Embedding 模型后传入，这里只提供数据层和服务封装。
     */
    public List<KnowledgeDocument> searchByEmbedding(float[] embedding, int limit) {
        if (embedding == null || embedding.length == 0) {
            return Collections.emptyList();
        }
        return knowledgeDocumentMapper.searchSimilar(embedding, limit);
    }
}


