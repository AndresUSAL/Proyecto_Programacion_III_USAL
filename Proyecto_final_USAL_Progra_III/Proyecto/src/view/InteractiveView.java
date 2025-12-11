package view;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.UUID;

import controller.Controller;
import model.Question;
import model.Option;
import model.RepositoryException;
import model.QuestionBackupIOException;
import model.QuestionCreator;
import model.QuestionCreatorException;
import model.Model;

public class InteractiveView extends BaseView {

    private Scanner scanner;

    public InteractiveView() {
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void init() {
        boolean exit = false;
        while (!exit) {
            showMainMenu();
            String option = scanner.nextLine().trim();
            switch (option) {
                case "1":
                    handleCrudMenu();
                    break;
                case "2":
                    handleBackupMenu();
                    break;
                case "3":
                    handleAutomaticQuestionMenu();
                    break;
                case "4":
                    handleExamMode();
                    break;
                case "q":
                case "Q":
                    exit = true;
                    controller.end();
                    break;
                default:
                    showErrorMessage("Opcion no valida");
                    break;
            }
        }
    }

    private void showMainMenu() {
        System.out.println();
        System.out.println("==== Examinador Megatron ====");
        System.out.println("1) Gestionar preguntas ");
        System.out.println("2) Importar / Exportar preguntas ");
        System.out.println("3) Crear pregunta automatica");
        System.out.println("4) Modo examen");
        System.out.println("q) Salir");
        System.out.print("Elija una opcion: ");
    }

    private void handleCrudMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("=== Menu CRUD ===");
            System.out.println("1) Crear nueva pregunta");
            System.out.println("2) Listar todas las preguntas");
            System.out.println("3) Listar preguntas por tema");
            System.out.println("4) Ver detalle de una pregunta");
            System.out.println("b) Volver");
            System.out.print("Opcion: ");
            String option = scanner.nextLine().trim();
            try {
                switch (option) {
                    case "1":
                        createQuestion();
                        break;
                    case "2":
                        listQuestions(false);
                        break;
                    case "3":
                        listQuestions(true);
                        break;
                    case "4":
                        showQuestionDetail();
                        break;
                    case "b":
                    case "B":
                        back = true;
                        break;
                    default:
                        showErrorMessage("Opcion no valida");
                        break;
                }
            } catch (RepositoryException e) {
                showErrorMessage("Error accediendo a las preguntas: " + e.getMessage());
            }
        }
    }

    private void createQuestion() throws RepositoryException {
        System.out.println();
        System.out.println("=== Crear nueva pregunta ===");
        String author = readNonEmptyString("Autor: ");
        String topicsInput = readNonEmptyString("Temas (separados por comas): ");
        String statement = readNonEmptyString("Enunciado: ");

        String[] optionTexts = new String[4];
        String[] optionRationales = new String[4];

        for (int i = 0; i < 4; i++) {
            System.out.println("Opcion " + (i + 1) + ":");
            optionTexts[i] = readNonEmptyString("  Texto: ");
            optionRationales[i] = readNonEmptyString("  Justificacion: ");
        }

        int correctIndex = readIntInRange("Numero de opcion correcta (1-4): ", 1, 4) - 1;

        Question q = controller.createQuestion(author, topicsInput, statement, optionTexts, optionRationales,
                correctIndex);
        showMessage("Pregunta creada con id: " + q.getId());
    }

    private void listQuestions(boolean filteredByTopic) throws RepositoryException {
        List<Question> questions;
        if (filteredByTopic) {
            String topic = readNonEmptyString("Tema a filtrar: ").toUpperCase();
            questions = controller.getQuestionsByTopic(topic);
        } else {
            questions = controller.getAllQuestionsOrdered();
        }

        if (questions.isEmpty()) {
            showMessage("No hay preguntas para mostrar");
            return;
        }

        System.out.println();
        System.out.println("Listado de preguntas:");
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            System.out.println((i + 1) + ". " + shortQuestionInfo(q));
        }
    }

    private void showQuestionDetail() throws RepositoryException {
        List<Question> questions = controller.getAllQuestionsOrdered();
        if (questions.isEmpty()) {
            showMessage("No hay preguntas disponibles");
            return;
        }

        System.out.println();
        System.out.println("Listado de preguntas:");
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            System.out.println((i + 1) + ". " + shortQuestionInfo(q));
        }
        int index = readIntInRange("Elige una pregunta por numero: ", 1, questions.size()) - 1;
        Question selected = questions.get(index);

        boolean back = false;
        while (!back) {
            printQuestionDetail(selected);
            System.out.println("1. Modificar");
            System.out.println("2. Eliminar");
            System.out.println("b. Volver");
            System.out.print("Opción: ");
            String option = scanner.nextLine().trim();
            switch (option) {
                case "1":
                    selected = modifyQuestion(selected);
                    break;
                case "2":
                    deleteQuestion(selected);
                    back = true;
                    break;
                case "b":
                case "B":
                    back = true;
                    break;
                default:
                    showErrorMessage("Opcion no valida");
                    break;
            }
        }
    }

    private Question modifyQuestion(Question q) throws RepositoryException {
        System.out.println();
        System.out.println("=== Modificar pregunta ===");
        System.out.println("Deja vacío para mantener el valor actual");

        System.out.println("Autor actual: " + q.getAuthor());
        System.out.print("Nuevo autor: ");
        String author = scanner.nextLine().trim();
        if (author.isEmpty()) {
            author = q.getAuthor();
        }

        System.out.println("Temas actuales: " + q.getTopics());
        System.out.print("Nuevos temas (separados por comas): ");
        String topicsInput = scanner.nextLine().trim();
        if (topicsInput.isEmpty()) {
            topicsInput = String.join(",", q.getTopics());
        }

        System.out.println("Enunciado actual: " + q.getStatement());
        System.out.print("Nuevo enunciado: ");
        String statement = scanner.nextLine().trim();
        if (statement.isEmpty()) {
            statement = q.getStatement();
        }

        String[] optionTexts = new String[4];
        String[] optionRationales = new String[4];
        int correctIndex = 0;

        List<Option> currentOptions = q.getOptions();
        for (int i = 0; i < 4; i++) {
            Option opt = currentOptions.get(i);
            System.out.println("Opcion " + (i + 1) + " actual: " + opt.getText());
            System.out.print("Nuevo texto (vacío para mantener): ");
            String text = scanner.nextLine().trim();
            if (text.isEmpty()) {
                text = opt.getText();
            }
            optionTexts[i] = text;

            System.out.println("Justificacion actual: " + opt.getRationale());
            System.out.print("Nueva justificación (vacío para mantener): ");
            String rationale = scanner.nextLine().trim();
            if (rationale.isEmpty()) {
                rationale = opt.getRationale();
            }
            optionRationales[i] = rationale;

            if (opt.isCorrect()) {
                correctIndex = i;
            }
        }

        System.out.println("Opcion correcta actual: " + (correctIndex + 1));
        System.out.print("Nueva opción correcta (1-4, vacio para mantener): ");
        String line = scanner.nextLine().trim();
        if (!line.isEmpty()) {
            try {
                int num = Integer.parseInt(line);
                if (num >= 1 && num <= 4) {
                    correctIndex = num - 1;
                } else {
                    showErrorMessage("Valor fuera de rango, se mantiene la opcion actual");
                }
            } catch (NumberFormatException e) {
                showErrorMessage("Valor no valido, se mantiene la opcióon actual");
            }
        }

        Question updated = controller.modifyQuestion(q.getId(), author, topicsInput,
                statement, optionTexts, optionRationales, correctIndex);
        showMessage("Pregunta modificada");
        return updated;
    }

    private void deleteQuestion(Question q) throws RepositoryException {
        System.out.print("¿Seguro que deseas eliminar la pregunta? (s/n): ");
        String answer = scanner.nextLine().trim().toLowerCase();
        if (answer.equals("s")) {
            controller.deleteQuestion(q.getId());
            showMessage("Pregunta eliminada");
        } else {
            showMessage("Operación cancelada");
        }
    }

    private void handleBackupMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("=== Importar / Exportar JSON ===");
            System.out.println("1) Exportar preguntas a JSON");
            System.out.println("2) Importar preguntas desde JSON");
            System.out.println("b) Volver");
            System.out.print("Opcion: ");
            String option = scanner.nextLine().trim();
            try {
                switch (option) {
                    case "1":
                        String fileNameExport = readNonEmptyString("Nombre del fichero (sin ruta): ");
                        controller.exportQuestions(fileNameExport);
                        showMessage("Exportacion completada");
                        break;
                    case "2":
                        String fileNameImport = readNonEmptyString("Nombre del fichero (sin ruta): ");
                        int imported = controller.importQuestions(fileNameImport);
                        showMessage("Importacion completada. Preguntas aniadidas: " + imported);
                        break;
                    case "b":
                    case "B":
                        back = true;
                        break;
                    default:
                        showErrorMessage("Opcion no valida");
                        break;
                }
            } catch (RepositoryException e) {
                showErrorMessage("Error de repositorio: " + e.getMessage());
            } catch (QuestionBackupIOException e) {
                showErrorMessage("Error en copia de seguridad: " + e.getMessage());
            }
        }
    }

    private void handleAutomaticQuestionMenu() {
        List<QuestionCreator> creators = controller.getQuestionCreators();
        if (creators == null || creators.isEmpty()) {
            showMessage("No hay creadores de preguntas automaticos disponibles");
            return;
        }

        System.out.println();
        System.out.println("=== Creacion automatica de preguntas ===");
        for (int i = 0; i < creators.size(); i++) {
            QuestionCreator c = creators.get(i);
            System.out.println((i + 1) + ". " + c.getQuestionCreatorDescription());
        }
        int index = readIntInRange("Elige un creador: ", 1, creators.size()) - 1;
        QuestionCreator creator = creators.get(index);

        String topic = readNonEmptyString("Tema para la pregunta automatica: ");

        try {
            Question q = controller.createQuestionAutomatically(creator, topic);
            System.out.println();
            System.out.println("Pregunta generada:");
            printQuestionDetail(q);
            System.out.print("¿Quieres guardar esta pregunta en el banco? (s/n): ");
            String answer = scanner.nextLine().trim().toLowerCase();
            if (answer.equals("s")) {
                controller.createQuestion(q.getAuthor(),
                        String.join(",", q.getTopics()),
                        q.getStatement(),
                        extractOptionTexts(q),
                        extractOptionRationales(q),
                        findCorrectOptionIndex(q));
                showMessage("Pregunta automatica guardada");
            } else {
                showMessage("Pregunta descartada");
            }
        } catch (QuestionCreatorException e) {
            showErrorMessage("Error creando la pregunta automatica: " + e.getMessage());
        } catch (RepositoryException e) {
            showErrorMessage("Error guardando la pregunta: " + e.getMessage());
        }
    }

    private void handleExamMode() {
        try {
            Set<String> topics = controller.getAvailableTopics();
            if (topics.isEmpty()) {
                showMessage("No hay preguntas disponibles para crear un examen");
                return;
            }

            System.out.println();
            System.out.println("=== Modo examen ===");
            List<String> topicsList = new ArrayList<>(topics);
            for (int i = 0; i < topicsList.size(); i++) {
                System.out.println((i + 1) + ". " + topicsList.get(i));
            }
            System.out.println((topicsList.size() + 1) + ". TODOS");

            int option = readIntInRange("Elige un tema: ", 1, topicsList.size() + 1);
            String selectedTopic;
            if (option == topicsList.size() + 1) {
                selectedTopic = "ALL";
            } else {
                selectedTopic = topicsList.get(option - 1);
            }

            int maxQuestions = controller.getMaxQuestionsForTopic(selectedTopic);
            if (maxQuestions == 0) {
                showMessage("No hay preguntas para ese tema");
                return;
            }

            int numQuestions = readIntInRange(
                    "Numero de preguntas del examen (1-" + maxQuestions + "): ", 1, maxQuestions);

            controller.configureExam(selectedTopic, numQuestions);
            showMessage("Examen configurado - Comienza ahora");

            while (controller.hasMoreExamQuestions()) {
                Question q = controller.getCurrentExamQuestion();
                System.out.println();
                printQuestionForExam(q);
                System.out.println("Elige opcion 1-4 o pulsa Enter para no responder");
                String line = scanner.nextLine().trim();
                Integer answerIndex = null;
                if (!line.isEmpty()) {
                    try {
                        int value = Integer.parseInt(line);
                        if (value >= 1 && value <= 4) {
                            answerIndex = value - 1;
                        } else {
                            showErrorMessage("Respuesta fuera de rango, se contará como no contestada");
                        }
                    } catch (NumberFormatException e) {
                        showErrorMessage("Respuesta no valida, se contara como no contestada");
                    }
                }
                String feedback = controller.answerCurrentQuestion(answerIndex);
                System.out.println(feedback);
            }

            Model.ExamResult result = controller.getExamResult();
            System.out.println();
            System.out.println("=== Resultado del examen ===");
            System.out.println("Preguntas totales: " + result.getTotalQuestions());
            System.out.println("Acertadas: " + result.getCorrect());
            System.out.println("Falladas: " + result.getIncorrect());
            System.out.println("No contestadas: " + result.getSkipped());
            System.out.println("Nota sobre 10: " + String.format("%.2f", result.getScoreOver10()));
            System.out.println("Tiempo empleado (segundos): "
                    + String.format("%.2f", result.getTimeMillis() / 1000.0));

        } catch (RepositoryException e) {
            showErrorMessage("Error durante el modo examen: " + e.getMessage());
        }
    }

    private String[] extractOptionTexts(Question q) {
        String[] texts = new String[4];
        for (int i = 0; i < 4; i++) {
            texts[i] = q.getOptions().get(i).getText();
        }
        return texts;
    }

    private String[] extractOptionRationales(Question q) {
        String[] rationales = new String[4];
        for (int i = 0; i < 4; i++) {
            rationales[i] = q.getOptions().get(i).getRationale();
        }
        return rationales;
    }

    private int findCorrectOptionIndex(Question q) {
        List<Option> options = q.getOptions();
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i).isCorrect()) {
                return i;
            }
        }
        return 0;
    }

    private void printQuestionForExam(Question q) {
        System.out.println("Tema(s): " + q.getTopics());
        System.out.println("Enunciado: " + q.getStatement());
        List<Option> options = q.getOptions();
        for (int i = 0; i < options.size(); i++) {
            Option opt = options.get(i);
            System.out.println((i + 1) + ". " + opt.getText());
        }
    }

    private String shortQuestionInfo(Question q) {
        return "[" + q.getId() + "] " + q.getStatement();
    }

    private void printQuestionDetail(Question q) {
        System.out.println();
        System.out.println("Id: " + q.getId());
        System.out.println("Autor: " + q.getAuthor());
        System.out.println("Temas: " + q.getTopics());
        System.out.println("Fecha creacion: " + q.getCreationDate());
        System.out.println("Enunciado: " + q.getStatement());
        List<Option> options = q.getOptions();
        for (int i = 0; i < options.size(); i++) {
            Option opt = options.get(i);
            System.out.println("Opcion " + (i + 1) + ": " + opt.getText());
            System.out.println("  Justificacion: " + opt.getRationale());
            System.out.println("  Correcta: " + opt.isCorrect());
        }
        System.out.println();
    }

    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            showErrorMessage("El valor no puede estar vacio");
        }
    }

    private int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
            }
            showErrorMessage("Introduce un numero entre " + min + " y " + max);
        }
    }

    @Override
    public void showMessage(String msg) {
        System.out.println(msg);
    }

    @Override
    public void showErrorMessage(String msg) {
        System.out.println("ERROR: " + msg);
    }

    @Override
    public void end() {
        System.out.println("Saliendo de Examinator 3000...");
    }
}
