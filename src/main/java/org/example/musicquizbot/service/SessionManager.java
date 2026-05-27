package ru.university.textbot.service;

import ru.university.textbot.model.UserSession;
import java.util.HashMap;
import java.util.Map;

public class SessionManager {
    // HashMap связывает ID чата с его уникальной сессией
    private final Map<Long, UserSession> sessions = new HashMap<>();

    public UserSession getSession(Long chatId) {
        return sessions.computeIfAbsent(chatId, k -> new UserSession());
    }
}