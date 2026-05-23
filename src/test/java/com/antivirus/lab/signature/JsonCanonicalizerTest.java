package com.antivirus.lab.signature;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonCanonicalizerTest {

    private final JsonCanonicalizer canonicalizer = new JsonCanonicalizer();

    @Test
    void sortsObjectKeysDeterministically() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("z", 1);
        payload.put("a", 2);
        String json = new String(canonicalizer.canonicalize(payload), StandardCharsets.UTF_8);
        assertEquals("{\"a\":2,\"z\":1}", json);
    }

    @Test
    void samePayloadProducesSameBytes() {
        Map<String, Object> first = Map.of("deviceId", "device-001", "userId", 3L);
        Map<String, Object> second = Map.of("userId", 3L, "deviceId", "device-001");
        byte[] a = canonicalizer.canonicalize(first);
        byte[] b = canonicalizer.canonicalize(second);
        assertEquals(new String(a, StandardCharsets.UTF_8), new String(b, StandardCharsets.UTF_8));
    }

    @Test
    void escapesControlCharactersInStrings() {
        Map<String, Object> payload = Map.of("text", "a\nb");
        String json = new String(canonicalizer.canonicalize(payload), StandardCharsets.UTF_8);
        assertEquals("{\"text\":\"a\\nb\"}", json);
    }
}
