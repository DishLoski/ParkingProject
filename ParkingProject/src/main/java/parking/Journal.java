package parking;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Journal {
    private final Path file;
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    public Journal() {
        try {
            Path folder = Path.of("logs");
            Files.createDirectories(folder);
            file = folder.resolve("parking-" + System.currentTimeMillis() + ".txt");
            Files.createFile(file);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать журнал", e);
        }
    }

    public void write(String message, LocalDateTime time) {
        String line = time.format(FORMAT) + ". " + message + System.lineSeparator();
        try {
            Files.writeString(file, line, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.out.println("Ошибка записи журнала: " + e.getMessage());
        }
    }
}
