package com.rikkei.ss8.b2;

import com.rikkei.ss8.b2.config.ChunkingConfig;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class Application implements CommandLineRunner {

    private final ApplicationContext context;

    public Application(ApplicationContext context) {
        this.context = context;
    }

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=================================================");
        System.out.println("   CHUNKING STRATEGY BEAN REGISTRATION - BÀI 2 (SS8)");
        System.out.println("=================================================");

        String[] beanNames = context.getBeanNamesForType(org.springframework.ai.transformer.splitter.TokenTextSplitter.class);
        System.out.println("Registered TextSplitter Beans count: " + beanNames.length);
        for (String beanName : beanNames) {
            System.out.println(" - Registered Bean Name: " + beanName);
        }

        System.out.println("=================================================");
    }
}
