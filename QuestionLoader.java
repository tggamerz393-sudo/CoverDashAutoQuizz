package com.coverdash.autoquiz.manager;

import com.coverdash.autoquiz.CoverDashAutoQuiz;
import com.coverdash.autoquiz.model.Question;
import org.bukkit.configuration.file.FileConfiguration;
import java.util.*;
import java.util.logging.Level;

public class QuestionLoader {
    private final CoverDashAutoQuiz plugin;
    private final List<Question> questions = new ArrayList<>();

    public QuestionLoader(CoverDashAutoQuiz plugin) { this.plugin = plugin; }

    @SuppressWarnings("unchecked")
    public void loadQuestions() {
        questions.clear();
        FileConfiguration config = plugin.getFileManager().get("questions.yml");
        List<?> list = config.getList("questions");
        if (list == null) return;

        for (Object item : list) {
            if (item instanceof Map) {
                try {
                    Map<?, ?> map = (Map<?, ?>) item;
                    String id = String.valueOf(map.get("id"));
                    String text = String.valueOf(map.get("question"));
                    List<String> answers = new ArrayList<>();
                    Object rawAnswers = map.get("answers");
                    if (rawAnswers instanceof List) {
                        for (Object ans : (List<?>) rawAnswers) answers.add(String.valueOf(ans));
                    } else {
                        answers.add(String.valueOf(rawAnswers));
                    }
                    questions.add(new Question(id, text, answers));
                } catch (Exception e) {
                    plugin.getLogger().log(Level.SEVERE, "Failed parsing question: " + item, e);
                }
            }
        }
    }

    public Question getRandomQuestion() {
        if (questions.isEmpty()) return null;
        List<Question> copy = new ArrayList<>(questions);
        Collections.shuffle(copy);
        return copy.get(0);
    }
}