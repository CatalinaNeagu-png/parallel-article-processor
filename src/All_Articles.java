package tema1;

import java.util.*;
import java.io.BufferedWriter;
import java.io.FileWriter;

public class All_Articles {
    public void write(List<Article> articles) throws Exception {
        articles.sort((a, b) -> {
            int cmp = b.published.compareTo(a.published);
            return cmp != 0 ? cmp : a.uuid.compareTo(b.uuid);
        });
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("all_articles.txt"))) {
            for (Article article : articles) {
                writer.write(article.uuid + " " + article.published);
                writer.newLine();
            }
        }
    }
}
