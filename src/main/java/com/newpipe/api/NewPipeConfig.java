
package com.newpipe.api;

import jakarta.annotation.PostConstruct;
import org.schabi.newpipe.extractor.NewPipe;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NewPipeConfig {

    private final NewPipeDownloader downloader;

    public NewPipeConfig(NewPipeDownloader downloader) {
        this.downloader = downloader;
    }

    @PostConstruct
    public void initialize() {
        NewPipe.init(downloader);
    }
}
