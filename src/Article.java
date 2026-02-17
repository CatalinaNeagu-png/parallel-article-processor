package tema1;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Article {
    public String uuid;
    public String title;
    public String author;
    public String url;
    public String text;
    public String published;
    public String language;
    public List<String> categories;
    
    public Article() {}
    
    public String getUuid() { return uuid; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getUrl() { return url; }
    public String getText() { return text; }
    public String getPublished() { return published; }
    public String getLanguage() { return language; }
    public List<String> getCategories() { return categories; }
}