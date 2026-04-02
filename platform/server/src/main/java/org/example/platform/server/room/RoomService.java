package org.example.platform.server.room;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.example.platform.protocol.room.CreateRoomRequest;
import org.example.platform.protocol.room.RoomSummary;
import org.example.platform.protocol.room.RoomStatus;
import org.example.platform.server.gamehost.HostedGameRegistry;
import org.example.platform.server.user.UserService;
import org.example.platform.server.websocket.RoomUpdatesBroadcaster;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RoomService {

    private final AtomicLong nextRoomId = new AtomicLong(1);
    private final ConcurrentHashMap<Long, PlatformRoom> rooms = new ConcurrentHashMap<>();
    private final UserService userService;
    private final HostedGameRegistry hostedGameRegistry;
    private final RoomUpdatesBroadcaster roomUpdatesBroadcaster;

    public RoomService(UserService userService, HostedGameRegistry hostedGameRegistry, RoomUpdatesBroadcaster roomUpdatesBroadcaster) {
        this.userService = userService;
        this.hostedGameRegistry = hostedGameRegistry;
        this.roomUpdatesBroadcaster = roomUpdatesBroadcaster;
    }

    public List<RoomSummary> listRooms() {
        return rooms.values().stream()
                .sorted((left, right) -> Long.compare(left.id(), right.id()))
                .map(this::toSummary)
                .toList();
    }

    public RoomSummary getRoom(long roomId) {
        PlatformRoom room = rooms.get(roomId);
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found");
        }
        return toSummary(room);
    }

    public RoomSummary createRoom(CreateRoomRequest request) {
        long hostUserId = request.hostUserId();
        userService.requireExistingUser(hostUserId);
        ensureUserNotInAnotherRoom(hostUserId, null);
        long roomId = nextRoomId.getAndIncrement();
        PlatformRoom room = new PlatformRoom(roomId, request.name(), request.gameType(), hostUserId, List.of(hostUserId));
        rooms.put(roomId, room);
        RoomSummary summary = toSummary(room);
        publishRooms();
        return summary;
    }

    public RoomSummary joinRoom(long roomId, long userId) {
        userService.requireExistingUser(userId);
        PlatformRoom room = rooms.get(roomId);
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found");
        }
        if (room.status() == RoomStatus.IN_GAME) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room already started");
        }
        ensureUserNotInAnotherRoom(userId, roomId);
        room.addMember(userId);
        RoomSummary summary = toSummary(room);
        publishRooms();
        return summary;
    }

    public RoomSummary startRoom(long roomId, long requestedByUserId) {
        userService.requireExistingUser(requestedByUserId);
        PlatformRoom room = rooms.get(roomId);
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found");
        }
        if (room.hostUserId() != requestedByUserId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the host can start the room");
        }
        if (room.status() == RoomStatus.IN_GAME) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room already started");
        }
        hostedGameRegistry.createGameForRoom(room);
        room.startGame();
        RoomSummary summary = toSummary(room);
        publishRooms();
        return summary;
    }

    public void leaveRoom(long roomId, long userId) {
        userService.requireExistingUser(userId);
        PlatformRoom room = rooms.get(roomId);
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found");
        }
        if (!room.hasMember(userId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User is not in this room");
        }
        room.removeMember(userId);
        if (room.isEmpty()) {
            rooms.remove(room.id());
            hostedGameRegistry.removeByRoomId(room.id());
        }
        publishRooms();
    }

    public void disconnectUser(long userId) {
        boolean changed = false;
        for (PlatformRoom room : rooms.values()) {
            if (!room.hasMember(userId)) {
                continue;
            }
            room.removeMember(userId);
            if (room.isEmpty()) {
                rooms.remove(room.id());
                hostedGameRegistry.removeByRoomId(room.id());
            }
            changed = true;
        }
        if (changed) {
            publishRooms();
        }
    }

    private RoomSummary toSummary(PlatformRoom room) {
        return new RoomSummary(room.id(), room.name(), room.gameType(), room.hostUserId(), room.memberUserIds(), room.status());
    }

    private void publishRooms() {
        roomUpdatesBroadcaster.publish(listRooms());
    }

    private void ensureUserNotInAnotherRoom(long userId, Long allowedRoomId) {
        for (PlatformRoom room : rooms.values()) {
            if (!room.hasMember(userId)) {
                continue;
            }
            if (allowedRoomId != null && room.id() == allowedRoomId) {
                return;
            }
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User is already in another room");
        }
    }
}
