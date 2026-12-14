
package com.newpipe.api;

import org.schabi.newpipe.extractor.stream.StreamInfo;
import org.schabi.newpipe.extractor.stream.VideoStream;
import org.schabi.newpipe.extractor.stream.AudioStream;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class VideoController {

    @GetMapping("/info")
    public ResponseEntity<?> getVideoInfo(
            @RequestParam String url) {

        try {
            String host = java.net.URI.create(url)
                    .getHost();

            if (host == null ||
                !(host.equalsIgnoreCase("youtube.com")
                || host.endsWith(".youtube.com")
                || host.equalsIgnoreCase("youtu.be")
                || host.endsWith(".youtu.be"))) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid YouTube URL"));
            }

            StreamInfo info = StreamInfo.getInfo(url);

            List<Map<String, Object>> videos =
                    new ArrayList<>();

            for (VideoStream stream : info.getVideoStreams()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("url", stream.getContent());
                item.put("resolution", stream.getResolution());
                item.put("height", stream.getHeight());
                item.put("video_only", stream.isVideoOnly());
                item.put("codec", stream.getCodec());
                videos.add(item);
            }

            List<Map<String, Object>> audios =
                    new ArrayList<>();

            for (AudioStream stream : info.getAudioStreams()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("url", stream.getContent());
                item.put("bitrate", stream.getAverageBitrate());
                audios.add(item);
            }

            Map<String, Object> result =
                    new LinkedHashMap<>();

            result.put("success", true);
            result.put("title", info.getName());
            result.put("duration_seconds", info.getDuration());
            result.put("videos", videos);
            result.put("audios", audios);

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    Map.of(
                            "success", false,
                            "error", e.getMessage() == null
                                    ? "Extraction failed"
                                    : e.getMessage()
                    )
            );
        }
    }
}
