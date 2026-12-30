package com.campus.lostfound;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class FileStorage implements WebMvcConfigurer {
    private final Path dir;

    public FileStorage(@Value("${app.upload-dir}") String path) throws IOException {
        dir = Files.createDirectories(Path.of(path).toAbsolutePath());
    }

    @Override public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**").addResourceLocations(dir.toUri().toString());
    }

    public String save(MultipartFile file) throws IOException {
        String original = Objects.toString(file.getOriginalFilename(), "").toLowerCase();
        String ext = original.substring(original.lastIndexOf('.') + 1);
        try (InputStream in = file.getInputStream()) {
            if (!Set.of("jpg", "jpeg", "png", "gif").contains(ext) || ImageIO.read(in) == null)
                throw new IllegalArgumentException("JPG, PNG, GIF 이미지만 올릴 수 있습니다.");
        }
        String name = UUID.randomUUID() + "." + ext;
        try (InputStream in = file.getInputStream()) { Files.copy(in, dir.resolve(name)); }
        return "/uploads/" + name;
    }

    public void delete(String url) throws IOException {
        if (url != null) Files.deleteIfExists(dir.resolve(Path.of(url).getFileName()));
    }
}
