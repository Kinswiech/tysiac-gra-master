package com.tysiac.model.match;

import com.tysiac.model.match.dto.MatchSummaryDto;
import org.springframework.stereotype.Component;

//Encja partii, wiersz listy "Ostatnie partie"
@Component
public class MatchMapper {

    //Encja partii, DTO z wynikiem, zwycięzcą i datami
    public MatchSummaryDto toSummary(GameMatch match) {
        return new MatchSummaryDto(match.getId(), match.getStatus(), match.getHumanScore(), match.getAgentScore(),
                match.getWinner(), match.getRoundsPlayed(), match.getCreatedAt(), match.getFinishedAt());
    }
}
