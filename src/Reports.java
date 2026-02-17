package tema1;

import java.io.*;
import java.util.*;

public class Reports {
    public void generateAndWrite(
            List<Article> articles,
            Map<String, List<String>> categoryMap,
            Map<String, List<String>> languageMap,
            Map<String, Integer> keywordMap,
            int duplicateCount) throws Exception {
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("reports.txt"))) {
            writer.write("duplicates_found - " + duplicateCount);
            writer.newLine();
            
            writer.write("unique_articles - " + articles.size());
            writer.newLine();
            
            writer.write("best_author - " + getBestAuthor(articles));
            writer.newLine();
            
            writer.write("top_language - " + getTopLanguage(languageMap));
            writer.newLine();
            
            writer.write("top_category - " + getTopCategory(categoryMap));
            writer.newLine();
            
            writer.write("most_recent_article - " + getMostRecentArticle(articles));
            writer.newLine();
            
            writer.write("top_keyword_en - " + getTopKeyword(keywordMap));
            writer.newLine();
        }
    }
    
    private String getBestAuthor(List<Article> articles) {
        Map<String, Integer> counts = new HashMap<>();
        for (Article a : articles) {
            counts.put(a.author, counts.getOrDefault(a.author, 0) + 1);
        }
        
        String bestAuthor = "";
        int maxCount = -1;
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > maxCount || 
                (entry.getValue() == maxCount && entry.getKey().compareTo(bestAuthor) < 0)) {
                maxCount = entry.getValue();
                bestAuthor = entry.getKey();
            }
        }
        return bestAuthor + " " + maxCount;
    }
    
    private String getTopLanguage(Map<String, List<String>> languageMap) {
        String topLang = "";
        int maxSize = -1;
        for (Map.Entry<String, List<String>> entry : languageMap.entrySet()) {
            int size = entry.getValue().size();
            if (size > maxSize || (size == maxSize && entry.getKey().compareTo(topLang) < 0)) {
                maxSize = size;
                topLang = entry.getKey();
            }
        }
        return topLang + " " + maxSize;
    }
    
    private String getTopCategory(Map<String, List<String>> categoryMap) {
        String topCat = "";
        int maxSize = -1;
        for (Map.Entry<String, List<String>> entry : categoryMap.entrySet()) {
            int size = entry.getValue().size();
            if (size > maxSize || (size == maxSize && entry.getKey().compareTo(topCat) < 0)) {
                maxSize = size;
                topCat = entry.getKey();
            }
        }
        return topCat + " " + maxSize;
    }
    
    private String getMostRecentArticle(List<Article> articles) {
        if (articles.isEmpty()) {
            return "";
        }
        Article mostRecent = articles.get(0);
        for (Article a : articles) {
            int cmp = a.published.compareTo(mostRecent.published);
            if (cmp > 0 || (cmp == 0 && a.uuid.compareTo(mostRecent.uuid) < 0)) {
                mostRecent = a;
            }
        }
        return mostRecent.published + " " + mostRecent.url;
    }
    
    private String getTopKeyword(Map<String, Integer> keywordMap) {
        String topKeyword = "";
        int maxCount = -1;
        for (Map.Entry<String, Integer> entry : keywordMap.entrySet()) {
            if (entry.getValue() > maxCount || 
                (entry.getValue() == maxCount && entry.getKey().compareTo(topKeyword) < 0)) {
                maxCount = entry.getValue();
                topKeyword = entry.getKey();
            }
        }
        return topKeyword + " " + maxCount;
    }
}