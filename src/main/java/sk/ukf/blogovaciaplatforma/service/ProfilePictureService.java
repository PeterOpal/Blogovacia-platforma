package sk.ukf.blogovaciaplatforma.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.*;
import java.util.UUID;

@Service
public class ProfilePictureService {
    private static final String UPLOAD_DIR = "src/main/resources/static/profile_img/";

    public String saveProfilePicture(int userId, MultipartFile imageFile) throws IOException {
        String uniqueFileName = UUID.randomUUID().toString() + "u_" + userId + "_"  + imageFile.getOriginalFilename();

        Path uploadPath = Path.of(UPLOAD_DIR);
        Path filePath = uploadPath.resolve(uniqueFileName);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return uniqueFileName;
    }

}
