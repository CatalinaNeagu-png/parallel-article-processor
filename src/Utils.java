package tema1;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Utils {
    public static List<String> readArticleFiles(String articlesFile) throws IOException {
        List<String> files = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(articlesFile))) {
            int n = Integer.parseInt(br.readLine().trim());
            for (int i = 0; i < n; i++) {
                files.add(br.readLine().trim());
            }
        }
        return files;
    }
    
    public static List<String> readAuxiliaryFiles(String inputsFile) throws IOException {
        List<String> files = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(inputsFile))) {
            int n = Integer.parseInt(br.readLine().trim());
            for (int i = 0; i < n; i++) {
                files.add(br.readLine().trim());
            }
        }
        return files;
    }
    
    public static List<String> readListFile(String filePath) throws IOException {
        List<String> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            int n = Integer.parseInt(br.readLine().trim());
            for (int i = 0; i < n; i++) {
                list.add(br.readLine().trim());
            }
        }
        return list;
    }
}
