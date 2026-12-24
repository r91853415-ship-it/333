package dev.sonicexe.client;

import dev.sonicexe.RadarSystem;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.Random;

/**
 * Радар как в хоррорах: ты -- точка в центре, луч вращается и "пингует" Xenophanes только в момент прохождения,
 * метка потом тает. Вблизи экран трясёт, появляются помехи, писк учащается.
 */
public class RadarScreen extends Screen {
    private static boolean hasData, present;
    private static float tx, ty, tz;
    private static long lastData;
    private static RadarScreen current;

    private static final double RANGE = 64.0;
    private static final int R = 92;                       // радиус радара на экране, px
    private static final long SWEEP_MS = 2800L;
    private final long openedAt = System.currentTimeMillis();
    private final long durationMs;
    private final Random rnd = new Random();
    private double lastSweep = -1;
    private long pingAt = -100000;
    private float pingX, pingY, pingDist;
    private boolean pingValid;

    private RadarScreen(int durationTicks) {
        super(Text.literal("Радар"));
        this.durationMs = durationTicks * 50L;
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(RadarSystem.OPEN, (client, handler, buf, sender) -> {
            int dur = buf.readVarInt();
            client.execute(() -> { hasData = false; present = false; client.setScreen(current = new RadarScreen(dur)); });
        });
        ClientPlayNetworking.registerGlobalReceiver(RadarSystem.DATA, (client, handler, buf, sender) -> {
            boolean p = buf.readBoolean();
            float x = 0, y = 0, z = 0;
            if (p) { x = buf.readFloat(); y = buf.readFloat(); z = buf.readFloat(); }
            final float fx = x, fy = y, fz = z;
            client.execute(() -> { present = p; tx = fx; ty = fy; tz = fz; hasData = true; lastData = System.currentTimeMillis(); });
        });
    }

    @Override public boolean shouldPause() { return false; }      // мир не замирает -- опасность настоящая

    private static double norm(double a) { a %= Math.PI * 2; return a < 0 ? a + Math.PI * 2 : a; }

    private void ring(DrawContext ctx, int cx, int cy, double r, int color) {
        int segs = (int) Math.max(48, r * 2.4);
        for (int i = 0; i < segs; i++) {
            double a = i * Math.PI * 2 / segs;
            int x = cx + (int) Math.round(Math.cos(a) * r), y = cy + (int) Math.round(Math.sin(a) * r);
            ctx.fill(x, y, x + 1, y + 1, color);
        }
    }

