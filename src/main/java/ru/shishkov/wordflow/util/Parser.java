package ru.shishkov.wordflow.util;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Parser {
    public static Map<String, List<String>> parse(URI uri){
        String rawQuery = uri.getRawQuery();
        if (rawQuery == null){
            return Collections.emptyMap();
        }
        Map<String,List<String>>map = new LinkedHashMap<>();
        String[] pairs = rawQuery.split("&");
        for (String pair : pairs){
            String[] words = pair.split("=",2);
            if(words.length == 2){
                String key = URLDecoder.decode(
                        words[0],
                        StandardCharsets.UTF_8
                );
                String valueRaw =  URLDecoder.decode(
                        words[1],
                        StandardCharsets.UTF_8
                );
                map.computeIfAbsent(key, k -> new ArrayList<>()).add(valueRaw);
            }
        }
        return map;
    }
}
