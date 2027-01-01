package ru.shishkov.wordflow.handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import ru.shishkov.wordflow.service.DictionaryService;

import java.io.IOException;



public class WordsCountHandler implements HttpHandler {
    private final DictionaryService dictionaryService;
    private final Sender sender;
    public WordsCountHandler(DictionaryService dictionaryService , Sender sender){
        this.dictionaryService = dictionaryService;
        this.sender = sender;
    }
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        if (!"/words/count".equals(path)){
            sender.sendResponse(exchange,404,"Not found");
            return;
        }
        if (!"GET".equals(method)){
            exchange.getResponseHeaders().set("Allow","GET");
            sender.sendResponse(exchange,405,"Not allowed");
            return;
        }
        String size =String.valueOf(dictionaryService.getUniqueWordCount());
        sender.sendResponse(exchange,200,size);
    }
}
