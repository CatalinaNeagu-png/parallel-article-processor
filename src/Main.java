package tema1;

import java.io.File;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Tema1 {
    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Too few arguments: java Tema1 <num_threads> <articles_file> <inputs_file>");
            return;
        }
        
        try {
            int numThreads = Integer.parseInt(args[0]);
            String articlesFile = args[1];
            String inputsFile = args[2];
            
            List<String> articleFiles = Utils.readArticleFiles(articlesFile);
            List<String> auxiliaryPaths = Utils.readAuxiliaryFiles(inputsFile);
            
            File inputsFileObj = new File(inputsFile);
            String inputsDir = inputsFileObj.getParent();
            if (inputsDir == null) inputsDir = ".";
            
            List<String> languages = Utils.readListFile(new File(inputsDir, auxiliaryPaths.get(0)).getPath());
            List<String> categories = Utils.readListFile(new File(inputsDir, auxiliaryPaths.get(1)).getPath());
            List<String> linkingWords = Utils.readListFile(new File(inputsDir, auxiliaryPaths.get(2)).getPath());
            
            Set<String> linkingWordsLower = new HashSet<>();
            for (String word : linkingWords) {
                linkingWordsLower.add(word.toLowerCase());
            }
            
            ArticleProcessor processor = new ArticleProcessor();
            processor.validLanguages = languages;
            processor.validCategories = categories;
            processor.linkingWordsEn = linkingWordsLower;
            
            File articlesFileObj = new File(articlesFile);
            String articlesDir = articlesFileObj.getParent();
            if (articlesDir == null) articlesDir = ".";
            
            ExecutorService executor = Executors.newFixedThreadPool(numThreads);
            for (String file : articleFiles) {
                String fullPath = new File(articlesDir, file).getPath();
                executor.execute(new Worker(fullPath, processor));
            }
            executor.shutdown();
            executor.awaitTermination(1, TimeUnit.HOURS);
            
            ConcurrentHashMap<String, AtomicInteger> uuidCount = new ConcurrentHashMap<>();
            ConcurrentHashMap<String, AtomicInteger> titleCount = new ConcurrentHashMap<>();

            parallelCountDuplicates(processor.allArticles, uuidCount, titleCount, numThreads);

            List<Article> uniqueArticles = parallelFilterDuplicates(processor.allArticles, uuidCount, titleCount, numThreads);
            
            int duplicateCount = processor.allArticles.size() - uniqueArticles.size();
            processor.authorCounts.clear();
            processor.languageCounts.clear();
            processor.categoryCounts.clear();
            processor.keywordCountsEn.clear();

            ExecutorService executor2 = Executors.newFixedThreadPool(numThreads);
            int chunkSize = (uniqueArticles.size() + numThreads - 1) / numThreads; // Calcul chunk size

            for (int i = 0; i < numThreads; i++) {
                int start = i * chunkSize;
                int end = Math.min(start + chunkSize, uniqueArticles.size());

                if (start < end) {
                    List<Article> subList = uniqueArticles.subList(start, end);
                    executor2.execute(() -> {
                        updateCountsForArticlesSublist(processor, subList);
                    });
                }
            }

            executor2.shutdown();
            executor2.awaitTermination(1, TimeUnit.HOURS);
            
            generateOutputs(processor, uniqueArticles, categories, languages, duplicateCount);
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void parallelCountDuplicates(List<Article> allArticles, 
                                              ConcurrentHashMap<String, AtomicInteger> uuidCount, 
                                              ConcurrentHashMap<String, AtomicInteger> titleCount,
                                              int numThreads) throws InterruptedException {
        
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        int chunkSize = (allArticles.size() + numThreads - 1) / numThreads;
        
        for (int i = 0; i < numThreads; i++) {
            int start = i * chunkSize;
            int end = Math.min(start + chunkSize, allArticles.size());
            
            if (start < end) {
                List<Article> subList = allArticles.subList(start, end);
                executor.execute(() -> {
                    for (Article article : subList) {
                        if (article.uuid != null) {
                            uuidCount.computeIfAbsent(article.uuid, k -> new AtomicInteger(0)).incrementAndGet();
                        }
                        if (article.title != null) {
                            titleCount.computeIfAbsent(article.title, k -> new AtomicInteger(0)).incrementAndGet();
                        }
                    }
                });
            }
        }
        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.HOURS);
    }
    
    private static List<Article> parallelFilterDuplicates(List<Article> allArticles, 
                                                        ConcurrentHashMap<String, AtomicInteger> uuidCount, 
                                                        ConcurrentHashMap<String, AtomicInteger> titleCount,
                                                        int numThreads) throws InterruptedException, ExecutionException {
        
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        List<Future<List<Article>>> futures = new ArrayList<>();
        
        int chunkSize = (allArticles.size() + numThreads - 1) / numThreads;
        
        for (int i = 0; i < numThreads; i++) {
            int start = i * chunkSize;
            int end = Math.min(start + chunkSize, allArticles.size());
            
            if (start < end) {
                List<Article> subList = allArticles.subList(start, end);
                Callable<List<Article>> task = () -> {
                    List<Article> localUnique = new ArrayList<>();
                    for (Article article : subList) {
                        boolean isUnique = true;
                        
                        if (article.uuid != null) {
                            AtomicInteger count = uuidCount.get(article.uuid);
                            if (count != null && count.get() > 1) {
                                isUnique = false;
                            }
                        }
                        
                        if (article.title != null && isUnique) {
                            AtomicInteger count = titleCount.get(article.title);
                            if (count != null && count.get() > 1) {
                                isUnique = false;
                            }
                        }
                        
                        if (isUnique) {
                            localUnique.add(article);
                        }
                    }
                    return localUnique;
                };
                futures.add(executor.submit(task));
            }
        }
        
        List<Article> uniqueArticles = new ArrayList<>();
        for (Future<List<Article>> future : futures) {
            uniqueArticles.addAll(future.get());
        }
        
        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.HOURS); 
        
        return uniqueArticles;
    }

    private static void updateCountsForArticlesSublist(ArticleProcessor processor, List<Article> subList) {
        for (Article article : subList) {
            processor.updateAuthorCount(article.author);
            processor.updateLanguageCount(article.language);

            if (article.categories != null) {
                for (String category : article.categories) {
                    processor.updateCategoryCount(category);
                }
            }

            if (article.language != null && "english".equalsIgnoreCase(article.language)) {
                processor.processEnglishKeywords(article);
            }
        }
    }
    
    private static void generateOutputs(
            ArticleProcessor processor, 
            List<Article> uniqueArticles,
            List<String> categories,
            List<String> languages,
            int duplicateCount) throws Exception {
        
        Map<String, Integer> keywordMap = new HashMap<>();
        processor.keywordCountsEn.forEach((k, v) -> keywordMap.put(k, v.get()));
        
        Category categoryProcessor = new Category(categories);
        Language languageProcessor = new Language(languages);
        
        Map<String, List<String>> categoryMap = categoryProcessor.process(uniqueArticles);
        Map<String, List<String>> languageMap = languageProcessor.process(uniqueArticles);
        
        new All_Articles().write(uniqueArticles);
        categoryProcessor.writeCategoryFiles(categoryMap);
        languageProcessor.writeLanguageFiles(languageMap);
        
        Map<String, Integer> sortedKeywords = sortByValue(keywordMap);
        new KeyWords().writeKeywordsFile(sortedKeywords);
        
        new Reports().generateAndWrite(
            uniqueArticles,
            categoryMap,
            languageMap,
            sortedKeywords,
            duplicateCount
        );
    }
    
    private static Map<String, Integer> sortByValue(Map<String, Integer> map) {
            List<Map.Entry<String, Integer>> list = new ArrayList<>(map.entrySet());
            list.sort((a, b) -> {
                int cmp = b.getValue().compareTo(a.getValue());
                return cmp != 0 ? cmp : a.getKey().compareTo(b.getKey());
            });
            
            Map<String, Integer> sorted = new LinkedHashMap<>();
            for (Map.Entry<String, Integer> entry : list) {
                sorted.put(entry.getKey(), entry.getValue());
            }
            return sorted;
        }
}