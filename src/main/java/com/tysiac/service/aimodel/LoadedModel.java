package com.tysiac.service.aimodel;

import com.tysiac.agent.onnx.PolicyModel;
import com.tysiac.model.aimodel.AiModel;

// Model z bazy razem z wczytaną siecią.
public record LoadedModel(AiModel entity, PolicyModel policy) {
}
