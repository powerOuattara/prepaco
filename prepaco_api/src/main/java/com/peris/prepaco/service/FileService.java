package com.peris.prepaco.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

/**
 * Service de gestion des fichiers locaux.
 *
 * <p>Migration :</p>
 * <ul>
 *   <li>{@code FileUtils} (commons-io) → {@link Files} natif Java NIO</li>
 *   <li>{@code FilenameUtils} → logique inline</li>
 *   <li>Ajout de {@code saveBase64()} utilisé par {@link UserService}</li>
 * </ul>
 */
@Slf4j
@Service
public class FileService {

    @Value("${app.upload.path}")
    private String uploadPath;

    /**
     * Sauvegarde une image encodée en Base64 sur le disque.
     *
     * @param folder   sous-dossier relatif (ex: {@code images/profile})
     * @param fileName nom du fichier sans extension
     * @param base64   contenu Base64 avec entête (ex: {@code data:image/png;base64,...})
     * @return chemin relatif du fichier sauvegardé
     */
    public String saveBase64(String folder, String fileName, String base64) throws IOException {
        String[] parts = base64.split(",");
        if (parts.length < 2) {
            throw new IOException("Format Base64 invalide");
        }
        String extension = extractExtension(parts[0]);
        byte[] decoded = Base64.getDecoder().decode(parts[1]);

        String relativePath = folder + "/" + fileName + "." + extension;
        Path target = Paths.get(uploadPath).resolve(relativePath);
        Files.createDirectories(target.getParent());
        Files.write(target, decoded);

        log.debug("Fichier sauvegardé : {}", relativePath);
        return relativePath;
    }

    private String extractExtension(String mimeHeader) {
        return switch (mimeHeader) {
            case "data:image/jpeg;base64" -> "jpeg";
            case "data:image/png;base64"  -> "png";
            case "data:image/gif;base64"  -> "gif";
            default                       -> "jpg";
        };
    }
}
