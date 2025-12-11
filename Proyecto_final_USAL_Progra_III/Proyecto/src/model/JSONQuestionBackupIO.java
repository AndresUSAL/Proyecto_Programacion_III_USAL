package model;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;

public class JSONQuestionBackupIO implements QuestionBackupIO {

    private String fileName;

    public JSONQuestionBackupIO() {
        this.fileName = "backup.json";
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    private File getFile() {
        File file = new File(fileName);
        System.out.println("Usando fichero JSON en: " + file.getAbsolutePath());
        return file;
    }

    private static final DateTimeFormatter LDT_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private Gson createGson(boolean pretty) {
        GsonBuilder builder = new GsonBuilder();

        builder.registerTypeAdapter(LocalDateTime.class, new JsonSerializer<LocalDateTime>() {
            @Override
            public JsonElement serialize(LocalDateTime src, Type typeOfSrc, JsonSerializationContext context) {
                if (src == null) {
                    return null;
                }
                return new JsonPrimitive(src.format(LDT_FORMATTER));
            }
        });

        builder.registerTypeAdapter(LocalDateTime.class, new JsonDeserializer<LocalDateTime>() {
            @Override
            public LocalDateTime deserialize(JsonElement json, Type typeOfT, com.google.gson.JsonDeserializationContext context)
                    throws JsonParseException {
                if (json == null || json.isJsonNull()) {
                    return null;
                }
                String text = json.getAsString();
                return LocalDateTime.parse(text, LDT_FORMATTER);
            }
        });

        if (pretty) {
            builder.setPrettyPrinting();
        }

        return builder.create();
    }

    @Override
    public void exportQuestions(List<Question> questions) throws QuestionBackupIOException {
        File file = getFile();
        Gson gson = createGson(true);
        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(questions, writer);
        } catch (Exception e) {
            throw new QuestionBackupIOException("Error exportando a JSON", e);
        }
    }

    @Override
    public List<Question> importQuestions() throws QuestionBackupIOException {
        File file = getFile();
        if (!file.exists()) {
            throw new QuestionBackupIOException("El fichero JSON no existe");
        }
        Gson gson = createGson(false);
        try (FileReader reader = new FileReader(file)) {
            List<Question> questions = gson.fromJson(reader,
                    new TypeToken<ArrayList<Question>>() {}.getType());
            if (questions == null) {
                questions = new ArrayList<>();
            }
            return questions;
        } catch (Exception e) {
            throw new QuestionBackupIOException("Error importando desde JSON", e);
        }
    }

    @Override
    public String getBackupIODescription() {
        return "JSON backup handler";
    }
}
