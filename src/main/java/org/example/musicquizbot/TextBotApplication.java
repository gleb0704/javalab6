package com.example.musicquizbot;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class TextBotApplication {
    public static void main(String[] args) {
        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(new MusicQuizBot());
            System.out.println("🎵 Music Quiz Bot запущен!");
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}