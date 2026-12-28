package demo01;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class FileMerger {

    public static long merge(List<Path> parts, Path output)
            throws IOException {

        long totalBytes = 0;
        byte[] buffer = new byte[FileSplitter.CHUNK_SIZE];
        Files.createDirectories(output.toAbsolutePath().getParent());

        try (FileOutputStream out =
                new FileOutputStream(output.toFile())) {

            // Dung danh sach tu FileSplitter de giu dung thu tu cac doan.
            for (Path part : parts) {

                try (FileInputStream in =
                        new FileInputStream(part.toFile())) {

                    int bytesRead;

                    while ((bytesRead = in.read(buffer)) != -1) {

                        out.write(buffer, 0, bytesRead);
                        totalBytes += bytesRead;
                    }
                }
            }
        }

        return totalBytes;
    }
}
