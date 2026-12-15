package edu.sfsu.csc413.chess.engine;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OpenAIChessService {

    private final HttpClient client = HttpClient.newHttpClient();

    public String chooseChessMove(String prompt)
            throws IOException, InterruptedException {

        String apiKey = System.getenv("OPENAI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "OPENAI_API_KEY is not configured.");
        }

        String requestBody = """
                {
                  "model": "gpt-4o-mini",
                  "input": "%s",
                  "max_output_tokens": 1000
                }
                """.formatted(escapeJson(prompt));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/responses"))
                .timeout(Duration.ofSeconds(60))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {

            System.err.println(
                    "FULL OPENAI ERROR: " + response.body()
            );

            throw new IOException(
                    "OpenAI API returned HTTP "
                            + response.statusCode()
                            + ": "
                            + response.body()
            );
        }

        Pattern pattern = Pattern.compile(
                "\"text\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\""
        );

        Matcher matcher = pattern.matcher(response.body());

        if (!matcher.find()) {

            System.out.println(
                    "OpenAI response: " + response.body()
            );

            throw new IOException(
                    "No chess move found in OpenAI response."
            );
        }

        String result = unescapeJson(matcher.group(1)).trim();

        System.out.println("CHESSMASTER RESPONSE: " + result);

        return result;
    }

    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private String unescapeJson(String text) {
        return text.replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }
}