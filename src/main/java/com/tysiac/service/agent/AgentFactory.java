package com.tysiac.service.agent;

import com.tysiac.agent.AuctionHeuristic;
import com.tysiac.agent.GameAgent;
import com.tysiac.agent.HeuristicCardPlayer;
import com.tysiac.agent.onnx.OnnxCardPlayer;
import com.tysiac.service.aimodel.AiModelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

// Tworzy przeciwnika gracza: agenta PPO z wytrenowanego modelu ONNX. Licytację prowadzi heurystyka (tak jak
// podczas treningu), rozgrywkę kartami - sieć polityki.
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentFactory {

    private final AiModelService aiModelService;

    // Tworzy przeciwnika do nowej partii: agent PPO z aktywnego modelu albo heurystyka, gdy modelu brak.
    public AgentSelection create() {
        AuctionHeuristic auction = AuctionHeuristic.withBlindMusik(new SecureRandom());
        return aiModelService.activeModel()
                .map(loaded -> new AgentSelection(
                        new GameAgent(auction, new OnnxCardPlayer(loaded.policy(), loaded.entity().getName(), true)),
                        "Agent PPO (" + loaded.entity().getName() + ")", loaded.entity()))
                .orElseGet(() -> {
                    log.warn("Brak modelu ONNX - agent gra regułami heurystycznymi");
                    return new AgentSelection(new GameAgent(auction, new HeuristicCardPlayer()),
                            "Agent heurystyczny (brak modelu ONNX)", null);
                });
    }
}
