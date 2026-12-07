package com.rsc_games.velocity.system;

import java.io.IOException;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Load resources from the local filesystem. The default resource loader used
 * when testing a game that isn't ready for deployment.
 */
public class FileResourceLoader extends ResourceLoader {
    /**
     * Create a resourceloader capable of loading files from the local filesystem.
     * 
     * @param filePath Path of the file to load.
     * @return The current file stream.
     * @throws IOException Unspecified IO error.
     */
    public SeekableByteChannel load(String filePath) throws IOException {
        return Files.newByteChannel(Path.of(filePath), StandardOpenOption.READ);
    }
}
