package org.example.games.connect4.client.facade;

import javafx.scene.Parent;
import org.example.games.connect4.client.transport.Connect4RemoteClient;
import org.example.games.connect4.client.ui.Connect4Pane;
import org.example.games.connect4.client.ui.c;

public final class Connect4ClientLauncher {

    public String launchLocalGame() {
        return "Launching Connect 4 in local mode";
    }

    public Parent createLocalGameView() { return new Connect4Pane(); }

    public Parent createRemoteGameView(Connect4RemoteClient remoteClient) {
        return new c(remoteClient);
    }
}
