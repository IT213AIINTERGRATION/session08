package com.rikkei.ss8.b2;

import com.rikkei.ss8.b2.config.ChunkingConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class ChunkingConfigTest {

    @Autowired
    private TokenTextSplitter primarySplitter;

    @Autowired
    @Qualifier("tokenTextSplitterTypeB")
    private TokenTextSplitter secondarySplitter;

    @Test
    @DisplayName("Both TokenTextSplitter Beans for Type A and Type B are successfully loaded into Spring Context")
    void testBeansLoaded() {
        assertNotNull(primarySplitter);
        assertNotNull(secondarySplitter);
    }
}
