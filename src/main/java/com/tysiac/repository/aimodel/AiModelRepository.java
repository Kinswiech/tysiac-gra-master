package com.tysiac.repository.aimodel;

import com.tysiac.model.aimodel.AiModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

//Dostęp do tabeli ai_model
public interface AiModelRepository extends JpaRepository<AiModel, Long> {

    Optional<AiModel> findByName(String name);

    Optional<AiModel> findFirstByActiveTrue();

    List<AiModel> findAllByOrderByNameAsc();
}
