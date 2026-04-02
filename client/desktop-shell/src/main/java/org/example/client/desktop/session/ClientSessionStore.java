package org.example.client.desktop.session;

public final class ClientSessionStore {

    private Long userId;
    private String username;
    private String token;

    public Long userId() {
        return userId;
    }

    public String username() {
        return username;
    }

    public String token() {
        return token;
    }

    public boolean isLoggedIn() {
        return userId != null && token != null && !token.isBlank();
    }

    public void openSession(long userId, String username, String token) {
        this.userId = userId;
        this.username = username;
        this.token = token;
    }

    public void clear() {
        userId = null;
        username = null;
        token = null;
    }
}
