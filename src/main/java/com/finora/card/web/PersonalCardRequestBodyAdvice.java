package com.finora.card.web;

import com.finora.card.CardSensitiveValueRules;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.Locale;
import java.util.Set;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@ControllerAdvice(assignableTypes = PersonalCardController.class)
public class PersonalCardRequestBodyAdvice extends RequestBodyAdviceAdapter {

    private static final Set<String> ALLOWED_FIELDS = Set.of(
            "name", "type", "lastFourDigits", "expirationDate", "closingDay", "dueDay", "creditLimit");

    private static final Set<String> FORBIDDEN_CREDENTIAL_FIELDS = Set.of(
            "pan", "cvv", "cvc", "pin", "cardnumber", "card_number", "primaryaccountnumber", "number");

    private final ObjectMapper objectMapper;

    public PersonalCardRequestBodyAdvice(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supports(
            MethodParameter methodParameter,
            Type targetType,
            Class<? extends HttpMessageConverter<?>> converterType) {
        return UpsertPersonalCardRequest.class.equals(methodParameter.getParameterType());
    }

    @Override
    public HttpInputMessage beforeBodyRead(
            HttpInputMessage input,
            MethodParameter parameter,
            Type targetType,
            Class<? extends HttpMessageConverter<?>> converterType)
            throws IOException {
        byte[] body = input.getBody().readAllBytes();
        rejectCredentialOrUnknownFields(body);
        return new CachedBodyHttpInputMessage(input.getHeaders(), body);
    }

    private void rejectCredentialOrUnknownFields(byte[] body) throws IOException {
        if (body.length == 0) {
            return;
        }
        JsonNode root = objectMapper.readTree(body);
        if (!root.isObject()) {
            return;
        }
        for (String field : root.propertyNames()) {
            String normalized = field.toLowerCase(Locale.ROOT);
            if (FORBIDDEN_CREDENTIAL_FIELDS.contains(normalized)) {
                throw new IllegalArgumentException("Card credentials are not accepted");
            }
            if (!ALLOWED_FIELDS.contains(field)) {
                throw new IllegalArgumentException("Unsupported request property");
            }
        }
        rejectPanLikeStringValues(root);
    }

    private static void rejectPanLikeStringValues(JsonNode root) {
        JsonNode name = root.get("name");
        if (name != null && name.isString() && CardSensitiveValueRules.containsPanLikeDigitRun(name.asString())) {
            throw new IllegalArgumentException("Card credentials are not accepted");
        }
    }

    private static final class CachedBodyHttpInputMessage implements HttpInputMessage {

        private final HttpHeaders headers;
        private final byte[] body;

        private CachedBodyHttpInputMessage(HttpHeaders headers, byte[] body) {
            this.headers = headers;
            this.body = body;
        }

        @Override
        public InputStream getBody() {
            return new ByteArrayInputStream(body);
        }

        @Override
        public HttpHeaders getHeaders() {
            return headers;
        }
    }
}