package com.tysiac.agent.onnx;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Model ONNX uruchomiony przez ONNX Runtime w Javie daje te same logity i te same decyzje co sieć polityki w
// Pythonie (dane: compat/model_tuned_v2_long.txt, stany z prawdziwych rozdań).
class OnnxPolicyModelTest {

    private static final Path MODEL = Path.of("models", "tuned_v2_long.onnx");

    @Test
    @DisplayName("ONNX Runtime w Javie odtwarza logity i decyzje modelu z Pythona")
    void matchesPythonPolicy() throws IOException {
        InputStream stream = getClass().getResourceAsStream("/compat/model_tuned_v2_long.txt");
        assertNotNull(stream);
        int states = 0;
        try (OnnxPolicyModel model = new OnnxPolicyModel(MODEL);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            assertEquals(2, model.observationVersion());
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("#") || line.isBlank()) {
                    continue;
                }
                String[] t = line.split(" ");
                float[] obs = floats(t[0]);
                String mask = t[1];
                float[] expected = floats(t[2]);
                int expectedAction = Integer.parseInt(t[3]);

                float[] logits = model.logits(obs);
                for (int i = 0; i < expected.length; i++) {
                    assertEquals(expected[i], logits[i], 1e-3f, "logit " + i);
                }
                int best = -1;
                for (int i = 0; i < logits.length; i++) {
                    if (mask.charAt(i) == '1' && (best < 0 || logits[i] > logits[best])) {
                        best = i;
                    }
                }
                assertEquals(expectedAction, best, "akcja modelu");
                states++;
            }
        }
        assertTrue(states > 100);
    }

    private static float[] floats(String csv) {
        String[] parts = csv.split(",");
        float[] result = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Float.parseFloat(parts[i]);
        }
        return result;
    }
}
