package com.kerajaan.game;

import android.graphics.*;
import java.util.*;

class Battle {
    static class S { float x, y, vx, vy, face, step, hp = 30, cd, swing, dead, think; boolean ally, archer, flank; S target; }
    static class Arrow { float x, y, p, dmg; S to; }
    static final float[] POWER = {0.8f, 1f, 1.15f};
    final List<S> list = new ArrayList<>();
    final List<Arrow> arrows = new ArrayList<>();
    final List<float[]> dust = new ArrayList<>();
    final Random rnd = new Random();
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    final int level;
    final float cx, cy;
    float time, armor = 1;

    Battle(float x, float y, int level) { cx = x; cy = y; this.level = level; }

    void spawn(int n, boolean ally) {
        for (int i = 0; i < n; i++) {
            S s = new S();
            s.ally = ally;
            s.archer = i >= n * 3 / 4;
            s.flank = !ally && level > 0 && !s.archer && i % (level == 2 ? 4 : 8) == 0;
            s.x = cx + (ally ? -1 : 1) * (90 + (i / 8) * 15) + rnd.nextFloat() * 4;
            s.y = cy - 60 + (i % 8) * 17 + rnd.nextFloat() * 4;
            s.face = ally ? 0 : (float) Math.PI;
            list.add(s);
        }
    }

    int count(boolean ally) {
        int n = 0;
        for (S s : list) if (s.ally == ally && s.hp > 0) n++;
        return n;
    }

    S choose(S s) {
        S best = null;
        double score = 1e9;
        for (S o : list) if (o.ally != s.ally && o.hp > 0) {
            double v = Math.hypot(o.x - s.x, o.y - s.y);
            if (!s.ally) {
                if (level == 0) v += rnd.nextInt(60);
                else if (level == 2) v += o.hp * 2 - (o.archer ? 45 : 0);
                else v += o.hp * 0.5;
            }
            if (v < score) { score = v; best = o; }
        }
        return best;
    }

    void update(float dt) {
        time += dt;
        for (S s : list) {
            if (s.hp <= 0) { s.dead += dt; continue; }
            s.think -= dt;
            if (s.target == null || s.target.hp <= 0 || s.think <= 0) { s.target = choose(s); s.think = 0.5f; }
            S t = s.target;
            if (t == null) continue;
            float dx = t.x - s.x, dy = t.y - s.y, d = Math.max(0.1f, (float) Math.hypot(dx, dy));
            float range = s.archer ? 100 : 16, speed = s.archer ? 28 : 38;
            float wx = 0, wy = 0;
            if (s.flank && time < 3.5f) {
                float gx = cx - s.x, gy = cy + (s.y < cy ? -100 : 100) - s.y, g = Math.max(1, (float) Math.hypot(gx, gy));
                wx = gx / g * speed * 1.2f; wy = gy / g * speed * 1.2f;
            } else if (d > range) { wx = dx / d * speed; wy = dy / d * speed; }
            else if (s.archer && !s.ally && level == 2 && d < 35) { wx = -dx / d * speed; wy = -dy / d * speed; }
            for (S o : list) if (o != s && o.hp > 0) {
                float ox = s.x - o.x, oy = s.y - o.y, q = ox * ox + oy * oy;
                if (q < 169 && q > 0.01f) {
                    float r = (float) Math.sqrt(q);
                    wx += ox / r * (13 - r) * 4; wy += oy / r * (13 - r) * 4;
                }
            }
            float k = Math.min(1, dt * 6);
            s.vx += (wx - s.vx) * k; s.vy += (wy - s.vy) * k;
            s.x += s.vx * dt; s.y += s.vy * dt;
            float v = (float) Math.hypot(s.vx, s.vy);
            s.step += v * dt * 0.35f;
            if (v > 25 && rnd.nextFloat() < dt * 1.5f) dust.add(new float[]{s.x, s.y, 1});
            double turn = (d > range && v > 5 ? Math.atan2(s.vy, s.vx) : Math.atan2(dy, dx)) - s.face;
            s.face += (float) Math.atan2(Math.sin(turn), Math.cos(turn)) * Math.min(1, dt * 9);
            s.cd -= dt;
            s.swing = Math.max(0, s.swing - dt * 3.5f);
            if (d <= range + 2 && s.cd <= 0) {
                s.cd = 0.8f + rnd.nextFloat() * 0.5f;
                s.swing = 1;
                float dmg = (5 + rnd.nextInt(8)) * (s.ally ? 1 : POWER[level] * armor);
                if (s.archer) {
                    Arrow a = new Arrow();
                    a.x = s.x; a.y = s.y; a.to = t; a.dmg = dmg;
                    arrows.add(a);
                } else t.hp -= dmg;
            }
        }
        for (Iterator<Arrow> i = arrows.iterator(); i.hasNext(); ) {
            Arrow a = i.next();
            a.p += dt / 0.5f;
            if (a.p >= 1) { a.to.hp -= a.dmg; i.remove(); }
        }
        for (Iterator<float[]> i = dust.iterator(); i.hasNext(); ) {
            float[] q = i.next();
            q[2] -= dt * 1.6f;
            if (q[2] <= 0) i.remove();
        }
    }

