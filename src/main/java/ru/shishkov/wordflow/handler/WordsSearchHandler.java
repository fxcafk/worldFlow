package ru.shishkov.wordflow.handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import ru.shishkov.wordflow.service.DictionaryService;
import ru.shishkov.wordflow.util.Parser;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class WordsSearchHandler implements HttpHandler {
    private final Sender sender;
    private final DictionaryService dictionaryService;
    public WordsSearchHandler(Sender sender,DictionaryService dictionaryService){
        this.sender = sender;
        this.dictionaryService = dictionaryService;
    }
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        if (!"/words/search".equals(path)){
            sender.sendResponse(exchange,404,"Not found");
            return;
        }
        if(!"GET".equals(method)){
            exchange.getResponseHeaders().set("Allow","GET");
            sender.sendResponse(exchange,405,"Not allowed");
            return;
        }
        String answer = extractWord(exchange.getRequestURI());
        if (answer == null){
            sender.sendResponse(exchange,400,"Bad request");
            return;
        }
        if (answer.isBlank()) {
            sender.sendResponse(exchange, 400, "Bad request");
            return;
        }
        Set<String>translations = dictionaryService.searchTranslation(answer);
        if (translations == null || translations.isEmpty()){
            sender.sendResponse(exchange,404,"Not found");
            return;
        }
        String join = String.join("\n",translations);
        sender.sendResponse(exchange,200,join);

    }
    private String extractWord(URI uri){
        Map<String, List<String>>map = Parser.parse(uri);
        List<String> values = map.get("word");
        return (values==null || values.size()>1) ? null : values.getFirst();
    }
}
