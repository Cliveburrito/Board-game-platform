package org.example.games.catan.core.actions;

public interface GameAction {
    boolean validate();
    void execute();
    String getLogMessage();
}