    void draw(Canvas c) {
        for (float[] q : dust) {
            p.setColor(0xFFD8C39A); p.setAlpha((int) (110 * q[2]));
            c.drawCircle(q[0], q[1], 3 + (1 - q[2]) * 6, p);
        }
        List<S> order = new ArrayList<>(list);
        order.sort((a, b) -> a.hp <= 0 != b.hp <= 0 ? (a.hp <= 0 ? -1 : 1) : Float.compare(a.y, b.y));
        for (S s : order) soldier(c, s);
        for (Arrow a : arrows) {
            float x = a.x + (a.to.x - a.x) * a.p, y = a.y + (a.to.y - a.y) * a.p;
            float h = (float) Math.sin(a.p * Math.PI) * 24;
            double g = Math.atan2(a.to.y - a.y, a.to.x - a.x);
            color(0x55000000, 2); c.drawCircle(x, y, 1.5f, p);
            color(0xFFFFF0C0, 1.6f);
            c.drawLine(x, y - h, x - (float) Math.cos(g) * 9, y - h - (float) Math.sin(g) * 9, p);
        }
    }

    void color(int c, float width) { p.setColor(c); p.setStrokeWidth(width); }

    void soldier(Canvas c, S s) {
        boolean down = s.hp <= 0;
        int team = s.ally ? 0xFF3C82D6 : 0xFFD04432;
        color(0x44000000, 1);
        c.drawOval(s.x - 7, s.y - 2, s.x + 8, s.y + 8, p);
        c.save();
        c.translate(s.x, s.y);
        c.rotate((float) Math.toDegrees(s.face) + (down ? Math.min(1, s.dead * 3) * 90 : 0));
        if (down) {
            color(s.ally ? 0xAA2A4F7A : 0xAA7A2D24, 1);
            c.drawOval(-9, -4, 7, 4, p);
            c.drawCircle(9, 0, 3, p);
            c.restore();
            return;
        }
        float leg = (float) Math.sin(s.step) * Math.min(5, (float) Math.hypot(s.vx, s.vy) / 7);
        color(0xFF2B2118, 3);
        c.drawLine(0, -3, leg, -3, p);
        c.drawLine(0, 3, -leg, 3, p);
        c.translate((float) Math.sin(s.swing * Math.PI) * 3, 0);
        color(team, 1);
        c.drawOval(-4, -7, 4, 7, p);
        color(0xFFF1C27D, 1);
        c.drawCircle(1, 0, 3.4f, p);
        color(0xFF9AA0A6, 1);
        c.drawCircle(0, 0, 2.6f, p);
        if (s.archer) {
            color(0xFF6B4423, 1.6f);
            p.setStyle(Paint.Style.STROKE);
            c.drawArc(0, -8, 11, 8, -80, 160, false, p);
            p.setStyle(Paint.Style.FILL);
            float pull = s.cd < 0.35f ? 1 : 6;
            color(0xFFEEEEEE, 0.7f);
            c.drawLine(6, -8, pull, 0, p);
            c.drawLine(pull, 0, 6, 8, p);
        } else {
            color(0xFF5A3A22, 1);
            c.drawCircle(4, -6, 4.2f, p);
            color(team, 1);
            c.drawCircle(4, -6, 2, p);
            double a = -Math.sin(s.swing * Math.PI) * 1.3;
            color(0xFFE8E8E8, 1.8f);
            c.drawLine(2, 6, 2 + (float) Math.cos(a) * 13, 6 + (float) Math.sin(a) * 13, p);
        }
        c.restore();
        if (s.hp < 30) {
            color(0xAA000000, 2); c.drawLine(s.x - 6, s.y - 11, s.x + 6, s.y - 11, p);
            color(0xFF7ED957, 2); c.drawLine(s.x - 6, s.y - 11, s.x - 6 + 12 * s.hp / 30, s.y - 11, p);
        }
    }
}
