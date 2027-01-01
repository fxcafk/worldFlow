package ru.shishkov.wordflow.handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;

public class HealthHandler implements HttpHandler {
    private final Sender sender;
    public HealthHandler(Sender sender){
        this.sender = sender;
    }
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        if (!"/health".equals(path)){
            sender.sendResponse(exchange,404,"Not found");
            return;
        }
        if(!"GET".equals(method)){
            exchange.getResponseHeaders().set("Allow","GET");
            sender.sendResponse(exchange,405,"Method not allowed");
            return;
        }
        sender.sendResponse(exchange,200,"OK");
    }
}
