import java.io.*;
import java.util.*;

/**
 * CodeQuest: An Interactive Programming Quiz System
 * A Java-powered terminal game that makes learning programming fun.
 *
 * - You start with 3 lives.
 * - Answer multiple-choice questions: correct = points + gold, wrong = lose a life.
 * - Points decide your RANK (shown at the end or on game over).
 * - Gold is spent in the SHOP on items that help you.
 * - Lives run out = automatic GAME OVER.
 *
 * Compile:  javac CodeQuest.java
 * Run:      java CodeQuest
 */
public class Main {

    
    //  Settings
    
    static final int START_LIVES = 3;
    static final int MAX_LIVES = 5;
    static final int QUESTIONS_PER_LEVEL = 6;
    static final int LEVELS = 3;
    static final String SCORE_FILE = "codequest_scores.txt";

    static final int PRICE_LIFE = 60, PRICE_FIFTY = 25, PRICE_SKIP = 30, PRICE_DOUBLE = 35;

    
    //  Terminal colours (auto-disabled where ANSI is not supported)
    
    static final boolean COLOR = System.getenv("NO_COLOR") == null
            && (!System.getProperty("os.name", "").toLowerCase().contains("win")
            || System.getenv("WT_SESSION") != null);

    static String c(String code, String text) {
        return COLOR ? "\u001B[" + code + "m" + text + "\u001B[0m" : text;
    }
    static String green(String s)  { return c("92", s); }
    static String red(String s)    { return c("91", s); }
    static String yellow(String s) { return c("93", s); }
    static String cyan(String s)   { return c("96", s); }
    static String magenta(String s){ return c("95", s); }
    static String bold(String s)   { return c("1", s); }
    static String dim(String s)    { return c("90", s); }

    
    //  Question data
    
    static final class Question {
        final String category, text, explanation;
        final String[] options; // options[0] is ALWAYS the correct answer (shuffled when asked)
        final int level;        // 1 = easy, 2 = medium, 3 = hard

        Question(int level, String category, String text, String explanation, String... options) {
            this.level = level; this.category = category; this.text = text;
            this.explanation = explanation; this.options = options;
        }
    }

    final List<Question> bank = new ArrayList<>();

    void q(int lvl, String cat, String text, String expl, String right, String w1, String w2, String w3) {
        bank.add(new Question(lvl, cat, text, expl, right, w1, w2, w3));
    }

