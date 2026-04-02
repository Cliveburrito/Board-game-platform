package org.example.platform.server.room;

import jakarta.validation.Valid;
import java.util.List;
import org.example.platform.protocol.room.CreateRoomRequest;
import org.example.platform.protocol.room.JoinRoomRequest;
import org.example.platform.protocol.room.LeaveRoomRequest;
import org.example.platform.protocol.room.RoomSummary;
import org.example.platform.protocol.room.StartRoomRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public List<RoomSummary> listRooms() {
        return roomService.listRooms();
    }

    @GetMapping("/{roomId}")
    public RoomSummary getRoom(@PathVariable long roomId) {
        return roomService.getRoom(roomId);
    }

    @PostMapping
    public RoomSummary createRoom(@Valid @RequestBody CreateRoomRequest request) {
        return roomService.createRoom(request);
    }

    @PostMapping("/{roomId}/join")
    public RoomSummary joinRoom(@PathVariable long roomId, @Valid @RequestBody JoinRoomRequest request) {
        return roomService.joinRoom(roomId, request.userId());
    }

    @PostMapping("/{roomId}/leave")
    public ResponseEntity<Void> leaveRoom(@PathVariable long roomId, @Valid @RequestBody LeaveRoomRequest request) {
        roomService.leaveRoom(roomId, request.userId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{roomId}/start")
    public RoomSummary startRoom(@PathVariable long roomId, @Valid @RequestBody StartRoomRequest request) {
        return roomService.startRoom(roomId, request.requestedByUserId());
    }
}
