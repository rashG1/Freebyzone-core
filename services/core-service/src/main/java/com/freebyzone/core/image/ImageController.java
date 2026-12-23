package com.freebyzone.core.image;

import com.freebyzone.core.common.ApiException;
import java.time.Duration;
import java.util.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/images")
public class ImageController {

    private static final CacheControl FOR_A_YEAR = CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable();

    private final ImageStore images;

    public ImageController(ImageStore images) {
        this.images = images;
    }

    @GetMapping("/{imageId}")
    ResponseEntity<byte[]> show(@PathVariable UUID imageId) {
        byte[] content = images.find(imageId)
                .orElseThrow(() -> ApiException.notFound("This picture was not found."));
        return ResponseEntity.ok().cacheControl(FOR_A_YEAR).contentType(MediaType.IMAGE_JPEG).body(content);
    }
}
