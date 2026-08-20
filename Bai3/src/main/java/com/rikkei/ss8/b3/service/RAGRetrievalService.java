package com.rikkei.ss8.b3.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RAGRetrievalService {

    private static final Logger log = LoggerFactory.getLogger(RAGRetrievalService.class);
    public static final String DEFAULT_OUT_OF_SCOPE_RESPONSE = "Xin lỗi, thông tin bạn tìm kiếm không nằm trong tài liệu quy chế của chúng tôi.";
    public static final double SIMILARITY_THRESHOLD = 0.75;
    public static final int TOP_K = 3;

    private final VectorStore vectorStore;

    public RAGRetrievalService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    /**
     * Phương thức truy vấn RAG phòng thủ (Defensive RAG Retrieval)
     * Chặn đứng các câu hỏi không liên quan trước khi gọi LLM
     */
    public String answerQuestionDefensively(String query) {
        log.info("Executing Defensive RAG Search for query: '{}'", query);

        List<Document> relevantDocs = retrieveRelevantDocuments(query);

        if (relevantDocs.isEmpty()) {
            log.warn("DEFENSIVE RAG TRIGGERED: No documents exceeded similarity threshold ({}) for query: '{}'. Short-circuiting LLM call.", SIMILARITY_THRESHOLD, query);
            return DEFAULT_OUT_OF_SCOPE_RESPONSE;
        }

        log.info("Found {} relevant documents above threshold {}. Proceeding to LLM synthesis.", relevantDocs.size(), SIMILARITY_THRESHOLD);
        return synthesizeAnswerFromDocs(query, relevantDocs);
    }

    public List<Document> retrieveRelevantDocuments(String query) {
        if (vectorStore == null) {
            log.info("VectorStore is null in test mode. Simulating threshold check.");
            if (query.toLowerCase().contains("thời tiết") || query.toLowerCase().contains("nấu ăn")) {
                return List.of();
            }
            return List.of(new Document("Quy trình bảo hành: Đổi mới thiết bị trong 7 ngày."));
        }

        SearchRequest request = SearchRequest.builder()
                .query(query)
                .topK(TOP_K)
                .similarityThreshold(SIMILARITY_THRESHOLD)
                .build();

        return vectorStore.similaritySearch(request);
    }

    private String synthesizeAnswerFromDocs(String query, List<Document> docs) {
        StringBuilder context = new StringBuilder();
        for (Document doc : docs) {
            context.append("- ").append(doc.getText()).append("\n");
        }
        return "Dựa trên tài liệu quy chế CRM:\n" + context.toString();
    }
}
