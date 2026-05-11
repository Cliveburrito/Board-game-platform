package org.example.client.desktop.games;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javafx.scene.Node;
import javafx.scene.control.Label;
import org.example.client.desktop.transport.websocket.GameUpdatesClient;
import org.example.games.connect4.client.facade.Connect4ClientLauncher;
import org.example.games.catan.client.facade.CatanClientLauncher;
import org.example.games.catan.client.transport.CatanRemoteClient;
import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.core.protocol.HostedCatanSnapshot;
import org.example.platform.protocol.game.GameType;

public final class GameClientRegistry {

    private final Map<GameType, GameClientLauncher> launchers;

    public GameClientRegistry() {
        this.launchers = buildRegistry(List.of(
                new CatanShellGameLauncher(),
                new Connect4ShellGameLauncher()
        ));
    }

    public GameClientLauncher launcherFor(GameType gameType) {
        GameClientLauncher launcher = launchers.get(gameType);
        if (launcher != null) {
            return launcher;
        }
        return new MissingGameLauncher(gameType);
    }

    private Map<GameType, GameClientLauncher> buildRegistry(List<GameClientLauncher> launchers) {
        EnumMap<GameType, GameClientLauncher> registry = new EnumMap<>(GameType.class);
        for (GameClientLauncher launcher : launchers) {
            registry.put(launcher.gameType(), launcher);
        }
        return registry;
    }

    private static final class CatanShellGameLauncher implements GameClientLauncher {

        private final CatanClientLauncher launcher = new CatanClientLauncher();

        @Override
        public GameType gameType() {
            return GameType.CATAN;
        }

        @Override
        public String launchMessage(GameLaunchContext context) {
            return "Launching Catan from hosted room #" + context.roomId();
        }

        @Override
        public Node createGameView(GameLaunchContext context) {
            return launcher.createRemoteGameView(new ShellCatanRemoteClient(context));
        }
    }

    private static final class Connect4ShellGameLauncher implements GameClientLauncher {

        private final Connect4ClientLauncher launcher = new Connect4ClientLauncher();

        @Override
        public GameType gameType() {
            return GameType.CONNECT4;
        }

        @Override
        public String launchMessage(GameLaunchContext context) {
            return "Launching Connect 4 from hosted room #" + context.roomId();
        }

        @Override
        public Node createGameView(GameLaunchContext context) {
            return launcher.createRemoteGameView(new ShellConnect4RemoteClient(context));
        }
    }

    private static final class MissingGameLauncher implements GameClientLauncher {

        private final GameType gameType;

        private MissingGameLauncher(GameType gameType) {
            this.gameType = gameType;
        }

        @Override
        public GameType gameType() {
            return gameType;
        }

        @Override
        public String launchMessage(GameLaunchContext context) {
            return "No client launcher is registered for " + gameType;
        }

        @Override
        public Node createGameView(GameLaunchContext context) {
            return new Label("Missing game launcher for " + gameType);
        }
    }

    private static final class ShellConnect4RemoteClient implements org.example.games.connect4.client.transport.Connect4RemoteClient {

        private final GameLaunchContext context;
        private final GameUpdatesClient gameUpdatesClient = new GameUpdatesClient();

        private ShellConnect4RemoteClient(GameLaunchContext context) {
            this.context = context;
        }

        @Override
        public org.example.platform.protocol.game.connect4.Connect4Snapshot fetchSnapshot() {
            return context.platformClient().getConnect4Snapshot(context.roomId(), context.userId());
        }

        @Override
        public org.example.platform.protocol.game.connect4.Connect4Snapshot dropDisc(int column) {
            return context.platformClient().dropConnect4Disc(context.roomId(), context.userId(), column);
        }

        @Override
        public void connect(java.util.function.Consumer<org.example.platform.protocol.game.connect4.Connect4Snapshot> onSnapshot,
                            java.util.function.Consumer<String> onError) {
            gameUpdatesClient.connect(context.platformClient().baseUrl(), context.roomId(), context.userId(), response -> {
                if (response.gameType() != GameType.CONNECT4) {
                    return;
                }
                onSnapshot.accept(context.platformClient().deserializePayload(response.payload(), org.example.platform.protocol.game.connect4.Connect4Snapshot.class));
            }, onError);
        }

        @Override
        public void close() {
            gameUpdatesClient.close();
        }
    }

    private static final class ShellCatanRemoteClient implements CatanRemoteClient {

        private final GameLaunchContext context;
        private final GameUpdatesClient gameUpdatesClient = new GameUpdatesClient();

        private ShellCatanRemoteClient(GameLaunchContext context) {
            this.context = context;
        }

        @Override
        public HostedCatanSnapshot fetchSnapshot() {
            return context.platformClient().getCatanSnapshot(context.roomId(), context.userId());
        }

        @Override
        public HostedCatanSnapshot send(GameCommand command) {
            return context.platformClient().sendCatanCommand(context.roomId(), context.userId(), command);
        }

        @Override
        public void connect(java.util.function.Consumer<HostedCatanSnapshot> onSnapshot,
                            java.util.function.Consumer<String> onError) {
            gameUpdatesClient.connect(context.platformClient().baseUrl(), context.roomId(), context.userId(), response -> {
                if (response.gameType() != GameType.CATAN) {
                    return;
                }
                onSnapshot.accept(context.platformClient().deserializePayload(response.payload(), HostedCatanSnapshot.class));
            }, onError);
        }

        @Override
        public void close() {
            gameUpdatesClient.close();
        }

        @Override
        public int localPlayerId() {
            return Math.toIntExact(context.userId());
        }
    }
}
