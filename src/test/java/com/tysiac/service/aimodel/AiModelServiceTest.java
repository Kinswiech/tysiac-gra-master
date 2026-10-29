package com.tysiac.service.aimodel;

import com.tysiac.agent.onnx.PolicyModel;
import com.tysiac.config.AgentProperties;
import com.tysiac.model.aimodel.AiModel;
import com.tysiac.repository.aimodel.AiModelRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiModelServiceTest {

    @TempDir
    Path modelsDir;

    private final AiModelRepository repository = mock(AiModelRepository.class);
    private final PolicyModelLoader loader = mock(PolicyModelLoader.class);

    private AiModelService service() {
        return new AiModelService(repository,
                new AgentProperties(modelsDir.toString(), "tuned_v2_long"), loader);
    }

    private static PolicyModel fakePolicy(int version) {
        return new PolicyModel() {
            @Override
            public float[] logits(float[] observation) {
                return new float[24];
            }

            @Override
            public int observationVersion() {
                return version;
            }
        };
    }

    @Test
    @DisplayName("Przy starcie rejestruje nowe pliki .onnx i aktywuje model domyślny")
    void registersModelsFromDisk() throws IOException {
        Files.createFile(modelsDir.resolve("tuned_v2_long.onnx"));
        Files.createFile(modelsDir.resolve("notatki.txt"));
        AiModel saved = new AiModel("tuned_v2_long", "tuned_v2_long.onnx", 2, null);
        when(loader.load(any())).thenReturn(fakePolicy(2));
        when(repository.findByName("tuned_v2_long")).thenReturn(Optional.empty(), Optional.of(saved));
        when(repository.findAllByOrderByNameAsc()).thenReturn(List.of(saved));

        service().syncModelsFromDisk();

        verify(repository).save(any(AiModel.class));
        assertThat(saved.isActive()).isTrue();
    }

    @Test
    @DisplayName("Uszkodzony plik modelu jest pomijany, aplikacja działa dalej")
    void skipsBrokenModel() throws IOException {
        Files.createFile(modelsDir.resolve("zepsuty.onnx"));
        when(repository.findByName("zepsuty")).thenReturn(Optional.empty());
        when(loader.load(any())).thenThrow(new IllegalStateException("zły plik"));

        service().syncModelsFromDisk();

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Aktywny jest dokładnie jeden model - ten z konfiguracji")
    void activatesOnlyDefaultModel() throws IOException {
        Files.createFile(modelsDir.resolve("tuned_v2_long.onnx"));
        AiModel chosen = new AiModel("tuned_v2_long", "tuned_v2_long.onnx", 2, null);
        AiModel other = new AiModel("bc_ppo_v2_long", "bc_ppo_v2_long.onnx", 2, null);
        other.setActive(true);
        when(repository.findByName("tuned_v2_long")).thenReturn(Optional.of(chosen));
        when(repository.findAllByOrderByNameAsc()).thenReturn(List.of(other, chosen));

        service().syncModelsFromDisk();

        assertThat(chosen.isActive()).isTrue();
        assertThat(other.isActive()).isFalse();
    }
}
