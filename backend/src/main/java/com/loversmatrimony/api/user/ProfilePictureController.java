package com.loversmatrimony.api.user;

import com.loversmatrimony.api.common.ApiException;
import com.loversmatrimony.api.security.UserPrincipal;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users/me/profile-picture")
public class ProfilePictureController {
    private final UserRepository users;
    private final Path uploadDirectory;
    private final String publicBaseUrl;

    public ProfilePictureController(UserRepository users,
                                    @Value("${app.upload-dir}") String uploadDirectory,
                                    @Value("${app.public-base-url}") String publicBaseUrl) {
        this.users = users;
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
        this.publicBaseUrl = publicBaseUrl;
    }

    @PostMapping
    ProfileDtos.OwnProfile upload(@AuthenticationPrincipal UserPrincipal principal,
                                  @RequestPart("file") MultipartFile file) throws IOException {
        if (file.isEmpty() || file.getSize() > 5 * 1024 * 1024) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose an image no larger than 5 MB.");
        }
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        String extension = switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            default -> throw new ApiException(HttpStatus.BAD_REQUEST, "Only JPEG and PNG images are supported.");
        };
        var image = ImageIO.read(file.getInputStream());
        if (image == null || image.getWidth() > 6000 || image.getHeight() > 6000) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The image is invalid or its dimensions exceed 6000 × 6000.");
        }
        Files.createDirectories(uploadDirectory);
        String fileName = UUID.randomUUID() + extension;
        Path target = uploadDirectory.resolve(fileName).normalize();
        if (!target.getParent().equals(uploadDirectory)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid image path.");
        }
        file.transferTo(target);
        User user = users.findById(principal.id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found."));
        user.setProfilePictureUrl(publicBaseUrl + "/uploads/" + fileName);
        return ProfileDtos.OwnProfile.from(users.save(user));
    }
}
