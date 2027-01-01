package ru.shishkov.wordflow;
import org.junit.jupiter.api.Test;
import ru.shishkov.wordflow.dto.AddWordRequest;
import ru.shishkov.wordflow.service.DictionaryService;
import ru.shishkov.wordflow.dto.AddWordResponse;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.core.JacksonException;
import static org.junit.jupiter.api.Assertions.*;
public class JsonTests {
    private final ObjectMapper mapper = JsonMapper.builder().build();
    private final DictionaryService dictionaryService = new DictionaryService();

    @Test
    void shouldDeserializeValidRequest() {
        String json = """
                {
                    "word": "journey",
                    "translation": "путешествие"
                }
                """;

        AddWordRequest dto = mapper.readValue(json, AddWordRequest.class);

        assertEquals("journey", dto.word());
        assertEquals("путешествие", dto.translation());
    }

    @Test
    void shouldSerializeSuccessResponse() {
        AddWordResponse response = new AddWordResponse("ADD_NEW_WORD");

        String json = mapper.writeValueAsString(response);

        assertEquals("{\"status\":\"ADD_NEW_WORD\"}", json);
    }

    @Test
    void shouldThrowExceptionOnMalformedJson() {
        String brokenJson = "{\"word\": \"journey\", \"translation\": ";

        assertThrows(JacksonException.class, () -> mapper.readValue(brokenJson, AddWordRequest.class));
    }
    @Test
    void shouldHandleMissingRequiredField() {
        String jsonWithoutTranslation = """
            {
                "word": "journey"
            }
            """;

        AddWordRequest dto = mapper.readValue(jsonWithoutTranslation, AddWordRequest.class);

        assertEquals("journey", dto.word());
        assertNull(dto.translation());
        assertThrows(NullPointerException.class, () ->
                dictionaryService.addWord(dto.word(), dto.translation())
        );
    }
}
