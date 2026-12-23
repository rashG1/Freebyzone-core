package com.freebyzone.core.image;

import com.freebyzone.core.common.ApiException;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;
import org.springframework.core.io.InputStreamSource;
import org.springframework.stereotype.Component;

@Component
public class ImageCleaner {

    private static final Set<String> ALLOWED = Set.of("jpeg", "png");

    private final ImageSettings settings;

    public ImageCleaner(ImageSettings settings) {
        this.settings = settings;
    }

    public byte[] clean(InputStreamSource upload) {
        try (InputStream file = upload.getInputStream(); ImageInputStream input = ImageIO.createImageInputStream(file)) {
            return write(shrink(read(input)));
        } catch (IOException | IllegalArgumentException | IndexOutOfBoundsException ex) {
            throw notAPicture();
        }
    }

    private BufferedImage read(ImageInputStream input) throws IOException {
        Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
        if (!readers.hasNext()) {
            throw notAPicture();
        }
        ImageReader reader = readers.next();
        try {
            if (!ALLOWED.contains(reader.getFormatName().toLowerCase(Locale.ROOT))) {
                throw notAPicture();
            }
            reader.setInput(input, true, true);
            int width = reader.getWidth(0);
            int height = reader.getHeight(0);
            if ((long) width * height > settings.maxPixels()) {
                throw ApiException.badRequest("This picture is too large. Use a smaller one.");
            }
            int step = Math.max(1, Math.max(width, height) / (settings.longestSide() * 2));
            ImageReadParam everyFewPixels = reader.getDefaultReadParam();
            everyFewPixels.setSourceSubsampling(step, step, 0, 0);
            return reader.read(0, everyFewPixels);
        } finally {
            reader.dispose();
        }
    }

    private BufferedImage shrink(BufferedImage picture) {
        double scale = Math.min(1.0,
                (double) settings.longestSide() / Math.max(picture.getWidth(), picture.getHeight()));
        int width = Math.max(1, (int) Math.round(picture.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(picture.getHeight() * scale));

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D canvas = result.createGraphics();
        try {
            canvas.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            canvas.drawImage(picture, 0, 0, width, height, Color.WHITE, null);
        } finally {
            canvas.dispose();
        }
        return result;
    }

    private byte[] write(BufferedImage picture) throws IOException {
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpeg").next();
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        try (ImageOutputStream output = ImageIO.createImageOutputStream(result)) {
            ImageWriteParam options = writer.getDefaultWriteParam();
            options.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            options.setCompressionQuality(settings.quality());
            writer.setOutput(output);
            writer.write(null, new IIOImage(picture, null, null), options);
        } finally {
            writer.dispose();
        }
        return result.toByteArray();
    }

    private static ApiException notAPicture() {
        return ApiException.badRequest("Use a JPG or PNG picture.");
    }
}
