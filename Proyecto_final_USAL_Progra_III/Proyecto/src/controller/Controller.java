package controller;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import model.Model;
import model.Question;
import model.RepositoryException;
import model.QuestionBackupIOException;
import model.QuestionCreatorException;
import view.BaseView;
import model.QuestionCreator;


public class Controller {

    private Model model;
    private BaseView view;

    public Controller(Model model, BaseView view) {
        this.model = model;
        this.view = view;
    }

    public void start() {
        String message = model.loadInitialData();
        view.showMessage(message);
        view.init();
    }

    public void end() {
        String message = model.saveState();
        view.showMessage(message);
        view.end();
    }

    public Question createQuestion(String author, String topicsInput, String statement,
            String[] optionTexts, String[] optionRationales, int correctIndex) throws RepositoryException {
        return model.createQuestion(author, topicsInput, statement, optionTexts, optionRationales, correctIndex);
    }

    public List<Question> getAllQuestionsOrdered() throws RepositoryException {
        return model.getAllQuestionsOrderedByCreationDate();
    }

    public List<Question> getQuestionsByTopic(String topic) throws RepositoryException {
        return model.getQuestionsByTopic(topic);
    }

    public Question getQuestionById(UUID id) throws RepositoryException {
        return model.getQuestionById(id);
    }

    public Question modifyQuestion(UUID id, String author, String topicsInput, String statement,
            String[] optionTexts, String[] optionRationales, int correctIndex) throws RepositoryException {
        return model.modifyQuestion(id, author, topicsInput, statement, optionTexts, optionRationales, correctIndex);
    }

    public void deleteQuestion(UUID id) throws RepositoryException {
        model.deleteQuestion(id);
    }

    public void exportQuestions(String fileName) throws RepositoryException, QuestionBackupIOException {
        model.exportQuestionsToJson(fileName);
    }

    public int importQuestions(String fileName) throws RepositoryException, QuestionBackupIOException {
        return model.importQuestionsFromJson(fileName);
    }


    public List<QuestionCreator> getQuestionCreators() {
        return model.getQuestionCreators();
    }

    public Question createQuestionAutomatically(QuestionCreator creator, String topic)
            throws QuestionCreatorException, RepositoryException {
        return model.createQuestionAutomatically(creator, topic);
    }

    public Set<String> getAvailableTopics() throws RepositoryException {
        return model.getAvailableTopics();
    }

    public int getMaxQuestionsForTopic(String topic) throws RepositoryException {
        return model.getMaxQuestionsForTopic(topic);
    }

    public void configureExam(String topic, int numQuestions) throws RepositoryException {
        model.configureExam(topic, numQuestions);
    }

    public Question getCurrentExamQuestion() {
        return model.getCurrentExamQuestion();
    }

    public String answerCurrentQuestion(Integer optionIndex) {
        return model.answerCurrentQuestion(optionIndex);
    }

    public boolean hasMoreExamQuestions() {
        return model.hasMoreExamQuestions();
    }

    public Model.ExamResult getExamResult() {
        return model.getExamResult();
    }
}
