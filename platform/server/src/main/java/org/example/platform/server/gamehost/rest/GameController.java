package org.example.platform.server.gamehost.rest;

import jakarta.validation.Valid;
import org.example.platform.protocol.game.GameCommandRequest;
import org.example.platform.protocol.game.GameSnapshotResponse;
import org.example.platform.server.gamehost.GameService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rooms/{roomId}/game")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public GameSnapshotResponse snapshot(@PathVariable long roomId, @RequestParam long userId) {
        return gameService.snapshot(roomId, userId);
    }

    @PostMapping("/command")
    public GameSnapshotResponse command(@PathVariable long roomId, @Valid @RequestBody GameCommandRequest request) {
        return gameService.handleCommand(roomId, request);
    }
}
