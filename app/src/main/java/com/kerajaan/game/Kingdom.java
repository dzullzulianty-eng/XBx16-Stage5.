package com.kerajaan.game;

import android.graphics.*;
import java.util.*;

class Kingdom {
    static final String[] NAME = {"Bank", "Lumbung", "Gudang", "Barak", "Pasar"};
    static final String[] BONUS = {"Bunga 2% per hari", "Tahan kemarau", "Bahan hemat 15%", "Baju zirah prajurit", "Jual sisa pangan"};
    static final float[] X = {200, 315, 430, 545, 660};
    static final float Y = 680;
    static class Job {
        final int target, level, workers;
        final float need;
        float done;
        boolean stalled;
        Job(int target, int level, int workers, float done, float need) {
            this.target = target; this.level = level; this.workers = workers; this.done = done; this.need = need;
        }
    }
    final int[] lv = new int[5];
    final List<Job> jobs = new ArrayList<>();
    int workers = 4, pick;
    private final Art art = new Art();
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    int goldCap() { return 250 + 250 * lv[0]; }
    int foodCap() { return 400 + 250 * lv[1]; }
    int woodCap() { return 150 + 200 * lv[2]; }
    int armyCap() { return 30 + 20 * lv[3]; }
    int woodCost(int level) { return Math.round(60 * level * (lv[2] >= 3 ? 0.85f : 1)); }

    String effect(int i, int l) {
        if (i == 0) return "Emas maks " + (250 + 250 * l);
        if (i == 1) return "Pangan maks " + (400 + 250 * l);
        if (i == 2) return "Kayu maks " + (150 + 200 * l);
        if (i == 3) return "Tentara maks " + (30 + 20 * l);
        return "+" + 6 * l + " emas per hari";
    }

    Job job(int target) {
        for (Job j : jobs) if (j.target == target) return j;
        return null;
    }

    void clear() { Arrays.fill(lv, 0); jobs.clear(); fx.clear(); workers = 4; }

    String save() {
        StringBuilder s = new StringBuilder();
        for (int l : lv) s.append(l).append(',');
        s.append(workers);
        for (Job j : jobs) s.append(';').append(j.target).append(',').append(j.level).append(',')
                .append(j.workers).append(',').append(j.done).append(',').append(j.need);
        return s.toString();
    }

    void load(String data) {
        if (data == null) return;
        clear();
        String[] parts = data.split(";");
        String[] a = parts[0].split(",");
        for (int i = 0; i < 5; i++) lv[i] = Integer.parseInt(a[i]);
        workers = Integer.parseInt(a[5]);
        for (int i = 1; i < parts.length; i++) {
            String[] b = parts[i].split(",");
            jobs.add(new Job(Integer.parseInt(b[0]), Integer.parseInt(b[1]), Integer.parseInt(b[2]),
                    Float.parseFloat(b[3]), Float.parseFloat(b[4])));
        }
    }

    private void box(Canvas c, float x, float y, float w, float h, int color) {
        p.setColor(color);
        c.drawRect(x, y, x + w, y + h, p);
    }

    private final List<float[]> fx = new ArrayList<>();

    void celebrate(float x, float y, float t) { fx.add(new float[]{x, y, t}); }

    private boolean workHour(int h) { return h >= 6 && h < 18; }

    float progress(Job j, float hour, float clock) {
        float extra = !j.stalled && workHour(((int) hour + 1) % 24) ? j.workers * Math.min(1, clock * 2) : 0;
        return Math.min(1, (j.done + extra) / j.need);
    }

    String remaining(float left, int n, float hour, int speed) {
        int work = (int) Math.ceil(left / n), h = (int) hour, total = 0;
        while (work > 0) {
            h = (h + 1) % 24;
            total++;
            if (workHour(h)) work--;
        }
        return (total >= 24 ? total / 24 + "hr " : "") + total % 24 + "j (" + (int) Math.ceil(total * 0.5f / Math.max(1, speed)) + " dtk)";
    }

    void draw(Canvas c, float t, float hour, float clock, int speed) {
        boolean dark = hour < 7 || hour >= 18;
        for (int i = 0; i < 5; i++) {
            float x = X[i];
            int l = lv[i];
            Job j = job(i);
            box(c, x - 52, Y - 55, 104, 95, 0xCCA8895C);
            if (l > 0) art.building(c, i, l, x, Y + 26, dark);
            if (j != null) {
                float full = 24 * (1 + j.level / 2) + 40;
                c.save();
                c.clipRect(x - 70, Y + 26 - full * progress(j, hour, clock), x + 70, Y + 36);
                art.building(c, i, j.level, x, Y + 26, false);
                c.restore();
            }
            label(c, NAME[i] + (j != null ? ": membangun Lv" + j.level : l > 0 ? " Lv" + l : " (kosong)"), x, Y + 57, j != null ? 12 : 17);
            if (j != null) site(c, x, Y, t, hour, clock, speed, j);
        }
        for (Iterator<float[]> it = fx.iterator(); it.hasNext(); ) {
            float[] f = it.next();
            float age = t - f[2];
            if (age > 3) { it.remove(); continue; }
            for (int k = 0; k < 24; k++) {
                double a = k * 0.2618;
                float d = 15 + (age * 45 + k % 3 * 9);
                p.setColor(k % 2 == 0 ? 0xFFFFD447 : 0xFFFFFFFF);
                c.drawCircle(f[0] + (float) Math.cos(a) * d, f[1] - 30 + (float) Math.sin(a) * d * 0.7f + age * age * 8, 3.5f - age, p);
            }
            label(c, "SELESAI!", f[0], f[1] - 80 - age * 12, 22);
        }
    }

