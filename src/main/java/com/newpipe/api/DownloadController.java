
package com.newpipe.api;

import org.schabi.newpipe.extractor.stream.StreamInfo;
import org.schabi.newpipe.extractor.stream.VideoStream;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@RestController
@RequestMapping("/api")
public class DownloadController {

    private final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    @GetMapping("/download")
    public ResponseEntity<?> download(
            @RequestParam String url,
            @RequestParam(defaultValue = "720p") String quality) {

        try {
            StreamInfo info = StreamInfo.getInfo(url);

            VideoStream selected = info.getVideoStreams()
                    .stream()
                    .filter(s -> !s.isVideoOnly())
                    .filter(s -> s.getResolution().equalsIgnoreCase(quality))
                    .findFirst()
                    .orElse(null);

            if (selected == null) {
                return ResponseEntity.badRequest()
                        .body("Combined stream unavailable for " + quality
                                + ". Separate streams require FFmpeg merging.");
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(selected.getContent()))
                    .timeout(Duration.ofMinutes(10))
                    .GET()
                    .build();

            HttpResponse<java.io.InputStream> response =
                    client.send(request,
                            HttpResponse.BodyHandlers.ofInputStream());

            if (response.statusCode() != 200) {
                response.body().close();
                return ResponseEntity.status(response.statusCode())
                        .body("Video download failed");
            }

            StreamingResponseBody body = output -> {
                try (var input = response.body()) {
                    input.transferTo(output);
                }
            };

            String filename = "video.mp4";

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + filename + "\"")
                    .body(body);

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Download failed: " + e.getMessage());
        }
    }
}
