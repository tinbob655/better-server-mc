package world.betterserver.server.service.profilePicture;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class ProfilePictureServiceImpl implements ProfilePictureService {

    private final Path uploadRoot = Paths.get("uploads/profilePictures").toAbsolutePath();
    private static final Set<String> ALLOWED_TYPES = Set.of("image/png", "image/jpeg", "image/webp");


    @Override
    public String store(String username, MultipartFile file) throws IOException, IllegalArgumentException {
        return store(
                username,
                file.getInputStream(),
                file.getOriginalFilename(),
                file.getContentType()
        );
    }

    @Override
    public String store(
            String username,
            InputStream input,
            String originalFilename,
            String contentType
    ) throws IOException, IllegalArgumentException {

        if (!ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException(
                    "Content type not allowed"
            );
        }

        Files.createDirectories(uploadRoot);

        String extension = StringUtils.getFilenameExtension(originalFilename);
        String storedName = username + '_' + UUID.randomUUID() + '.' + extension;

        Path target = uploadRoot.resolve(storedName).normalize();

        if (!target.startsWith(uploadRoot)) {
            throw new IOException("Bad path");
        }

        try (input) {
            Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
        }

        return storedName;
    }


    @Override
    public void delete(String storedFilename) throws IOException {
        if (storedFilename != null) Files.deleteIfExists(this.uploadRoot.resolve(storedFilename));
    }

    @Override
    public Resource load(String storedFilename) throws MalformedURLException {

        //Google profile pictures are stored as full URLs
        if (storedFilename.startsWith("https://") || storedFilename.startsWith("http://")) {
            return new UrlResource(URI.create(storedFilename));
        }

        //anything else is a local file, which may have spaces in its name
        return new UrlResource(this.uploadRoot.resolve(storedFilename).toUri());
    }
}
