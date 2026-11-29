package http;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.FieldSource;

import java.util.List;
import java.util.Map;

public class HttpRequestTest {
    @Test
    void shouldNotCompareEqualToNull() {
        HttpRequest request = new HttpRequest("GET", "/", "HTTP/1.1", null, null);
        Assertions.assertNotEquals(null, request);
    }

    @Test
    void shouldCompareEqualProperly() {
        HttpRequest requestA = new HttpRequest("POST", "/", "HTTP/1.1", null, new byte[] {'a'});
        HttpRequest requestB = new HttpRequest("POST", "/", "HTTP/1.1", null, new byte[] {'a'});
        Assertions.assertEquals(requestA, requestB);
    }

    private static final List<Arguments> COMPARE_UNEQUAL_CASES =
            List.of(
                    Arguments.of(
                            "method",
                            new HttpRequest("PUT", "/", "HTTP/1.1", null, new byte[] {'a'})),
                    Arguments.of(
                            "path",
                            new HttpRequest("POST", "/other", "HTTP/1.1", null, new byte[] {'a'})),
                    Arguments.of(
                            "version",
                            new HttpRequest("POST", "/", "HTTP/1.0", null, new byte[] {'a'})),
                    Arguments.of(
                            "headers",
                            new HttpRequest(
                                    "POST",
                                    "/",
                                    "HTTP/1.1",
                                    Map.of("host", "localhost"),
                                    new byte[] {'a'})),
                    Arguments.of(
                            "body",
                            new HttpRequest("POST", "/", "HTTP/1.1", null, new byte[] {'b'})));

    @ParameterizedTest(name = "different {0}")
    @FieldSource("COMPARE_UNEQUAL_CASES")
    void shouldCompareUnequalWhenOneFieldDiffers(String field, HttpRequest other) {
        HttpRequest request = new HttpRequest("POST", "/", "HTTP/1.1", null, new byte[] {'a'});
        Assertions.assertNotEquals(request, other);
    }
}
