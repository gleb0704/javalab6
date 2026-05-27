package ru.university.textbot;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.university.textbot.config.BotConfig;
import ru.university.textbot.model.Song;
import ru.university.textbot.model.UserSession;
import ru.university.textbot.service.QuizService;
import ru.university.textbot.service.SessionManager;

public class MusicQuizBot implements LongPollingSingleThreadUpdateConsumer {
    private final TelegramClient telegramClient;
    private final SessionManager sessionManager = new SessionManager();
    private final QuizService quizService = new QuizService();

    public MusicQuizBot() {
        this.telegramClient = new OkHttpTelegramClient(BotConfig.BOT_TOKEN);
    }

    @Override
    public void consume(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String text = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();
            UserSession session = sessionManager.getSession(chatId);

            if (text.startsWith("/")) {
                handleCommand(chatId, text, session);
            } else if (session.isQuizActive()) {
                handleGameAnswer(chatId, text, session);
            } else {
                sendMsg(chatId, "Напиши /quiz, чтобы начать игру или /stats для просмотра счета.");
            }
        }
    }

    private void handleCommand(long chatId, String command, UserSession session) {
        switch (command) {
            case "/start" -> sendMsg(chatId, "🎵 Добро пожаловать в музыкальную угадайку!\nКоманды:\n/quiz - задать вопрос\n/stats - твоя статистика\n/stop - сбросить прогресс");
            case "/quiz" -> sendNextQuestion(chatId, session);
            case "/stats" -> sendMsg(chatId, "📊 Ваша статистика: " + session.getScore() + " из " + session.getTotalAsked());
            case "/stop" -> {
                session.reset();
                sendMsg(chatId, "Прогресс сброшен. Чтобы начать заново, введи /quiz.");
            }
            default -> sendMsg(chatId, "Неизвестная команда. Попробуй /quiz.");
        }
    }

    private void sendNextQuestion(long chatId, UserSession session) {
        Song song = quizService.getNextQuestion(session);
        if (song == null) {
            sendMsg(chatId, "🏁 Все песни закончились! Твой итоговый счет: " + session.getScore() + ".\nИспользуй /stop для сброса.");
            session.setQuizActive(false);
            return;
        }
        session.setQuizActive(true);
        session.setCurrentSong(song);
        session.incrementTotal();
        sendMsg(chatId, "Угадай песню по строчке:\n\n\"" + song.lyricLine() + "\"");
    }

    private void handleGameAnswer(long chatId, String text, UserSession session) {
        if (quizService.checkAnswer(session.getCurrentSong(), text)) {
            session.addPoint();
            sendMsg(chatId, "✅ Верно! Это был " + session.getCurrentSong().artist() + " — " + session.getCurrentSong().title());
        } else {
            sendMsg(chatId, "❌ Неверно. Это " + session.getCurrentSong().artist() + "!");
        }
        sendNextQuestion(chatId, session);
    }

    private void sendMsg(long chatId, String text) {
        try {
            telegramClient.execute(SendMessage.builder().chatId(chatId).text(text).build());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}