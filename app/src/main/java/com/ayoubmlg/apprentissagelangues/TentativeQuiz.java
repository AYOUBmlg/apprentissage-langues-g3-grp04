package com.ayoubmlg.apprentissagelangues;

public class TentativeQuiz {
    public final String leconId;
    public final int score;
    public final int total;
    public final long date;

    public TentativeQuiz(String leconId, int score, int total, long date) {
        this.leconId = leconId;
        this.score = score;
        this.total = total;
        this.date = date;
    }
}
