package dev.sonicexe.client;

import dev.sonicexe.RageNet;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

/** Клиентский HUD ярости: кольцо-таймер с пульсом, виньетка, шкала QTE, серия верных реакций. */
public final class RageHud {
    private RageHud() {}

    private static boolean active;
    private static int total = 1, qLeft, qTotal = 1, streak, fails, resultSeq, result;
    private static float remaining;
    private static long recv, resultAt;
    private static String qTitle = "", qHint = "";

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(RageNet.ID, (client, handler, buf, sender) -> {
            boolean a = buf.readBoolean();
            int rem = buf.readVarInt(), tot = buf.readVarInt();
            String title = buf.readString(), hint = buf.readString();
            int ql = buf.readVarInt(), qt = buf.readVarInt(), st = buf.readVarInt(), fl = buf.readVarInt(), rs = buf.readVarInt(), rr = buf.readVarInt();
            client.execute(() -> {
                long now = System.currentTimeMillis();
                if (rs != resultSeq && rr != 0) { result = rr; resultAt = now; }
                resultSeq = rs;
                active = a; remaining = rem; total = tot; qTitle = title; qHint = hint; qLeft = ql; qTotal = qt; streak = st; fails = fl; recv = now;
            });
        });
        HudRenderCallback.EVENT.register(RageHud::render);
    }

    private static int shade(float frac) {      // зелёный -> жёлтый -> красный по мере убывания времени
        int r = (int) (255 * Math.min(1f, 2f * (1f - frac))), g = (int) (255 * Math.min(1f, 2f * frac));
        return 0xFF000000 | (r << 16) | (g << 8) | 0x28;
    }

    private static void render(DrawContext ctx, float td) {
        if (!active) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.hudHidden || mc.player == null) return;
        long now = System.currentTimeMillis();
        if (now - recv > 3000) { active = false; return; }               // связь потеряна -- гасим
        TextRenderer tr = mc.textRenderer;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        float rem = Math.max(0f, remaining - (now - recv) / 50f);
        float frac = Math.min(1f, rem / total);
        float time = (now % 100000L) / 1000f;
        float pulse = 0.5f + 0.5f * (float) Math.sin(time * (3f + 9f * (1f - frac)));     // чем меньше времени, тем чаще пульс

        // красная виньетка по краям
        for (int i = 0; i < 10; i++) {
            int a = Math.max(0, Math.min(255, (int) ((25 + 70 * pulse * (1f - frac) + 25) * (1f - i / 10f))));
            int col = (a << 24) | 0x8B0000;
            ctx.fill(0, i * 5, w, i * 5 + 5, col);
            ctx.fill(0, h - i * 5 - 5, w, h - i * 5, col);
            ctx.fill(i * 5, 0, i * 5 + 5, h, col);
            ctx.fill(w - i * 5 - 5, 0, w - i * 5, h, col);
        }

        // кольцо обратного отсчёта
        int cx = w / 2, cy = 42;
        float r = 22f * (1f + 0.05f * pulse);
        int segs = 72;
        for (int i = 0; i < segs; i++) {
            double ang = -Math.PI / 2 + i * 2 * Math.PI / segs;
            int px = cx + (int) Math.round(Math.cos(ang) * r), py = cy + (int) Math.round(Math.sin(ang) * r);
            ctx.fill(px - 1, py - 1, px + 2, py + 2, i < frac * segs ? shade(frac) : 0x55222222);
        }
        int sec = (int) Math.ceil(rem / 20f);
        ctx.drawCenteredTextWithShadow(tr, (sec / 60) + ":" + String.format("%02d", sec % 60), cx, cy - 4, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(tr, "ЯРОСТЬ XENOPHANES", cx, 5, 0xFF4444);

        // серия верных реакций и промахи
        int pipY = cy + 29;
        int n = Math.min(10, streak);
        int startX = cx - (n * 8) / 2;
        for (int i = 0; i < n; i++) ctx.fill(startX + i * 8, pipY, startX + i * 8 + 6, pipY + 6, 0xFF55FF55);
        if (streak > 10) ctx.drawCenteredTextWithShadow(tr, "x" + streak, cx, pipY + 9, 0x55FF55);
        if (fails > 0) ctx.drawCenteredTextWithShadow(tr, "\u2716".repeat(Math.min(fails, 8)), cx, pipY + (streak > 10 ? 19 : 9), 0xFF4040);

        // QTE по центру экрана
        TextRenderer t2 = tr;
        if (!qTitle.isEmpty()) {
            float k = Math.max(0f, Math.min(1f, qLeft / (float) Math.max(1, qTotal)));
            MatrixStack m = ctx.getMatrices();
            m.push();
            m.translate(w / 2f, h / 2f - 46f, 0f);
            float sc = 2.6f + 0.25f * pulse;
            m.scale(sc, sc, 1f);
            ctx.drawCenteredTextWithShadow(t2, "\u26A0 " + qTitle, 0, 0, 0xFF4040);
            m.pop();
            ctx.drawCenteredTextWithShadow(t2, qHint, w / 2, h / 2 - 14, 0xCCCCCC);
            int bw = 160, bx = w / 2 - bw / 2, by = h / 2 + 2;
            ctx.fill(bx - 1, by - 1, bx + bw + 1, by + 7, 0xAA000000);
            ctx.fill(bx, by, bx + (int) (bw * k), by + 6, k > 0.5f ? 0xFFFFD040 : 0xFFFF3030);
        } else if (now - resultAt < 900 && result != 0) {
            MatrixStack m = ctx.getMatrices();
            m.push();
            m.translate(w / 2f, h / 2f - 46f, 0f);
            m.scale(2.2f, 2.2f, 1f);
            ctx.drawCenteredTextWithShadow(t2, result == 1 ? "\u2714 ВЕРНО" : "\u2716 СЛИШКОМ МЕДЛЕННО", 0, 0, result == 1 ? 0x55FF55 : 0xAA0000);
            m.pop();
        }
    }
}