    private void label(Canvas c, String s, float x, float y, float size) {
        p.setTextSize(size); p.setTextAlign(Paint.Align.CENTER); p.setFakeBoldText(true);
        p.setColor(Color.BLACK); c.drawText(s, x + 1.2f, y + 1.2f, p);
        p.setColor(Color.WHITE); c.drawText(s, x, y, p);
    }

    private void line(Canvas c, float x1, float y1, float x2, float y2, int color, float w) {
        p.setColor(color); p.setStrokeWidth(w); c.drawLine(x1, y1, x2, y2, p);
    }

    private void dot(Canvas c, float x, float y, float r, int color) { p.setColor(color); c.drawCircle(x, y, r, p); }

    private void man(Canvas c, float x, float y, float leg, float handX, float handY) {
        line(c, x, y - 7, x - leg, y, 0xFF2B2118, 2.5f);
        line(c, x, y - 7, x + leg, y, 0xFF2B2118, 2.5f);
        line(c, x, y - 7, x, y - 16, 0xFF4A6FA5, 5);
        line(c, x, y - 14, handX, handY, 0xFFF1C27D, 2);
        dot(c, x, y - 19, 3.5f, 0xFFF1C27D);
        box(c, x - 4.5f, y - 24, 9, 3.5f, 0xFFFFC928);
    }

    void site(Canvas c, float x, float y, float t, float hour, float clock, int speed, Job j) {
        float prog = progress(j, hour, clock), top = y + 6 - 70 * prog;
        for (int k = -1; k <= 1; k += 2) line(c, x + k * 40, y + 24, x + k * 40, top - 22, 0xFF7B5334, 3);
        for (float py = y; py >= top - 4; py -= 22) line(c, x - 44, py, x + 44, py, 0xFF9A6B42, 2.5f);
        line(c, x - 40, y + 22, x + 40, top, 0x887B5334, 1.5f);
        for (int k = 0; k < (int) (12 * (1 - prog)) + 2; k++)
            box(c, x - 64 + (k % 3) * 8, y + 19 - (k / 3) * 5, 7, 4, 0xFFB5563A);
        for (int k = 0; k < 3; k++) line(c, x + 45, y + 24 - k * 5, x + 68, y + 24 - k * 5, 0xFF8A633F, 4);
        if (j.level >= 3) {
            float lift = y - 20 - (float) Math.abs(Math.sin(t * 0.8)) * 45;
            line(c, x + 52, y + 20, x + 52, top - 48, 0xFF5A3A22, 4);
            line(c, x + 52, top - 48, x + 12, top - 48, 0xFF5A3A22, 3);
            line(c, x + 14, top - 48, x + 14, lift, 0xFF2B2118, 1);
            box(c, x + 7, lift, 14, 9, 0xFF9A948A);
        }
        boolean working = workHour((int) hour) && !j.stalled;
        if (!working) {
            float flame = 5 + (float) Math.sin(t * 13) * 2;
            dot(c, x, y + 28, flame + 4, 0x55FFA030);
            dot(c, x, y + 28, flame, 0xFFFF8A1F);
            dot(c, x, y + 29, flame * 0.5f, 0xFFFFE27A);
        }
        for (int i = 0; i < j.workers; i++) {
            if (!working) {
                float wx = x - 30 + i * 12 + (i >= j.workers / 2 ? 8 : 0);
                man(c, wx, y + 36, 5, wx + (x - wx) * 0.15f, y + 27);
            } else if (i % 3 == 0) {
                float q = (t * 0.3f + i * 0.21f) % 1;
                boolean going = q < 0.5f;
                float wx = x - 52 + 34 * (going ? q * 2 : 2 - q * 2), wy = y + 30 + (i / 3) * 6;
                man(c, wx, wy, (float) Math.sin(t * 10 + i) * 4, wx + (going ? 6 : -4), wy - 11);
                if (going) box(c, wx + 3, wy - 15, 8, 5, 0xFFB5563A);
            } else if (i % 3 == 1) {
                float wx = x - 22 + (i / 3) * 34, hit = (float) Math.abs(Math.sin(t * 8 + i));
                float hx = wx + 9, hy = top - 6 - hit * 9;
                man(c, wx, top, 3, hx, hy);
                box(c, hx - 2, hy - 3, 7, 5, 0xFF9AA0A6);
                if (hit < 0.25f) for (int k = 0; k < 4; k++) dot(c, hx + 3 + k * 3, top - 5 - (k % 2) * 4, 1.3f, 0xFFFFE27A);
            } else {
                float wx = x + 34 + (i / 3) * 14, saw = (float) Math.sin(t * 9 + i) * 5, wy = y + 34;
                man(c, wx, wy, 4, wx + 9 + saw, wy - 9);
                line(c, wx + 6 + saw, wy - 9, wx + 20 + saw, wy - 5, 0xFFD8DCE0, 2);
                for (int k = 0; k < 4; k++) dot(c, wx + 12 + k * 3, wy - (t * 14 + k * 3) % 6, 1, 0xFFE8C78A);
            }
        }
        box(c, x - 46, top - 40, 92, 9, 0xCC000000);
        box(c, x - 45, top - 39, 90 * prog, 7, j.stalled ? 0xFFE0533F : 0xFF7ED957);
        String status = j.stalled ? "Menunggu upah" : (int) (prog * 100) + "%" + (working ? "" : " - istirahat");
        label(c, status, x, top - 44, 13);
        label(c, "Sisa " + remaining(j.need - j.done, j.workers, hour, speed), x, top - 57, 10);
    }
}
