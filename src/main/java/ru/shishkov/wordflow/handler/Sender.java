package ru.shishkov.wordflow.handler;
import tools.jackson.databind.ObjectMapper;
import  com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import ru.shishkov.wordflow.dto.*;

public class Sender {
    private final ObjectMapper mapper;
    public Sender(ObjectMapper mapper){
        this.mapper = mapper;
    }
    private void send(HttpExchange exchange, int statusCode, String body, String contentType) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type",contentType);
        exchange.sendResponseHeaders(statusCode,bytes.length);
        try(OutputStream outputStream = exchange.getResponseBody()){
            outputStream.write(bytes);
        }
    }
    public void sendResponse(HttpExchange exchange,int statusCode,String message) throws IOException{
        send(exchange,statusCode,message,"text/plain; charset=UTF-8");
    }
    public void sendJson(HttpExchange exchange,int statusCode,String message) throws IOException{
        send(exchange,statusCode,message,"application/json; charset=UTF-8");
    }
    public void sendError(HttpExchange exchange,int statusCode,String message) throws IOException{
        String json = mapper.writeValueAsString(new ErrorResponse(message));
        sendJson(exchange,statusCode,json);
    }
}
