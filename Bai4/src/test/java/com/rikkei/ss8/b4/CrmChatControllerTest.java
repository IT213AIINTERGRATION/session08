package com.rikkei.ss8.b4;

import com.rikkei.ss8.b4.controller.CrmChatController;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CrmChatControllerTest {

    @Test
    @DisplayName("CrmChatController returns bad request when query parameter is empty")
    void testEmptyQuery() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        ChatClient chatClient = mock(ChatClient.class);
        when(builder.defaultSystem(anyString())).thenReturn(builder);
        when(builder.build()).thenReturn(chatClient);

        CrmChatController controller = new CrmChatController(builder, null);

        ResponseEntity<Map<String, Object>> response = controller.chatWithCrmAdvisor(Map.of("query", ""));
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    @DisplayName("CrmChatController handles valid chat request with fallback mode when LLM key is absent")
    void testValidChatRequest() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        ChatClient chatClient = mock(ChatClient.class);
        when(builder.defaultSystem(anyString())).thenReturn(builder);
        when(builder.build()).thenReturn(chatClient);

        CrmChatController controller = new CrmChatController(builder, null);

        ResponseEntity<Map<String, Object>> response = controller.chatWithCrmAdvisor(Map.of("query", "Quy trình đổi máy?"));
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("FALLBACK", response.getBody().get("status"));
    }
}
