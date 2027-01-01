package ru.shishkov.wordflow.handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;

public class OtherHandler implements HttpHandler {
    private final Sender sender;
    public OtherHandler(Sender sender){
        this.sender = sender;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        sender.sendResponse(exchange,404,"Not found");
    }
}
