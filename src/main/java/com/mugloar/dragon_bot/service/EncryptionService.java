package com.mugloar.dragon_bot.service;

import com.mugloar.dragon_bot.model.Ad;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class EncryptionService {

    private static final Logger log = LoggerFactory.getLogger(EncryptionService.class);

    public Ad decrypt(Ad ad) {

        if (ad.getEncrypted() == null) {
            return ad;
        }

        log.debug("Decrypting ad {}", ad.getAdId());

        ad.setAdId(decode(ad.getAdId()));

        if (looksLikeBase64(ad.getMessage())) {
            ad.setMessage(decode(ad.getMessage()));
        }

        if (looksLikeBase64(ad.getProbability())) {
            ad.setProbability(decode(ad.getProbability()));
        }

        return ad;
    }

    private boolean looksLikeBase64(String value) {

        return value != null
                && value.matches("^[A-Za-z0-9+/=]+$")
                && value.length() % 4 == 0;
    }

    private String decode(String value) {
        return new String(
                Base64.getDecoder().decode(value),
                StandardCharsets.UTF_8
        );
    }
}
