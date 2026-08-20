package com.rikkei.ss8.b1;

import com.rikkei.ss8.b1.service.DocumentIngestionService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.io.ByteArrayResource;

import java.nio.charset.StandardCharsets;

@SpringBootApplication
public class Application implements CommandLineRunner {

    private final DocumentIngestionService ingestionService;

    public Application(DocumentIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=================================================");
        System.out.println("   ETL PIPELINE SUPABASE PGVECTOR - BÀI 1 (SS8)");
        System.out.println("=================================================");

        String markdownContent = """
                # QUY TRÌNH HỖ TRỢ BẢO HÀNH CRM
                ---
                ## Điều 1: Đổi trả thiết bị
                Khách hàng đăng ký yêu cầu đổi trả trên hệ thống CRM trong 7 ngày được miễn phí 100%.
                ---
                ## Điều 2: Hoàn tiền dịch vụ
                Yêu cầu hoàn tiền được xử lý qua cổng thanh toán ngân hàng trong 3 ngày làm việc.
                """;

        ByteArrayResource resource = new ByteArrayResource(markdownContent.getBytes(StandardCharsets.UTF_8)) {
            @Override
            public String getFilename() {
                return "quy_trinh_crm_demo.md";
            }
        };

        ingestionService.ingestCrmDocument(resource, "BAO_HANH");
        System.out.println("=================================================");
    }
}
