package com.kerajaan.game;

import android.graphics.*;
import java.util.*;

class Art {
    private static final int S = 4;
    private final Map<String, Bitmap> cache = new HashMap<>();
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), out = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Random r = new Random(3);
    private Canvas c;

    private Bitmap open(int w, int h) {
        Bitmap b = Bitmap.createBitmap(w * S, h * S, Bitmap.Config.ARGB_8888);
        c = new Canvas(b);
        c.scale(S, S);
        c.translate(w / 2f, h - 10);
        return b;
    }

    private void put(Canvas to, Bitmap b, float x, float y) {
        float w = b.getWidth() / (float) S, h = b.getHeight() / (float) S;
        to.drawBitmap(b, null, new RectF(x - w / 2, y - h + 10, x + w / 2, y + 10), out);
    }

    private void fill(float l, float t, float rt, float b, int color) { p.setColor(color); c.drawRect(l, t, rt, b, p); }
    private void dot(float x, float y, float rad, int color) { p.setColor(color); c.drawCircle(x, y, rad, p); }

    private void shade(float l, float t, float rt, float b) {
        p.setColor(Color.BLACK);
        p.setShader(new LinearGradient(l, 0, rt, 0, new int[]{0x33FFFFFF, 0x00000000, 0x77000000}, null, Shader.TileMode.CLAMP));
        c.drawRect(l, t, rt, b, p);
        p.setShader(null);
    }

    private int vary(int color) {
        float k = 0.86f + r.nextFloat() * 0.26f;
        return Color.rgb(Math.min(255, (int) (Color.red(color) * k)), Math.min(255, (int) (Color.green(color) * k)),
                Math.min(255, (int) (Color.blue(color) * k)));
    }

    private void bricks(float l, float t, float rt, float b, int color, float bw, float bh) {
        fill(l, t, rt, b, 0xFF6E655A);
        int row = 0;
        for (float y = t; y < b; y += bh, row++)
            for (float x = l - (row % 2) * bw / 2; x < rt; x += bw)
                fill(Math.max(l, x), y, Math.min(rt, x + bw - 0.6f), Math.min(b, y + bh - 0.6f), vary(color));
    }

    private void roof(int color, float... q) {
        Path path = new Path();
        path.moveTo(q[0], q[1]);
        for (int i = 2; i < q.length; i += 2) path.lineTo(q[i], q[i + 1]);
        path.close();
        RectF b = new RectF();
        path.computeBounds(b, true);
        c.save();
        c.clipPath(path);
        fill(b.left, b.top, b.right, b.bottom, 0xFF35231A);
        int row = 0;
        for (float y = b.top - 2; y < b.bottom; y += 3.5f, row++)
            for (float x = b.left - (row % 2) * 2.5f; x < b.right; x += 5) {
                p.setColor(vary(color));
                c.drawRoundRect(x, y, x + 4.5f, y + 4.2f, 2, 2, p);
            }
        shade(b.left, b.top, b.right, b.bottom);
        c.restore();
        p.setColor(0xFF2B1A12); p.setStrokeWidth(1.2f); p.setStyle(Paint.Style.STROKE);
        c.drawPath(path, p);
        p.setStyle(Paint.Style.FILL);
    }

    private void window(float x, float y, boolean lit) {
        fill(x - 4.5f, y - 6, x + 4.5f, y + 6, 0xFF4A2F1C);
        fill(x - 3.5f, y - 5, x + 3.5f, y + 5, lit ? 0xFFFFD66B : 0xFF5C86A0);
        if (!lit) fill(x - 3, y - 4.5f, x - 1, y - 1, 0x99FFFFFF);
        fill(x - 0.4f, y - 5, x + 0.4f, y + 5, 0xFF4A2F1C);
        fill(x - 3.5f, y - 0.4f, x + 3.5f, y + 0.4f, 0xFF4A2F1C);
        fill(x - 5.5f, y + 6, x + 5.5f, y + 8, 0xFFD8CFBC);
    }

    private void door(float x, float w, float h) {
        fill(x - w / 2 - 1.5f, -h - 1.5f, x + w / 2 + 1.5f, 0, 0xFF3A2414);
        for (float k = x - w / 2; k < x + w / 2 - 1; k += 3) fill(k, -h, k + 2.6f, 0, vary(0xFF7A4E2A));
        dot(x + w / 4, -h / 2, 0.9f, 0xFFFFD447);
    }

    private void flag(float x, float y, int color) {
        fill(x, y - 18, x + 1.4f, y, 0xFF2B2118);
        fill(x + 1.4f, y - 18, x + 15, y - 9, color);
        dot(x + 0.7f, y - 19, 1.6f, 0xFFFFD447);
    }

    private void shadow(float half) {
        p.setColor(0x55000000);
        c.drawOval(-half - 4, -8, half + 14, 9, p);
    }

    void house(Canvas to, float x, float y, int team, boolean lit) {
        String key = "h" + team + lit;
        Bitmap b = cache.get(key);
        if (b == null) {
            b = open(44, 52);
            shadow(12);
            bricks(-12, -19, 12, 0, 0xFFC9A27A, 6, 3);
            shade(-12, -19, 12, 0);
            fill(7, -34, 11, -24, 0xFF8A4A38);
            roof(team, -16, -17, -8, -32, 8, -32, 16, -17);
            door(-4, 7, 11);
            window(6, -10, lit);
            cache.put(key, b);
        }
        put(to, b, x, y);
    }

    void castle(Canvas to, float x, float y, int team, boolean lit) {
        String key = "c" + team + lit;
        Bitmap b = cache.get(key);
        if (b == null) {
            b = open(140, 150);
            shadow(56);
            bricks(-22, -88, 22, -40, 0xFFA8A196, 9, 5);
            shade(-22, -88, 22, -40);
            roof(team, -27, -86, 0, -112, 27, -86);
            window(-9, -70, lit); window(9, -70, lit);
            flag(0, -111, team);
            bricks(-46, -46, 46, 0, 0xFF97907F, 10, 6);
            for (int i = -46; i < 46; i += 13) bricks(i, -54, i + 8, -46, 0xFF97907F, 8, 4);
            shade(-46, -54, 46, 0);
            p.setColor(0xFF1F1610);
            c.drawOval(-12, -34, 12, -10, p);
            fill(-12, -22, 12, 0, 0xFF1F1610);
            for (int i = -9; i <= 9; i += 6) fill(i, -30, i + 1.2f, 0, 0xFF7C756A);
            for (int side = -50; side <= 50; side += 100) {
                bricks(side - 12, -70, side + 12, 3, 0xFFB0A999, 8, 5);
                shade(side - 12, -70, side + 12, 3);
                roof(team, side - 16, -68, side, -96, side + 16, -68);
                window(side, -48, lit);
                flag(side, -95, team);
            }
            cache.put(key, b);
        }
        put(to, b, x, y);
    }

    void building(Canvas to, int type, int level, float x, float y, boolean lit) {
        String key = "b" + type + level + lit;
        Bitmap b = cache.get(key);
        if (b == null) {
            b = open(140, 150);
            float half = 24 + level * 5, h = 24 * (1 + level / 2) + 4;
            int[] wall = {0xFFE3DCCB, 0xFFB8864E, 0xFF96693F, 0xFF9A948A, 0xFFE2C9A0};
            int[] top = {0xFF33648F, 0xFFC59A45, 0xFF8B4A2F, 0xFF7A2D24, 0xFFB5523A};
            shadow(half);
            boolean plank = type == 1 || type == 2;
            bricks(-half, -h, half, 0, wall[type], plank ? 3.5f : 9, plank ? 30 : 4.5f);
            shade(-half, -h, half, 0);
            for (float fy = -15; fy > -h; fy -= 24)
                for (float wx = -half + 10; wx <= half - 10; wx += 17)
                    if (fy < -20 || Math.abs(wx) > 11) window(wx, fy, lit);
            if (type == 1) roof(top[1], -half - 9, -h + 2, -half + 7, -h - 20, 0, -h - 34, half - 7, -h - 20, half + 9, -h + 2);
            else roof(top[type], -half - 7, -h + 2, -half + 10, -h - 24, half - 10, -h - 24, half + 7, -h + 2);
            door(0, type == 2 ? 24 : 13, type == 2 ? 22 : 17);
            if (type == 0) {
                for (float k = -half + 2; k < half; k += 17) {
                    if (Math.abs(k) < 8) continue;
                    fill(k - 2.5f, -h + 3, k + 2.5f, -1, 0xFFF7F3E8);
                    shade(k - 2.5f, -h + 3, k + 2.5f, -1);
                    fill(k - 4, -h + 1, k + 4, -h + 4, 0xFFD9CDB0);
                    fill(k - 4, -3, k + 4, 0, 0xFFD9CDB0);
                }
                dot(0, -h - 11, 9, 0xFFB8860B);
                dot(0, -h - 11, 7, 0xFFFFD447);
                dot(-2, -h - 13, 2, 0xFFFFF3B0);
            } else if (type == 1) {
                for (int i = 0; i < 2 + level; i++) {
                    float sx = half - 4 + (i % 3) * 7, sy = -5 - (i / 3) * 9;
                    dot(sx, sy, 5, vary(0xFFD9C08A));
                    fill(sx - 1.5f, sy - 7, sx + 1.5f, sy - 4, 0xFF8A6A3A);
                }
            } else if (type == 2) {
                for (int row = 0; row < 3; row++) for (int i = 0; i < 4 - row; i++) {
                    float lx = half - 6 + i * 8 + row * 4, ly = -4 - row * 7;
                    dot(lx, ly, 4.2f, 0xFF5A3A22);
                    dot(lx, ly, 2.8f, 0xFFD2A86E);
                }
            } else if (type == 3) {
                flag(0, -h - 23, 0xFF3C82D6);
                for (int i = 0; i < 4; i++) {
                    float sx = -half - 12 + i * 4;
                    fill(sx, -28, sx + 1.3f, 0, 0xFF5A3A22);
                    dot(sx + 0.6f, -29, 2, 0xFFD8DCE0);
                }
            } else {
                for (int i = 0; i * 7 < half * 2; i++) {
                    fill(-half + i * 7, -23, -half + i * 7 + 7, -16, i % 2 == 0 ? 0xFFD04432 : 0xFFF5EFE0);
                    dot(-half + i * 7 + 3.5f, -16, 3.5f, i % 2 == 0 ? 0xFFD04432 : 0xFFF5EFE0);
                }
                fill(-half - 8, -8, half + 8, 1, 0xFF7A4E2A);
                int[] fruit = {0xFFE0533F, 0xFFF2A62B, 0xFF6BAF45};
                for (float k = -half - 5; k < half + 6; k += 4.5f) dot(k, -9, 2.6f, fruit[r.nextInt(3)]);
            }
            if (level == 5) flag(-half + 12, -h - 22, 0xFFFFC928);
            cache.put(key, b);
        }
        put(to, b, x, y);
    }
}
