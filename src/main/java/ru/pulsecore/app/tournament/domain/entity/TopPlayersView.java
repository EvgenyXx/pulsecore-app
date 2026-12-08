package ru.pulsecore.app.tournament.domain.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;
import ru.pulsecore.app.shared.enums.City;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "top_players_view")
@Immutable
@Data
@NoArgsConstructor
public class TopPlayersView implements Serializable {
    @Id
    @Column(name = "player_id")
    private UUID playerId;
    private String name;
    private String primaryLeague;
    private String period;
    private Double total;
    private Long tournaments;

    @Enumerated(EnumType.STRING)
    @Column(name = "city")
    private City city;
}