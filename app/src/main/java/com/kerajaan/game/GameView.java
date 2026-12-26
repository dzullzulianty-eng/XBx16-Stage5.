package com.kerajaan.game;

import android.content.*;
import android.graphics.*;
import android.view.*;
import java.util.*;

public class GameView extends View {
    static class Region {
        final String name; final int type, guard; final float x, y;
        boolean mine, demo; float mood; int pop, level;
        Region(String n, int t, float x, float y, int g) { name = n; type = t; this.x = x; this.y = y; guard = g; }
    }
    static class Btn { final RectF r; final Runnable a; Btn(RectF r, Runnable a) { this.r = r; this.a = a; } }

    static final int[][] ROADS = {{0,1},{0,2},{0,3},{2,4},{3,5},{4,5}};
    static final String[] TAX = {"Rendah", "Sedang", "Tinggi"};
    final Region[] regs = {
        new Region("Ibu Kota", 0, 430, 520, 0), new Region("Lumbung Padi", 1, 230, 230, 0),
        new Region("Hutan Jati", 2, 670, 210, 0), new Region("Tambang Emas", 3, 880, 620, 18),
        new Region("Pelabuhan", 4, 1130, 270, 24), new Region("Benteng Musuh", 5, 1400, 520, 55)};
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Random rnd = new Random();
    final List<Btn> btns = new ArrayList<>();
    static final String[] LEVEL = {"Mudah", "Sedang", "Sulit"};
    static final float[] GUARD = {0.8f, 1f, 1.3f}, GROW = {1.5f, 2.5f, 4f}, CAP = {28, 42, 60};
    static final int[] GAP = {9, 7, 5};
    Battle battle;
    Bitmap ground;
    final Kingdom kd = new Kingdom();
    boolean shop;
    final Art art = new Art();
    int diff = -1, lastAtk = 1, raid;
    float reserve = 10;
    final SharedPreferences sp;
    final GestureDetector tap;
    final ScaleGestureDetector pinch;
    float food, gold, wood, hour, clock, t, zoom, camX = 800, camY = 450;
    int army, day, tax, drought, sent, end, speed = 1;
    Region sel, war;
    boolean attacking;
    long last, ask;
    String msg;

