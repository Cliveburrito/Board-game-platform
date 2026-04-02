package org.example.platform.server.room;

import java.util.ArrayList;
import java.util.List;
import org.example.platform.protocol.game.GameType;
import org.example.platform.protocol.room.RoomStatus;

public final class PlatformRoom {

    private final long id;
    private final String name;
    private final GameType gameType;
    private long hostUserId;
    private final List<Long> memberUserIds;
    private RoomStatus status;

    public PlatformRoom(long id, String name, GameType gameType, long hostUserId, List<Long> memberUserIds) {
        this.id = id;
        this.name = name;
        this.gameType = gameType;
        this.hostUserId = hostUserId;
        this.memberUserIds = new ArrayList<>(memberUserIds);
        this.status = RoomStatus.OPEN;
    }

    public long id() {
        return id;
    }

    public String name() {
        return name;
    }

    public GameType gameType() {
        return gameType;
    }

    public long hostUserId() {
        return hostUserId;
    }

    public List<Long> memberUserIds() {
        return new ArrayList<>(memberUserIds);
    }

    public void addMember(long userId) {
        if (!memberUserIds.contains(userId)) {
            memberUserIds.add(userId);
        }
    }

    public void removeMember(long userId) {
        memberUserIds.remove(userId);
        if (hostUserId == userId && !memberUserIds.isEmpty()) {
            hostUserId = memberUserIds.getFirst();
        }
    }

    public boolean hasMember(long userId) {
        return memberUserIds.contains(userId);
    }

    public boolean isEmpty() {
        return memberUserIds.isEmpty();
    }

    public RoomStatus status() {
        return status;
    }

    public void startGame() {
        status = RoomStatus.IN_GAME;
    }
}
