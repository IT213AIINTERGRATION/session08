package com.rikkei.ss8.b1;

import com.rikkei.ss8.b1.service.DocumentIngestionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;

import org.springframework.core.io.ByteArrayResource;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DocumentIngestionTest {

    @Test
    @DisplayName("DocumentIngestionService correctly ingests markdown document and attaches metadata")
    void testIngestMarkdownDocument() {
        DocumentIngestionService service = new DocumentIngestionService(null);

        String markdownContent = """
                # CHÍNH SÁCH BẢO HÀNH THIẾT BỊ
                Khách hàng mua sản phẩm trong vòng 7 ngày đầu tiên nếu bị sự cố vỡ sọc màn hình do lỗi nhà sản xuất sẽ được đổi mới 100%.
                """;

        ByteArrayResource resource = new ByteArrayResource(markdownContent.getBytes(StandardCharsets.UTF_8)) {
            @Override
            public String getFilename() {
                return "test_doc.md";
            }
        };

        List<Document> docs = service.ingestCrmDocument(resource, "BAO_HANH");

        assertNotNull(docs);
        assertFalse(docs.isEmpty());
        assertEquals("BAO_HANH", docs.get(0).getMetadata().get("category"));
        assertEquals("test_doc.md", docs.get(0).getMetadata().get("source_file"));
    }
}
