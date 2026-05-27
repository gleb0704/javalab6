package ru.university.textbot.model;

import java.util.HashSet;
import java.util.Set;

public class UserSession {
    private int score = 0;
    private int totalAsked = 0;
    private boolean isQuizActive = false;
    private Song currentSong;
    // Используем HashSet для отслеживания уже заданных вопросов (по индексу)
    private final Set<Integer> askedSongsIndices = new HashSet<>();

    public void addPoint() { score++; }
    public void incrementTotal() { totalAsked++; }
    public int getScore() { return score; }
    public int getTotalAsked() { return totalAsked; }
    public boolean isQuizActive() { return isQuizActive; }
    public void setQuizActive(boolean active) { isQuizActive = active; }
    public Song getCurrentSong() { return currentSong; }
    public void setCurrentSong(Song song) { this.currentSong = song; }
    public Set<Integer> getAskedSongsIndices() { return askedSongsIndices; }

    public void reset() {
        score = 0;
        totalAsked = 0;
        askedSongsIndices.clear();
        isQuizActive = false;
    }
}