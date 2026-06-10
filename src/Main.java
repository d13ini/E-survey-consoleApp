import repositories.ResponseRepository;
import repositories.SurveyRepository;
import repositories.UserRepository;
import services.ResponseService;
import services.SurveyService;
import services.UserService;
import utils.IdGeneratorInitializer;
import services.SurveyStatisticsService;

public static void main(String[] args) {

    SurveyRepository surveyRepo = new SurveyRepository();
    ResponseRepository responseRepo = new ResponseRepository();
    UserRepository userRepo = new UserRepository();

    SurveyService surveyService =
            new SurveyService(surveyRepo);

    ResponseService responseService =
            new ResponseService(
                    responseRepo,
                    surveyRepo);

    UserService userService =
            new UserService(userRepo);

    IdGeneratorInitializer.initialize(
            userRepo.findAll(),
            surveyRepo.findAll(),
            responseRepo.findAll()
    );
    SurveyStatisticsService statisticsService =
            new SurveyStatisticsService(responseRepo, surveyRepo);

    ConsoleApp app =
            new ConsoleApp(
                    surveyService,
                    responseService,
                    userService,
                    statisticsService);

    app.run();
}