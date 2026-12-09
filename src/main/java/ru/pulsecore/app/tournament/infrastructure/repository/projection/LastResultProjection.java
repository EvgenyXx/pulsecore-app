package ru.pulsecore.app.tournament.infrastructure.repository.projection;

public interface LastResultProjection {


    Long getId();

    String getDate();

    double getAmount();

    Integer getPlace();

    String getLeague();
}