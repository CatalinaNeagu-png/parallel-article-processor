package tema1;

import java.util.*;
import java.io.BufferedWriter;
import java.io.FileWriter;

public class Language {
    private final Set<String> validLanguages;
    
    public Language(List<String> validLanguages) {
        this.validLanguages = new HashSet<>(validLanguages);
    }
    
    public Map<String, List<String>> process(List<Article> articles) {
        Map<String, List<String>> result = new TreeMap<>();
        
        for (Article article : articles) {
            if (validLanguages.contains(article.language)) {
                result.computeIfAbsent(article.language, k -> new ArrayList<>()).add(article.uuid);
            }
        }
        
        result.values().forEach(Collections::sort);
        return result;
    }
    
    public void writeLanguageFiles(Map<String, List<String>> languageMap) throws Exception {
        for (Map.Entry<String, List<String>> entry : languageMap.entrySet()) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(entry.getKey() + ".txt"))) {
                for (String uuid : entry.getValue()) {
                    writer.write(uuid);
                    writer.newLine();
                }
            }
        }
    }
}