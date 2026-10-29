package com.tysiac.service.agent;

import com.tysiac.agent.onnx.PolicyModel;
import com.tysiac.model.aimodel.AiModel;
import com.tysiac.service.aimodel.AiModelService;
import com.tysiac.service.aimodel.LoadedModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AgentFactoryTest {

    private final AiModelService aiModelService = mock(AiModelService.class);
    private final AgentFactory factory = new AgentFactory(aiModelService);

    @Test
    @DisplayName("Przeciwnikiem jest agent PPO z aktywnego modelu ONNX")
    void usesActiveModel() {
        AiModel entity = new AiModel("tuned_v2_long", "tuned_v2_long.onnx", 2, null);
        PolicyModel policy = mock(PolicyModel.class);
        when(policy.observationVersion()).thenReturn(2);
        when(aiModelService.activeModel()).thenReturn(Optional.of(new LoadedModel(entity, policy)));

        AgentSelection selection = factory.create();

        assertThat(selection.displayName()).contains("PPO").contains("tuned_v2_long");
        assertThat(selection.model()).isSameAs(entity);
    }

    @Test
    @DisplayName("Bez pliku modelu partia nie upada - agent gra regułami heurystycznymi")
    void fallsBackToHeuristic() {
        when(aiModelService.activeModel()).thenReturn(Optional.empty());

        AgentSelection selection = factory.create();

        assertThat(selection.agent().getName()).isEqualTo("Heuristic");
        assertThat(selection.displayName()).contains("brak modelu");
        assertThat(selection.model()).isNull();
    }
}
