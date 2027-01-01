package ru.shishkov.wordflow;
import com.sun.net.httpserver.HttpServer;
import ru.shishkov.wordflow.handler.*;
import ru.shishkov.wordflow.service.DictionaryService;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.InetSocketAddress;

public class WordFlowServer {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 8080), 0
        );
        DictionaryService dictionaryService = new DictionaryService();
        DictionaryService.initDictionery(dictionaryService);
        ObjectMapper mapper = JsonMapper.builder().build();
        Sender sender = new Sender(mapper);
        HealthHandler healthHandler = new HealthHandler(sender);
        OtherHandler otherHandler = new OtherHandler(sender);
        WordsCountHandler wordsCountHandler = new WordsCountHandler(dictionaryService,sender);
        WordsHandler wordsHandler = new WordsHandler(sender,dictionaryService,mapper);
        WordsSearchHandler wordsSearchHandler = new WordsSearchHandler(sender,dictionaryService);
        server.createContext("/health",healthHandler);
        server.createContext("/words/count",wordsCountHandler);
        server.createContext("/",otherHandler);
        server.createContext("/words/search",wordsSearchHandler);
        server.createContext("/words",wordsHandler);
        server.start();
    }

}
