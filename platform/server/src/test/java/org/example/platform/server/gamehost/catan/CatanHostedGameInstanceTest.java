package org.example.platform.server.gamehost.catan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.core.commands.GameCommandTypes;
import org.example.games.catan.core.protocol.HostedCatanSnapshot;
import org.example.platform.protocol.game.GameCommandRequest;
import org.example.platform.protocol.game.GameType;
import org.example.platform.server.room.PlatformRoom;
import org.junit.jupiter.api.Test;

class CatanHostedGameInstanceTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void firstRoomMemberCanBuildFirstSetupSettlement() {
        PlatformRoom room = new PlatformRoom(10, "Catan", GameType.CATAN, 1, List.of(1L, 2L));
        CatanHostedGameInstance game = new CatanHostedGameInstance(room);
        HostedCatanSnapshot start = (HostedCatanSnapshot) game.snapshotFor(1);
        int firstPlayerId = start.snapshot().currentPlayerId();
        int settlementId = start.snapshot().buildableSettlementIds().iterator().next();

        Object response = game.handleCommand(
                firstPlayerId,
                GameCommandTypes.BUILD_SETTLEMENT,
                objectMapper.valueToTree(new GameCommand.BuildSettlement(firstPlayerId, settlementId))
        );

        HostedCatanSnapshot after = (HostedCatanSnapshot) response;
        assertEquals(firstPlayerId, after.snapshot().vertices().stream()
                .filter(vertex -> vertex.id() == settlementId)
                .findFirst()
                .orElseThrow()
                .ownerPlayerId());
    }

    @Test
    void firstSetupSettlementSurvivesPlatformJsonEnvelope() throws Exception {
        PlatformRoom room = new PlatformRoom(10, "Catan", GameType.CATAN, 1, List.of(1L, 2L));
        CatanHostedGameInstance game = new CatanHostedGameInstance(room);
        HostedCatanSnapshot start = (HostedCatanSnapshot) game.snapshotFor(1);
        int firstPlayerId = start.snapshot().currentPlayerId();
        int settlementId = start.snapshot().buildableSettlementIds().iterator().next();
        GameCommandRequest request = new GameCommandRequest(
                (long) firstPlayerId,
                GameType.CATAN,
                GameCommandTypes.BUILD_SETTLEMENT,
                objectMapper.valueToTree(new GameCommand.BuildSettlement(firstPlayerId, settlementId))
        );
        GameCommandRequest roundTripped = objectMapper.readValue(objectMapper.writeValueAsString(request), GameCommandRequest.class);

        Object response = game.handleCommand(
                roundTripped.requestedByUserId(),
                roundTripped.commandType(),
                roundTripped.payload()
        );

        HostedCatanSnapshot after = (HostedCatanSnapshot) response;
        HostedCatanSnapshot roundTrippedSnapshot = objectMapper.convertValue(
                objectMapper.valueToTree(after),
                HostedCatanSnapshot.class
        );
        assertEquals(firstPlayerId, after.snapshot().vertices().stream()
                .filter(vertex -> vertex.id() == settlementId)
                .findFirst()
                .orElseThrow()
                .ownerPlayerId());
        assertEquals(firstPlayerId, roundTrippedSnapshot.snapshot().vertices().stream()
                .filter(vertex -> vertex.id() == settlementId)
                .findFirst()
                .orElseThrow()
                .ownerPlayerId());
    }
}
