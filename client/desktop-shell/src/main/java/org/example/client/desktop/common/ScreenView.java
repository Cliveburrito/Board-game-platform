package org.example.client.desktop.common;

import javafx.scene.Parent;

public interface ScreenView {

    Parent root();

    default void close() {
    }
}
