package com.example.aichat.service.rag;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagService {

    private static final Logger log = LoggerFactory.getLogger(RagService.class);

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

    public RagService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @PostConstruct
    public void init() {
        loadDocuments();
    }

    private void loadDocuments() {
        try {
            Resource resource = new ClassPathResource("rag/ecommerce-faq.txt");
            if (!resource.exists()) {
                log.warn("RAG文档未找到: rag/ecommerce-faq.txt");
                return;
            }

            // 直接读取文件内容
            String content = Files.readString(resource.getFile().toPath());

            // 按行分割并过滤空行
            String[] lines = content.split("\\r?\\n");
            for (String line : lines) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                    // 创建文本段
                    TextSegment segment = TextSegment.from(trimmed);
                    // 生成嵌入向量并存储
                    embeddingStore.add(embeddingModel.embed(trimmed).content(), segment);
                }
            }

            log.info("RAG文档已索引，共 {} 条段落", embeddingStore.toString());
        } catch (IOException e) {
            log.error("加载RAG文档失败", e);
        }
    }

    public String retrieveContext(String query, int maxResults) {
        try {
            List<EmbeddingMatch<TextSegment>> matches = embeddingStore.findRelevant(
                    embeddingModel.embed(query).content(),
                    maxResults
            );

            if (matches.isEmpty()) {
                return "";
            }

            return matches.stream()
                    .map(match -> match.embedded().text())
                    .collect(Collectors.joining("\n\n"));
        } catch (Exception e) {
            log.error("检索RAG上下文失败", e);
            return "";
        }
    }
}
