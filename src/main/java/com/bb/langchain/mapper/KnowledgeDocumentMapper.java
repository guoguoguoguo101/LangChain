package com.bb.langchain.mapper;

import com.bb.langchain.domain.KnowledgeDocument;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface KnowledgeDocumentMapper {

    /**
     * 根据向量相似度检索 TopN 文档。
     * 这里的方法签名简化为直接传入问题文本的向量表示，由你在业务中生成并入参。
     */
    List<KnowledgeDocument> searchSimilar(
            @Param("embedding") float[] embedding,
            @Param("limit") int limit
    );
}


