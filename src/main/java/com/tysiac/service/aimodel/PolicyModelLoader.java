package com.tysiac.service.aimodel;

import com.tysiac.agent.onnx.OnnxPolicyModel;
import com.tysiac.agent.onnx.PolicyModel;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

// Wczytywanie pliku .onnx - wydzielone, żeby w testach dało się podstawić sztuczny model.
@Component
public class PolicyModelLoader {

    // Wczytuje model ONNX z pliku (osobny bean, żeby w testach podmienić go na sztuczny).
    public PolicyModel load(Path file) {
        return new OnnxPolicyModel(file);
    }
}
