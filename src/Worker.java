package tema1;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.util.*;

public class Worker implements Runnable {
    private final String jsonFilePath;
    private final ArticleProcessor processor;
    private final ObjectMapper mapper = new ObjectMapper();
    
    public Worker(String jsonFilePath, ArticleProcessor processor) {
        this.jsonFilePath = jsonFilePath;
        this.processor = processor;
    }

    @Override
    public void run() {
        try {
            Article[] articles = mapper.readValue(new File(jsonFilePath), Article[].class);

            for (Article article : articles) {
                processor.allArticles.add(article);
            }
            
        } catch (Exception e) {
            System.err.println("Error processing " + jsonFilePath + ": " + e.getMessage());
        }
    }
}