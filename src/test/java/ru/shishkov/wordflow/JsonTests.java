package ru.shishkov.wordflow;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.core.JacksonException;
import static org.junit.jupiter.api.Assertions.*;
import practise.*;
public class JsonTests {
    private final ObjectMapper mapper = JsonMapper.builder().build();
    private final  DictionaryService dictionaryService = new DictionaryService();

    @Test
    void shouldDeserializeValidRequest() {
        String json = """
                {
                    "word": "journey",
                    "translation": "путешествие"
                }
                """;

        Dict dto = mapper.readValue(json, Dict.class);

        assertEquals("journey", dto.word());
        assertEquals("путешествие", dto.translation());
    }

    @Test
    void shouldSerializeSuccessResponse() {
        ResultStatus response = new ResultStatus("ADD_NEW_WORD");

        String json = mapper.writeValueAsString(response);

        assertEquals("{\"status\":\"ADD_NEW_WORD\"}", json);
    }

    @Test
    void shouldThrowExceptionOnMalformedJson() {
        String brokenJson = "{\"word\": \"journey\", \"translation\": ";

        assertThrows(JacksonException.class, () -> mapper.readValue(brokenJson, Dict.class));
    }
    @Test
    void shouldHandleMissingRequiredField() {
        String jsonWithoutTranslation = """
            {
                "word": "journey"
            }
            """;

        Dict dto = mapper.readValue(jsonWithoutTranslation, Dict.class);

        assertEquals("journey", dto.word());
        assertNull(dto.translation());
        assertThrows(NullPointerException.class, () ->
                dictionaryService.addWord(dto.word(), dto.translation())
        );
    }
}
