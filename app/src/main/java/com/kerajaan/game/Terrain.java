package com.kerajaan.game;

import android.graphics.*;
import java.util.Random;

class Terrain {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random r = new Random(7);
    private Canvas c;

    static Bitmap build(float[][] pos, int[][] roads) {
        Bitmap b = Bitmap.createBitmap(2400, 1350, Bitmap.Config.ARGB_8888);
        Terrain t = new Terrain();
        t.c = new Canvas(b);
        t.c.scale(1.5f, 1.5f);
        t.grass();
        t.water();
        for (int[] e : roads) t.road(pos[e[0]], pos[e[1]]);
        t.plaza(pos[0][0], pos[0][1]);
        t.farm(pos[1][0], pos[1][1]);
        t.forest(pos[2][0], pos[2][1]);
        t.mine(pos[3][0], pos[3][1]);
        t.plaza(pos[5][0], pos[5][1]);
        t.scatter(pos);
        return b;
    }

    private void oval(float x, float y, float rx, float ry, int color) {
        p.setColor(color);
        c.drawOval(x - rx, y - ry, x + rx, y + ry, p);
    }

    private void grass() {
        int w = 200, h = 113;
        float[][] n = new float[26][16];
        for (float[] col : n) for (int i = 0; i < col.length; i++) col[i] = r.nextFloat();
        int[] px = new int[w * h];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            float gx = x / 8f, gy = y / 8f, fx = gx % 1, fy = gy % 1;
            int ix = (int) gx, iy = (int) gy;
            float a = n[ix][iy] + (n[ix + 1][iy] - n[ix][iy]) * fx;
            float d = n[ix][iy + 1] + (n[ix + 1][iy + 1] - n[ix][iy + 1]) * fx;
            float v = a + (d - a) * fy + r.nextFloat() * 0.15f;
            px[y * w + x] = Color.rgb((int) (82 + v * 42), (int) (118 + v * 36), (int) (58 + v * 18));
        }
        p.setFilterBitmap(true);
        c.drawBitmap(Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888), null, new RectF(0, 0, 1600, 904), p);
        p.setStrokeWidth(1.2f);
        for (int i = 0; i < 9000; i++) {
            float x = r.nextFloat() * 1600, y = r.nextFloat() * 900;
            p.setColor(r.nextBoolean() ? 0x883F6B30 : 0x88A8C46A);
            c.drawLine(x, y, x + r.nextFloat() * 4 - 2, y - 3 - r.nextFloat() * 4, p);
        }
    }

    private void water() {
        oval(1180, 35, 262, 185, 0xFFD9C38C);
        oval(1180, 35, 245, 170, 0xFF6FB3C4);
        oval(1180, 25, 215, 145, 0xFF3E86AD);
        oval(1190, 10, 160, 100, 0xFF2F6E99);
    }

    private void road(float[] a, float[] b) {
        Path path = new Path();
        path.moveTo(a[0], a[1]);
        path.quadTo((a[0] + b[0]) / 2 + 35, (a[1] + b[1]) / 2 + 35, b[0], b[1]);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        int[] colors = {0x99604A2C, 0xFFB29162, 0xFF9C7C50, 0xFFBE9F70};
        float[] widths = {28, 21, 11, 6};
        for (int i = 0; i < 4; i++) {
            p.setColor(colors[i]); p.setStrokeWidth(widths[i]);
            c.drawPath(path, p);
        }
        p.setStyle(Paint.Style.FILL);
        PathMeasure m = new PathMeasure(path, false);
        float[] q = new float[2];
        for (float d = 0; d < m.getLength(); d += 5) {
            m.getPosTan(d, q, null);
            oval(q[0] + r.nextInt(19) - 9, q[1] + r.nextInt(19) - 9, 1.8f, 1.3f, r.nextBoolean() ? 0xFF7D6645 : 0xFFD8C096);
        }
    }

    private void plaza(float x, float y) {
        oval(x, y - 5, 92, 78, 0xFFA8956F);
        for (int i = 0; i < 420; i++) {
            float a = r.nextFloat() * 6.283f, d = (float) Math.sqrt(r.nextFloat());
            oval(x + (float) Math.cos(a) * 86 * d, y - 5 + (float) Math.sin(a) * 72 * d, 4, 3,
                    r.nextBoolean() ? 0xFF8F887A : 0xFFB9B09C);
        }
    }

    private void farm(float x, float y) {
        p.setColor(0xFF6E4B2A);
        c.drawRoundRect(x - 80, y - 72, x + 80, y + 8, 8, 8, p);
        for (int row = 0; row < 8; row++) {
            float ry = y - 66 + row * 10;
            p.setColor(0xFF4F3420);
            c.drawRect(x - 76, ry + 3, x + 76, ry + 6, p);
            p.setStrokeWidth(1.5f);
            for (float cx = x - 74; cx < x + 75; cx += 5) {
                p.setColor(row < 4 ? 0xFFE3C355 : 0xFF8FC14A);
                c.drawLine(cx, ry + 3, cx - 2, ry - 4, p);
                c.drawLine(cx, ry + 3, cx + 2, ry - 4, p);
            }
        }
    }

    private void tree(float x, float y, float s) {
        oval(x + s * 0.6f, y + s * 0.5f, s, s * 0.6f, 0x55000000);
        oval(x, y, s, s, 0xFF28512F);
        for (int i = 0; i < 14; i++)
            oval(x + (r.nextFloat() - 0.6f) * s, y + (r.nextFloat() - 0.6f) * s, s * 0.32f, s * 0.28f,
                    r.nextBoolean() ? 0xFF3F7A42 : 0xFF5C9450);
    }

    private void forest(float x, float y) {
        oval(x, y - 25, 98, 62, 0x883A4A22);
        for (int row = 0; row < 3; row++) for (int i = 0; i < 6; i++)
            tree(x - 72 + i * 28 + r.nextInt(10), y - 62 + row * 26 + r.nextInt(8), 14 + r.nextInt(5));
    }

    private void mine(float x, float y) {
        oval(x, y - 15, 92, 66, 0xFF8A7B68);
        for (int i = 0; i < 45; i++) {
            float rx = x - 75 + r.nextInt(150), ry = y - 68 + r.nextInt(68), s = 5 + r.nextInt(12);
            oval(rx + 3, ry + 3, s, s * 0.7f, 0x55000000);
            oval(rx, ry, s, s * 0.75f, 0xFF6F6A66);
            oval(rx - s * 0.25f, ry - s * 0.25f, s * 0.55f, s * 0.4f, 0xFF9B958C);
            if (i % 5 == 0) oval(rx, ry, 3, 2, 0xFFFFD447);
        }
        oval(x, y - 8, 17, 15, 0xFF5A3A22);
        oval(x, y - 6, 12, 11, 0xFF17100B);
    }

    private void scatter(float[][] pos) {
        for (int i = 0; i < 260; i++) {
            float x = r.nextInt(1600), y = r.nextInt(900);
            if (x > 900 && y < 240) continue;
            boolean near = false;
            for (float[] q : pos) near |= Math.hypot(x - q[0], y - q[1]) < 125;
            if (near) continue;
            if (i % 3 == 0) tree(x, y, 8 + r.nextInt(9));
            else if (i % 3 == 1) oval(x, y, 3 + r.nextInt(5), 3, 0xFF8D8A7E);
            else for (int f = 0; f < 6; f++)
                oval(x + r.nextInt(16), y + r.nextInt(12), 1.8f, 1.8f, f % 2 == 0 ? 0xFFF3E27A : 0xFFF1F1E8);
        }
    }
}
