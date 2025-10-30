import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Interactive Quiz Game with Categories and Scoring
 * Loads questions from JSON file and tracks performance
 */
public class QuizGame {
    private static final String QUESTIONS_FILE = "questions.json";
    private static List<Question> allQuestions = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    private static List<Integer> highScores = new ArrayList<>();
    private static final int TIME_LIMIT_SECONDS = 15;

    public static void main(String[] args) {
        System.out.println("=================================");
        System.out.println("      Interactive Quiz Game");
        System.out.println("=================================\n");

        loadQuestions();

        if (allQuestions.isEmpty()) {
            System.out.println("No questions available. Please check " + QUESTIONS_FILE);
            return;
        }

        boolean playAgain = true;
        while (playAgain) {
            playQuiz();

            System.out.print("\nPlay again? (y/n): ");
            playAgain = scanner.nextLine().trim().equalsIgnoreCase("y");
        }

        displayHighScores();
        System.out.println("\nThanks for playing!");
        scanner.close();
    }

    private static void playQuiz() {
        System.out.println("\n--- Select Category ---");
        Set<String> categories = allQuestions.stream()
                .map(Question::getCategory)
                .collect(Collectors.toSet());

        List<String> categoryList = new ArrayList<>(categories);
        categoryList.add(0, "All Categories");

        for (int i = 0; i < categoryList.size(); i++) {
            System.out.println((i + 1) + ". " + categoryList.get(i));
        }

        System.out.print("\nChoose category: ");
        int categoryChoice;
        try {
            categoryChoice = Integer.parseInt(scanner.nextLine().trim());
            if (categoryChoice < 1 || categoryChoice > categoryList.size()) {
                System.out.println("Invalid choice. Using all categories.");
                categoryChoice = 1;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Using all categories.");
            categoryChoice = 1;
        }

        List<Question> selectedQuestions;
        if (categoryChoice == 1) {
            selectedQuestions = new ArrayList<>(allQuestions);
        } else {
            String selectedCategory = categoryList.get(categoryChoice - 1);
            selectedQuestions = allQuestions.stream()
                    .filter(q -> q.getCategory().equals(selectedCategory))
                    .collect(Collectors.toList());
        }

        Collections.shuffle(selectedQuestions);
        int numQuestions = Math.min(10, selectedQuestions.size());
        selectedQuestions = selectedQuestions.subList(0, numQuestions);

        System.out.println("\n--- Quiz Starting! ---");
        System.out.println("Answer " + numQuestions + " questions");
        System.out.println("Each question has " + TIME_LIMIT_SECONDS + " seconds time limit");
        System.out.println("Type the number of your answer (1-4)\n");
        System.out.print("Press Enter to begin...");
        scanner.nextLine();

        int score = 0;
        int questionNum = 1;
        List<Boolean> results = new ArrayList<>();

        for (Question question : selectedQuestions) {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("Question " + questionNum + " of " + numQuestions);
            System.out.println("Category: " + question.getCategory());
            System.out.println("=".repeat(50));

            boolean correct = askQuestion(question);
            results.add(correct);

            if (correct) {
                score += 10;
                System.out.println("Correct! +10 points");
            } else {
                System.out.println("Wrong! The correct answer was: " + question.getCorrectAnswer());
            }

            System.out.println("Current Score: " + score + "/" + (questionNum * 10));
            questionNum++;

            if (questionNum <= numQuestions) {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        displayResults(score, numQuestions, results);
        highScores.add(score);
    }

    private static boolean askQuestion(Question question) {
        System.out.println("\n" + question.getQuestion());

        List<String> options = question.getOptions();
        for (int i = 0; i < options.size(); i++) {
            System.out.println((i + 1) + ". " + options.get(i));
        }

        // Timer thread
        Timer timer = new Timer();
        final boolean[] answered = {false};

        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (!answered[0]) {
                    System.out.println("\n\nTime's up!");
                }
            }
        }, TIME_LIMIT_SECONDS * 1000);

        System.out.print("\nYour answer (1-4): ");
        long startTime = System.currentTimeMillis();
        String input = scanner.nextLine().trim();
        long endTime = System.currentTimeMillis();

        answered[0] = true;
        timer.cancel();

        long timeTaken = (endTime - startTime) / 1000;
        if (timeTaken > TIME_LIMIT_SECONDS) {
            return false;
        }

        try {
            int answer = Integer.parseInt(input);
            if (answer < 1 || answer > options.size()) {
                return false;
            }
            return options.get(answer - 1).equals(question.getCorrectAnswer());
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static void displayResults(int score, int numQuestions, List<Boolean> results) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("              QUIZ COMPLETE!");
        System.out.println("=".repeat(50));

        int maxScore = numQuestions * 10;
        double percentage = (score * 100.0) / maxScore;

        System.out.println("\nFinal Score: " + score + "/" + maxScore);
        System.out.printf("Percentage: %.1f%%%n", percentage);

        System.out.println("\nAnswer Pattern: ");
        for (int i = 0; i < results.size(); i++) {
            System.out.print("Q" + (i + 1) + ": " + (results.get(i) ? "✓" : "✗") + "  ");
            if ((i + 1) % 5 == 0) System.out.println();
        }
        System.out.println();

        System.out.println("\nPerformance Rating:");
        if (percentage >= 90) {
            System.out.println("EXCELLENT! You're a quiz master!");
        } else if (percentage >= 70) {
            System.out.println("GOOD! Well done!");
        } else if (percentage >= 50) {
            System.out.println("FAIR. Keep learning!");
        } else {
            System.out.println("NEEDS IMPROVEMENT. Try again!");
        }
    }

    private static void displayHighScores() {
        if (highScores.isEmpty()) return;

        System.out.println("\n=== High Scores ===");
        Collections.sort(highScores, Collections.reverseOrder());

        int displayCount = Math.min(5, highScores.size());
        for (int i = 0; i < displayCount; i++) {
            System.out.println((i + 1) + ". " + highScores.get(i) + " points");
        }
    }

    private static void loadQuestions() {
        try {
            if (!Files.exists(Paths.get(QUESTIONS_FILE))) {
                createSampleQuestions();
            }

            String content = Files.readString(Paths.get(QUESTIONS_FILE));
            allQuestions = parseQuestions(content);
            System.out.println("Loaded " + allQuestions.size() + " questions");
        } catch (IOException e) {
            System.err.println("Error loading questions: " + e.getMessage());
            createDefaultQuestions();
        }
    }

    private static void createSampleQuestions() throws IOException {
        String json = "[\n" +
                "  {\n" +
                "    \"category\": \"Science\",\n" +
                "    \"question\": \"What is the chemical symbol for gold?\",\n" +
                "    \"options\": [\"Go\", \"Au\", \"Gd\", \"Ag\"],\n" +
                "    \"correct\": \"Au\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"category\": \"Science\",\n" +
                "    \"question\": \"What planet is known as the Red Planet?\",\n" +
                "    \"options\": [\"Venus\", \"Mars\", \"Jupiter\", \"Saturn\"],\n" +
                "    \"correct\": \"Mars\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"category\": \"History\",\n" +
                "    \"question\": \"In which year did World War II end?\",\n" +
                "    \"options\": [\"1943\", \"1944\", \"1945\", \"1946\"],\n" +
                "    \"correct\": \"1945\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"category\": \"History\",\n" +
                "    \"question\": \"Who was the first President of the United States?\",\n" +
                "    \"options\": [\"Thomas Jefferson\", \"George Washington\", \"John Adams\", \"Benjamin Franklin\"],\n" +
                "    \"correct\": \"George Washington\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"category\": \"Geography\",\n" +
                "    \"question\": \"What is the capital of France?\",\n" +
                "    \"options\": [\"London\", \"Berlin\", \"Paris\", \"Madrid\"],\n" +
                "    \"correct\": \"Paris\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"category\": \"Geography\",\n" +
                "    \"question\": \"Which is the largest ocean on Earth?\",\n" +
                "    \"options\": [\"Atlantic\", \"Indian\", \"Arctic\", \"Pacific\"],\n" +
                "    \"correct\": \"Pacific\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"category\": \"Technology\",\n" +
                "    \"question\": \"What does CPU stand for?\",\n" +
                "    \"options\": [\"Central Processing Unit\", \"Computer Personal Unit\", \"Central Program Utility\", \"Central Processor Universal\"],\n" +
                "    \"correct\": \"Central Processing Unit\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"category\": \"Technology\",\n" +
                "    \"question\": \"Who founded Microsoft?\",\n" +
                "    \"options\": [\"Steve Jobs\", \"Bill Gates\", \"Mark Zuckerberg\", \"Elon Musk\"],\n" +
                "    \"correct\": \"Bill Gates\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"category\": \"Sports\",\n" +
                "    \"question\": \"How many players are on a soccer team?\",\n" +
                "    \"options\": [\"9\", \"10\", \"11\", \"12\"],\n" +
                "    \"correct\": \"11\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"category\": \"Sports\",\n" +
                "    \"question\": \"What sport is known as 'the beautiful game'?\",\n" +
                "    \"options\": [\"Basketball\", \"Tennis\", \"Soccer\", \"Cricket\"],\n" +
                "    \"correct\": \"Soccer\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"category\": \"Movies\",\n" +
                "    \"question\": \"Which movie won the first Academy Award for Best Picture?\",\n" +
                "    \"options\": [\"Wings\", \"Sunrise\", \"The Jazz Singer\", \"Metropolis\"],\n" +
                "    \"correct\": \"Wings\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"category\": \"Movies\",\n" +
                "    \"question\": \"Who directed 'The Godfather'?\",\n" +
                "    \"options\": [\"Martin Scorsese\", \"Steven Spielberg\", \"Francis Ford Coppola\", \"Stanley Kubrick\"],\n" +
                "    \"correct\": \"Francis Ford Coppola\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"category\": \"Music\",\n" +
                "    \"question\": \"Which band released the album 'Abbey Road'?\",\n" +
                "    \"options\": [\"The Rolling Stones\", \"The Beatles\", \"Led Zeppelin\", \"Pink Floyd\"],\n" +
                "    \"correct\": \"The Beatles\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"category\": \"Music\",\n" +
                "    \"question\": \"How many strings does a standard guitar have?\",\n" +
                "    \"options\": [\"4\", \"5\", \"6\", \"7\"],\n" +
                "    \"correct\": \"6\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"category\": \"Literature\",\n" +
                "    \"question\": \"Who wrote 'Romeo and Juliet'?\",\n" +
                "    \"options\": [\"Charles Dickens\", \"William Shakespeare\", \"Jane Austen\", \"Mark Twain\"],\n" +
                "    \"correct\": \"William Shakespeare\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"category\": \"Literature\",\n" +
                "    \"question\": \"Which book begins with 'Call me Ishmael'?\",\n" +
                "    \"options\": [\"Moby Dick\", \"The Odyssey\", \"Treasure Island\", \"Robinson Crusoe\"],\n" +
                "    \"correct\": \"Moby Dick\"\n" +
                "  }\n" +
                "]";

        Files.writeString(Paths.get(QUESTIONS_FILE), json);
        System.out.println("Created sample questions file: " + QUESTIONS_FILE);
    }

    private static List<Question> parseQuestions(String json) {
        List<Question> questions = new ArrayList<>();
        String[] entries = json.split("\\{");

        for (String entry : entries) {
            if (entry.contains("\"question\"")) {
                try {
                    String category = extractValue(entry, "category");
                    String question = extractValue(entry, "question");
                    String correct = extractValue(entry, "correct");

                    List<String> options = extractArray(entry, "options");

                    if (!question.isEmpty() && !options.isEmpty() && !correct.isEmpty()) {
                        questions.add(new Question(category, question, options, correct));
                    }
                } catch (Exception e) {
                    // Skip malformed questions
                }
            }
        }

        return questions;
    }

    private static String extractValue(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*\"([^\"]+)\"";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : "";
    }

    private static List<String> extractArray(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*\\[([^\\]]+)\\]";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);

        if (m.find()) {
            String arrayContent = m.group(1);
            String[] items = arrayContent.split(",");
            List<String> result = new ArrayList<>();
            for (String item : items) {
                result.add(item.trim().replaceAll("\"", ""));
            }
            return result;
        }
        return new ArrayList<>();
    }

    private static void createDefaultQuestions() {
        allQuestions.add(new Question("Science", "What is H2O?",
                Arrays.asList("Hydrogen", "Water", "Oxygen", "Helium"), "Water"));
        allQuestions.add(new Question("Math", "What is 2 + 2?",
                Arrays.asList("3", "4", "5", "6"), "4"));
    }
}

/**
 * Question class representing a quiz question
 */
class Question {
    private String category;
    private String question;
    private List<String> options;
    private String correctAnswer;

    public Question(String category, String question, List<String> options, String correctAnswer) {
        this.category = category;
        this.question = question;
        this.options = options;
        this.correctAnswer = correctAnswer;
    }

    public String getCategory() { return category; }
    public String getQuestion() { return question; }
    public List<String> getOptions() { return options; }
    public String getCorrectAnswer() { return correctAnswer; }
}
