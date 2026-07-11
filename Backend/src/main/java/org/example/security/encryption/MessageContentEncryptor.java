package org.example.security.encryption;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class MessageContentEncryptor implements AttributeConverter<String, String> {

    private static MessageEncryptionUtil encryptionUtil;

    public static void initialize(String base64Key) {
        encryptionUtil = new MessageEncryptionUtil(base64Key);
    }

    @Override
    public String convertToDatabaseColumn(String attribute) {
        if (attribute == null) {
            return null;
        }
        return encryptionUtil.encrypt(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return encryptionUtil.decrypt(dbData);
    }
}