    public GameView(Context c) {
        super(c);
        sp = c.getSharedPreferences("save", 0);
        reset();
        load();
        pinch = new ScaleGestureDetector(c, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override public boolean onScale(ScaleGestureDetector d) {
                zoom = Math.max(minZoom(), Math.min(minZoom() * 3, zoom * d.getScaleFactor()));
                return true;
            }
        });
        tap = new GestureDetector(c, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onDown(MotionEvent e) { return true; }
            @Override public boolean onScroll(MotionEvent a, MotionEvent b, float dx, float dy) {
                if (!pinch.isInProgress()) { camX += dx / zoom; camY += dy / zoom; }
                return true;
            }
            @Override public boolean onSingleTapUp(MotionEvent e) { touch(e.getX(), e.getY()); return true; }
        });
    }

    float minZoom() { return Math.max(getWidth() / 1600f, getHeight() / 900f); }

    @Override public boolean onTouchEvent(MotionEvent e) {
        pinch.onTouchEvent(e);
        tap.onTouchEvent(e);
        return true;
    }

    void touch(float x, float y) {
        for (Btn b : btns) if (b.r.contains(x, y)) { b.a.run(); return; }
        if (end != 0 || war != null || diff < 0) return;
        float wx = camX + (x - getWidth() / 2f) / zoom, wy = camY + (y - getHeight() / 2f) / zoom;
        sel = null;
        for (Region r : regs) if (Math.hypot(wx - r.x, wy - r.y) < 95) sel = r;
        shop = false;
        for (int i = 0; i < 5; i++) if (Math.abs(wx - Kingdom.X[i]) < 55 && Math.abs(wy - Kingdom.Y) < 55) {
            shop = true; sel = null; kd.pick = i;
        }
    }

    void reset() {
        food = 300; gold = 150; wood = 100; army = 20; day = 1; hour = 6; tax = 1; drought = 0; end = 0;
        war = null; sel = null; battle = null; kd.clear(); shop = false; diff = -1; reserve = 10; lastAtk = 1;
        int[] pop = {450, 200, 150, 150, 180, 300};
        for (int i = 0; i < 6; i++) {
            Region r = regs[i];
            r.mine = i < 3; r.demo = false; r.mood = 70; r.pop = pop[i]; r.level = 1;
        }
        msg = "Ketuk wilayah. Jaga pangan dan rakyat, lalu rebut semua wilayah!";
    }

    void save() {
        StringBuilder s = new StringBuilder();
        s.append(food).append(',').append(gold).append(',').append(wood).append(',')
         .append(war != null ? sent : army).append(',').append(day).append(',').append(hour).append(',')
         .append(tax).append(',').append(drought).append(',').append(end);
        for (Region r : regs)
            s.append(',').append(r.mine).append(',').append(r.demo).append(',').append(r.mood)
             .append(',').append(r.pop).append(',').append(r.level);
        sp.edit().putString("s", s.toString()).putString("k", kd.save()).putInt("d", diff).putInt("la", lastAtk).putFloat("rv", reserve).apply();
    }

    void load() {
        String s = sp.getString("s", null);
        if (s == null) return;
        String[] a = s.split(",");
        food = Float.parseFloat(a[0]); gold = Float.parseFloat(a[1]); wood = Float.parseFloat(a[2]);
        army = Integer.parseInt(a[3]); day = Integer.parseInt(a[4]); hour = Float.parseFloat(a[5]);
        tax = Integer.parseInt(a[6]); drought = Integer.parseInt(a[7]); end = Integer.parseInt(a[8]);
        diff = sp.getInt("d", -1); lastAtk = sp.getInt("la", day); reserve = sp.getFloat("rv", 10);
        kd.load(sp.getString("k", null));
        int i = 9;
        for (Region r : regs) {
            r.mine = Boolean.parseBoolean(a[i++]); r.demo = Boolean.parseBoolean(a[i++]);
            r.mood = Float.parseFloat(a[i++]); r.pop = Integer.parseInt(a[i++]); r.level = Integer.parseInt(a[i++]);
        }
    }

    void tickHour() {
        if (hour < 6 || hour >= 18) return;
        for (Iterator<Kingdom.Job> it = kd.jobs.iterator(); it.hasNext(); ) {
            Kingdom.Job j = it.next();
            if (j.target >= 10 && !regs[j.target - 10].mine) { it.remove(); continue; }
            float wage = j.workers * 0.25f;
            if (gold < wage) { j.stalled = true; msg = "Tukang berhenti: emas untuk upah habis"; continue; }
            gold -= wage;
            j.stalled = false;
            j.done += j.workers;
            if (j.done < j.need) continue;
            it.remove();
            if (j.target < 5) kd.celebrate(Kingdom.X[j.target], Kingdom.Y, t);
            else kd.celebrate(regs[j.target - 10].x, regs[j.target - 10].y + 30, t);
            if (j.target < 5) {
                kd.lv[j.target] = j.level;
                msg = Kingdom.NAME[j.target] + " selesai: level " + j.level + (j.level == 3 ? ". Baru: " + Kingdom.BONUS[j.target] : "");
            } else {
                regs[j.target - 10].level = j.level;
                msg = regs[j.target - 10].name + " naik ke level " + j.level;
            }
        }
        for (Region r : regs) if (r.mine && !r.demo) {
            float k = r.level * r.pop / 100f;
            if (r.type == 1) food += 4 * k * (drought > 0 && kd.lv[1] < 3 ? 0.4f : 1);
            else if (r.type == 2) wood += k;
            else if (r.type == 3) gold += k;
            else if (r.type == 4) gold += 0.7f * k;
        }
    }

    void newDay() {
        day++;
        int pop = 0;
        for (Region r : regs) if (r.mine) pop += r.pop;
        float need = pop / 8f + army * 0.5f;
        boolean hungry = food < need;
        food = Math.max(0, food - need);
        gold += pop * (tax + 1) / 100f - army * 0.2f;
        if (gold < 0) { gold = 0; army -= army / 8; msg = "Kas kosong, sebagian tentara desersi"; }
        gold += kd.lv[4] * 6;
        if (kd.lv[0] >= 3) gold *= 1.02f;
        if (kd.lv[4] >= 3 && food > kd.foodCap() * 0.8f) { food -= 50; gold += 20; }
        if (drought > 0) drought--;
        if (hungry) msg = "KELAPARAN! Pangan tidak cukup";
        for (Region r : regs) if (r.mine) {
            r.mood = Math.max(0, Math.min(100, r.mood + (hungry ? -18 : 2) + (1 - tax) * 6));
            r.pop += hungry ? -r.pop / 20 : r.pop / 60;
            if (r.mood < 35 && !r.demo) { r.demo = true; msg = "Demo pecah di " + r.name + "!"; }
            else if (r.mood >= 50) r.demo = false;
            if (r.mood < 8) {
                if (r.type == 0) end = -1;
                else { r.mine = false; r.demo = false; r.mood = 60; msg = r.name + " memberontak!"; }
            }
        }
        int e = rnd.nextInt(20);
        if (e == 0) { food += 120; msg = "Panen raya! Pangan +120"; }
        else if (e == 1) { drought = 4; msg = "Kemarau: panen turun 4 hari"; }
        else if (e == 2) { gold += 80; msg = "Saudagar datang: emas +80"; }
        else if (e == 3) { for (Region r : regs) if (r.mine) r.pop -= r.pop / 15; msg = "Wabah melanda negeri"; }
        enemyTurn();
    }

    void enemyTurn() {
        int lands = 0;
        for (Region r : regs) if (!r.mine) lands++;
        if (lands == 0 || diff < 0 || end != 0) return;
        reserve = Math.min(CAP[diff], reserve + GROW[diff] + lands * 0.3f);
        int wait = day - lastAtk;
        boolean chance = diff == 2 && army < reserve * 0.6f && wait >= 3;
        if (reserve < 14 || (wait < GAP[diff] && !chance)) return;
        Region best = null;
        double low = 1e9;
        for (Region r : regs) if (r.mine && near(r, false)) {
            double v = diff == 0 ? rnd.nextInt(100) + (r.type == 0 ? 200 : 0)
                    : r.level * 10 + r.mood * 0.3 - (diff == 2 ? (r.type == 1 ? 30 : 0) + (r.type == 0 ? 15 : 0) : 0);
            if (v < low) { low = v; best = r; }
        }
        if (best != null) { raid = (int) reserve; reserve = 0; lastAtk = day; startWar(best, false); }
    }

    int guardOf(Region r) { return Math.round(Math.max(15, r.guard) * GUARD[Math.max(0, diff)]); }

    boolean near(Region r, boolean mine) {
        for (int[] e : ROADS) {
            Region a = regs[e[0]], b = regs[e[1]];
            if ((a == r && b.mine == mine) || (b == r && a.mine == mine)) return true;
        }
        return false;
    }

    void startWar(Region r, boolean atk) {
        war = r; attacking = atk; sent = army; army = 0; sel = null;
        shop = false;
        battle = new Battle(r.x, r.y, diff);
        if (kd.lv[3] >= 3) battle.armor = 0.75f;
        battle.spawn(sent + (atk ? 0 : r.level * 6), true);
        battle.spawn(atk ? guardOf(r) : raid, false);
        camX = r.x; camY = r.y; zoom = minZoom() * 2f;
        msg = (atk ? "Pasukan menyerang " : "Musuh menyerbu ") + r.name + "!";
    }

    void fight(float dt) {
        battle.update(dt);
        int alive = battle.count(true);
        if (alive == 0 || battle.count(false) == 0) finish(alive);
    }

    void finish(int alive) {
        boolean win = alive > 0;
        army = Math.min(alive, sent);
        if (attacking && win) { war.mine = true; war.mood = 55; gold += 60; msg = war.name + " direbut! Emas +60"; }
        else if (attacking) msg = "Serangan ke " + war.name + " gagal";
        else if (win) msg = "Musuh dipukul mundur!";
        else {
            war.mine = false; war.demo = false; msg = war.name + " jatuh ke tangan musuh";
            if (war.type == 0) end = -1;
        }
        boolean all = true;
        for (Region r : regs) all &= r.mine;
        if (all) end = 1;
        war = null; battle = null; zoom = minZoom();
    }

    void recruit() {
        if (war == null && gold >= 30 && food >= 20 && army + 10 <= kd.armyCap()) {
            gold -= 30; food -= 20; army += 10; msg = "10 prajurit baru bergabung";
        } else msg = "Butuh 30 emas dan 20 pangan (batas tentara ditentukan Barak)";
    }

    @Override protected void onDraw(Canvas c) {
        long now = System.nanoTime();
        float dt = last == 0 ? 0 : Math.min(0.05f, (now - last) / 1e9f);
        last = now;
        if (zoom == 0) zoom = minZoom();
        if (end == 0 && speed > 0 && diff >= 0) {
            t += dt;
            if (war != null) fight(dt);
            else {
                clock += dt * speed;
                while (clock > 0.5f && war == null) {
                    clock -= 0.5f;
                    hour++;
                    if (hour >= 24) { hour = 0; newDay(); }
                    tickHour();
                }
            }
        }
        gold = Math.min(gold, kd.goldCap());
        food = Math.min(food, kd.foodCap());
        wood = Math.min(wood, kd.woodCap());
        float hw = getWidth() / 2f / zoom, hh = getHeight() / 2f / zoom;
        camX = Math.max(hw, Math.min(1600 - hw, camX));
        camY = Math.max(hh, Math.min(900 - hh, camY));
        c.save();
        c.translate(getWidth() / 2f, getHeight() / 2f);
        c.scale(zoom, zoom);
        c.translate(-camX, -camY);
        world(c);
        c.restore();
        hud(c);
        postInvalidateOnAnimation();
    }

    void world(Canvas c) {
        if (ground == null) {
            float[][] pos = new float[regs.length][];
            for (int i = 0; i < regs.length; i++) pos[i] = new float[]{regs[i].x, regs[i].y};
            ground = Terrain.build(pos, ROADS);
        }
        p.setColor(Color.WHITE);
        p.setFilterBitmap(true);
        c.drawBitmap(ground, null, new RectF(0, 0, 1600, 900), p);
        for (int i = 0; i < 45; i++) {
            float x = 1010 + (i * 83) % 340 + (float) Math.sin(t * 1.3 + i) * 7, y = 10 + (i * 47) % 150;
            line(c, x, y, x + 10, y - 2, 0x88DDF4FF, 1.5f);
            line(c, x + 10, y - 2, x + 20, y, 0x88DDF4FF, 1.5f);
        }
        for (Region r : regs) region(c, r);
        kd.draw(c, t, hour, clock, speed);
        for (int i = 0; i < regs.length; i++) {
            Kingdom.Job j = kd.job(10 + i);
            if (j != null) kd.site(c, regs[i].x, regs[i].y + 30, t, hour, clock, speed, j);
        }
        if (battle != null) battle.draw(c);
        int night = hour < 5 || hour >= 20 ? 100 : hour < 7 || hour >= 18 ? 50 : 0;
        rect(c, 0, 0, 1600, 900, Color.argb(night, 10, 20, 60));
    }

    void region(Canvas c, Region r) {
        dot(c, r.x, r.y, 95, r.mine ? 0x182F7BD0 : 0x22C0392B);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(r == sel ? 6 : 3);
        p.setColor(r == sel ? 0xFFFFE27A : r.mine ? 0xCC4C9BF0 : 0xCCE0533F);
        c.drawCircle(r.x, r.y, 95, p);
        p.setStyle(Paint.Style.FILL);
        if (r.type == 4) {
            float bob = (float) Math.sin(t * 2) * 4;
            rect(c, r.x - 10, r.y - 75, 20, 75, 0xFF7B5334);
            rect(c, r.x + 20, r.y - 62 + bob, 55, 17, 0xFF5A3A22);
            rect(c, r.x + 38, r.y - 90 + bob, 22, 26, 0xFFF3EAD3);
        }
        boolean fort = r.type == 0 || r.type == 5;
        int flag = r.mine ? 0xFF2F5D8A : 0xFFA33B2B;
        boolean dark = hour < 7 || hour >= 18;
        int team = r.mine ? 0xFF2F5D8A : 0xFFA33B2B;
        if (fort) art.castle(c, r.x, r.y + 8, team, dark);
        int houses = fort ? 8 : Math.min(8, 2 + r.level);
        for (int i = 0; i < houses; i++) {
            float x = r.x - 51 + (i % 4) * 34, y = r.y + 40 + (i / 4) * 30;
            art.house(c, x, y, team, dark);
            if (i % 3 == 0) for (int k = 0; k < 3; k++) {
                float q = (t * 0.35f + k / 3f + i * 0.17f) % 1;
                dot(c, x + 9 + q * 10, y - 35 - q * 24, 2 + q * 5, Color.argb((int) (120 * (1 - q)), 225, 225, 220));
            }
        }
        if (r.demo) for (int i = 0; i < 14; i++) {
            float x = r.x - 52 + (i % 7) * 17, y = r.y + 70 + (i / 7) * 14 + (float) Math.sin(t * 9 + i) * 3;
            dot(c, x, y, 6, 0xFFF1C27D);
            if (i % 3 == 0) {
                rect(c, x - 13, y - 27, 26, 15, 0xFFFFFFFF);
                text(c, "!!", x, y - 15, 14, 0xFFB00020, Paint.Align.CENTER);
            }
        } else if (r.mine && hour >= 6 && hour < 18) for (int i = 0; i < 7; i++) {
            double a = t * 0.4 + i * 0.9;
            dot(c, r.x + (float) Math.cos(a) * (60 + i * 4), r.y + (float) Math.sin(a) * (45 + i * 3), 4, 0xFF3A2A1A);
        }
        text(c, r.name, r.x, r.y - (fort ? 122 : 100), 24, Color.WHITE, Paint.Align.CENTER);
    }

    void hud(Canvas c) {
        btns.clear();
        float w = getWidth(), u = getHeight() / 100f;
        rect(c, 0, 0, w, 9 * u, 0xF02B2118);
        text(c, String.format(Locale.US, "Hari %d  %02d:00   Pangan %d/%d   Emas %d/%d   Kayu %d/%d   Tentara %d/%d",
                day, (int) hour, (int) food, kd.foodCap(), (int) gold, kd.goldCap(), (int) wood, kd.woodCap(), war != null ? sent : army, kd.armyCap()),
                2 * u, 6 * u, 3f * u, 0xFFE9D8A6, Paint.Align.LEFT);
        rect(c, w * 0.15f, 10 * u, w * 0.7f, 6 * u, 0xAA000000);
        text(c, war != null ? msg + "  Biru " + battle.count(true) + " vs Merah " + battle.count(false) : msg,
                w / 2, 14.2f * u, 3.2f * u, Color.WHITE, Paint.Align.CENTER);
        float bw = w / 6 - u, y = 88 * u, step = w / 6;
        btn(c, u / 2, y, bw, "Jeda", speed == 0, () -> speed = 0);
        btn(c, step + u / 2, y, bw, "Normal", speed == 1, () -> speed = 1);
        btn(c, 2 * step + u / 2, y, bw, "Cepat 3x", speed == 3, () -> speed = 3);
        btn(c, 3 * step + u / 2, y, bw, "Rekrut 10", false, this::recruit);
        btn(c, 4 * step + u / 2, y, bw, "Pajak " + TAX[tax], false, () -> tax = (tax + 1) % 3);
        boolean sure = System.currentTimeMillis() - ask < 3000;
        btn(c, 5 * step + u / 2, y, bw, sure ? "Yakin?" : "Ulang", false, () -> {
            if (System.currentTimeMillis() - ask < 3000) { reset(); ask = 0; }
            else ask = System.currentTimeMillis();
        });
        final Region r = sel;
        if (r != null) {
            float x = w - 56 * u;
            rect(c, x, 18 * u, 54 * u, 68 * u, 0xEE2B2118);
            text(c, r.name + (r.mine ? "" : " (musuh)"), x + 3 * u, 25 * u, 4.2f * u, 0xFFFFE27A, Paint.Align.LEFT);
            text(c, "Penduduk " + r.pop + "   Level " + r.level, x + 3 * u, 31 * u, 3.3f * u, Color.WHITE, Paint.Align.LEFT);
            text(c, "Kepuasan " + (int) r.mood + "%", x + 3 * u, 36.5f * u, 3.3f * u, Color.WHITE, Paint.Align.LEFT);
            rect(c, x + 3 * u, 39 * u, 48 * u, 2 * u, 0xFF555555);
            rect(c, x + 3 * u, 39 * u, 48 * u * r.mood / 100, 2 * u, r.mood < 35 ? 0xFFD04432 : 0xFF6BBF59);
            if (r.mine) {
                final int id = 10 + Arrays.asList(regs).indexOf(r);
                Kingdom.Job job = kd.job(id);
                btn(c, x + 3 * u, 44 * u, 48 * u, job != null ? "Dibangun " + (int) (100 * kd.progress(job, hour, clock)) + "%"
                        : "Bangun: " + kd.woodCost(r.level) + " kayu, " + 50 * r.level + " emas", false,
                        () -> order(id, r.level + 1, kd.woodCost(r.level), 50 * r.level));
                btn(c, x + 3 * u, 57 * u, 48 * u, "Bagi 60 pangan", false, () -> {
                    if (food >= 60) {
                        food -= 60; r.mood = Math.min(100, r.mood + 25);
                        if (r.mood >= 40) r.demo = false;
                        msg = "Rakyat " + r.name + " menerima pangan";
                    } else msg = "Pangan tidak cukup";
                });
                if (r.demo) btn(c, x + 3 * u, 70 * u, 48 * u, "Bubarkan demo (10 tentara)", false, () -> {
                    if (army >= 10) { r.demo = false; r.mood = Math.max(10, r.mood - 10); msg = "Demo dibubarkan, rakyat kecewa"; }
                    else msg = "Tentara kurang";
                });
            } else btn(c, x + 3 * u, 57 * u, 48 * u, "Serang (penjaga " + guardOf(r) + ")", false, () -> {
                if (!near(r, true)) msg = "Rebut dulu wilayah yang tersambung jalan";
                else if (army < 10) msg = "Minimal 10 tentara";
                else { if (speed == 0) speed = 1; startWar(r, true); }
            });
        }
        if (war == null) btn(c, u, 18 * u, 26 * u, "Bangunan", shop, () -> { shop = !shop; sel = null; });
        if (shop) shopPanel(c, u);
        if (diff < 0) {
            btns.clear();
            rect(c, 0, 0, w, getHeight(), 0xDD1C140E);
            text(c, "Pilih tingkat kesulitan", w / 2, 35 * u, 6 * u, 0xFFFFE27A, Paint.Align.CENTER);
            for (int i = 0; i < 3; i++) {
                final int d = i;
                btn(c, w / 2 - 25 * u, (43 + i * 13) * u, 50 * u, LEVEL[i], i == 1, () -> { diff = d; lastAtk = day; msg = "Kesulitan: " + LEVEL[d]; });
            }
        }
        if (end != 0) {
            btns.clear();
            rect(c, 0, 0, w, getHeight(), 0xCC000000);
            text(c, end > 0 ? "KEJAYAAN! Seluruh negeri bersatu" : "Kerajaan runtuh", w / 2, 45 * u, 7 * u, 0xFFFFE27A, Paint.Align.CENTER);
            btn(c, w / 2 - 25 * u, 60 * u, 50 * u, "Main lagi", true, this::reset);
        }
    }

    void shopPanel(Canvas c, float u) {
        float x = getWidth() - 76 * u, d = x + 34 * u;
        rect(c, x, 17 * u, 75 * u, 69 * u, 0xF22B2118);
        for (int i = 0; i < 5; i++) {
            final int n = i;
            btn(c, x + 2 * u, (19 + i * 13) * u, 29 * u, Kingdom.NAME[i] + " Lv" + kd.lv[i], kd.pick == i, () -> kd.pick = n);
        }
        final int i = kd.pick, next = kd.lv[i] + 1;
        Kingdom.Job job = kd.job(i);
        String[] info = {
            "Sekarang: " + kd.effect(i, kd.lv[i]),
            next > 5 ? "Level maksimal" : "Berikut: " + kd.effect(i, next),
            "Lv3 membuka: " + Kingdom.BONUS[i],
            next > 5 ? "" : "Bahan: " + kd.woodCost(next) + " kayu, " + 70 * next + " emas",
            next > 5 ? "" : "Upah total: " + 30 * next + " emas",
            next > 5 ? "" : (job == null ? "Waktu " : "Sisa ") + kd.remaining(job == null ? 120 * next : job.need - job.done, job == null ? kd.workers : job.workers, hour, speed)};
        for (int k = 0; k < info.length; k++)
            text(c, info[k], d, (23 + k * 5.5f) * u, 2.8f * u, Color.WHITE, Paint.Align.LEFT);
        btn(c, d, 52 * u, 39 * u, "Sewa " + kd.workers + " tukang (ubah)", false, () -> kd.workers = kd.workers >= 6 ? 2 : kd.workers + 2);
        btn(c, d, 65 * u, 39 * u, job != null ? "Dikerjakan " + (int) (100 * kd.progress(job, hour, clock)) + "%" : "Mulai bangun", true,
                () -> order(i, next, kd.woodCost(next), 70 * next));
    }

    void order(int target, int level, int w, int g) {
        if (level > 5) msg = "Sudah level maksimal";
        else if (kd.job(target) != null) msg = "Tukang masih mengerjakannya";
        else if (kd.jobs.size() >= 3) msg = "Maksimal 3 proyek sekaligus";
        else if (wood < w || gold < g) msg = "Bahan kurang (cek juga kapasitas Gudang dan Bank)";
        else {
            wood -= w; gold -= g;
            kd.jobs.add(new Kingdom.Job(target, level, kd.workers, 0, 120 * level));
            msg = kd.workers + " tukang mulai bekerja (pukul 06-18)";
        }
    }

    void btn(Canvas c, float x, float y, float w, String label, boolean on, Runnable a) {
        float u = getHeight() / 100f;
        RectF r = new RectF(x, y, x + w, y + 10 * u);
        p.setColor(on ? 0xFFC8912E : 0xF04A3525);
        c.drawRoundRect(r, 2 * u, 2 * u, p);
        text(c, label, r.centerX(), r.centerY() + 1.2f * u, 3.2f * u, 0xFFFFF3D0, Paint.Align.CENTER);
        btns.add(new Btn(r, a));
    }

    void text(Canvas c, String s, float x, float y, float size, int color, Paint.Align al) {
        p.setColor(color); p.setTextSize(size); p.setTextAlign(al); p.setFakeBoldText(true);
        c.drawText(s, x, y, p);
    }
    void rect(Canvas c, float x, float y, float w, float h, int color) { p.setColor(color); c.drawRect(x, y, x + w, y + h, p); }
    void dot(Canvas c, float x, float y, float rad, int color) { p.setColor(color); c.drawCircle(x, y, rad, p); }
    void line(Canvas c, float x1, float y1, float x2, float y2, int color, float w) {
        p.setColor(color); p.setStrokeWidth(w); c.drawLine(x1, y1, x2, y2, p);
    }
}
