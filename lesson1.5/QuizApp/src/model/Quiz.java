package model;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Quiz implements Serializable {
    private final String name;
    private final List<QuizQuestion> questions;
    private final List<Team> teams;
    private boolean isFinished;

    public Quiz(String name) {
        this.name = name;
        this.questions = new ArrayList<>();
        this.teams = new ArrayList<>();
        this.isFinished = false;
    }

    public String getName() {
        return name;
    }

    public List<QuizQuestion> getQuestions() {
        return questions;
    }

    public List<Team> getTeams() {
        return teams;
    }

    public boolean isFinished() {
        return isFinished;
    }

    public void setFinished(boolean finished) {
        isFinished = finished;
    }
}