package me.waffles.additional.render;

/** Places a projected world point on the GUI, or on the edge of a margin rectangle when it is off-screen. */
final class ScreenEdge {
    private ScreenEdge() {
    }

    /**
     * Converts clip coordinates to GUI coordinates.
     *
     * <p>{@code out} receives x, y, and a unit direction from the screen centre.
     * The direction is zero for points inside the margin rectangle.
     *
     * @return true when the point lies outside the margin rectangle or behind the camera
     */
    static boolean place(double clipX, double clipY, double clipW,
                         float width, float height, float margin, float[] out) {
        float halfWidth = width * 0.5F;
        float halfHeight = height * 0.5F;
        double innerWidth = Math.max(halfWidth - margin, 1.0F);
        double innerHeight = Math.max(halfHeight - margin, 1.0F);
        // Offset from the centre multiplied by clipW. GUI y points down. Dividing
        // by clipW gives the screen position in front of the camera, but flips
        // the direction behind it, so the clamp below uses the undivided offset.
        double dx = clipX * halfWidth;
        double dy = -clipY * halfHeight;
        if (clipW > 0.0) {
            double x = dx / clipW;
            double y = dy / clipW;
            if (Math.abs(x) <= innerWidth && Math.abs(y) <= innerHeight) {
                out[0] = (float) (halfWidth + x);
                out[1] = (float) (halfHeight + y);
                out[2] = 0.0F;
                out[3] = 0.0F;
                return false;
            }
        }
        // Directly behind the camera has no direction; point down.
        if (dx == 0.0 && dy == 0.0) dy = 1.0;
        // Dividing by a zero component gives infinity, which min discards.
        double scale = Math.min(innerWidth / Math.abs(dx), innerHeight / Math.abs(dy));
        double length = Math.sqrt(dx * dx + dy * dy);
        out[0] = (float) (halfWidth + dx * scale);
        out[1] = (float) (halfHeight + dy * scale);
        out[2] = (float) (dx / length);
        out[3] = (float) (dy / length);
        return true;
    }
}
