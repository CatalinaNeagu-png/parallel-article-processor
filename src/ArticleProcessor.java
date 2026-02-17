package tema1;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ArticleProcessor {
    public final List<Article> allArticles = Collections.synchronizedList(new ArrayList<>());
    
    public final ConcurrentHashMap<String, AtomicInteger> authorCounts = new ConcurrentHashMap<>();
    public final ConcurrentHashMap<String, AtomicInteger> languageCounts = new ConcurrentHashMap<>();
    public final ConcurrentHashMap<String, AtomicInteger> categoryCounts = new ConcurrentHashMap<>();
    public final ConcurrentHashMap<String, AtomicInteger> keywordCountsEn = new ConcurrentHashMap<>();
    
    public List<String> validCategories;
    public List<String> validLanguages;
    public Set<String> linkingWordsEn;

    private String normalizeCategory(String category) {
        if (category == null) return "";
        return category.replace(",", "")
                      .trim()
                      .replaceAll("\\s+", "_");
    }
    
    public void updateAuthorCount(String author) {
        if (author != null) {
            authorCounts.computeIfAbsent(author, k -> new AtomicInteger(0)).incrementAndGet();
        }
    }
    
    public void updateLanguageCount(String language) {
        if (language != null) {
            languageCounts.computeIfAbsent(language, k -> new AtomicInteger(0)).incrementAndGet();
        }
    }
    
    public void updateCategoryCount(String category) {
        if (category == null) return;
        
        String normalized = normalizeCategory(category);
        
        boolean isValid = false;
        for (String validCat : validCategories) {
            if (normalizeCategory(validCat).equals(normalized)) {
                isValid = true;
                break;
            }
        }
        
        if (isValid) {
            categoryCounts.computeIfAbsent(normalized, k -> new AtomicInteger(0)).incrementAndGet();
        }
    }
    
    public void updateKeywordCount(String keyword) {
        if (keyword != null && !keyword.isEmpty()) {
            keywordCountsEn.computeIfAbsent(keyword, k -> new AtomicInteger(0)).incrementAndGet();
        }
    }
    
    public void processEnglishKeywords(Article article) {
        if (article.text == null || article.text.isEmpty()) return;
        
        Set<String> distinctKeywords = new HashSet<>();
        String textLower = article.text.toLowerCase();
        
        String normalizedText = textLower.replaceAll("\\s+", " ");
        String[] words = normalizedText.split(" ");
        
        for (String rawWord : words) {
            String cleanedWord = rawWord.replaceAll("[^a-z]", "");
            if (!cleanedWord.isEmpty() && !linkingWordsEn.contains(cleanedWord)) {
                distinctKeywords.add(cleanedWord);
            }
        }
        
        for (String keyword : distinctKeywords) {
            updateKeywordCount(keyword);
        }
    }
}