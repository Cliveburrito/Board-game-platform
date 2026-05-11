package org.example.games.catan.core.actions;

import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.Resource;
import org.example.games.catan.core.models.ResourceTransfer;
import org.example.games.catan.core.models.Vertex;

public class StealAction implements GameAction {
    private final Player robber;
    private final Player victim;
    private final Vertex location; // ADD THIS: So the UI knows where the crime happened
    private Resource stolenResource;

    public StealAction(Player robber, Player victim, Vertex location) {
        this.robber = robber;
        this.victim = victim;
        this.location = location;
    }

    public Resource getStolenResource() { return stolenResource; }
    public Player getRobber() { return robber; }
    public Player getVictim() { return victim; }
    public Vertex getLocation() { return location; } // Getter for the controller

    @Override
    public boolean validate() {
        return victim.getTotalResourceCount() > 0 && !robber.equals(victim);
    }

    @Override
    public void execute() {
        // 1. Logic to pick random resource from victim
        this.stolenResource = victim.removeRandomResource();
        // 2. Add to robber
        if (stolenResource != null) {
            robber.addResource(stolenResource, 1);
        }
    }

    @Override
    public String getLogMessage() {
        return robber.getName() + " stole " + stolenResource.name() + "from " + victim.getName();
    }
}
