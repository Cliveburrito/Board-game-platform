package org.example.client.desktop.games;

import javafx.scene.Node;
import org.example.platform.protocol.game.GameType;

public interface GameClientLauncher {

    GameType gameType();

    String launchMessage(GameLaunchContext context);

    Node createGameView(GameLaunchContext context);
}
