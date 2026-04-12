package com.ahicode.AsyncTaskExecutor.unit.other;

import com.ahicode.AsyncTaskExecutor.config.security.JwtKeyProvider;
import io.jsonwebtoken.io.DecodingException;
import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.Key;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class JwtKeyProviderTest {

    private JwtKeyProvider keyProvider;

    @BeforeEach
    void setup() {
        keyProvider = new JwtKeyProvider();
    }

    @Test
    void getSignKey_shouldReturnValidKeyWhenSecretKeyIsValidBase64AndLongEnough() {
        String secretKey = "dGVzdFNlY3JldEtleVRlc3RTZWNyZXRLZXlUZXN0ZXN0ZXN0ZXN0ZXN0ZXN0ZXN";

        Key signKey = keyProvider.getSignKey(secretKey);

        assertThat(signKey).isNotNull();
        assertThat(signKey.getEncoded()).isNotEmpty();
        assertThat(signKey.getAlgorithm()).isEqualTo("HmacSHA256");
    }

    @Test
    void getSignKey_shouldThrowWeakKeyExceptionWhenSecretKeyIsTooShortAfterDecoding() {
        String shortBase64Key = "dGVzdA==";

        assertThatThrownBy(() -> keyProvider.getSignKey(shortBase64Key))
                .isInstanceOf(WeakKeyException.class);
    }

    @Test
    void getSignKey_shouldThrowExceptionWhenSecretKeyIsNull() {
        assertThatThrownBy(() -> keyProvider.getSignKey(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getSignKey_shouldThrowWeakKeyExceptionWhenSecretKeyIsEmpty() {
        assertThatThrownBy(() -> keyProvider.getSignKey(""))
                .isInstanceOf(WeakKeyException.class);
    }

    @Test
    void getSignKey_shouldThrowErrorWithInvalidBase64SecretKey() {
        String invalidBase64SecretKey = "dGVzdF lY3JldEtleVRlc3%TZWNyZXRLZ*lUZXN0Z&N0ZXN0!XN0ZXN0Z#N0ZXN";

        assertThatThrownBy(() -> keyProvider.getSignKey(invalidBase64SecretKey))
                .isInstanceOf(DecodingException.class);
    }
}
