package ru.shishkov.wordflow.handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import ru.shishkov.wordflow.dto.AddWordRequest;
import ru.shishkov.wordflow.service.DictionaryService;
import ru.shishkov.wordflow.dto.AddWordResponse;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;

public class WordsHandler implements HttpHandler {
    private final Sender sender;
    private final DictionaryService dictionaryService;
    private final ObjectMapper mapper;
    public WordsHandler(Sender sender,DictionaryService dictionaryService, ObjectMapper mapper){
        this.sender = sender;
        this.dictionaryService = dictionaryService;
        this.mapper = mapper;
    }
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        if (!"/words".equals(path)){
            sender.sendError(exchange,404,"Not found");
            return;
        }
        if(!"POST".equals(method)){
            exchange.getResponseHeaders().set("Allow","POST");
            sender.sendError(exchange,405,"Method not allowed");
            return;
        }
        if(!isJsonContentType(exchange)){
            sender.sendError(exchange,415,"Unsupported Media Type: expected application/json");
            return;
        }
        try(InputStream inputStream = exchange.getRequestBody()){
            AddWordRequest addWordRequest = mapper.readValue(inputStream,AddWordRequest.class);
            String error = getError(addWordRequest);
            if (!error.isEmpty()){
                sender.sendError(exchange,400,error);
                return;
            }
            DictionaryService.Result result = dictionaryService.addWord(addWordRequest.word(),addWordRequest.translation());
            int status = getStatus(result);
            String json = mapper.writeValueAsString(new AddWordResponse(result.toString()));
            sender.sendJson(exchange,status,json);
        }catch (JacksonException e){
            sender.sendError(exchange,400,"Invalid or empty json");
        }catch (IllegalArgumentException e){
            sender.sendError(exchange,400,"Word or translation can not be empty");
        }

    }
    private boolean isJsonContentType(HttpExchange exchange){
        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
        String mediaType = (contentType == null) ? "" : contentType.split(";")[0].trim().toLowerCase();
        return "application/json".equals(mediaType);
    }
    private int getStatus(DictionaryService.Result result){
        return switch (result){
            case ADD_NEW_WORD -> 201;
            case ADD_NEW_TRANSLATION -> 200;
            case DUPLICATE -> 409;
        };
    }
    private String getError(AddWordRequest addWordRequest){
        if (addWordRequest == null){
            return "Request body cannot be empty";
        }
        if (addWordRequest.word() == null){
            return "Word is missing";
        }
        if (addWordRequest.translation() == null){
            return "Translation is missing";
        }
        return "";
    }
}
