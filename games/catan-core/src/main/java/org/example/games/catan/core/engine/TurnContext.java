package org.example.games.catan.core.engine;

import org.example.games.catan.core.TurnPhase;

public interface TurnContext {
    boolean isSetupPhase();
    boolean hasCompletedSetupRequirements();
    TurnPhase getCurrentPhase();
    boolean isWaitingForMandatoryAction();
    void advanceTurn();
}
