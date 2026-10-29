package com.tysiac.agent.onnx;

import ai.onnxruntime.NodeInfo;
import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;
import ai.onnxruntime.TensorInfo;

import java.nio.file.Path;
import java.util.Map;

//Model polityki wczytany z pliku .onnx
public class OnnxPolicyModel implements PolicyModel {

    private final OrtEnvironment environment;
    private final OrtSession session;
    private final String inputName;
    private final int observationVersion;

    //Wczytuje plik .onnx do ONNX Runtime i rozpoznaje wersję obserwacji po rozmiarze wejścia sieci
    public OnnxPolicyModel(Path modelFile) {
        try {
            this.environment = OrtEnvironment.getEnvironment();
            this.session = environment.createSession(modelFile.toString(), new OrtSession.SessionOptions());
            Map.Entry<String, NodeInfo> input = session.getInputInfo().entrySet().iterator().next();
            this.inputName = input.getKey();
            long[] shape = ((TensorInfo) input.getValue().getInfo()).getShape();
            this.observationVersion = ObservationEncoder.versionForSize(shape[shape.length - 1]);
        } catch (OrtException e) {
            throw new IllegalStateException("Nie udało się wczytać modelu ONNX: " + modelFile, e);
        }
    }

    //Przepuszcza jedną obserwację przez sieć
    @Override
    public synchronized float[] logits(float[] observation) {
        try (OnnxTensor tensor = OnnxTensor.createTensor(environment, new float[][]{observation});
             OrtSession.Result result = session.run(Map.of(inputName, tensor))) {
            return ((float[][]) result.get(0).getValue())[0];
        } catch (OrtException e) {
            throw new IllegalStateException("Błąd inferencji modelu ONNX", e);
        }
    }

    @Override
    public int observationVersion() {
        return observationVersion;
    }

    @Override
    public void close() {
        try {
            session.close();
        } catch (OrtException e) {
            throw new IllegalStateException(e);
        }
    }
}
