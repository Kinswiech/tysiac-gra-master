package com.tysiac.service.aimodel;

import com.tysiac.agent.onnx.PolicyModel;
import com.tysiac.config.AgentProperties;
import com.tysiac.model.aimodel.AiModel;
import com.tysiac.repository.aimodel.AiModelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

// Rejestr modeli agenta. Przy starcie aplikacji skanuje katalog z plikami .onnx i dopisuje nowe modele do bazy.
@Slf4j
@Service
@RequiredArgsConstructor
public class AiModelService {

    private static final String EXTENSION = ".onnx";
    private static final Map<String, String> DESCRIPTIONS = Map.of(
            "tuned_v2_long", "PPO bez pretrainingu, 8 mln kroków - model końcowy (58% wygranych rozdań vs heurystyczny)",
            "bc_ppo_v2_long", "Behavioral cloning + PPO, 6 mln kroków (58% vs heurystyczny)",
            "tuned_v2_mix", "PPO trenowane z mieszanką przeciwników, 6 mln kroków (58% vs heurystyczny)");

    private final AiModelRepository repository;
    private final AgentProperties properties;
    private final PolicyModelLoader loader;
    private final Map<String, PolicyModel> cache = new ConcurrentHashMap<>();

    // Po starcie aplikacji: rejestruje w bazie nowe pliki .onnx z katalogu models/ i ustawia jako aktywny model z
    // konfiguracji (tysiac.agent.default-model).
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void syncModelsFromDisk() {
        Path dir = Path.of(properties.modelsDir());
        if (!Files.isDirectory(dir)) {
            log.warn("Brak katalogu z modelami {} - agent zagra regułami heurystycznymi", dir.toAbsolutePath());
            return;
        }
        try (Stream<Path> files = Files.list(dir)) {
            files.filter(f -> f.getFileName().toString().endsWith(EXTENSION)).sorted().forEach(this::register);
        } catch (IOException e) {
            log.warn("Nie udało się odczytać katalogu z modelami: {}", e.getMessage());
        }
        // aktywny jest dokładnie jeden model: domyślny z konfiguracji (albo pierwszy dostępny)
        repository.findByName(properties.defaultModel())
                .or(() -> repository.findAllByOrderByNameAsc().stream().findFirst())
                .ifPresent(chosen -> repository.findAllByOrderByNameAsc()
                        .forEach(model -> model.setActive(model.getName().equals(chosen.getName()))));
    }

    private void register(Path file) {
        String fileName = file.getFileName().toString();
        String name = fileName.substring(0, fileName.length() - EXTENSION.length());
        if (repository.findByName(name).isPresent()) {
            return;
        }
        try {
            PolicyModel policy = policy(fileName);
            repository.save(new AiModel(name, fileName, policy.observationVersion(), DESCRIPTIONS.get(name)));
            log.info("Zarejestrowano model agenta {} (obserwacja v{})", name, policy.observationVersion());
        } catch (RuntimeException e) {
            log.warn("Pominięto model {}: {}", fileName, e.getMessage());
        }
    }

    // Aktywny model z wczytaną siecią albo pusty, jeśli nie ma modelu lub pliku nie da się wczytać.
    @Transactional(readOnly = true)
    public Optional<LoadedModel> activeModel() {
        return repository.findFirstByActiveTrue().flatMap(this::load);
    }

    private Optional<LoadedModel> load(AiModel model) {
        try {
            return Optional.of(new LoadedModel(model, policy(model.getFileName())));
        } catch (RuntimeException e) {
            log.warn("Nie udało się wczytać modelu {}: {}", model.getName(), e.getMessage());
            return Optional.empty();
        }
    }

    private PolicyModel policy(String fileName) {
        return cache.computeIfAbsent(fileName, f -> loader.load(Path.of(properties.modelsDir()).resolve(f)));
    }
}
