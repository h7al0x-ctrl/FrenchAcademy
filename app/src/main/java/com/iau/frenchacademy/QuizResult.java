package com.iau.frenchacademy;

/** One saved quiz attempt. */
public class QuizResult {
    public String categoryName;
    public int score;
    public int total;
    public String date;

    public int percent() {
        return total == 0 ? 0 : Math.round(score * 100f / total);
    }
}
