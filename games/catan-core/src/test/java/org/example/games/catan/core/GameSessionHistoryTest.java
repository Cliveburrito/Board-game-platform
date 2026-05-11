package org.example.games.catan.core;

import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.core.engine.GameEngine;
import org.example.games.catan.core.protocol.CommandResult;
import org.example.games.catan.core.server.GameSession;
import org.example.games.catan.core.server.SessionHistoryEntry;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

class GameSessionHistoryTest {

    @Test
    void acceptedCommandIsRecordedInSessionHistory() {
        GameEngine engine = GameEngineTestSupport.createEngine(3);
        GameSession session = new GameSession(engine);
        int currentPlayerId = session.getSnapshot().currentPlayerId();
        int settlementId = session.getSnapshot().buildableSettlementIds().iterator().next();

        CommandResult result = session.handleCommand(new GameCommand.BuildSettlement(currentPlayerId, settlementId));

        assertThat(result.accepted()).isTrue();
        assertThat(session.getHistory()).hasSize(1);
        SessionHistoryEntry entry = session.getHistory().getFirst();
        assertThat(entry.command()).isEqualTo(new GameCommand.BuildSettlement(currentPlayerId, settlementId));
        assertThat(entry.accepted()).isTrue();
        assertThat(entry.errorMessage()).isNull();
        assertThat(entry.events()).isNotEmpty();
        assertThat(entry.snapshot()).isEqualTo(result.snapshot());
        assertThat(entry.timestamp()).isNotNull();
    }

    @Test
    void rejectedCommandIsRecordedInSessionHistory() {
        GameEngine engine = GameEngineTestSupport.createEngine(3);
        GameSession session = new GameSession(engine);
        int currentPlayerId = session.getSnapshot().currentPlayerId();

        CommandResult result = session.handleCommand(new GameCommand.EndTurn(currentPlayerId));

        assertThat(result.accepted()).isFalse();
        assertThat(session.getHistory()).hasSize(1);
        SessionHistoryEntry entry = session.getHistory().getFirst();
        assertThat(entry.command()).isEqualTo(new GameCommand.EndTurn(currentPlayerId));
        assertThat(entry.accepted()).isFalse();
        assertThat(entry.errorMessage()).contains("Invalid move");
        assertThat(entry.snapshot()).isEqualTo(result.snapshot());
        assertThat(entry.timestamp()).isNotNull();
    }
}
