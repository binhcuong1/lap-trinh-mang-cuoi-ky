package demo01;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FileSplitter {

    public static final int CHUNK_SIZE = 100;

    public static List<Path> split(Path input, Path partsDir)
            throws IOException {

        Files.createDirectories(partsDir);

        List<Path> parts = new ArrayList<>();
        byte[] buffer = new byte[CHUNK_SIZE];

        try (FileInputStream in = new FileInputStream(input.toFile())) {

            int bytesRead;

            // readNBytes doc du 100 byte neu chua den cuoi file.
            while ((bytesRead = in.readNBytes(
                    buffer, 0, buffer.length)) > 0) {

                String fileName = String.format(
                        "part_%05d.bin", parts.size() + 1);

                Path part = partsDir.resolve(fileName);

                try (FileOutputStream out = new FileOutputStream(part.toFile())) {

                    out.write(buffer, 0, bytesRead);
                }

                parts.add(part);
            }
        }

        return parts;
    }
}
