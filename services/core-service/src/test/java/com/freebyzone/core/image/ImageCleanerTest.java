package com.freebyzone.core.image;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.freebyzone.core.common.ApiException;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;

class ImageCleanerTest {

    private final ImageCleaner cleaner = new ImageCleaner(new ImageSettings(200, 1_000_000, 0.85f));

    @Test
    void largePicturesAreMadeSmallerAndKeepTheirShape() throws IOException {
        BufferedImage result = ImageIO.read(new ByteArrayInputStream(clean(picture(900, 450, "png"))));
        assertThat(result.getWidth()).isEqualTo(200);
        assertThat(result.getHeight()).isEqualTo(100);
    }

    @Test
    void smallPicturesKeepTheirSize() throws IOException {
        BufferedImage result = ImageIO.read(new ByteArrayInputStream(clean(picture(80, 60, "jpeg"))));
        assertThat(result.getWidth()).isEqualTo(80);
    }

    @Test
    void hiddenContentIsRemoved() throws IOException {
        byte[] picture = picture(80, 60, "png");
        byte[] secret = "<script>steal()</script>".getBytes(StandardCharsets.UTF_8);
        byte[] upload = Arrays.copyOf(picture, picture.length + secret.length);
        System.arraycopy(secret, 0, upload, picture.length, secret.length);

        assertThat(new String(clean(upload), StandardCharsets.ISO_8859_1)).doesNotContain("script");
    }

    @Test
    void hugeAndUnknownFilesAreRefused() throws IOException {
        byte[] huge = picture(1_100, 1_000, "png");
        byte[] gif = picture(10, 10, "gif");
        assertThatThrownBy(() -> clean(huge)).isInstanceOf(ApiException.class).hasMessageContaining("too large");
        assertThatThrownBy(() -> clean(gif)).isInstanceOf(ApiException.class).hasMessageContaining("JPG or PNG");
        assertThatThrownBy(() -> clean(new byte[] {1, 2, 3})).isInstanceOf(ApiException.class);
    }

    private byte[] clean(byte[] upload) {
        return cleaner.clean(new ByteArrayResource(upload));
    }

    private static byte[] picture(int width, int height, String format) throws IOException {
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), format, result);
        return result.toByteArray();
    }
}
