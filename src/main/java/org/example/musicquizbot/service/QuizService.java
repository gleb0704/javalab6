package ru.university.textbot.service;

import ru.university.textbot.model.Song;
import ru.university.textbot.model.UserSession;
import java.util.*;

public class QuizService {
    private final List<Song> songDatabase = new ArrayList<>();

    public QuizService() {
        // База данных песен (List)
        songDatabase.add(new Song("Король и Шут", "Кукла колдуна", "В черном цилиндре, в наряде старинном..."));
        songDatabase.add(new Song("The Weeknd", "Blinding Lights", "I said, ooh, I'm blinded by the lights..."));
        songDatabase.add(new Song("Кино", "Группа крови", "Группа крови на рукаве, мой порядковый номер на рукаве..."));
        songDatabase.add(new Song("Daft Punk", "Get Lucky", "We've come too far to give up who we are..."));
        songDatabase.add(new Song("Instasamka", "За деньги да", "Я не сплю, я не ем, я не плачу, я не злюсь..."));
    }

    public Song getNextQuestion(UserSession session) {
        if (session.getAskedSongsIndices().size() >= songDatabase.size()) {
            return null; // Вопросы закончились
        }

        Random rand = new Random();
        int index;
        // Цикл ищет индекс, которого ещё нет в HashSet сессии пользователя
        do {
            index = rand.nextInt(songDatabase.size());
        } while (session.getAskedSongsIndices().contains(index));

        session.getAskedSongsIndices().add(index);
        return songDatabase.get(index);
    }

    public boolean checkAnswer(Song song, String userAnswer) {
        String answer = userAnswer.trim().toLowerCase();
        // Принимаем либо фамилию/название группы, либо название песни
        return answer.contains(song.artist().toLowerCase()) ||
                answer.contains(song.title().toLowerCase());
    }
}