package me.waffles.additional.render;

import me.waffles.additional.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Draws a fire charge icon and distance on each large fireball. Fireballs
 * outside the view are shown on a ring around the crosshair instead, with an
 * arrow pointing toward them.
 *
 * <p>Fireballs are collected once per client tick and drawn on the HUD each
 * frame. Positions are projected with the matrices vanilla already reads back
 * in {@link Camera#setup}, so no GL query is made here.
 */
public final class FireballTracker {
    private static final Identifier ICON = new Identifier("textures/items/fireball.png");
    private static final int ICON_HALF = 8;
    private static final int TEXT_OFFSET = 5;
    // Room for the icon and the distance below it before a fireball moves to the ring.
    private static final float EDGE_MARGIN = 16.0F;
    // Distances from the crosshair: arrow base, then the icon beyond the arrow tip.
    private static final float RING_RADIUS = 22.0F;
    private static final float ARROW_LENGTH = 6.0F;
    private static final float ICON_RADIUS = 40.0F;
    private static final float ARROW_HALF_WIDTH = 4.0F;
    private static final int ARROW_RED = 255, ARROW_GREEN = 140, ARROW_BLUE = 0, ARROW_ALPHA = 230;
    private static final int TEXT_COLOR = 0xFFFFFF;
    private static final String[] DISTANCES = new String[257];

    private static final List<FireballEntity> tracked = new ArrayList<>();
    private static final float[] matrices = new float[32];
    private static final float[] placement = new float[4];
    // x, y, arrow dx, arrow dy for each drawn fireball.
    private static float[] markers = new float[16];
    private static int[] distances = new int[4];

    static {
        for (int i = 0; i < DISTANCES.length; i++) DISTANCES[i] = i + "m";
    }

    private FireballTracker() {
    }

    public static void clear() {
        tracked.clear();
    }

    /** Collects fireballs in range, and in line of sight unless walls are ignored. */
    public static void tick() {
        tracked.clear();
        if (!ModConfig.fireballTracker) return;
        Minecraft mc = Minecraft.getInstance();
        ClientWorld world = mc.world;
        Entity camera = mc.getCamera();
        if (camera == null) camera = mc.player;
        if (world == null || camera == null) return;

        // Slack covers movement until the next tick; the frame applies the exact range.
        double range = ModConfig.fireballRange + 4.0;
        double rangeSquared = range * range;
        boolean throughWalls = ModConfig.fireballsThroughWalls;
        Vec3d eye = null;
        List<Entity> entities = world.entities;
        for (int i = 0, count = entities.size(); i < count; i++) {
            Entity entity = entities.get(i);
            if (!(entity instanceof FireballEntity) || entity.removed) continue;
            if (entity.squaredDistanceTo(camera) > rangeSquared) continue;
            if (!throughWalls) {
                if (eye == null) eye = camera.getEyePosition(1.0F);
                Vec3d center = new Vec3d(entity.x, entity.y + entity.height * 0.5, entity.z);
                // Skip blocks without collision, such as tall grass.
                HitResult hit = world.rayTrace(eye, center, false, true, false);
                if (hit != null && hit.type == HitResult.Type.BLOCK) continue;
            }
            tracked.add((FireballEntity) entity);
        }
    }

    /** Called from the HUD pass after the crosshair, with GUI projection active. */
    public static void render(Window window, float tickDelta) {
        if (!ModConfig.fireballTracker || tracked.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        Entity camera = mc.getCamera();
        if (camera == null) camera = mc.player;
        if (camera == null) return;

        int count = place(camera, window.getWidth(), window.getHeight(), tickDelta);
        if (count == 0) return;

        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuffer();

        mc.getTextureManager().bind(ICON);
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_TEX);
        for (int i = 0; i < count; i++) {
            float x = markers[i * 4], y = markers[i * 4 + 1];
            // Same corner order as GuiElement.drawTexture.
            buffer.vertex(x - ICON_HALF, y + ICON_HALF, 0.0).texture(0.0, 1.0).nextVertex();
            buffer.vertex(x + ICON_HALF, y + ICON_HALF, 0.0).texture(1.0, 1.0).nextVertex();
            buffer.vertex(x + ICON_HALF, y - ICON_HALF, 0.0).texture(1.0, 0.0).nextVertex();
            buffer.vertex(x - ICON_HALF, y - ICON_HALF, 0.0).texture(0.0, 0.0).nextVertex();
        }
        tesselator.end();

        boolean arrows = false;
        for (int i = 0; i < count && !arrows; i++) arrows = markers[i * 4 + 2] != 0.0F || markers[i * 4 + 3] != 0.0F;
        if (arrows) {
            GlStateManager.disableTexture();
            buffer.begin(GL11.GL_TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
            for (int i = 0; i < count; i++) {
                float dx = markers[i * 4 + 2], dy = markers[i * 4 + 3];
                if (dx == 0.0F && dy == 0.0F) continue;
                float x = markers[i * 4], y = markers[i * 4 + 1];
                float baseX = x - dx * (ICON_RADIUS - RING_RADIUS), baseY = y - dy * (ICON_RADIUS - RING_RADIUS);
                float sideX = -dy * ARROW_HALF_WIDTH, sideY = dx * ARROW_HALF_WIDTH;
                // Same winding as the icon quads.
                buffer.vertex(baseX + dx * ARROW_LENGTH, baseY + dy * ARROW_LENGTH, 0.0)
                        .color(ARROW_RED, ARROW_GREEN, ARROW_BLUE, ARROW_ALPHA).nextVertex();
                buffer.vertex(baseX - sideX, baseY - sideY, 0.0)
                        .color(ARROW_RED, ARROW_GREEN, ARROW_BLUE, ARROW_ALPHA).nextVertex();
                buffer.vertex(baseX + sideX, baseY + sideY, 0.0)
                        .color(ARROW_RED, ARROW_GREEN, ARROW_BLUE, ARROW_ALPHA).nextVertex();
            }
            tesselator.end();
            GlStateManager.enableTexture();
        }

        TextRenderer text = mc.textRenderer;
        for (int i = 0; i < count; i++) {
            String label = DISTANCES[distances[i]];
            text.drawWithShadow(label, markers[i * 4] - text.getWidth(label) / 2.0F,
                    markers[i * 4 + 1] + TEXT_OFFSET, TEXT_COLOR);
        }

        // The HUD draws status bars next without rebinding their texture.
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bind(GuiElement.ICONS_LOCATION);
    }

    /** Projects every tracked fireball into {@link #markers}, returning how many to draw. */
    private static int place(Entity camera, int width, int height, float tickDelta) {
        FloatBuffer modelView = Camera.MODELVIEW_MATRIX_BUFFER;
        FloatBuffer projection = Camera.PROJECTION_MATRIX_BUFFER;
        float[] m = matrices;
        for (int i = 0; i < 16; i++) {
            m[i] = modelView.get(i);
            m[16 + i] = projection.get(i);
        }
        // The world modelview is relative to the camera entity's interpolated feet.
        double cameraX = camera.prevX + (camera.x - camera.prevX) * tickDelta;
        double cameraY = camera.prevY + (camera.y - camera.prevY) * tickDelta;
        double cameraZ = camera.prevZ + (camera.z - camera.prevZ) * tickDelta;
        double eyeHeight = camera.getEyeHeight();
        int range = ModConfig.fireballRange;
        double rangeSquared = (double) range * range;
        boolean arrows = ModConfig.fireballArrows;
        // Vanilla's crosshair is centred on this pixel.
        float crosshairX = width / 2 + 0.5F;
        float crosshairY = height / 2 + 0.5F;

        int count = 0;
        for (int i = 0, size = tracked.size(); i < size; i++) {
            FireballEntity fireball = tracked.get(i);
            if (fireball.removed) continue;
            double x = fireball.prevX + (fireball.x - fireball.prevX) * tickDelta - cameraX;
            double y = fireball.prevY + (fireball.y - fireball.prevY) * tickDelta + fireball.height * 0.5 - cameraY;
            double z = fireball.prevZ + (fireball.z - fireball.prevZ) * tickDelta - cameraZ;
            double eyeY = y - eyeHeight;
            double distanceSquared = x * x + eyeY * eyeY + z * z;
            if (distanceSquared > rangeSquared) continue;

            // Column-major: element (row, column) is at column * 4 + row.
            double viewX = m[0] * x + m[4] * y + m[8] * z + m[12];
            double viewY = m[1] * x + m[5] * y + m[9] * z + m[13];
            double viewZ = m[2] * x + m[6] * y + m[10] * z + m[14];
            double viewW = m[3] * x + m[7] * y + m[11] * z + m[15];
            double clipX = m[16] * viewX + m[20] * viewY + m[24] * viewZ + m[28] * viewW;
            double clipY = m[17] * viewX + m[21] * viewY + m[25] * viewZ + m[29] * viewW;
            double clipW = m[19] * viewX + m[23] * viewY + m[27] * viewZ + m[31] * viewW;
            boolean offScreen = ScreenEdge.place(clipX, clipY, clipW, width, height, EDGE_MARGIN, placement);
            if (offScreen) {
                if (!arrows) continue;
                // Keep the direction toward the fireball, but place it on the ring.
                placement[0] = crosshairX + placement[2] * ICON_RADIUS;
                placement[1] = crosshairY + placement[3] * ICON_RADIUS;
            }

            if (count * 4 == markers.length) {
                markers = Arrays.copyOf(markers, markers.length * 2);
                distances = Arrays.copyOf(distances, distances.length * 2);
            }
            System.arraycopy(placement, 0, markers, count * 4, 4);
            distances[count] = Math.min((int) Math.round(Math.sqrt(distanceSquared)), DISTANCES.length - 1);
            count++;
        }
        return count;
    }
}
