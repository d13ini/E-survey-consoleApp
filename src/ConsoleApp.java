import exceptions.InvalidAnswerException;
import exceptions.SurveyNotFoundException;
import models.*;
import services.ResponseService;
import services.SurveyService;
import services.SurveyStatisticsService;
import services.UserService;
import utils.ConsoleUtils;
import utils.IdGenerator;


import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class ConsoleApp {

    private final Scanner         scanner = new Scanner(System.in);
    private final SurveyService   surveyService;
    private final ResponseService responseService;
    private final UserService     userService;
    private final Admin           admin;
    private       User            currentUser = null;
    private final SurveyStatisticsService statisticsService;

    public ConsoleApp(SurveyService ss, ResponseService rs, UserService us, SurveyStatisticsService statisticsService) {
        this.surveyService   = ss;
        this.responseService = rs;
        this.userService     = us;
        this.statisticsService = statisticsService;
        this.admin = new Admin("Admin", "admin123");
    }

    // ──────────────────────────── LOOP KRYESOR ───────────────────────────

    public void run() {
        System.out.println("╔═══════════════════════════════════╗");
        System.out.println("║    Survey Management System       ║");
        System.out.println("╚═══════════════════════════════════╝");
        boolean running = true;
        while (running) {
            if      (currentUser == null)              running = showLoginMenu();
            else if (currentUser instanceof Admin)     showAdminMenu();
            else                                       showUserMenu();
        }
        System.out.println("\nMirupafshim!");
    }

    // ──────────────────────────── LOGIN ──────────────────────────────────

    private boolean showLoginMenu() {
        System.out.println("\n--- MENU KRYESORE ---");
        System.out.println("1. Hyr si Admin");
        System.out.println("2. Hyr si User ekzistues");
        System.out.println("3. Regjistrohu si User i ri");
        System.out.println("0. Dil");
        System.out.print("Zgjidhni: ");
        switch (scanner.nextLine().trim()) {
            case "1" -> loginAdmin();
            case "2" -> loginUser();
            case "3" -> registerUser();
            case "0" -> { return false; }
            default  -> System.out.println("Zgjedhje e pavlefshme.");
        }
        return true;
    }

    private void loginAdmin() {
        System.out.print("Fjalëkalimi: ");
        String pwd = scanner.nextLine().trim();
        if (admin.authenticate(pwd)) {
            currentUser = admin;
            System.out.println("✓ Mirë se erdhe, " + admin.getName() + "!");
        } else {
            System.out.println("✗ Fjalëkalim i gabuar.");
        }
    }

    private void loginUser() {

        System.out.print(
                "Perdorni Username ose ID per log in:");

        String input =
                scanner.nextLine().trim();

        Integer id =
                ConsoleUtils.parseInteger(input);

        User user;

        if (id != null) {

            user =
                    userService.getUser(id);

        } else {

            user =
                    userService.getUserByName(input);
        }

        if (user == null) {

            System.out.println(
                    "User nuk u gjet.");

        } else {

            currentUser = user;

            System.out.println(
                    "✓ Mirë se erdhe, "
                            + user.getName()
                            + "!");
        }
    }

    private void registerUser() {
        System.out.print("Emri juaj: ");
        String name = scanner.nextLine().trim();
        try {if (userService.getUserByName(name) != null) {

            System.out.println(
                    "Ky username ekziston,ju lutem zgjidhni nje username te veqant");

            return;
        }

            User user = userService.createUser(new User(name));
            currentUser = user;
            System.out.println("✓ U regjistrove " +user.getName() + " me ID: " + user.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("Gabim: " + e.getMessage());
        }
    }

    // ──────────────────────────── MENU ADMIN ─────────────────────────────

    private void showAdminMenu() {
        System.out.println("\n--- ADMIN MENU ---");
        System.out.println("1. Krijo Survey të re");
        System.out.println("2. Shto Pyetje te Survey");
        System.out.println("3. Listo të gjitha Surveys");
        System.out.println("4. Shiko Survey me detaje");
        System.out.println("5. Shiko Përgjigjet e Survey");
        System.out.println("6. Fshi Survey");
        System.out.println("7. Shiko User-at");
        System.out.println("8. Shiko Statistikat e Survey");
        System.out.println("0. Logout");
        System.out.print("Zgjidhni: ");
        switch (scanner.nextLine().trim()) {
            case "1" -> createSurvey();
            case "2" -> addQuestion();
            case "3" -> listSurveys();
            case "4" -> viewSurveyDetails();
            case "5" -> viewSurveyResponses();
            case "6" -> deleteSurvey();
            case "7" -> listUsers();
            case "8" -> viewSurveyStatistics();
            case "0" -> logout();
            default  -> System.out.println("Zgjedhje e pavlefshme.");
        }
    }




    private void createSurvey() {
        System.out.print("Titulli i Survey: ");
        String title = scanner.nextLine().trim();
        try {
            Survey s = surveyService.createSurvey(
                    new Survey(IdGenerator.getInstance().nextId(), title));
            System.out.println("✓ Survey u krijua! ID: " + s.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("Gabim: " + e.getMessage());
        }
    }

    private void addQuestion() {
        Survey survey = chooseSurvey();
        if (survey == null) return;

        System.out.print("Teksti i pyetjes: ");
        String text = scanner.nextLine().trim();
        if (text.isEmpty()) { System.out.println("Teksti nuk mund të jetë bosh."); return; }

        System.out.print("E detyrueshme? (y/n): ");
        boolean required = scanner.nextLine().trim().equalsIgnoreCase("y");

        System.out.println("Lloji:  1=TEXT  2=PO/JO  3=ZGJEDHJE  4=VLERËSIM");
        System.out.print("Zgjidhni llojin: ");
        String type = scanner.nextLine().trim();

        int qId = IdGenerator.getInstance().nextId();
        try {
            Question<?> q = buildQuestion(type, qId, text, required);
            if (q == null) return;
            survey.addQuestion(q);
            surveyService.saveChanges();
            System.out.println("✓ Pyetja u shtua!");

        } catch (IllegalArgumentException e) {
            System.out.println("Gabim: " + e.getMessage());
        }
    }

    private Question<?> buildQuestion(String type, int id, String text, boolean required) {
        switch (type) {
            case "1":
                return new TextQuestion(id, text, required);
            case "2":
                return new TrueFalseQuestion(id, text, required);
            case "3": {
                List<String> opts = new ArrayList<>();
                System.out.println("Shto opsionet (shkruaj 'fund' kur të kesh mbaruar, min. 2):");
                while (true) {
                    System.out.print("  Opsioni: ");
                    String opt = scanner.nextLine().trim();
                    if (opt.equalsIgnoreCase("fund")) {
                        if (opts.size() < 2) System.out.println("  Nevojiten të paktën 2 opsione.");
                        else break;
                    } else if (!opt.isEmpty()) {
                        opts.add(opt);
                    }
                }
                return new MultipleChoiceQuestion(id, text, opts, required);
            }
            case "4": {
                System.out.print("Vlera min: ");
                Integer min = ConsoleUtils.parseInteger(scanner.nextLine());
                System.out.print("Vlera max: ");
                Integer max = ConsoleUtils.parseInteger(scanner.nextLine());
                if (min == null || max == null) { System.out.println("Vlera e pavlefshme."); return null; }
                return new RatingQuestion(id, text, min, max, required);
            }
            default:
                System.out.println("Lloj i panjohur.");
                return null;
        }
    }

    private void listSurveys() {
        List<Survey> list = surveyService.listSurveys();
        if (list.isEmpty()) { System.out.println("Nuk ka surveys."); return; }
        System.out.println("\n=== LISTA E SURVEYS ===");
        for (Survey s : list) {
            System.out.println("  [" + s.getId() + "] " + s.getTitle()
                    + " (" + s.getQuestions().size() + " pyetje)");
        }
    }

    private void viewSurveyDetails() {
        Survey survey = chooseSurvey();
        if (survey != null) survey.display();  // Displayable — polimorfizëm
    }

    private void viewSurveyResponses() {
        Survey survey = chooseSurvey();
        if (survey == null) return;
        List<Response> responses = responseService.getResponsesForSurvey(survey.getId());
        if (responses.isEmpty()) { System.out.println("Nuk ka përgjigje për këtë survey."); return; }
        System.out.println("\n=== PËRGJIGJET (" + responses.size() + ") ===");
        for (Response r : responses) {

            User user =
                    userService.getUser(
                            r.getUserId());

            System.out.println(
                    "\n================================");

            System.out.println(
                    "Përgjigje #"
                            + r.getId());

            System.out.println(
                    "Survey: "
                            + survey.getTitle());

            System.out.println(
                    "User: "
                            + (user != null
                            ? user.getName()
                            : "Anonim"));
            System.out.println(
                    "Data: "
                            + r.getSubmittedAt());

            System.out.println(
                    "================================");

            for (Answer<?> answer :
                    r.getAnswers()) {

                Question<?> question =
                        survey.findQuestionById(
                                answer.getQuestionId());

                if (question != null) {

                    System.out.println(
                            "\n"
                                    + question.getText());

                    System.out.println(
                            answer.getValue());
                }
            }

            System.out.println(
                    "\n--------------------------------");
        }
    }


    private void listUsers() {

        List<User> users =
                userService.listUsers();

        if (users.isEmpty()) {

            System.out.println(
                    "Nuk ka usera.");

            return;
        }

        System.out.println(
                "\n=== USERAT E REGJISTRUAR ===");

        for (User user : users) {

            user.display();
        }
    }

    private void deleteSurvey() {
        Survey survey = chooseSurvey();
        if (survey == null) return;
        surveyService.deleteSurvey(survey.getId());
        System.out.println("✓ Survey #" + survey.getId() + " u fshi.");
    }

    // ──────────────────────────── MENU USER ──────────────────────────────

    private void showUserMenu() {
        System.out.println("\n--- USER MENU [" + currentUser.getName() + "] ---");
        System.out.println("1. Shiko Surveys");
        System.out.println("2. Plotëso Survey");
        System.out.println("3. Përgjigjet e mia");
        System.out.println("0. Logout");
        System.out.print("Zgjidhni: ");
        switch (scanner.nextLine().trim()) {
            case "1" -> listSurveys();
            case "2" -> fillSurvey();
            case "3" -> viewMyResponses();
            case "0" -> logout();
            default  -> System.out.println("Zgjedhje e pavlefshme.");
        }
    }

    private void fillSurvey() {
        Survey survey = chooseSurvey();
        if (survey == null) return;
        if (survey.getQuestions().isEmpty()) {
            System.out.println("Ky survey nuk ka pyetje ende.");
            return;
        }

        System.out.println("\n=== PLOTËSO: " + survey.getTitle() + " ===");
        Response response = new Response(
                IdGenerator.getInstance().nextId(),
                survey.getId(),
                currentUser.getId());

        for (Question<?> q : survey.getQuestions()) {
            q.display();  // polimorfizëm — çdo lloj pyetjeje shfaq udhëzimet e veta
            if (!q.isRequired()) System.out.println("  (Opsionale — shtypni Enter për të kaluar)");

            boolean answered = false;
            while (!answered) {
                System.out.print("  > ");
                String raw = scanner.nextLine();
                Object parsed =
                        q.parseAnswer(raw);

                if (ConsoleUtils.validateQuestionAnswer(q, parsed)) {
                    if (parsed != null) {
                        response.addAnswer(ConsoleUtils.createAnswer(q.getId(), parsed));
                    }
                    answered = true;
                } else {
                    System.out.println("  ⚠ Përgjigje e pavlefshme. Provo përsëri.");
                }
            }
        }

        try {
            responseService.submitResponse(response);
            System.out.println("✓ Përgjigjet u dërguan me sukses!");
        } catch (InvalidAnswerException e) {
            System.out.println("Gabim gjatë dërgimit: " + e.getMessage());
        }
    }


    private void viewMyResponses() {
        List<Response> myResponses = responseService.getResponsesForUser(currentUser.getId());
        if (myResponses.isEmpty()) { System.out.println("Nuk keni dhënë asnjë përgjigje."); return; }
        System.out.println("\n=== PËRGJIGJET E MIA ===");
        for (Response r : myResponses) {

            Survey survey =
                    surveyService.getSurvey(
                            r.getSurveyId());

            System.out.println(
                    "\n================================");

            System.out.println(
                    "Survey: "
                            + survey.getTitle());

            System.out.println(
                    "================================");

            for (Answer<?> answer :
                    r.getAnswers()) {

                Question<?> question =
                        survey.findQuestionById(
                                answer.getQuestionId());

                if (question != null) {

                    System.out.println(
                            "\n"
                                    + question.getText() + ":");

                    System.out.println(
                            answer.getValue());
                }
            }

            System.out.println(
                    "\n--------------------------------");
        }
        
        
    }
    private void viewSurveyStatistics() {
        Survey survey = chooseSurvey();
        if (survey == null) return;
        statisticsService.printSurveyStatistics(survey.getId());
    }

    // ──────────────────────────── HELPERS ────────────────────────────────

    private Survey chooseSurvey() {
        List<Survey> list = surveyService.listSurveys();
        if (list.isEmpty()) { System.out.println("Nuk ka surveys."); return null; }
        System.out.println("\n=== ZGJEDH SURVEY ===");
        for (Survey s : list) {
            System.out.println("  [" + s.getId() + "] " + s.getTitle()
                    + " (" + s.getQuestions().size() + " pyetje)");
        }
        System.out.print("ID e Survey: ");
        Integer id = ConsoleUtils.parseInteger(scanner.nextLine());
        if (id == null) { System.out.println("ID e pavlefshme."); return null; }
        try {
            return surveyService.getSurvey(id);
        } catch (SurveyNotFoundException e) {
            System.out.println("Survey nuk u gjet.");
            return null;
        }
    }

    private void logout() {
        System.out.println("U çkyçët, " + currentUser.getName() + ".");
        currentUser = null;
    }
   
}