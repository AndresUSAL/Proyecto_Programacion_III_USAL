package model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BinaryRepository implements IRepository {

    private ArrayList<Question> questions;
    private File file;

    public BinaryRepository() throws RepositoryException {
        this.questions = new ArrayList<>();
        String home = System.getProperty("user.home");
        this.file = new File(home, "questions.bin");
        loadFromFile();
    }

    @SuppressWarnings("unchecked")
    private void loadFromFile() throws RepositoryException {
        if (!file.exists()) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (obj instanceof ArrayList<?>) {
                this.questions = (ArrayList<Question>) obj;
            }
        } catch (Exception e) {
            throw new RepositoryException("No se pudo cargar el fichero binario", e);
        }
    }

    private void saveToFile() throws RepositoryException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(questions);
        } catch (Exception e) {
            throw new RepositoryException("No se pudo guardar el fichero binario", e);
        }
    }

    @Override
    public Question addQuestion(Question q) throws RepositoryException {
        questions.add(q);
        saveToFile();
        return q;
    }

    @Override
    public void removeQuestion(Question q) throws RepositoryException {
        questions.remove(q);
        saveToFile();
    }

    @Override
    public Question modifyQuestion(Question q) throws RepositoryException {
        UUID id = q.getId();
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).getId().equals(id)) {
                questions.set(i, q);
                saveToFile();
                return q;
            }
        }
        throw new RepositoryException("Pregunta no encontrada");
    }

    @Override
    public List<Question> getAllQuestions() throws RepositoryException {
        return new ArrayList<>(questions);
    }

    @Override
    public void saveAll() throws RepositoryException {
        saveToFile();
    }
}
