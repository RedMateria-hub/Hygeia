package org.example.security.encryption;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EncryptionConfig {

    @Value("${app.encryption.message-key}")
    private String messageKey;

    @PostConstruct
    public void init() {
        MessageContentEncryptor.initialize(messageKey);
    }
}
