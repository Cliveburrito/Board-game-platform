package org.example.games.catan.core.commands;

public final class GameCommandTypes {

    public static final String ROLL_DICE = "catan.rollDice";
    public static final String END_TURN = "catan.endTurn";
    public static final String BUILD_ROAD = "catan.buildRoad";
    public static final String BUILD_SETTLEMENT = "catan.buildSettlement";
    public static final String BUILD_CITY = "catan.buildCity";
    public static final String MOVE_ROBBER = "catan.moveRobber";
    public static final String STEAL_RESOURCE = "catan.stealResource";
    public static final String DROP_CARDS = "catan.dropCards";
    public static final String BANK_TRADE = "catan.bankTrade";
    public static final String BUY_DEVELOPMENT_CARD = "catan.buyDevelopmentCard";
    public static final String PLAY_KNIGHT = "catan.playKnight";
    public static final String PLAY_ROAD_BUILDING = "catan.playRoadBuilding";
    public static final String PLAY_MONOPOLY = "catan.playMonopoly";
    public static final String PLAY_YEAR_OF_PLENTY = "catan.playYearOfPlenty";
    public static final String PROPOSE_TRADE = "catan.proposeTrade";
    public static final String ACCEPT_TRADE = "catan.acceptTrade";
    public static final String DECLINE_TRADE = "catan.declineTrade";
    public static final String EXECUTE_TRADE = "catan.executeTrade";
    public static final String CANCEL_TRADE = "catan.cancelTrade";

    private GameCommandTypes() {
    }

    public static String typeFor(GameCommand command) {
        return switch (command) {
            case GameCommand.RollDice ignored -> ROLL_DICE;
            case GameCommand.EndTurn ignored -> END_TURN;
            case GameCommand.BuildRoad ignored -> BUILD_ROAD;
            case GameCommand.BuildSettlement ignored -> BUILD_SETTLEMENT;
            case GameCommand.BuildCity ignored -> BUILD_CITY;
            case GameCommand.MoveRobber ignored -> MOVE_ROBBER;
            case GameCommand.StealResource ignored -> STEAL_RESOURCE;
            case GameCommand.DropCards ignored -> DROP_CARDS;
            case GameCommand.BankTrade ignored -> BANK_TRADE;
            case GameCommand.BuyDevelopmentCard ignored -> BUY_DEVELOPMENT_CARD;
            case GameCommand.PlayKnight ignored -> PLAY_KNIGHT;
            case GameCommand.PlayRoadBuilding ignored -> PLAY_ROAD_BUILDING;
            case GameCommand.PlayMonopoly ignored -> PLAY_MONOPOLY;
            case GameCommand.PlayYearOfPlenty ignored -> PLAY_YEAR_OF_PLENTY;
            case GameCommand.ProposeTrade ignored -> PROPOSE_TRADE;
            case GameCommand.AcceptTrade ignored -> ACCEPT_TRADE;
            case GameCommand.DeclineTrade ignored -> DECLINE_TRADE;
            case GameCommand.ExecuteTrade ignored -> EXECUTE_TRADE;
            case GameCommand.CancelTrade ignored -> CANCEL_TRADE;
        };
    }

    public static Class<? extends GameCommand> commandClassFor(String commandType) {
        return switch (commandType) {
            case ROLL_DICE -> GameCommand.RollDice.class;
            case END_TURN -> GameCommand.EndTurn.class;
            case BUILD_ROAD -> GameCommand.BuildRoad.class;
            case BUILD_SETTLEMENT -> GameCommand.BuildSettlement.class;
            case BUILD_CITY -> GameCommand.BuildCity.class;
            case MOVE_ROBBER -> GameCommand.MoveRobber.class;
            case STEAL_RESOURCE -> GameCommand.StealResource.class;
            case DROP_CARDS -> GameCommand.DropCards.class;
            case BANK_TRADE -> GameCommand.BankTrade.class;
            case BUY_DEVELOPMENT_CARD -> GameCommand.BuyDevelopmentCard.class;
            case PLAY_KNIGHT -> GameCommand.PlayKnight.class;
            case PLAY_ROAD_BUILDING -> GameCommand.PlayRoadBuilding.class;
            case PLAY_MONOPOLY -> GameCommand.PlayMonopoly.class;
            case PLAY_YEAR_OF_PLENTY -> GameCommand.PlayYearOfPlenty.class;
            case PROPOSE_TRADE -> GameCommand.ProposeTrade.class;
            case ACCEPT_TRADE -> GameCommand.AcceptTrade.class;
            case DECLINE_TRADE -> GameCommand.DeclineTrade.class;
            case EXECUTE_TRADE -> GameCommand.ExecuteTrade.class;
            case CANCEL_TRADE -> GameCommand.CancelTrade.class;
            default -> throw new IllegalArgumentException("Unsupported Catan command: " + commandType);
        };
    }
}
