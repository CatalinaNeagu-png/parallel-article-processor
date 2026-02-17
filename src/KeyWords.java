package tema1;

import java.util.*;
import java.io.BufferedWriter;
import java.io.FileWriter;

public class KeyWords {
    public void writeKeywordsFile(Map<String, Integer> keywordMap) throws Exception {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("keywords_count.txt"))) {
            for (Map.Entry<String, Integer> entry : keywordMap.entrySet()) {
                writer.write(entry.getKey() + " " + entry.getValue());
                writer.newLine();
            }
        }
    }
}