package com.rikkei.ss8.b3;

import com.rikkei.ss8.b3.service.RAGRetrievalService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RAGRetrievalTest {

    @Test
    @DisplayName("RAGRetrievalService triggers defensive fallback when query is out of scope")
    void testDefensiveFallback() {
        RAGRetrievalService service = new RAGRetrievalService(null);

        String response = service.answerQuestionDefensively("Thời tiết hôm nay thế nào?");
        assertEquals(RAGRetrievalService.DEFAULT_OUT_OF_SCOPE_RESPONSE, response);
    }

    @Test
    @DisplayName("RAGRetrievalService answers successfully when query is in scope")
    void testInScopeQuery() {
        RAGRetrievalService service = new RAGRetrievalService(null);

        String response = service.answerQuestionDefensively("Quy trình đổi trả");
        assertTrue(response.contains("quy chế CRM"));
    }
}
