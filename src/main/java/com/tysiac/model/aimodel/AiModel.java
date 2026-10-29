package com.tysiac.model.aimodel;

import com.tysiac.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//Wytrenowany model agenta
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ai_model")
public class AiModel extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "observation_version", nullable = false)
    private int observationVersion;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private boolean active;

    public AiModel(String name, String fileName, int observationVersion, String description) {
        this.name = name;
        this.fileName = fileName;
        this.observationVersion = observationVersion;
        this.description = description;
    }
}