    void loadQuestions() {
        // ---------------- LEVEL 1 : EASY ----------------
        q(1, "Java", "Which keyword is used to create a new object in Java?",
                "The 'new' keyword allocates memory and calls the constructor, e.g. new Scanner(System.in).",
                "new", "create", "make", "object");
        q(1, "Java", "Which symbol ends a statement in Java?",
                "Java statements are terminated with a semicolon (;).",
                ";", ":", ".", ",");
        q(1, "Web", "What does HTML stand for?",
                "HTML = HyperText Markup Language. It describes the structure of web pages.",
                "HyperText Markup Language", "High Text Machine Language", "Hyper Transfer Markup Link", "Home Tool Markup Language");
        q(1, "Java", "Which data type is used to store whole numbers in Java?",
                "int stores 32-bit whole numbers. double is for decimals, boolean for true/false.",
                "int", "String", "boolean", "double");
        q(1, "Hardware", "What does CPU stand for?",
                "The Central Processing Unit is the 'brain' of the computer that executes instructions.",
                "Central Processing Unit", "Computer Personal Unit", "Central Program Utility", "Control Processing Union");
        q(1, "General", "Which of these is NOT a programming language?",
                "HTTP is a communication protocol used by browsers and servers, not a programming language.",
                "HTTP", "Python", "Java", "C++");
        q(1, "Basics", "Which loop keeps repeating while its condition is true?",
                "A while loop checks its condition before every pass and repeats until it becomes false.",
                "while", "if", "switch", "import");
        q(1, "Java", "Which method is the starting point of a Java program?",
                "The JVM looks for public static void main(String[] args) to start running your code.",
                "main", "start", "run", "begin");
        q(1, "Database", "What does SQL stand for?",
                "SQL = Structured Query Language, used to talk to relational databases.",
                "Structured Query Language", "Simple Question Logic", "System Query Library", "Sequential Query Layout");
        q(1, "Java", "Which symbols start a single-line comment in Java?",
                "// comments out the rest of the line. # is used in Python, <!-- --> in HTML.",
                "//", "#", "<!-- -->", "--");

        // ---------------- LEVEL 2 : MEDIUM ----------------
        q(2, "Java", "What is the result of 7 / 2 when both numbers are int in Java?",
                "Integer division drops the decimal part, so 7 / 2 = 3.",
                "3", "3.5", "4", "2");
        q(2, "OOP", "Which OOP concept hides the internal data of a class using private fields?",
                "Encapsulation bundles data with methods and restricts direct access to it.",
                "Encapsulation", "Polymorphism", "Recursion", "Compilation");
        q(2, "Java", "What is the index of the first element of an array in Java?",
                "Java arrays are zero-indexed, so the first element is at index 0.",
                "0", "1", "-1", "It depends on the array");
        q(2, "Java", "Which keyword prevents a class from being inherited?",
                "A class declared 'final' cannot be extended. String is a famous example.",
                "final", "static", "private", "abstract");
        q(2, "Database", "Which SQL command is used to retrieve data from a table?",
                "SELECT reads rows from a table, e.g. SELECT * FROM students;",
                "SELECT", "GET", "FETCHROW", "OPEN");
        q(2, "Java", "Which method should you use to compare the CONTENT of two Strings?",
                "== compares references; equals() compares the actual characters.",
                "equals()", "==", "compareRef()", "same()");
        q(2, "Data Structures", "Which data structure follows the LIFO (Last In, First Out) rule?",
                "A stack: the last item pushed is the first item popped, like a pile of plates.",
                "Stack", "Queue", "Array", "Linked list");
        q(2, "Networking", "Which HTTP status code means 'Not Found'?",
                "404 means the server could not find the requested resource.",
                "404", "200", "500", "301");
        q(2, "Java", "What is the result of 10 % 3 in Java?",
                "% is the modulus (remainder) operator. 10 divided by 3 leaves a remainder of 1.",
                "1", "3", "0", "3.33");
        q(2, "OOP", "Which keyword is used in Java to inherit from another class?",
                "'extends' makes a subclass inherit fields and methods of a superclass.",
                "extends", "implements", "inherits", "super");

        // ---------------- LEVEL 3 : HARD ----------------
        q(3, "Algorithms", "What is the time complexity of binary search on a sorted array?",
                "Binary search halves the search range every step, giving O(log n).",
                "O(log n)", "O(n)", "O(n^2)", "O(1)");
        q(3, "Java", "Which Java collection does NOT allow duplicate elements?",
                "A Set (such as HashSet) stores only unique elements.",
                "HashSet", "ArrayList", "LinkedList", "Vector");
        q(3, "Java", "Which of these is a CHECKED exception?",
                "IOException must be caught or declared; the others are unchecked (runtime) exceptions.",
                "IOException", "NullPointerException", "ArithmeticException", "ArrayIndexOutOfBoundsException");
        q(3, "Java", "What does the 'static' keyword on a method mean?",
                "A static method belongs to the class itself, so you can call it without creating an object.",
                "It belongs to the class, not to an object", "It cannot return a value",
                "It can only be called once", "It is automatically private");
        q(3, "Database", "Which SQL clause filters the results of GROUP BY?",
                "WHERE filters rows before grouping; HAVING filters the groups after aggregation.",
                "HAVING", "WHERE", "FILTER", "ORDER");
        q(3, "Java", "What does System.out.println(\"5\" + 3 + 2); print?",
                "Because \"5\" is a String, + concatenates left to right: \"5\"+3 = \"53\", then \"53\"+2 = \"532\".",
                "532", "10", "55", "37");
        q(3, "Software Eng.", "In the SOLID principles, what does the letter 'S' stand for?",
                "S = Single Responsibility Principle: a class should have only one reason to change.",
                "Single Responsibility", "Static Binding", "Structured Syntax", "Simple Serialization");
        q(3, "Java", "Which block ALWAYS runs after try/catch, whether or not an exception happened?",
                "The finally block is used for cleanup such as closing files or connections.",
                "finally", "catch", "throw", "default");
        q(3, "Algorithms", "Which sorting algorithm uses a pivot and has O(n log n) average time?",
                "Quick sort partitions the data around a pivot and sorts each part recursively.",
                "Quick sort", "Bubble sort", "Insertion sort", "Selection sort");
        q(3, "Tools", "Which Git command merges another branch into your current branch?",
                "git merge <branch> combines the histories of two branches.",
                "git merge", "git clone", "git init", "git status");
    }

    // ------------------------------------------------------------------
    //  Player state
    
