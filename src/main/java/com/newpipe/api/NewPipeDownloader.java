
package com.newpipe.api;

import org.schabi.newpipe.extractor.downloader.Downloader;
import org.schabi.newpipe.extractor.downloader.Request;
import org.schabi.newpipe.extractor.downloader.Response;
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
public class NewPipeDownloader extends Downloader {

    private final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    @Override
    public Response execute(Request request)
            throws IOException, ReCaptchaException {

        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(request.url()))
                    .timeout(Duration.ofSeconds(60));

            Map<String, List<String>> headers = request.headers();

            boolean hasUserAgent = false;

            if (headers != null) {
                for (var entry : headers.entrySet()) {
                    String name = entry.getKey();

                    if (name.equalsIgnoreCase("User-Agent")) {
                        hasUserAgent = true;
                    }

                    if (name.equalsIgnoreCase("Host")
                            || name.equalsIgnoreCase("Content-Length")
                            || name.equalsIgnoreCase("Connection")
                            || name.equalsIgnoreCase("Expect")
                            || name.equalsIgnoreCase("Upgrade")) {
                        continue;
                    }

                    for (String value : entry.getValue()) {
                        builder.header(name, value);
                    }
                }
            }

            if (!hasUserAgent) {
                builder.header("User-Agent",
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                        + "AppleWebKit/537.36 (KHTML, like Gecko) "
                        + "Chrome/131.0.0.0 Safari/537.36");
            }

            String method = request.httpMethod();
            byte[] data = request.dataToSend();

            if ("GET".equalsIgnoreCase(method)) {
                builder.GET();
            } else if ("HEAD".equalsIgnoreCase(method)) {
                builder.method("HEAD",
                        HttpRequest.BodyPublishers.noBody());
            } else {
                builder.method(method,
                        data == null
                                ? HttpRequest.BodyPublishers.noBody()
                                : HttpRequest.BodyPublishers.ofByteArray(data));
            }

            var result = client.send(
                    builder.build(),
                    BodyHandlers.ofString()
            );

            String contentType = result.headers()
                    .firstValue("Content-Type")
                    .orElse("unknown");

            System.out.println("NewPipe HTTP status: "
                    + result.statusCode());

            System.out.println("NewPipe Content-Type: "
                    + contentType);

            if (result.body() != null
                    && result.body().toLowerCase().contains("<html")) {
                System.out.println("YouTube HTML response preview: "
                        + result.body().substring(
                                0, Math.min(300, result.body().length())));
            }

            return new Response(
                    result.statusCode(),
                    "",
                    result.headers().map(),
                    result.body(),
                    result.uri().toString()
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Request interrupted", e);
        }
    }
}
