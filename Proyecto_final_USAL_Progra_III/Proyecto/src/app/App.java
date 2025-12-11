package app;

import java.util.ArrayList;

import controller.Controller;
import model.BinaryRepository;
import model.IRepository;
import model.JSONQuestionBackupIO;
import model.Model;
import model.QuestionBackupIO;
import model.QuestionCreator;
import model.GeminiQuestionCreator;
import model.RepositoryException;
import view.BaseView;
import view.InteractiveView;

public class App {

    public static void main(String[] args) {
        try {
            IRepository repository = new BinaryRepository();
            QuestionBackupIO backupHandler = new JSONQuestionBackupIO();
            ArrayList<QuestionCreator> questionCreators = new ArrayList<>();

            for (int i = 0; i < args.length; i++) {
                if ("-question-creator".equals(args[i]) && i + 2 < args.length) {
                    String modelId = args[i + 1];
                    String apiKey = args[i + 2];
                    QuestionCreator creator = new GeminiQuestionCreator(modelId, apiKey);
                    questionCreators.add(creator);
                    i += 2;
                }
            }

            Model model = new Model(repository, backupHandler, questionCreators);
            BaseView view = new InteractiveView();

            Controller controller = new Controller(model, view);
            view.setController(controller);

            controller.start();
        } catch (RepositoryException e) {
            System.out.println("Error al iniciar la aplicacion: " + e.getMessage());
        }
    }
}
