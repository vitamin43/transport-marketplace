package com.kmp.cargonaut.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

@Service
public class UserService {

    private final UserRepository userRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserDTO getUserByEmail(String email) {
        User user = userRepository.findUserByEmail(email);
        return new UserDTO(
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getBirthday(),
                user.getPhone_number(),
                user.getNote()
                );
    }

    public UserPublicDTO getUserByEmailPublic(String email) {
        User user = userRepository.findUserByEmail(email);
        if(user == null) {
            return null;
        }
        String userLastNamePublic = user.getLastName() != null && !user.getLastName().isEmpty()
                ? user.getLastName().charAt(0) + "."
                : "";
        return new UserPublicDTO(
                user.getEmail(),
                user.getFirstName(),
                userLastNamePublic,
                user.getBirthday(),
                user.getNote()
        );
    }

    public UserDTO updateUserByEmail(String email, UserDTO userDTO) {
        User user = userRepository.findUserByEmail(email);

        user.setFirstName(userDTO.firstName());
        user.setLastName(userDTO.lastName());
        user.setBirthday(userDTO.birthday());
        user.setPhone_number(userDTO.phone_number());
        user.setNote(userDTO.note());
        userRepository.save(user);

        return getUserByEmail(email);
    }

    public BigDecimal getCredit(String email) {
        User user = userRepository.findUserByEmail(email);
        return user.getCredit();
    }

    public BigDecimal topUpCredit(String email, BigDecimal amount) {
        User user = userRepository.findUserByEmail(email);
        BigDecimal newCredit = user.getCredit().add(amount);
        user.setCredit(newCredit);
        userRepository.save(user);
        return newCredit;
    }

    public void offset(String purchaser, String receiver, BigDecimal amount) throws InsufficientBalanceException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }

        withdrawCredit(purchaser, amount); // Falls hier eine Exception auftritt, wird nichts weiter gemacht
        topUpCredit(receiver, amount); // Nur ausführen, wenn withdrawCredit erfolgreich war
    }

    public void withdrawCredit(String email, BigDecimal amount) throws InsufficientBalanceException {
        User user = userRepository.findUserByEmail(email);
        if (user.getCredit().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Not enough credit to complete the transaction.");
        }
        user.setCredit(user.getCredit().subtract(amount));
        userRepository.save(user);
    }

    public String storeFile(MultipartFile file, String email) throws IOException {
        // Bereinige den Dateinamen
        String fileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));

        // Validierung des Dateiformats
        if (!fileName.endsWith(".jpg") && !fileName.endsWith(".jpeg") && !fileName.endsWith(".png")) {
            throw new IllegalArgumentException("Unsupported file type");
        }

        // Dateipfad basierend auf E-Mail oder Benutzer-ID
        String userSpecificDir = uploadDir + "/" + email;
        Path userDirPath = Paths.get(userSpecificDir);

        // Erstelle das Verzeichnis, falls es nicht existiert
        if (!Files.exists(userDirPath)) {
            Files.createDirectories(userDirPath);
        }

        // Überprüfe, ob ein bestehendes Profilbild gelöscht werden muss
        User user = userRepository.findUserByEmail(email);
        if (user != null && user.getUploadDir() != null) {
            Path oldFilePath = Paths.get(user.getUploadDir());
            Files.deleteIfExists(oldFilePath);
        }

        // Speichere die neue Datei
        Path filePath = userDirPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath);

        // Speichere den neuen relativen Pfad als String in der Datenbank
        String userPath = userSpecificDir + "/" + fileName;
        updateUserUploadDir(email, userPath);

        return userPath;
    }


    public void deleteStoreFile(String email) {
        User user = userRepository.findUserByEmail(email);

        if (user.getUploadDir() != null) {
            Path filePath = Paths.get(user.getUploadDir());
            try {
                Files.deleteIfExists(filePath); // Datei aus dem Dateisystem löschen
            } catch (IOException e) {
                throw new RuntimeException("Failed to delete profile image file: " + filePath, e);
            }
        }
        updateUserUploadDir(email, null);
    }


    public Path getUploadDir(String email) throws IOException {
        User user = userRepository.findUserByEmail(email);
        String uploadDir = user.getUploadDir();

        if (uploadDir == null || uploadDir.isBlank()) {
            throw new IOException("No upload directory found for user: " + email);
        }

        return Paths.get(uploadDir);
    }

    private void updateUserUploadDir(String email, String userPath) {
        User user = userRepository.findUserByEmail(email);
        user.setUploadDir(userPath);
        userRepository.save(user);
    }
}