    final Scanner in = new Scanner(System.in);
    final Random rnd = new Random();

    String name;
    int lives, points, gold, correct, wrong, skipped, streak, bestStreak;
    int fifty, skips, doubles;       // inventory
    boolean doubleActive;

    void resetPlayer() {
        lives = START_LIVES; points = 0; gold = 0; correct = 0; wrong = 0; skipped = 0;
        streak = 0; bestStreak = 0; fifty = 0; skips = 0; doubles = 0; doubleActive = false;
    }

    // ------------------------------------------------------------------
    //  Helpers
   
    String read() {
        if (!in.hasNextLine()) {
            System.out.println("\nInput closed. Goodbye!");
            System.exit(0);
        }
        return in.nextLine().trim();
    }

    void pause() {
        System.out.print(dim("\n  Press ENTER to continue..."));
        read();
    }

    String line(char ch, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(ch);
        return sb.toString();
    }

    void banner(String text) {
        System.out.println();
        System.out.println(cyan("  +" + line('=', 56) + "+"));
        int pad = (56 - text.length()) / 2;
        System.out.println(cyan("  |") + line(' ', pad) + bold(text) + line(' ', 56 - pad - text.length()) + cyan("|"));
        System.out.println(cyan("  +" + line('=', 56) + "+"));
    }

