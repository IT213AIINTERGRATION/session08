package com.rikkei.ss8.b1.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DocumentIngestionService {

    private static final Logger log = LoggerFactory.getLogger(DocumentIngestionService.class);

    private final VectorStore vectorStore;

    public DocumentIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<Document> ingestCrmDocument(Resource resource, String category) {
        log.info("Starting ETL Ingestion pipeline for CRM document: {}", resource.getFilename());
        try {
            // 1. Read Markdown document
            MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                    .withHorizontalRuleCreateDocument(true)
                    .build();
            MarkdownDocumentReader reader = new MarkdownDocumentReader(resource, config);
            List<Document> rawDocs = reader.get();
            log.info("Read {} raw document sections from {}", rawDocs.size(), resource.getFilename());

            // 2. TokenTextSplitter (chunkSize = 600, minChunkSizeChars = 120, maxTokens = 10000)
            TokenTextSplitter splitter = new TokenTextSplitter(600, 120, 10, 10000, true);
            List<Document> splitDocs = splitter.apply(rawDocs);
            log.info("Split into {} chunks using TokenTextSplitter (chunkSize=600, minChunkSizeChars=120)", splitDocs.size());

            // 3. Dynamic Metadata Enrichment
            List<Document> enrichedDocs = splitDocs.stream().map(doc -> {
                Map<String, Object> metadata = new HashMap<>(doc.getMetadata());
                metadata.put("category", category);
                metadata.put("source_file", resource.getFilename());
                metadata.put("ingested_at", System.currentTimeMillis());
                return new Document(doc.getId(), doc.getText(), metadata);
            }).toList();

            // 4. Save to Vector Store if active
            if (vectorStore != null) {
                vectorStore.accept(enrichedDocs);
                log.info("Successfully persisted {} documents into Supabase pgvector store.", enrichedDocs.size());
            }

            return enrichedDocs;

        } catch (Exception e) {
            log.error("ETL Ingestion failed for resource: {}", resource.getFilename(), e);
            throw new RuntimeException("ETL Document Ingestion Failure: " + e.getMessage(), e);
        }
    }
}
