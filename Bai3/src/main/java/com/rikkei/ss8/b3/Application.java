package com.rikkei.ss8.b3;

import com.rikkei.ss8.b3.service.RAGRetrievalService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application implements CommandLineRunner {

    private final RAGRetrievalService service;

    public Application(RAGRetrievalService service) {
        this.service = service;
    }

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=================================================");
        System.out.println("   DEFENSIVE RAG RETRIEVAL SERVICE - BÀI 3 (SS8)");
        System.out.println("=================================================");

        String queryInScope = "Quy trình đổi mới máy bị sọc màn hình như thế nào?";
        System.out.println("Query 1 (Hợp lệ): " + service.answerQuestionDefensively(queryInScope));

        String queryOutOfScope = "Hôm nay thời tiết Hà Nội bao nhiêu độ?";
        System.out.println("Query 2 (Ngoài phạm vi): " + service.answerQuestionDefensively(queryOutOfScope));

        System.out.println("=================================================");
    }
}
