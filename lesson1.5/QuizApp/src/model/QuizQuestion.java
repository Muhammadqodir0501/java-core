package model;

import java.io.Serializable;

public class QuizQuestion implements Serializable {
    private final String questionText;
    private final int points;
    private final String correctAnswer;

    public QuizQuestion(String questionText, int points, String correctAnswer) {
        this.questionText = questionText;
        this.points = points;
        this.correctAnswer = correctAnswer.trim().toLowerCase();
    }

    public String getQuestionText() {
        return questionText;
    }

    public int getPoints() {
        return points;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }
}