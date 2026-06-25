package cl.rednorte.authservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class RecaptchaService {

    private static final String VERIFY_URL = "https://www.google.com/recaptcha/api/siteverify";

    private final RestTemplate restTemplate;
    private final String secretKey;

    public RecaptchaService(@Value("${rednorte.recaptcha.secret-key:}") String secretKey) {
        this.restTemplate = new RestTemplate();
        this.secretKey = secretKey;
    }

    public boolean validarToken(String token) {
        if (!StringUtils.hasText(token) || !StringUtils.hasText(secretKey)) {
            return false;
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("secret", secretKey);
        body.add("response", token);

        try {
            RecaptchaResponse response = restTemplate.postForObject(
                    VERIFY_URL,
                    new HttpEntity<>(body, headers),
                    RecaptchaResponse.class
            );

            return response != null && response.success();
        } catch (RestClientException ex) {
            return false;
        }
    }

    private record RecaptchaResponse(boolean success) {
    }
}
