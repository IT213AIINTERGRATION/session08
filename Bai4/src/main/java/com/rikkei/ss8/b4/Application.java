package com.rikkei.ss8.b4;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        System.out.println("=================================================");
        System.out.println("   CRM CHAT API WITH QUESTION_ANSWER_ADVISOR - BÀI 4 (SS8)");
        System.out.println("   Endpoint POST: http://localhost:8080/api/v1/crm/chat");
        System.out.println("=================================================");
    }
}
