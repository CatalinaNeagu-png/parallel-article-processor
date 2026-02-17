package tema1;

import java.util.*;
import java.io.BufferedWriter;
import java.io.FileWriter;

public class Category {
    private final Set<String> validCategoriesNormalized;
    
    public Category(List<String> validCategories) {
        this.validCategoriesNormalized = new HashSet<>();
        for (String category : validCategories) {
            this.validCategoriesNormalized.add(normalizeCategory(category));
        }
    }
    
    public Map<String, List<String>> process(List<Article> articles) {
        Map<String, Set<String>> categorySets = new HashMap<>();
        
        for (String category : validCategoriesNormalized) {
            categorySets.put(category, new HashSet<>());
        }
        
        for (Article article : articles) {
            if (article.categories == null) continue;
            
            for (String articleCategory : article.categories) {
                String normalized = normalizeCategory(articleCategory);
                
                if (validCategoriesNormalized.contains(normalized)) {
                    categorySets.get(normalized).add(article.uuid);
                }
            }
        }
        
        Map<String, List<String>> result = new TreeMap<>();
        for (Map.Entry<String, Set<String>> entry : categorySets.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                List<String> sortedList = new ArrayList<>(entry.getValue());
                Collections.sort(sortedList);
                result.put(entry.getKey(), sortedList);
            }
        }
        
        return result;
    }
    
    public void writeCategoryFiles(Map<String, List<String>> categoryMap) throws Exception {
        for (Map.Entry<String, List<String>> entry : categoryMap.entrySet()) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(entry.getKey() + ".txt"))) {
                for (String uuid : entry.getValue()) {
                    writer.write(uuid);
                    writer.newLine();
                }
            }
        }
    }
    
    private String normalizeCategory(String category) {
        if (category == null) return "";
        return category.replace(",", "")
                      .trim()
                      .replaceAll("\\s+", "_");
    }
}