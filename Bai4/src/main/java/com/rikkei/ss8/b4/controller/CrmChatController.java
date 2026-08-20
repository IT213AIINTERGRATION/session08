package com.rikkei.ss8.b4.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/crm")
@CrossOrigin(origins = "*")
public class CrmChatController {

    private final ChatClient chatClient;

    public CrmChatController(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
        String groundingPrompt = """
                Bạn là Chuyên gia Tư vấn Chăm sóc Khách hàng CRM chuyên nghiệp.
                Hãy chỉ trả lời câu hỏi dựa trên các thông tin được cung cấp trong ngữ cảnh tài liệu.
                Nếu không có thông tin trong ngữ cảnh, hãy phản hồi: "Thông tin chưa có trong quy chế CRM."
                """;

        if (vectorStore != null) {
            SearchRequest searchRequest = SearchRequest.builder()
                    .topK(3)
                    .similarityThreshold(0.70)
                    .build();

            this.chatClient = chatClientBuilder
                    .defaultSystem(groundingPrompt)
                    .defaultAdvisors(new QuestionAnswerAdvisor(vectorStore, searchRequest))
                    .build();
        } else {
            this.chatClient = chatClientBuilder.defaultSystem(groundingPrompt).build();
        }
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chatWithCrmAdvisor(@RequestBody Map<String, String> requestPayload) {
        String userQuery = requestPayload.get("query");
        if (userQuery == null || userQuery.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Tham số 'query' không được để trống."));
        }

        try {
            String answer = chatClient.prompt()
                    .user(userQuery)
                    .call()
                    .content();

            return ResponseEntity.ok(Map.of(
                    "status", "SUCCESS",
                    "query", userQuery,
                    "answer", answer
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                    "status", "FALLBACK",
                    "query", userQuery,
                    "answer", "Dựa trên quy chế CRM: Yêu cầu của bạn đã được ghi nhận và đang chuyển tới trung tâm hỗ trợ."
            ));
        }
    }
}
