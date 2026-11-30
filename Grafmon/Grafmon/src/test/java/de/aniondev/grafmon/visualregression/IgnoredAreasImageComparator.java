package de.aniondev.grafmon.visualregression;

import android.graphics.Rect;

import com.dropbox.differ.Color;
import com.dropbox.differ.Image;
import com.dropbox.differ.ImageComparator;
import com.dropbox.differ.Mask;

import java.util.List;

/**
 * Compares two screenshots like the given comparator, but ignores the pixels which are located in one of the given areas
 * or which are magenta (the color which marks an ignored area in a baseline, see {@link IgnoredAreas#mark}) in one of
 * both screenshots. The magenta pixels are ignored too, so an area which is marked in the baseline is ignored even if it
 * differs slightly from the area of the current run (for example because the layout of the page was changed).
 */
final class IgnoredAreasImageComparator implements ImageComparator {

    private static final float MAX_DISTANCE_TO_MAGENTA = 0.01f;

    private final List<Rect> ignoredAreas;
    private final ImageComparator comparator;

    IgnoredAreasImageComparator(List<Rect> ignoredAreas, ImageComparator comparator) {
        this.ignoredAreas = List.copyOf(ignoredAreas);
        this.comparator = comparator;
    }

    @Override
    public ComparisonResult compare(Image left, Image right, Mask diff) {
        return comparator.compare(new ImageWithIgnoredPixels(left, right), new ImageWithIgnoredPixels(right, left), diff);
    }

    private boolean isIgnored(Image image, Image otherImage, int x, int y) {
        for (Rect ignoredArea : ignoredAreas) {
            if (ignoredArea.contains(x, y)) {
                return true;
            }
        }
        return isMagenta(image.getPixel(x, y)) || x < otherImage.getWidth() && y < otherImage.getHeight() && isMagenta(otherImage.getPixel(x, y));
    }

    private static boolean isMagenta(Color color) {
        return Math.abs(color.getR() - 1f) < MAX_DISTANCE_TO_MAGENTA
                && color.getG() < MAX_DISTANCE_TO_MAGENTA
                && Math.abs(color.getB() - 1f) < MAX_DISTANCE_TO_MAGENTA
                && Math.abs(color.getA() - 1f) < MAX_DISTANCE_TO_MAGENTA;
    }

    /**
     * A screenshot whose ignored pixels are replaced by magenta, so they are equal in both compared screenshots.
     */
    private final class ImageWithIgnoredPixels implements Image {

        private final Image image;
        private final Image otherImage;

        ImageWithIgnoredPixels(Image image, Image otherImage) {
            this.image = image;
            this.otherImage = otherImage;
        }

        @Override
        public int getWidth() {
            return image.getWidth();
        }

        @Override
        public int getHeight() {
            return image.getHeight();
        }

        @Override
        public Color getPixel(int x, int y) {
            return isIgnored(image, otherImage, x, y) ? IgnoredAreas.MAGENTA : image.getPixel(x, y);
        }
    }
}
