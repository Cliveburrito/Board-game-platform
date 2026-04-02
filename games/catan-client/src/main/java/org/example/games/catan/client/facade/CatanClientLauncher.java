package org.example.games.catan.client.facade;

import org.example.games.catan.core.session.CatanGameSession;

/**
 * Minimal bridge from a host application into the Catan client module.
 */
public final class CatanClientLauncher {

    public String launchLocalGame() {
        return "Launching Catan using " + new CatanGameSession().mode();
    }
}
