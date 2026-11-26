package vn.money24h.documentprocessor;

import android.annotation.TargetApi;
import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.ColorSpace;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import java.io.File;
import java.io.IOException;

/**
 * ImageDecoder (API 28) decoding, kept out of DocumentProcessorModule on purpose.
 * React Native's TurboModule interop calls getDeclaredMethods() on the module, and
 * any ImageDecoder type in a method signature there (including the synthetic lambda
 * method) throws NoClassDefFoundError on Android 8.x, hiding the whole module from JS.
 */
@TargetApi(Build.VERSION_CODES.P)
final class ImageDecoderApi28 {
    private ImageDecoderApi28() { }

    static Bitmap decode(ContentResolver resolver, Uri uri, int maxDimension) throws IOException {
        ImageDecoder.Source source = "file".equals(uri.getScheme())
                ? ImageDecoder.createSource(new File(uri.getPath()))
                : ImageDecoder.createSource(resolver, uri);
        // ImageDecoder applies EXIF orientation, including mirrored images.
        return ImageDecoder.decodeBitmap(source, (decoder, info, input) -> {
            decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
            decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB));
            int width = info.getSize().getWidth();
            int height = info.getSize().getHeight();
            double scale = Math.min(1.0, (double) maxDimension / Math.max(width, height));
            decoder.setTargetSize(Math.max(1, (int) Math.round(width * scale)),
                    Math.max(1, (int) Math.round(height * scale)));
        });
    }
}
