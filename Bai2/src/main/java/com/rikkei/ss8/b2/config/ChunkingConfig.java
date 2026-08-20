package com.rikkei.ss8.b2.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class ChunkingConfig {

    private static final Logger log = LoggerFactory.getLogger(ChunkingConfig.class);

    @Bean
    @Primary
    public TokenTextSplitter tokenTextSplitterTypeA() {
        log.info("Registering Bean [tokenTextSplitterTypeA]: chunkSize=600, minChunkSizeChars=150 for Step-by-step Document Type A");
        return new TokenTextSplitter(600, 150, 10, 10000, true);
    }

    @Bean(name = "tokenTextSplitterTypeB")
    public TokenTextSplitter tokenTextSplitterTypeB() {
        log.info("Registering Bean [tokenTextSplitterTypeB]: chunkSize=400, minChunkSizeChars=80 for Hierarchical Markdown Type B");
        return new TokenTextSplitter(400, 80, 5, 10000, true);
    }
}
