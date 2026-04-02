package org.example.games.connect4.client.ui;

import javafx.scene.layout.StackPane;
import org.example.games.connect4.client.transport.Connect4RemoteClient;

public final class Connect4Pane extends StackPane {

    private final Connect4View view;
    private final Connect4Controller controller;

    public Connect4Pane() {
        this.view = new Connect4View();
        this.controller = Connect4Controller.local(view);
        build();
    }

    public Connect4Pane(Connect4RemoteClient remoteClient) {
        this.view = new Connect4View();
        this.controller = Connect4Controller.remote(view, remoteClient);
        build();
    }

    private void build() {
        getChildren().add(view);
        setMinSize(0, 0);

        controller.initialize();

        sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene == null) {
                controller.close();
            }
        });
    }
}