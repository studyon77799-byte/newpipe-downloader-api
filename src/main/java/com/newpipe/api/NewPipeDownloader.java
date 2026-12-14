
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

            if (headers != null) {
                headers.forEach((name, values) ->
                        values.forEach(value ->
                                builder.header(name, value)));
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

            java.net.http.HttpResponse<String> result =
                    client.send(builder.build(),
                            BodyHandlers.ofString());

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
