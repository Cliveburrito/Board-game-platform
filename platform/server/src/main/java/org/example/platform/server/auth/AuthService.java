package org.example.platform.server.auth;

import java.util.UUID;
import org.example.platform.protocol.auth.LoginRequest;
import org.example.platform.protocol.auth.LoginResponse;
import org.example.platform.protocol.auth.LogoutRequest;
import org.example.platform.protocol.auth.RegisterRequest;
import org.example.platform.protocol.auth.RegisterResponse;
import org.example.platform.server.room.RoomService;
import org.example.platform.server.session.SessionService;
import org.example.platform.server.user.PlatformUser;
import org.example.platform.server.user.UserService;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserService userService;
    private final SessionService sessionService;
    private final RoomService roomService;

    public AuthService(UserService userService, SessionService sessionService, RoomService roomService) {
        this.userService = userService;
        this.sessionService = sessionService;
        this.roomService = roomService;
    }

    public RegisterResponse register(RegisterRequest request) {
        PlatformUser user = userService.register(request.username(), request.password(), request.displayName());
        return new RegisterResponse(user.id(), user.username(), user.displayName());
    }

    public LoginResponse login(LoginRequest request) {
        PlatformUser user = userService.authenticate(request.username(), request.password());
        String token = sessionService.createSession(user.id(), UUID.randomUUID().toString());
        return new LoginResponse(user.id(), user.username(), token);
    }

    public void logout(LogoutRequest request) {
        sessionService.invalidateSession(request.userId(), request.token());
        roomService.disconnectUser(request.userId());
    }
}
