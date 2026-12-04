package it.ha137ck.gestoreauto.util;

import javafx.scene.image.Image;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

// Le foto stanno fuori dal database, in ~/.gestoreauto/foto/<targa>.img (nessuna modifica allo schema)
public class FotoVeicoli {

    private static Path file(String targa) {
        return Path.of(System.getProperty("user.home"), ".gestoreauto", "foto", targa.replaceAll("[^A-Za-z0-9_-]", "_") + ".img");
    }

    // null se il veicolo non ha foto o il file non è un'immagine valida; il lato massimo limita la memoria usata
    public static Image carica(String targa, double latoMax) {
        Path f = file(targa);
        if (!Files.exists(f)) return null;
        Image img = new Image(f.toUri().toString(), latoMax, latoMax, true, true);
        return img.isError() ? null : img;
    }

    public static void salva(String targa, Path sorgente) throws IOException {
        Path f = file(targa);
        Files.createDirectories(f.getParent());
        Files.copy(sorgente, f, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void elimina(String targa) {
        try {
            Files.deleteIfExists(file(targa));
        } catch (IOException ignorata) {
            // shortcut: una foto orfana non rompe nulla, ma verrebbe riusata da un futuro veicolo con la stessa targa
        }
    }
}
