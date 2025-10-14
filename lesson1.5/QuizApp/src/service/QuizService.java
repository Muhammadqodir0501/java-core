package service;

import model.Quiz;
import model.QuizQuestion;
import model.Team;

import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class QuizService {

    public void addQuestion(Quiz quiz, QuizQuestion question) {
        quiz.getQuestions().add(question);
    }

    public void addTeam(Quiz quiz, Team team) {
        quiz.getTeams().add(team);
    }

    public boolean checkAnswer(QuizQuestion question, String answer) {
        return answer.trim().toLowerCase().equals(question.getCorrectAnswer());
    }

    public void runQuiz(Quiz quiz, Scanner scanner) {
        if (quiz.getQuestions().isEmpty() || quiz.getTeams().isEmpty()) {
            System.out.println("Нужно добавить вопросы и команды, чтобы начать.");
            return;
        }

        System.out.println("\n--- НАЧИНАЕМ КВИЗ: " + quiz.getName() + " ---");

        for (int i = 0; i < quiz.getQuestions().size(); i++) {
            QuizQuestion currentQuestion = quiz.getQuestions().get(i);
            System.out.println("\n--- ВОПРОС " + (i + 1) + " из " + quiz.getQuestions().size() + " ---");

            // Отображение вопроса
            System.out.println("Вопрос (" + currentQuestion.getPoints() + " очков): " + currentQuestion.getQuestionText());
            System.out.print("Введите ответ: ");

            for (Team team : quiz.getTeams()) {
                System.out.print("Ответ команды [" + team.getName() + "]: ");
                String answer = scanner.nextLine();

                if (checkAnswer(currentQuestion, answer)) {
                    team.addScore(currentQuestion.getPoints());
                    System.out.println("Команда " + team.getName() + ": Правильно +" + currentQuestion.getPoints() + " очков.");
                } else {
                    System.out.println("Команда " + team.getName() + ": Неправильно.");
                }
            }
        }

        quiz.setFinished(true);
        System.out.println("\n--- КВИЗ ЗАВЕРШЕН ---");
        displayResults(quiz);
    }

    public void displayResults(Quiz quiz) {
        List<Team> teams = quiz.getTeams();
        if (teams.isEmpty()) {
            System.out.println("Нет команд.");
            return;
        }

        System.out.println("\n--- ФИНАЛЬНЫЕ РЕЗУЛЬТАТЫ КВИЗА: " + quiz.getName() + " ---");

        teams.stream()
                .sorted(Comparator.comparingInt(Team::getScore).reversed())
                .forEach(team -> System.out.println(team.getName() + " - " + team.getScore() + " очков"));
    }
}