package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class Model {

    private IRepository repository;
    private QuestionBackupIO backupHandler;
    private ArrayList<QuestionCreator> questionCreators;

    private List<Question> examQuestions;
    private int examCurrentIndex;
    private int examCorrect;
    private int examIncorrect;
    private int examSkipped;
    private long examStartTime;
    private long examEndTime;

    public Model(IRepository repository, QuestionBackupIO backupHandler,
            ArrayList<QuestionCreator> questionCreators) {
        this.repository = repository;
        this.backupHandler = backupHandler;
        this.questionCreators = questionCreators;
        this.examQuestions = new ArrayList<>();
    }

    public String loadInitialData() {
        try {
            List<Question> questions = repository.getAllQuestions();
            return "Banco de preguntas cargado. Total: " + questions.size();
        } catch (RepositoryException e) {
            return "No se pudieron cargar las preguntas: " + e.getMessage();
        }
    }

    public String saveState() {
        try {
            repository.saveAll();
            return "Estado guardado correctamente";
        } catch (RepositoryException e) {
            return "Error al guardar el estado: " + e.getMessage();
        }
    }

    public Question createQuestion(String author, String topicsInput, String statement,
            String[] optionTexts, String[] optionRationales, int correctIndex) throws RepositoryException {

        HashSet<String> topics = parseTopics(topicsInput);
        List<Option> options = buildOptions(optionTexts, optionRationales, correctIndex);

        Question q = new Question(
                UUID.randomUUID(),
                author,
                topics,
                statement,
                options,
                LocalDateTime.now());

        return repository.addQuestion(q);
    }

    private HashSet<String> parseTopics(String topicsInput) {
        HashSet<String> topics = new HashSet<>();
        if (topicsInput != null) {
            String[] parts = topicsInput.split(",");
            for (String p : parts) {
                String trimmed = p.trim();
                if (!trimmed.isEmpty()) {
                    topics.add(trimmed.toUpperCase());
                }
            }
        }
        return topics;
    }

    private List<Option> buildOptions(String[] optionTexts, String[] optionRationales, int correctIndex) {
        ArrayList<Option> options = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            boolean correct = (i == correctIndex);
            Option opt = new Option(optionTexts[i], optionRationales[i], correct);
            options.add(opt);
        }
        return options;
    }

    public List<Question> getAllQuestionsOrderedByCreationDate() throws RepositoryException {
        List<Question> list = repository.getAllQuestions();
        Collections.sort(list, (a, b) -> a.getCreationDate().compareTo(b.getCreationDate()));
        return list;
    }

    public List<Question> getQuestionsByTopic(String topic) throws RepositoryException {
        String normalized = topic.toUpperCase();
        List<Question> all = repository.getAllQuestions();
        ArrayList<Question> filtered = new ArrayList<>();
        for (Question q : all) {
            if (q.getTopics().contains(normalized)) {
                filtered.add(q);
            }
        }
        Collections.sort(filtered, (a, b) -> a.getCreationDate().compareTo(b.getCreationDate()));
        return filtered;
    }

    public Question getQuestionById(UUID id) throws RepositoryException {
        List<Question> all = repository.getAllQuestions();
        for (Question q : all) {
            if (q.getId().equals(id)) {
                return q;
            }
        }
        throw new RepositoryException("Pregunta no encontrada");
    }

    public Question modifyQuestion(UUID id, String author, String topicsInput, String statement,
            String[] optionTexts, String[] optionRationales, int correctIndex) throws RepositoryException {

        Question existing = getQuestionById(id);

        HashSet<String> topics = parseTopics(topicsInput);
        List<Option> options = buildOptions(optionTexts, optionRationales, correctIndex);

        Question updated = new Question(
                existing.getId(),
                author,
                topics,
                statement,
                options,
                existing.getCreationDate());

        return repository.modifyQuestion(updated);
    }

    public void deleteQuestion(UUID id) throws RepositoryException {
        Question q = getQuestionById(id);
        repository.removeQuestion(q);
    }

    // Backup JSON

    public void exportQuestionsToJson(String fileName) throws RepositoryException, QuestionBackupIOException {
        if (backupHandler instanceof JSONQuestionBackupIO) {
            JSONQuestionBackupIO jsonBackup = (JSONQuestionBackupIO) backupHandler;
            jsonBackup.setFileName(fileName);
        }
        List<Question> questions = repository.getAllQuestions();
        backupHandler.exportQuestions(questions);
    }

    public int importQuestionsFromJson(String fileName) throws RepositoryException, QuestionBackupIOException {
        if (backupHandler instanceof JSONQuestionBackupIO) {
            JSONQuestionBackupIO jsonBackup = (JSONQuestionBackupIO) backupHandler;
            jsonBackup.setFileName(fileName);
        }
        List<Question> imported = backupHandler.importQuestions();
        List<Question> existing = repository.getAllQuestions();

        HashSet<UUID> existingIds = new HashSet<>();
        for (Question q : existing) {
            existingIds.add(q.getId());
        }

        int added = 0;
        for (Question q : imported) {
            if (!existingIds.contains(q.getId())) {
                repository.addQuestion(q);
                added++;
            }
        }
        return added;
    }

    public ArrayList<QuestionCreator> getQuestionCreators() {
        return questionCreators;
    }

    public Question createQuestionAutomatically(QuestionCreator creator, String topic)
            throws QuestionCreatorException {
        return creator.createQuestion(topic);
    }

    public Set<String> getAvailableTopics() throws RepositoryException {
        List<Question> all = repository.getAllQuestions();
        HashSet<String> topics = new HashSet<>();
        for (Question q : all) {
            topics.addAll(q.getTopics());
        }
        return topics;
    }

    public int getMaxQuestionsForTopic(String topic) throws RepositoryException {
        List<Question> all = repository.getAllQuestions();
        int count = 0;
        if ("ALL".equalsIgnoreCase(topic)) {
            return all.size();
        }
        String normalized = topic.toUpperCase();
        for (Question q : all) {
            if (q.getTopics().contains(normalized)) {
                count++;
            }
        }
        return count;
    }

    public void configureExam(String topic, int numQuestions) throws RepositoryException {
        List<Question> all = repository.getAllQuestions();
        ArrayList<Question> candidates = new ArrayList<>();

        if ("ALL".equalsIgnoreCase(topic)) {
            candidates.addAll(all);
        } else {
            String normalized = topic.toUpperCase();
            for (Question q : all) {
                if (q.getTopics().contains(normalized)) {
                    candidates.add(q);
                }
            }
        }

        Collections.shuffle(candidates);
        if (numQuestions < candidates.size()) {
            candidates = new ArrayList<>(candidates.subList(0, numQuestions));
        }

        this.examQuestions = candidates;
        this.examCurrentIndex = 0;
        this.examCorrect = 0;
        this.examIncorrect = 0;
        this.examSkipped = 0;
        this.examStartTime = System.currentTimeMillis();
        this.examEndTime = 0;
    }

    public boolean hasMoreExamQuestions() {
        return examCurrentIndex < examQuestions.size();
    }

    public Question getCurrentExamQuestion() {
        if (!hasMoreExamQuestions()) {
            return null;
        }
        return examQuestions.get(examCurrentIndex);
    }

    public String answerCurrentQuestion(Integer optionIndex) {
        if (!hasMoreExamQuestions()) {
            return "No hay mas preguntas";
        }

        Question q = examQuestions.get(examCurrentIndex);
        StringBuilder feedback = new StringBuilder();

        if (optionIndex == null) {
            examSkipped++;
            feedback.append("Pregunta no contestada.");
        } else {
            List<Option> options = q.getOptions();
            if (optionIndex < 0 || optionIndex >= options.size()) {
                examSkipped++;
                feedback.append("Respuesta fuera de rango. Se cuenta como no contestada.");
            } else {
                Option chosen = options.get(optionIndex);
                if (chosen.isCorrect()) {
                    examCorrect++;
                    feedback.append("Respuesta correcta. ");
                    feedback.append(chosen.getRationale());
                } else {
                    examIncorrect++;
                    feedback.append("Respuesta incorrecta. ");
                    feedback.append(chosen.getRationale());
                    for (Option opt : options) {
                        if (opt.isCorrect()) {
                            feedback.append(" La opcion correcta es: ");
                            feedback.append(opt.getText());
                            feedback.append(" (");
                            feedback.append(opt.getRationale());
                            feedback.append(")");
                            break;
                        }
                    }
                }
            }
        }

        examCurrentIndex++;
        if (!hasMoreExamQuestions()) {
            examEndTime = System.currentTimeMillis();
        }

        return feedback.toString();
    }

    public ExamResult getExamResult() {
        int total = examQuestions.size();
        double rawScore = examCorrect - (examIncorrect / 3.0);
        if (rawScore < 0) {
            rawScore = 0;
        }
        double scoreOver10 = 0.0;
        if (total > 0) {
            scoreOver10 = (rawScore / total) * 10.0;
        }
        long timeMillis = 0;
        if (examStartTime != 0 && examEndTime != 0) {
            timeMillis = examEndTime - examStartTime;
        }

        return new ExamResult(total, examCorrect, examIncorrect, examSkipped, scoreOver10, timeMillis);
    }

    public static class ExamResult {
        private int totalQuestions;
        private int correct;
        private int incorrect;
        private int skipped;
        private double scoreOver10;
        private long timeMillis;

        public ExamResult(int totalQuestions, int correct, int incorrect, int skipped,
                double scoreOver10, long timeMillis) {
            this.totalQuestions = totalQuestions;
            this.correct = correct;
            this.incorrect = incorrect;
            this.skipped = skipped;
            this.scoreOver10 = scoreOver10;
            this.timeMillis = timeMillis;
        }

        public int getTotalQuestions() {
            return totalQuestions;
        }

        public int getCorrect() {
            return correct;
        }

        public int getIncorrect() {
            return incorrect;
        }

        public int getSkipped() {
            return skipped;
        }

        public double getScoreOver10() {
            return scoreOver10;
        }

        public long getTimeMillis() {
            return timeMillis;
        }
    }
}
