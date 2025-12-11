package model;

import java.util.List;

public interface QuestionBackupIO {

    void exportQuestions(List<Question> questions) throws QuestionBackupIOException;

    List<Question> importQuestions() throws QuestionBackupIOException;

    String getBackupIODescription() throws QuestionBackupIOException;
}
