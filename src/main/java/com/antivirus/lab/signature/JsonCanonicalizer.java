package com.antivirus.lab.signature;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Канонизация RFC 8785 (JCS)
 * Канонизация JSON по RFC 8785 (JCS): без пробелов, сортировка ключей, UTF-8.
 */
@Component
public class JsonCanonicalizer implements PayloadCanonicalizer {

    private final ObjectMapper mapper;

    public JsonCanonicalizer() {
        this.mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
    }

    @Override
    public byte[] canonicalize(Object payload) {
        try {
            JsonNode tree = mapper.valueToTree(payload);
            String canonical = canonicalizeNode(tree);
            return canonical.getBytes(StandardCharsets.UTF_8);
        } catch (SignatureException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new SignatureCryptoException("Failed to canonicalize payload", ex);
        }
    }

    String canonicalizeNode(JsonNode node) {
        if (node == null || node.isNull()) {
            return "null";
        }
        if (node.isBoolean()) {
            return node.booleanValue() ? "true" : "false";
        }
        if (node.isNumber()) {
            return canonicalizeNumber(node);
        }
        if (node.isTextual()) {
            return "\"" + escapeString(node.textValue()) + "\"";
        }
        if (node.isArray()) {
            return canonicalizeArray(node);
        }
        if (node.isObject()) {
            return canonicalizeObject(node);
        }
        throw new SignatureCryptoException("Unsupported JSON node type: " + node.getNodeType());
    }

    private String canonicalizeArray(JsonNode array) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < array.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(canonicalizeNode(array.get(i)));
        }
        sb.append(']');
        return sb.toString();
    }

    private String canonicalizeObject(JsonNode object) {
        List<String> names = new ArrayList<>();
        Iterator<Map.Entry<String, JsonNode>> fields = object.fields();
        while (fields.hasNext()) {
            names.add(fields.next().getKey());
        }
        Collections.sort(names);

        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            String name = names.get(i);
            sb.append('"').append(escapeString(name)).append("\":");
            sb.append(canonicalizeNode(object.get(name)));
        }
        sb.append('}');
        return sb.toString();
    }

    private String canonicalizeNumber(JsonNode node) {
        if (node.isFloatingPointNumber()) {
            double value = node.asDouble();
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new SignatureCryptoException("NaN and Infinity are not allowed in canonical JSON");
            }
        }
        BigDecimal value = node.decimalValue();
        if (value.scale() <= 0 || value.stripTrailingZeros().scale() <= 0) {
            try {
                long asLong = value.longValueExact();
                return Long.toString(asLong);
            } catch (ArithmeticException ignored) {
                // fall through to plain decimal
            }
        }
        String plain = value.stripTrailingZeros().toPlainString();
        if (plain.equals("-0")) {
            return "0";
        }
        return plain;
    }

    static String escapeString(String value) {
        StringBuilder sb = new StringBuilder(value.length() + 8);
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (ch < 0x20) {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else if (Character.isSurrogate(ch)) {
                        throw new SignatureCryptoException("Lone surrogate in JSON string");
                    } else {
                        sb.append(ch);
                    }
                }
            }
        }
        return sb.toString();
    }
}
