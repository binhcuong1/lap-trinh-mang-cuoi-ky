package demo01;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {

    public static void main(String[] args) throws IOException {

        // Co the truyen duong dan anh/PDF khac qua tham so dong lenh.
        Path input = args.length == 0 ? Path.of("data/sample.png") : Path.of(args[0]);

        if (!Files.isRegularFile(input)) {
            throw new IOException("Khong tim thay file goc: " + input.toAbsolutePath());
        }

        // Tao thu muc luu ket qua
        Path outputDir = Path.of("output");
        Files.createDirectories(outputDir);

        Path runDir = Files.createTempDirectory(
                outputDir, "demo-");

        Path partsDir = runDir.resolve("parts");
        Path mergedFile = runDir.resolve("merged-" + input.getFileName());
        Path logFile = runDir.resolve("demo_log.txt");

        try (PrintWriter log = new PrintWriter(
                Files.newBufferedWriter(
                        logFile, StandardCharsets.UTF_8))) {

            print(log, "=== DEMO 01: CHIA VA GHEP FILE ===");
            print(log, "File goc: " + input.toAbsolutePath());
            long originalSize = Files.size(input);
            print(log, "Kich thuoc file goc: "
                    + originalSize + " byte");

            // Buoc 1: Chia file
            List<Path> parts = FileSplitter.split(input, partsDir);

            long splitBytes = 0;

            boolean validParts = true;
            for (int i = 0; i < parts.size(); i++) {
                long partSize = Files.size(parts.get(i));
                splitBytes += partSize;
                if (partSize < 1 || partSize > FileSplitter.CHUNK_SIZE
                        || (i < parts.size() - 1 && partSize != FileSplitter.CHUNK_SIZE)) {
                    validParts = false;
                }
            }

            long lastPartSize = parts.isEmpty() ? 0 : Files.size(parts.get(parts.size() - 1));
            long expectedParts = originalSize / FileSplitter.CHUNK_SIZE
                    + (originalSize % FileSplitter.CHUNK_SIZE == 0 ? 0 : 1);
            validParts = validParts && parts.size() == expectedParts;

            print(log, "Kich thuoc doan toi da: " + FileSplitter.CHUNK_SIZE + " byte");
            print(log, "So doan da chia: " + parts.size());
            print(log, "Kich thuoc doan cuoi: " + lastPartSize + " byte");
            print(log, "Kich thuoc cac doan hop le: " + validParts);
            print(log, "Tong so byte da chia: " + splitBytes + " byte");

            // Buoc 2: Ghep file
            long mergedBytes = FileMerger.merge(parts, mergedFile);

            long mergedSize = Files.size(mergedFile);
            print(log, "Tong so byte da ghep: " + mergedBytes + " byte");
            print(log, "Kich thuoc file da ghep: " + mergedSize + " byte");

            // Buoc 3: So sanh file goc va file ghep
            boolean same = Files.mismatch(input, mergedFile) == -1;
            boolean success = validParts && same && originalSize == splitBytes
                    && originalSize == mergedBytes && originalSize == mergedSize;

            print(log, "Noi dung nhi phan giong nhau: " + same);
            if (success) {
                print(log, "KET QUA: THANH CONG");
                print(log, "Hai file giong het nhau.");
            } else {
                print(log, "KET QUA: THAT BAI");
            }

            print(log, "Thu muc ket qua: "
                    + runDir.toAbsolutePath());
            print(log, "File da ghep: " + mergedFile.toAbsolutePath());
            print(log, "File log: " + logFile.toAbsolutePath());

            if (log.checkError()) {
                throw new IOException("Khong the ghi file log.");
            }
            if (!success) {
                throw new IOException("Kiem tra chia/ghep file that bai. Xem " + logFile);
            }
        }
    }

    private static void print(PrintWriter log, String message) {
        System.out.println(message);
        log.println(message);
    }
}