    String livesBar() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lives; i++) sb.append("<3 ");
        return red(sb.toString().trim());
    }

    void hud() {
        System.out.println(dim("  " + line('-', 58)));
        System.out.println("  Lives: " + livesBar() + "   Points: " + yellow(String.valueOf(points))
                + "   Gold: " + yellow(String.valueOf(gold)) + "   Streak: " + cyan(String.valueOf(streak)));
        System.out.println("  Items: 50/50 x" + fifty + "  |  Skip x" + skips + "  |  Double x" + doubles
                + (doubleActive ? magenta("  [DOUBLE POINTS ACTIVE]") : ""));
        System.out.println(dim("  " + line('-', 58)));
    }

    // ------------------------------------------------------------------
    //  Menu
    // ------------------------------------------------------------------
    void run() {
        loadQuestions();
        while (true) {
            banner("C O D E Q U E S T");
            System.out.println(magenta("       An Interactive Programming Quiz System"));
            System.out.println();
            System.out.println("   [1] Start Game");
            System.out.println("   [2] How to Play");
            System.out.println("   [3] Hall of Fame");
            System.out.println("   [4] Quit");
            System.out.print("\n  > ");
            String choice = read();
            switch (choice) {
                case "1": playGame(); break;
                case "2": howToPlay(); break;
                case "3": showHallOfFame(); pause(); break;
                case "4": System.out.println(green("\n  Keep coding! See you next time, adventurer.\n")); return;
                default: System.out.println(red("  Please choose 1-4."));
            }
        }
    }

    void howToPlay() {
        banner("HOW TO PLAY");
        System.out.println("  * You begin with " + START_LIVES + " lives. Wrong answer = lose 1 life.");
        System.out.println("  * Lives reach 0 = GAME OVER.");
        System.out.println("  * Correct answers earn POINTS (for your rank) and GOLD (for the shop).");
        System.out.println("  * Harder questions are worth more. 3 correct in a row = streak bonus!");
        System.out.println("  * There are " + LEVELS + " levels of " + QUESTIONS_PER_LEVEL + " questions: Easy, Medium, Hard.");
        System.out.println("  * Visit the SHOP between levels to spend your gold:");
        System.out.println("       Extra Life ... " + PRICE_LIFE + "g  (max " + MAX_LIVES + " lives)");
        System.out.println("       50/50 ........ " + PRICE_FIFTY + "g  (removes two wrong answers)");
        System.out.println("       Skip ......... " + PRICE_SKIP + "g  (skip a question, no penalty)");
        System.out.println("       Double Points  " + PRICE_DOUBLE + "g  (next answer earns 2x points)");
        System.out.println("  * During a question type:  1-4 = answer,  F = 50/50,  K = skip,  X = double points");
        pause();
    }

    // ------------------------------------------------------------------
    //  Game flow
    // ------------------------------------------------------------------
    void playGame() {
        resetPlayer();
        System.out.print("\n  Enter your hero name: ");
        name = read();
        if (name.isEmpty()) name = "Player";
        if (name.length() > 16) name = name.substring(0, 16);
        name = name.replace(",", " ");

        String[] levelNames = {"EASY", "MEDIUM", "HARD"};
        boolean survived = true;

        for (int lvl = 1; lvl <= LEVELS && survived; lvl++) {
            banner("LEVEL " + lvl + " - " + levelNames[lvl - 1]);
            List<Question> pool = new ArrayList<>();
            for (Question qu : bank) if (qu.level == lvl) pool.add(qu);
            Collections.shuffle(pool, rnd);
            int count = Math.min(QUESTIONS_PER_LEVEL, pool.size());

            for (int i = 0; i < count; i++) {
                askQuestion(pool.get(i), i + 1, count, lvl);
                if (lives <= 0) { survived = false; break; }
            }
            if (survived && lvl < LEVELS) {
                System.out.println(green("\n  Level " + lvl + " cleared!"));
                shop();
            }
        }
        showResults(survived);
    }

    void askQuestion(Question qu, int num, int total, int lvl) {
        // shuffle options, remember where the right answer ended up
        List<Integer> order = new ArrayList<>(Arrays.asList(0, 1, 2, 3));
        Collections.shuffle(order, rnd);
        int rightSlot = order.indexOf(0);
        boolean[] hidden = new boolean[4];
        boolean fiftyUsed = false;

        System.out.println();
        hud();
        System.out.println("  " + bold("Question " + num + "/" + total) + dim("   [" + qu.category + "]"));
        System.out.println("\n  " + yellow(qu.text) + "\n");

        while (true) {
            for (int i = 0; i < 4; i++) {
                if (hidden[i]) System.out.println("   " + dim((i + 1) + ") ----"));
                else System.out.println("   " + cyan(String.valueOf(i + 1)) + ") " + qu.options[order.get(i)]);
            }
            System.out.print("\n  Your answer (1-4, F=50/50, K=skip, X=double) > ");
            String in1 = read().toUpperCase();

            if (in1.equals("F")) {
                if (fifty <= 0) { System.out.println(red("  You have no 50/50 items.")); }
                else if (fiftyUsed) { System.out.println(red("  Already used on this question.")); }
                else {
                    fifty--; fiftyUsed = true;
                    int removed = 0;
                    List<Integer> slots = new ArrayList<>(Arrays.asList(0, 1, 2, 3));
                    Collections.shuffle(slots, rnd);
                    for (int s : slots) if (s != rightSlot && removed < 2) { hidden[s] = true; removed++; }
                    System.out.println(green("  50/50 used! Two wrong answers removed.\n"));
                }
            } else if (in1.equals("K")) {
                if (skips <= 0) System.out.println(red("  You have no Skip items."));
                else {
                    skips--; skipped++;
                    System.out.println(yellow("\n  Question skipped. Answer: " + qu.options[0]));
                    System.out.println(dim("  " + qu.explanation));
                    return;
                }
            } else if (in1.equals("X")) {
                if (doubleActive) System.out.println(red("  Double Points is already active."));
                else if (doubles <= 0) System.out.println(red("  You have no Double Points items."));
                else { doubles--; doubleActive = true; System.out.println(magenta("  Double Points active for this answer!\n")); }
            } else if (in1.matches("[1-4]")) {
                int pick = Integer.parseInt(in1) - 1;
                if (hidden[pick]) { System.out.println(red("  That option was removed.")); }
                else { resolve(qu, pick == rightSlot, lvl); return; }
            } else {
                System.out.println(red("  Invalid input. Type 1, 2, 3, 4, F, K or X."));
            }
        }
    }

    void resolve(Question qu, boolean isRight, int lvl) {
        if (isRight) {
            correct++; streak++;
            bestStreak = Math.max(bestStreak, streak);
            int pts = lvl * 10;
            int g = lvl == 1 ? 10 : lvl == 2 ? 15 : 25;
            int bonus = streak >= 3 ? 5 : 0;
            pts += bonus;
            if (doubleActive) { pts *= 2; doubleActive = false; }
            points += pts; gold += g;
            System.out.println(green("\n  CORRECT! ") + "+" + pts + " points, +" + g + " gold"
                    + (bonus > 0 ? yellow("  (streak bonus!)") : ""));
        } else {
            wrong++; streak = 0; lives--;
            doubleActive = false;
            System.out.println(red("\n  WRONG! ") + "You lost a life.  Correct answer: " + green(qu.options[0]));
        }
        System.out.println(dim("  " + qu.explanation));
        if (lives <= 0) System.out.println(red("\n  You have no lives left..."));
    }

    // ------------------------------------------------------------------
    //  Shop
    // ------------------------------------------------------------------
    void shop() {
        while (true) {
            banner("ITEM SHOP");
            System.out.println("  Your gold: " + yellow(String.valueOf(gold)) + "     Lives: " + livesBar());
            System.out.println();
            System.out.println("   [1] Extra Life ........ " + PRICE_LIFE + "g   (you have " + lives + "/" + MAX_LIVES + ")");
            System.out.println("   [2] 50/50 ............. " + PRICE_FIFTY + "g   (you have " + fifty + ")");
            System.out.println("   [3] Skip Question ..... " + PRICE_SKIP + "g   (you have " + skips + ")");
            System.out.println("   [4] Double Points ..... " + PRICE_DOUBLE + "g   (you have " + doubles + ")");
            System.out.println("   [0] Leave shop & continue");
            System.out.print("\n  > ");
            String ch = read();
            switch (ch) {
                case "0": return;
                case "1":
                    if (lives >= MAX_LIVES) System.out.println(red("  You already have the maximum lives."));
                    else if (spend(PRICE_LIFE)) { lives++; System.out.println(green("  +1 life!")); }
                    break;
                case "2": if (spend(PRICE_FIFTY)) { fifty++; System.out.println(green("  50/50 purchased!")); } break;
                case "3": if (spend(PRICE_SKIP)) { skips++; System.out.println(green("  Skip purchased!")); } break;
                case "4": if (spend(PRICE_DOUBLE)) { doubles++; System.out.println(green("  Double Points purchased!")); } break;
                default: System.out.println(red("  Choose 0-4."));
            }
        }
    }

    boolean spend(int price) {
        if (gold < price) { System.out.println(red("  Not enough gold!")); return false; }
        gold -= price;
        return true;
    }

    // ------------------------------------------------------------------
    //  Results, rank and Hall of Fame
    // ------------------------------------------------------------------
    String rankFor(int pts) {
        if (pts >= 320) return "Grandmaster Programmer";
        if (pts >= 220) return "Senior Developer";
        if (pts >= 120) return "Code Apprentice";
        if (pts >= 50)  return "Junior Coder";
        return "Bug Spawner";
    }

    void showResults(boolean survived) {
        if (survived) banner("QUEST COMPLETE!");
        else banner("GAME OVER");
        int answered = correct + wrong;
        int acc = answered == 0 ? 0 : (int) Math.round(100.0 * correct / answered);
        String rank = rankFor(points);

        System.out.println();
        System.out.println("  Player ........ " + bold(name));
        System.out.println("  Final points .. " + yellow(String.valueOf(points)));
        System.out.println("  Gold left ..... " + gold);
        System.out.println("  Correct ....... " + green(String.valueOf(correct)) + "   Wrong: " + red(String.valueOf(wrong))
                + "   Skipped: " + skipped);
        System.out.println("  Accuracy ...... " + acc + "%");
        System.out.println("  Best streak ... " + bestStreak);
        System.out.println();
        System.out.println("  RANK: " + magenta(bold(rank)));
        System.out.println(survived
                ? green("  You survived every level. Fantastic work!")
                : red("  You ran out of lives. Review the explanations and try again!"));

        saveScore(name, points, rank);
        showHallOfFame();
        pause();
    }

    void saveScore(String player, int pts, String rank) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(SCORE_FILE, true))) {
            pw.println(player + "," + pts + "," + rank);
        } catch (IOException e) {
            System.out.println(dim("  (Could not save score: " + e.getMessage() + ")"));
        }
    }

    void showHallOfFame() {
        List<String[]> rows = new ArrayList<>();
        File f = new File(SCORE_FILE);
        if (f.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                String ln;
                while ((ln = br.readLine()) != null) {
                    String[] p = ln.split(",", 3);
                    if (p.length == 3) {
                        try { Integer.parseInt(p[1].trim()); rows.add(p); } catch (NumberFormatException ignored) { }
                    }
                }
            } catch (IOException ignored) { }
        }
        rows.sort((a, b) -> Integer.parseInt(b[1].trim()) - Integer.parseInt(a[1].trim()));
        banner("HALL OF FAME");
        if (rows.isEmpty()) System.out.println("  No scores yet. Be the first legend!");
        for (int i = 0; i < Math.min(5, rows.size()); i++) {
            String[] r = rows.get(i);
            System.out.println(String.format("   %d. %-16s %5s pts   %s", i + 1, r[0], r[1].trim(), r[2]));
        }
    }

    // ------------------------------------------------------------------
    public static void main(String[] args) {
        new Main().run();
    }
}