    private void dot(DrawContext ctx, int x, int y, int rad, int color) {
        ctx.fill(x - rad, y - rad, x + rad + 1, y + rad + 1, color);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        long now = System.currentTimeMillis();
        long el = now - openedAt;
        if (el > durationMs || mc.player == null) { close(); return; }

        // положение цели относительно взгляда игрока: вверх -- вперёд
        double yaw = Math.toRadians(mc.player.getYaw());
        boolean sig = hasData && present && now - lastData < 2000;
        double fwd = 0, rgt = 0, dist = 1e9, dy = 0;
        if (sig) {
            double dx = tx, dz = tz;
            fwd = dx * -Math.sin(yaw) + dz * Math.cos(yaw);
            rgt = dx * -Math.cos(yaw) + dz * -Math.sin(yaw);
            dist = Math.sqrt(dx * dx + dz * dz);
            dy = ty;
        }
        float danger = sig ? (float) Math.max(0, Math.min(1, 1 - (Math.sqrt(dist * dist + dy * dy) - 6) / 34)) : 0f;   // 0 далеко .. 1 вплотную

        // фон и панель; вблизи картинку трясёт
        ctx.fill(0, 0, width, height, 0xE6000000);
        int cx = width / 2 + (danger > 0.35f ? rnd.nextInt(3) - 1 : 0), cy = height / 2 + (danger > 0.6f ? rnd.nextInt(3) - 1 : 0);
        int px0 = cx - R - 18, py0 = cy - R - 22, px1 = cx + R + 18, py1 = cy + R + 26;
        ctx.fill(px0 - 2, py0 - 2, px1 + 2, py1 + 2, 0xFF1A2A1F);
        ctx.fill(px0, py0, px1, py1, 0xFF03100A);

        // сетка: кольца 16/32/48/64 м и оси
        int grid = 0xFF0B4D26;
        for (int k = 1; k <= 4; k++) ring(ctx, cx, cy, R * k / 4.0, k == 4 ? 0xFF14A649 : grid);
        ctx.fill(cx - R, cy, cx + R + 1, cy + 1, grid);
        ctx.fill(cx, cy - R, cx + 1, cy + R + 1, grid);
        ctx.drawCenteredTextWithShadow(textRenderer, "N", cx, cy - R - 12, 0xFF3CFF7A);
        // метка севера вращается вместе с поворотом игрока
        double nAng = yaw;     // направление на север относительно взгляда (север = -Z)
        int nx = cx + (int) Math.round(Math.sin(nAng + Math.PI) * (R - 7)), ny = cy - (int) Math.round(Math.cos(nAng + Math.PI) * (R - 7));
        ctx.drawCenteredTextWithShadow(textRenderer, "С", nx, ny - 4, 0xFF1FBF55);

        // вращающийся луч с шлейфом
        double sweep = (el % SWEEP_MS) / (double) SWEEP_MS * Math.PI * 2;
        for (int t = 0; t < 46; t++) {
            double a = sweep - t * 0.018;
            int alpha = (int) (170 * (1 - t / 46.0));
            int col = (alpha << 24) | 0x20FF70;
            for (int rr = 2; rr < R; rr += 2) {
                int x = cx + (int) Math.round(Math.sin(a) * rr), y = cy - (int) Math.round(Math.cos(a) * rr);
                ctx.fill(x, y, x + 1, y + 1, col);
            }
        }

        // пинг: метка вспыхивает, когда луч проходит по цели, и тает до следующего прохода
        if (sig) {
            double ang = norm(Math.atan2(rgt, fwd));
            if (lastSweep >= 0) {
                double d1 = norm(ang - lastSweep), d2 = norm(sweep - lastSweep);
                if (d2 < Math.PI && d1 <= d2) {
                    pingAt = now; pingValid = true; pingDist = (float) dist;
                    double k = Math.min(dist, RANGE) / RANGE * R;
                    pingX = (float) (cx + Math.sin(ang) * k); pingY = (float) (cy - Math.cos(ang) * k);
                    float pitch = 0.7f + 1.3f * danger;
                    mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.BLOCK_NOTE_BLOCK_BIT.value(), pitch, 0.6f));
                }
            }
        }
        lastSweep = sweep;
        if (pingValid) {
            float f = Math.max(0f, 1f - (now - pingAt) / (float) SWEEP_MS);
            if (f > 0.02f) {
                int a = (int) (255 * f);
                int col = (a << 24) | 0xFF2A2A;
                int rad = 2 + (int) (3 * f);
                dot(ctx, Math.round(pingX), Math.round(pingY), rad, col);
                ring(ctx, Math.round(pingX), Math.round(pingY), 5 + (1 - f) * 10, ((int) (140 * f) << 24) | 0xFF4040);
            }
        }

        // ты -- точка в центре
        dot(ctx, cx, cy, 2, 0xFF7CFF9C);
        ctx.fill(cx - 4, cy, cx + 5, cy + 1, 0x667CFF9C);
        ctx.fill(cx, cy - 6, cx + 1, cy, 0x667CFF9C);       // чёрточка "вперёд"

        // помехи: чем ближе Xenophanes, тем их больше
        int noise = (int) (danger * 520) + 12;
        for (int i = 0; i < noise; i++) {
            int x = px0 + rnd.nextInt(px1 - px0), y = py0 + rnd.nextInt(py1 - py0);
            int g = 90 + rnd.nextInt(160);
            ctx.fill(x, y, x + 1 + rnd.nextInt(2), y + 1, ((20 + (int) (danger * 120)) << 24) | (g << 16) | (255 << 8) | g);
        }
        // строчная развёртка ЭЛТ
        for (int y = py0; y < py1; y += 3) ctx.fill(px0, y, px1, y + 1, 0x33000000);
        if (danger > 0.5f && (now / 120) % 4 == 0) ctx.fill(px0, py0 + rnd.nextInt(py1 - py0), px1, py0 + rnd.nextInt(py1 - py0) + 2, 0x33FF3030);

        // подписи
        ctx.drawCenteredTextWithShadow(textRenderer, "РАДАР ТЕЙЛЗА", cx, py0 + 4 - 12, 0xFF3CFF7A);
        String status;
        int sc = 0xFF3CFF7A;
        if (!hasData) status = "ПОИСК...";
        else if (!sig) { status = "НЕТ СИГНАЛА"; sc = 0xFF8A8A8A; }
        else {
            status = "ЦЕЛЬ: " + Math.round(Math.sqrt(dist * dist + dy * dy)) + " м" + (dy > 4 ? "  \u25B2" : dy < -4 ? "  \u25BC" : "") + (dist > RANGE ? "  (вне зоны)" : "");
            sc = danger > 0.6f ? 0xFFFF4040 : danger > 0.25f ? 0xFFFFC040 : 0xFF3CFF7A;
        }
        ctx.drawCenteredTextWithShadow(textRenderer, status, cx, cy + R + 8, sc);
        if (sig && dist > RANGE) {            // цель за краем: стрелка на границе круга
            double ang = Math.atan2(rgt, fwd);
            dot(ctx, cx + (int) Math.round(Math.sin(ang) * (R - 2)), cy - (int) Math.round(Math.cos(ang) * (R - 2)), 2, 0x99FF3030);
        }
        // заряд до отключения
        float left = 1f - el / (float) durationMs;
        int bw = R * 2;
        ctx.fill(cx - bw / 2 - 1, py1 - 9, cx + bw / 2 + 1, py1 - 3, 0xFF1A2A1F);
        ctx.fill(cx - bw / 2, py1 - 8, cx - bw / 2 + (int) (bw * left), py1 - 4, left > 0.25f ? 0xFF2BD35F : 0xFFFF4040);
    }

    @Override public void close() { current = null; super.close(); }
}
