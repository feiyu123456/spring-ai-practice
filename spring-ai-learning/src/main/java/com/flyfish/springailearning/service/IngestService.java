package com.flyfish.springailearning.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.vectorstore.VectorStore;
import jakarta.annotation.PostConstruct;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import java.nio.file.Path;
import java.util.List;

@Service
public class IngestService {

    private static final Path COURSE_DOCS = Path.of("spring-ai-learning/FlyingFish相关介绍.txt");

    private final VectorStore vectorStore;
    private final TokenTextSplitter splitter;

    public IngestService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
        this.splitter = new TokenTextSplitter();
    }

    @PostConstruct
    public void init() {
        ingest(COURSE_DOCS);
    }

    public void ingest(Path file) {
        TikaDocumentReader reader = new TikaDocumentReader(new FileSystemResource(file));
        List<Document> documents = reader.read();          // 读取
        List<Document> chunks = splitter.apply(documents); // 切块
        vectorStore.add(chunks);                           // 向量化并入库(add 自动算 embedding)
    }
}
