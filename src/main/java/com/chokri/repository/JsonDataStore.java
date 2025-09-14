package com.chokri.repository;

import com.chokri.model.question.*;
import com.chokri.model.quiz.Quiz;
import com.chokri.model.submission.Submission;
import com.chokri.model.user.User;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class JsonDataStore {
    private final ObjectMapper mapper;
    private final String DATA_DIR;
    private final String QUIZ_FILE = "quiz.json";
    private final String QUESTIONS_FILE = "questions.json";
    private final String SUBMISSIONS_FILE = "submissions.json";
    private final String USER_FILE = "user.json";
    private List<Quiz> quizzes;
    private List<Submission> submissions;

    /**
     * Constructeur avec répertoire de données configurable
     *
     * @param dataDir Le répertoire où stocker les données
     */
    public JsonDataStore(String dataDir) {
        this.DATA_DIR = dataDir;
        mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        mapper.registerModule(new JavaTimeModule()); // Pour gérer les LocalDateTime

        ensureDataDirectoryExists();
        ensureFilesExist();
        quizzes = loadQuizzes();
        submissions = loadSubmissions();
    }

    /**
     * Crée une instance de JsonDataStore pour les tests, utilisant un répertoire temporaire
     *
     * @param tempDir Le répertoire temporaire à utiliser
     * @return Une instance de JsonDataStore configurée pour les tests
     */
    public static JsonDataStore createForTest(Path tempDir) {
        return new JsonDataStore(tempDir.toString());
    }

    private void ensureFilesExist() {
        ensureQuestionsFileExists();
        ensureSubmissionsFileExists();
    }

    private void ensureQuestionsFileExists() {
        File file = Paths.get(DATA_DIR, QUESTIONS_FILE).toFile();
        if (!file.exists()) {
            try {
                Files.write(file.toPath(), "[]".getBytes());
            } catch (IOException e) {
                System.err.println("Erreur lors de la création du fichier de questions: " + e.getMessage());
            }
        }
    }

    private void ensureSubmissionsFileExists() {
        File file = Paths.get(DATA_DIR, SUBMISSIONS_FILE).toFile();
        if (!file.exists()) {
            try {
                Files.write(file.toPath(), "[]".getBytes());
            } catch (IOException e) {
                System.err.println("Erreur lors de la création du fichier de soumissions: " + e.getMessage());
            }
        }
    }


    private void ensureDataDirectoryExists() {
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
    }

    private List<Quiz> loadQuizzes() {
        File file = Paths.get(DATA_DIR, QUIZ_FILE).toFile();
        if (file.exists()) {
            try {
                return mapper.readValue(file, new TypeReference<List<Quiz>>() {
                });
            } catch (IOException e) {
                System.err.println("Erreur lors du chargement des quizzes: " + e.getMessage());
                return new ArrayList<>();
            }
        }
        return new ArrayList<>();
    }

    public boolean saveQuiz(Quiz quiz) {
        if (quiz == null) return false;

        try {
            // Mettre à jour ou ajouter le quiz
            Optional<Quiz> existingQuiz = quizzes.stream()
                    .filter(q -> q.getId().equals(quiz.getId()))
                    .findFirst();

            existingQuiz.ifPresent(value -> quizzes.remove(value));
            quizzes.add(quiz);

            // Sauvegarder tous les quiz
            return saveQuizzes();
        } catch (Exception e) {
            System.err.println("Erreur lors de la sauvegarde du quiz: " + e.getMessage());
            return false;
        }
    }

    private boolean saveQuizzes() {
        File targetFile = Paths.get(DATA_DIR, QUIZ_FILE).toFile();
        File tempFile = Paths.get(DATA_DIR, QUIZ_FILE + ".tmp").toFile();

        try {
            ensureDataDirectoryExists();
            mapper.writeValue(tempFile, quizzes);
            Files.move(tempFile.toPath(), targetFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde des quizzes: " + e.getMessage());
            if (tempFile.exists()) {
                tempFile.delete();
            }
            return false;
        }
    }

    public List<Quiz> getAllQuizzes() {
        return new ArrayList<>(quizzes);
    }

    public Optional<Quiz> getQuizById(String id) {
        return quizzes.stream()
                .filter(quiz -> quiz.getId().equals(id))
                .findFirst();
    }

    public boolean deleteQuiz(String id) {
        if (id == null || id.isEmpty()) {
            return false;
        }
        boolean removed = quizzes.removeIf(quiz -> quiz.getId().equals(id));
        if (removed) {
            return saveQuizzes();
        }
        return false;
    }

    public boolean updateQuiz(Quiz quiz) {
        if (quiz == null || quiz.getId() == null) {
            return false;
        }
        return saveQuiz(quiz);
    }

    public List<Question> getAllQuestions() {
        File file = Paths.get(DATA_DIR, QUESTIONS_FILE).toFile();
        List<Question> questions = new ArrayList<>();

        if (!file.exists()) {
            ensureQuestionsFileExists();
            return questions;
        }

        try {
            // On lit le fichier comme un tableau de JsonNode
            ArrayNode arrayNode = (ArrayNode) mapper.readTree(file);

            // Pour chaque élément, on détecte le type et on convertit en la classe appropriée
            for (JsonNode node : arrayNode) {
                if (node.has("type")) {
                    String type = node.get("type").asText();
                    Question question = switch (type) {
                        case "text" -> mapper.treeToValue(node, QuestionText.class);
                        case "qcm" -> mapper.treeToValue(node, QuestionQCM.class);
                        case "numeric" -> mapper.treeToValue(node, QuestionNum.class);
                        case "yesno" -> mapper.treeToValue(node, QuestionYesNo.class);
                        default -> mapper.treeToValue(node, Question.class);
                    };

                    if (question != null) {
                        questions.add(question);
                    }
                }
            }

            return questions;
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement des questions: " + e.getMessage());
            return questions;
        }
    }

    public void saveQuestions(List<Question> questions) {
        File targetFile = Paths.get(DATA_DIR, QUESTIONS_FILE).toFile();
        File tempFile = Paths.get(DATA_DIR, QUESTIONS_FILE + ".tmp").toFile();

        try {
            ensureDataDirectoryExists();

            if (questions == null) {
                questions = new ArrayList<>();
            }

            // Création d'un ArrayNode pour contenir les questions
            ArrayNode arrayNode = mapper.createArrayNode();

            // Pour chaque question, on crée un ObjectNode avec le type approprié
            for (Question question : questions) {
                ObjectNode questionNode = mapper.valueToTree(question);

                // Ajout de la propriété "type" selon la classe
                if (question instanceof QuestionText) {
                    questionNode.put("type", "text");
                } else if (question instanceof QuestionQCM) {
                    questionNode.put("type", "qcm");
                } else if (question instanceof QuestionNum) {
                    questionNode.put("type", "numeric");
                } else if (question instanceof QuestionYesNo) {
                    questionNode.put("type", "yesno");
                } else if (question.getClass() == Question.class) {
                    // Si c'est une instance directe de Question (sans être une sous-classe)
                    questionNode.put("type", "open");
                }

                arrayNode.add(questionNode);
            }

            // Écriture d'abord dans un fichier temporaire
            mapper.writeValue(tempFile, arrayNode);

            // Puis renommer atomiquement
            Files.move(tempFile.toPath(), targetFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);

        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde des questions: " + e.getMessage());
            // Nettoyer le fichier temporaire en cas d'erreur
            if (tempFile.exists()) {
                tempFile.delete();
            }
            throw new RuntimeException("Erreur lors de la sauvegarde des questions", e);
        }
    }

    public Optional<Question> getQuestionById(String id) {
        return getAllQuestions().stream()
                .filter(question -> question.getId().equals(id))
                .findFirst();
    }

    private List<Submission> loadSubmissions() {
        File file = Paths.get(DATA_DIR, SUBMISSIONS_FILE).toFile();
        if (file.exists()) {
            try {
                return mapper.readValue(file, new TypeReference<List<Submission>>() {
                });
            } catch (IOException e) {
                System.err.println("Erreur lors du chargement des soumissions: " + e.getMessage());
                return new ArrayList<>();
            }
        }
        return new ArrayList<>();
    }

    public boolean saveSubmission(Submission submission) {
        if (submission == null) return false;

        // Mettre à jour ou ajouter la soumission
        Optional<Submission> existingSubmission = submissions.stream()
                .filter(s -> s.getId().equals(submission.getId()))
                .findFirst();

        existingSubmission.ifPresent(value -> submissions.remove(value));
        submissions.add(submission);

        // Sauvegarder toutes les soumissions
        return saveSubmissions();
    }

    private boolean saveSubmissions() {
        File targetFile = Paths.get(DATA_DIR, SUBMISSIONS_FILE).toFile();
        File tempFile = Paths.get(DATA_DIR, SUBMISSIONS_FILE + ".tmp").toFile();

        try {
            ensureDataDirectoryExists();
            mapper.writeValue(tempFile, submissions);
            Files.move(tempFile.toPath(), targetFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde des soumissions: " + e.getMessage());
            if (tempFile.exists()) {
                tempFile.delete();
            }
            return false;
        }
    }

    public List<Submission> getAllSubmissions() {
        return new ArrayList<>(submissions);
    }

    public Optional<Submission> getSubmissionById(String id) {
        return submissions.stream()
                .filter(submission -> submission.getId().equals(id))
                .findFirst();
    }

    public void deleteSubmission(String id) {
        submissions.removeIf(submission -> submission.getId().equals(id));
        saveSubmissions();
    }

    public void updateSubmission(Submission submission) {
        deleteSubmission(submission.getId());
        saveSubmission(submission);
    }

    public List<Submission> getSubmissionsByQuizId(String quizId) {
        return submissions.stream()
                .filter(submission -> submission.getQuizId().equals(quizId))
                .collect(Collectors.toList());
    }

    /**
     * Récupère toutes les questions associées à un quiz spécifique
     *
     * @param quizId L'identifiant du quiz
     * @return Liste des questions du quiz
     */
    public List<Question> getQuestionsForQuiz(String quizId) {
        // Récupérer le quiz
        Optional<Quiz> optionalQuiz = getQuizById(quizId);
        if (optionalQuiz.isEmpty()) {
            return new ArrayList<>();
        }

        Quiz quiz = optionalQuiz.get();
        List<String> questionIds = quiz.getQuestionIds();

        if (questionIds == null || questionIds.isEmpty()) {
            return new ArrayList<>();
        }

        // Récupérer toutes les questions
        List<Question> allQuestions = getAllQuestions();

        // Filtrer les questions qui font partie du quiz
        return allQuestions.stream()
                .filter(q -> questionIds.contains(q.getId()))
                .collect(Collectors.toList());
    }

    /**
     * Vérifie si un étudiant a déjà soumis un quiz spécifique
     *
     * @param studentId L'identifiant de l'étudiant
     * @param quizId    L'identifiant du quiz
     * @return true si l'étudiant a déjà soumis ce quiz, false sinon
     */
    public boolean hasStudentSubmittedQuiz(String studentId, String quizId) {
        if (studentId == null || quizId == null) {
            return false;
        }

        return submissions.stream()
                .anyMatch(submission ->
                        studentId.equals(submission.getStudentId()) &&
                                quizId.equals(submission.getQuizId())
                );
    }

    /**
     * Récupère les soumissions pour un étudiant spécifique
     *
     * @param studentId L'identifiant de l'étudiant
     * @return Une liste des soumissions de l'étudiant
     */
    public List<Submission> getSubmissionsForStudent(String studentId) {
        if (studentId == null) {
            return new ArrayList<>();
        }

        return submissions.stream()
                .filter(submission -> studentId.equals(submission.getStudentId()))
                .toList();
    }

    /**
     * Retourne tous les utilisateurs
     *
     * @return Liste des utilisateurs, vide si le fichier n'existe pas ou en cas d'erreur
     */
    public List<User> getAllUsers() {
        File file = Paths.get(DATA_DIR, USER_FILE).toFile();
        if (!file.exists()) {
            try {
                Files.write(file.toPath(), "[]".getBytes());
            } catch (IOException e) {
                System.err.println("Erreur lors de la création du fichier users: " + e.getMessage());
            }
            return new ArrayList<>();
        }
        try {
            return mapper.readValue(file, new TypeReference<List<User>>() {
            });
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement des utilisateurs: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Récupère un utilisateur par son ID
     *
     * @param userId L'ID de l'utilisateur
     * @return Optional contenant l'utilisateur si trouvé, vide sinon
     */
    public Optional<User> getUserById(String userId) {
        return getAllUsers().stream()
                .filter(user -> user.getId().equals(userId))
                .findFirst();
    }

    /**
     * Sauvegarde la liste des utilisateurs dans le fichier JSON
     *
     * @param user La liste des utilisateurs à sauvegarder
     * @return true si la sauvegarde a réussi, false sinon
     */
    public boolean saveUser(User user) {
        if (user == null || user.getId() == null) return false;
        List<User> users = getAllUsers();
        users.removeIf(u -> u.getId().equals(user.getId()));
        users.add(user);
        return writeUsers(users);
    }

    /**
     * Supprime un utilisateur par son ID
     *
     * @param userId L'ID de l'utilisateur à supprimer
     * @return true si la suppression a réussi, false sinon
     */
    public boolean deleteUser(String userId) {
        List<User> users = getAllUsers();
        boolean removed = users.removeIf(u -> u.getId().equals(userId));
        if (removed) {
            return writeUsers(users);
        }
        return false;
    }

    /**
     * Écrit la liste des utilisateurs dans le fichier JSON de manière atomique
     *
     * @param users La liste des utilisateurs à écrire
     * @return true si l'écriture a réussi, false sinon
     */
    private boolean writeUsers(List<User> users) {
        File targetFile = Paths.get(DATA_DIR, USER_FILE).toFile();
        File tempFile = Paths.get(DATA_DIR, USER_FILE + ".tmp").toFile();
        try {
            mapper.writeValue(tempFile, users);
            Files.move(tempFile.toPath(), targetFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde des utilisateurs: " + e.getMessage());
            if (tempFile.exists()) tempFile.delete();
            return false;
        }
    }

}