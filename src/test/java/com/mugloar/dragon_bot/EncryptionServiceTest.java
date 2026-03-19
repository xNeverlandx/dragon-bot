package com.mugloar.dragon_bot;

import com.mugloar.dragon_bot.model.Ad;
import com.mugloar.dragon_bot.service.EncryptionService;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

public class EncryptionServiceTest {

    private final EncryptionService service = new EncryptionService();

    @Test
    void decryptDecodesBase64Fields() {
        Ad ad = new Ad();
        ad.setEncrypted(1);
        ad.setAdId(Base64.getEncoder().encodeToString("abc".getBytes(StandardCharsets.UTF_8)));
        ad.setMessage(Base64.getEncoder().encodeToString("msg".getBytes(StandardCharsets.UTF_8)));
        ad.setProbability(Base64.getEncoder().encodeToString("risk".getBytes(StandardCharsets.UTF_8)));

        Ad result = service.decrypt(ad);

        assertThat(result.getAdId()).isEqualTo("abc");
        assertThat(result.getMessage()).isEqualTo("msg");
        assertThat(result.getProbability()).isEqualTo("risk");
    }

    @Test
    void decryptSkipsWhenFlagNotSet() {
        Ad ad = new Ad();
        ad.setEncrypted(null);
        ad.setMessage("plain");

        assertThat(service.decrypt(ad).getMessage()).isEqualTo("plain");
    }

    @Test
    void decryptDecodesOnlyAdIdWhenOthersPlain() {
        Ad ad = new Ad();
        ad.setEncrypted(1);
        ad.setAdId(Base64.getEncoder().encodeToString("id123".getBytes(StandardCharsets.UTF_8)));
        ad.setMessage("plain message");

        Ad result = service.decrypt(ad);

        assertThat(result.getAdId()).isEqualTo("id123");
        assertThat(result.getMessage()).isEqualTo("plain message");
    }
}
