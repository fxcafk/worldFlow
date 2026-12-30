package practise;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.*;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.core.JacksonException;

public class httpServer {
    public static void main(String[] args) throws IOException{
        DictionaryService dictionaryService = new DictionaryService();
        dictionaryService.addWord("Apple","яблоко");
        dictionaryService.addWord("Sly","хитрый");
        dictionaryService.addWord("kind","добрый");
        dictionaryService.addWord("run","бeжать");
        dictionaryService.addWord("run","запускать");
        dictionaryService.addWord("sky","небо");
        dictionaryService.addWord("brave","храбрый");
        ObjectMapper mapper = JsonMapper.builder().build();
        HttpServer server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 8080), 0
        );
        server.createContext("/health",exchange -> {
           String path = exchange.getRequestURI().getPath();
           String method = exchange.getRequestMethod();
           if (!"/health".equals(path)){
               sendResponse(exchange,404,"Not found");
               return;
           }
           if (!"GET".equals(method)){
               exchange.getResponseHeaders().set("Allow" ,"GET");
               sendResponse(exchange,405,"Method not allowed");
               return;
           }
           sendResponse(exchange,200,"OK");
        });
        server.createContext("/words/count",exchange -> {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            if (!"/words/count".equals(path)){
                sendResponse(exchange,404,"Not found");
                return;
            }
            if(!"GET".equals(method)){
                exchange.getResponseHeaders().set("Allow","GET");
                sendResponse(exchange,405,"Not allowed");
                return;
            }
            String size = String.valueOf(dictionaryService.getUniqueWordCount());
            sendResponse(exchange,200,size);
        });
        server.createContext("/",exchange -> {
            sendResponse(exchange,404,"Not found");
        });
        server.createContext("/words/search",exchange -> {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            if(!"/words/search".equals(path)){
                sendResponse(exchange,404,"Not found");
                return;
            }
            if(!"GET".equals(method)){
                exchange.getResponseHeaders().set("Allow","GET");
                sendResponse(exchange,405,"Not allowed");
                return;
            }
            URI uri = exchange.getRequestURI();
            Map<String, List<String>> map = Parser.parse(uri);
            List<String>values = map.get("word");
            if (values == null){
                sendResponse(exchange,400,"Bad Request");
                return;
            }
            if (values.size() > 1){
                sendResponse(exchange,400,"Bad Request");
                return;
            }
            String val = values.get(0);
            if (val.isBlank()){
                sendResponse(exchange,400,"Bad request");
                return;
            }
            Set<String>transaltions = dictionaryService.searchTranslation(val);
            if (transaltions == null || transaltions.isEmpty()){
                sendResponse(exchange,404,"Not found");
                return;
            }
            String join = String.join("\n",transaltions);
            sendResponse(exchange,200,join);
        });
        server.createContext("/words",exchange -> {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            if (!"/words".equals(path)){
                sendError(exchange,404,"Not found",mapper);
                return;
            }
            if (!"POST".equals(method)){
                exchange.getResponseHeaders().set("Allow","POST");
                sendError(exchange,405,"Not allowed",mapper);
                return;
            }
            String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
            String mediaType = (contentType == null) ? "" : contentType.split(";")[0].trim().toLowerCase();
            if (!"application/json".equals(mediaType)){
                sendError(exchange,415,"Unsupported Media Type: expected application/json",mapper);
                return;
            }
            try(InputStream inputStream = exchange.getRequestBody()){
                Dict dict = mapper.readValue(inputStream,Dict.class);
                if (dict == null) {
                    sendError(exchange, 400, "Request body cannot be empty", mapper);
                    return;
                }
                DictionaryService.Result result  = dictionaryService.addWord(dict.word(),dict.translation());
                int status = switch (result){
                    case ADD_NEW_WORD -> 201;
                    case ADD_NEW_TRANSLATION -> 200;
                    case DUPLICATE -> 409;
                };
                String json = mapper.writeValueAsString(new ResultStatus(result.toString()));
                sendJson(exchange,status,json);
            }catch (JacksonException e){
                sendError(exchange,400,"Invalid or empty JSON",mapper);
            }catch (IllegalArgumentException e){
                sendError(exchange,400,"Word and translation can not be null",mapper);
            }catch (NullPointerException e){
                sendError(exchange,400,"Word and translations can not be null",mapper);
            }
        });
        server.start();
        System.out.println("Server started");
    }
    private static void sendResponse(HttpExchange exchange,int statusCode,String body) throws IOException{
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set(
                "Content-Type", "text/plain; charset=UTF-8"
        );
        exchange.sendResponseHeaders(statusCode,bytes.length);
        try(OutputStream outputStream = exchange.getResponseBody()){
            outputStream.write(bytes);
        }
    }
    private static void sendJson(HttpExchange exchange,int statusCode,String jsonBody) throws IOException {
        byte[] bytes = jsonBody.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8"
        );
        exchange.sendResponseHeaders(statusCode,bytes.length);
        try(OutputStream outputStream = exchange.getResponseBody()){
            outputStream.write(bytes);
        }
    }
    private static void sendError(HttpExchange exchange, int statusCode,String toJason,ObjectMapper mapper) throws IOException {
        String jason = mapper.writeValueAsString(new ErrorResponse(toJason));
        sendJson(exchange,statusCode,jason);
    }
}
