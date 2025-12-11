package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.UUID;

public class GeminiQuestionCreator implements QuestionCreator {

    private String modelId;
    private String apiKey;
    private String questionCreatorDescription;

    public GeminiQuestionCreator(String modelId, String apiKey) {
        this.modelId = modelId;
        this.apiKey = apiKey;
        this.questionCreatorDescription = "Gemini Question Creator (" + modelId + ")";
    }

    @Override
    public Question createQuestion(String topic) throws QuestionCreatorException {
        try {
            String upperTopic = topic.toUpperCase();

            HashSet<String> topics = new HashSet<>();
            topics.add(upperTopic);

            String statement = "Pregunta automatica sobre " + topic + ": ¿qué afirmacion es correcta?";

            ArrayList<Option> options = new ArrayList<>();
            options.add(new Option("Definicion basica del tema " + topic,
                    "Es una descripcion general sencilla del tema", true));
            options.add(new Option("Afirmacion falsa relacionada con " + topic,
                    "Este enunciado no es correcto para el tema", false));
            options.add(new Option("Otra afirmacion falsa sobre " + topic,
                    "Tampoco describe bien el tema", false));
            options.add(new Option("Respuesta que no tiene relacion con " + topic,
                    "No esta conectada con el tema tratado", false));

            Question q = new Question(
                    UUID.randomUUID(),
                    "Gemini-" + modelId,
                    topics,
                    statement,
                    options,
                    LocalDateTime.now());

            return q;
        } catch (Exception e) {
            throw new QuestionCreatorException("Error creando la pregunta automatica", e);
        }
    }

    @Override
    public String getQuestionCreatorDescription() {
        return questionCreatorDescription;
    }
}
