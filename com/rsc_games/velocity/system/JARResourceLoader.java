package com.rsc_games.velocity.system;

import java.io.IOException;
import java.net.URI;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;

import com.rsc_games.velocity.util.Logger;

/**
 * The deployment resource loader. Loads provided resources from a local 
 * JAR file.
 */
public class JARResourceLoader extends ResourceLoader {
    /**
     * Resource bundle path on disk.
     */
    String resPath;

    /**
     * The resource bundle handle.
     */
    FileSystem bundle;

    /**
     * Creates a resource loader.
     * 
     * @param resourcePath The path of the resource bundle.
     * @throws IOException If the file cannot be opened.
     */
    public JARResourceLoader(String resourcePath) throws IOException {
        Logger.log("velocity.system", "Creating resource loader with path " + resourcePath);
        this.resPath = resourcePath;

        // filesystem flags and jarfile locator.
        URI zipURI = URI.create("jar:" + Path.of(resourcePath).toUri().toString());
        HashMap<String, String> env = new HashMap<>();
        env.put("create", "false");

        this.bundle = FileSystems.newFileSystem(zipURI, env);
    }

    /**
     * Loads an input stream from a provided file path within a jar file.
     * 
     * @param filePath Path within the jar to load from.
     * @return The loaded input stream.
     * @throws IOException If there is no file or it cannot be loaded.
     */
    @Override
    public SeekableByteChannel load(String filePath) throws IOException {
        // Parse off the ./ for relative paths.
        if (filePath.substring(0, 2).equals("./"))
            filePath = filePath.substring(2);

        System.out.printf("loading file from path %s got jar path %s\n", filePath, bundle.getPath(filePath));

        SeekableByteChannel sbc = Files.newByteChannel(bundle.getPath(filePath), StandardOpenOption.READ);
        System.out.printf("testing %s\n", sbc);
        return sbc;
    }
}
