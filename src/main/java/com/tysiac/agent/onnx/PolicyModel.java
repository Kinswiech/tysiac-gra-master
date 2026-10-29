package com.tysiac.agent.onnx;

public interface PolicyModel extends AutoCloseable {

    float[] logits(float[] observation);
    int observationVersion();

    @Override
    default void close() {
    }
}
