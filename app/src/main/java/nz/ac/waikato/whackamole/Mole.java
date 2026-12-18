package nz.ac.waikato.whackamole;

import android.widget.ImageView;

/**
 * One of the nine holes in the game grid.
 *
 * <p>A mole knows its position and the {@link ImageView} that draws it. The
 * image for the hole and the visible mole come from the supplied resources,
 * so showing or hiding a mole only requires swapping that image.</p>
 */
public class Mole {

    /** Position of this hole in the grid, from 0 to 8. */
    private final int index;

    /** View that draws the hole and, when visible, the mole in it. */
    private final ImageView imageView;

    /** Whether the mole is currently showing. */
    private boolean isVisible;

    /**
     * Creates a hidden mole for one grid cell.
     *
     * @param index     position of the hole in the grid
     * @param imageView view used to draw the hole
     */
    public Mole(int index, ImageView imageView) {
        this.index = index;
        this.imageView = imageView;
        setVisible(false);
    }

    /** Returns the position of this hole in the grid. */
    public int getIndex() {
        return index;
    }

    /** Returns the view that draws the hole. */
    public ImageView getImageView() {
        return imageView;
    }

    /** Returns {@code true} while the mole is showing. */
    public boolean isVisible() {
        return isVisible;
    }

    /**
     * Shows or hides the mole by swapping the hole image.
     *
     * @param visible {@code true} to show the mole, {@code false} to show an
     *                empty hole
     */
    public void setVisible(boolean visible) {
        isVisible = visible;
        imageView.setImageResource(visible
                ? R.drawable.img_with_mole
                : R.drawable.img_without_mole);
    }
}
