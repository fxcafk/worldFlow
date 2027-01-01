package ru.shishkov.wordflow;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.List;
import java.util.Map;
import ru.shishkov.wordflow.util.Parser;
import static org.junit.jupiter.api.Assertions.*;

class ParserTest {

    @Test
    void shouldPreserveOriginalCase() {
        URI uri = URI.create("/words/search?word=APPLE");

        Map<String, List<String>> result = Parser.parse(uri);

        assertEquals(1, result.size());
        assertEquals(List.of("APPLE"), result.get("word"));
    }

    @Test
    void shouldPreserveLeadingAndTrailingSpaces() {
        URI uri = URI.create("/words/search?word=%20Apple%20");

        Map<String, List<String>> result = Parser.parse(uri);

        assertEquals(List.of(" Apple "), result.get("word"));
    }

    @Test
    void shouldDecodeEncodedPlusSign() {
        URI uri = URI.create("/words/search?word=C%2B%2B");

        Map<String, List<String>> result = Parser.parse(uri);

        assertEquals(List.of("C++"), result.get("word"));
    }

    @Test
    void shouldDecodeEncodedAmpersandInsideValue() {
        URI uri = URI.create("/search?text=Tom%26Jerry");

        Map<String, List<String>> result = Parser.parse(uri);

        assertEquals(1, result.size());
        assertEquals(List.of("Tom&Jerry"), result.get("text"));
    }

    @Test
    void shouldDecodePlusSignAsSpace() {
        URI uri = URI.create("/search?text=Hello+World");

        Map<String, List<String>> result = Parser.parse(uri);

        assertEquals(List.of("Hello World"), result.get("text"));
    }

    @Test
    void shouldPreserveAllValuesForDuplicateKeys() {
        URI uri = URI.create("/words/search?word=apple&word=book");

        Map<String, List<String>> result = Parser.parse(uri);

        assertEquals(1, result.size());
        assertEquals(List.of("apple", "book"), result.get("word"));
    }

    @Test
    void shouldParseMultipleDifferentParameters() {
        URI uri = URI.create("/words/search?word=Apple&lang=EN&limit=5");

        Map<String, List<String>> result = Parser.parse(uri);

        assertAll(
                () -> assertEquals(3, result.size()),
                () -> assertEquals(List.of("Apple"), result.get("word")),
                () -> assertEquals(List.of("EN"), result.get("lang")),
                () -> assertEquals(List.of("5"), result.get("limit"))
        );
    }

    @Test
    void shouldParseEmptyValueAsEmptyString() {
        URI uri = URI.create("/words/search?word=");

        Map<String, List<String>> result = Parser.parse(uri);

        assertEquals(List.of(""), result.get("word"));
    }

    @Test
    void shouldPreserveBlankSpacesInValue() {
        URI uri = URI.create("/words/search?word=%20%20");

        Map<String, List<String>> result = Parser.parse(uri);

        assertEquals(List.of("  "), result.get("word"));
    }

    @Test
    void shouldReturnEmptyMapWhenQueryIsMissing() {
        URI uri = URI.create("/words/search");

        Map<String, List<String>> result = Parser.parse(uri);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyMapWhenQueryIsBlank() {
        URI uri = URI.create("/words/search?");

        Map<String, List<String>> result = Parser.parse(uri);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldIgnoreMalformedPairsWithoutEquals() {
        URI uri = URI.create("/words/search?flag&word=apple");

        Map<String, List<String>> result = Parser.parse(uri);

        assertEquals(1, result.size());
        assertEquals(List.of("apple"), result.get("word"));
    }
}
