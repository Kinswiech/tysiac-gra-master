package com.tysiac.service.agent;

import com.tysiac.agent.GameAgent;
import com.tysiac.model.aimodel.AiModel;

// Utworzony przeciwnik: agent, jego nazwa wyświetlana graczowi i model ONNX, którym gra.
public record AgentSelection(GameAgent agent, String displayName, AiModel model) {
}
