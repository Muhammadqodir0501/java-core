import model.Quiz;
import model.QuizQuestion;
import model.Team;
import service.QuizService;

import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    private static Quiz currentQuiz = null;
    private static final QuizService quizService = new QuizService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int choice = -1;

        currentQuiz = new Quiz("Демо-Квиз");
        quizService.addQuestion(currentQuiz, new QuizQuestion("Какого цвета небо?", 10, "синий"));
        quizService.addQuestion(currentQuiz, new QuizQuestion("Сколько часов в сутках?", 20, "24"));
        quizService.addTeam(currentQuiz, new Team("Гении"));
        quizService.addTeam(currentQuiz, new Team("RealMadrid"));
        System.out.println("Демо-квиз 'Демо-Квиз' создан и готов.");

        do {
            displayMenu();
            try {
                choice = getIntInput("Выберите действие: ");

                switch (choice) {
                    case 1 -> createQuiz();
                    case 2 -> addQuestion();
                    case 3 -> addTeam();
                    case 4 -> runQuiz();
                    case 5 -> showResults();
                    case 0 -> System.out.println("Выход из программы.");
                    default -> System.out.println("Неверный выбор. Пожалуйста, введите число из меню.");
                }
            } catch (Exception e) {
                System.out.println("Произошла ошибка ввода. Попробуйте снова.");
                choice = -1;
            }
        } while (choice != 0);

        scanner.close();
    }

    private static void displayMenu() {
        String name = (currentQuiz != null) ? currentQuiz.getName() : "Нет";
        System.out.println("\n----КОНСОЛЬНЫЙ КВИЗ-МЕНЕДЖЕР ----");
        System.out.println("Текущий квиз: " + name);
        System.out.println("1. Создать новый квиз");
        System.out.println("2. Добавить вопрос в квиз");
        System.out.println("3. Добавить команду");
        System.out.println("4. Запустить квиз");
        System.out.println("5. Показать результаты");
        System.out.println("0. Выход");
    }

    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        if (scanner.hasNextInt()) {
            int value = scanner.nextInt();
            scanner.nextLine();
            return value;
        } else {
            scanner.nextLine();
            throw new InputMismatchException();
        }
    }

    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static void createQuiz() {
        String name = getStringInput("Введите название нового квиза: ");
        currentQuiz = new Quiz(name);
        System.out.println("Квиз '" + name + "' готов.");
    }

    private static void addQuestion() {
        if (currentQuiz == null) {
            System.out.println("Сначала создайте квиз .");
            return;
        }

        String text = getStringInput("Введите вопрос: ");
        int points = getIntInput("Введите очки за вопрос: ");
        String answer = getStringInput("Введите правильный ответ: ");

        QuizQuestion newQuestion = new QuizQuestion(text, points, answer);
        quizService.addQuestion(currentQuiz, newQuestion);
        System.out.println("Вопрос добавлен.");
    }

    private static void addTeam() {
        if (currentQuiz == null) {
            System.out.println("Сначала создайте квиз.");
            return;
        }
        String name = getStringInput("Введите название команды: ");
        Team newTeam = new Team(name);
        quizService.addTeam(currentQuiz, newTeam);
        System.out.println("Команда '" + name + "' добавлена.");
    }

    private static void runQuiz() {
        if (currentQuiz == null || currentQuiz.isFinished()) {
            System.out.println("Квиз не создан или уже завершен.");
            return;
        }

        quizService.runQuiz(currentQuiz, scanner);
    }

    private static void showResults() {
        if (currentQuiz == null) {
            System.out.println("Нет активного квиза для отображения результатов.");
            return;
        }
        if (!currentQuiz.isFinished()) {
            System.out.println("Квиз еще не завершен.");
            return;
        }
        quizService.displayResults(currentQuiz);
    }
}