package com.maximasoft.direksiyon.render;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.opengl.GLES20;
import android.opengl.GLUtils;

import java.util.Random;

/** Procedurally painted textures (no image assets needed). */
public final class Textures {
    public int white, asphalt, sidewalk, grass, roofTile, signs, shops, concrete;
    public final int[] facades = new int[5];
    public static final int SIGN_GRID = 8;
    /** Shop fronts: familiar Turkish chains (plain lettering, no logos) and local shops. */
    public static final String[] SHOPS = {"MİGROS", "ECZANE", "BİM", "A101", "ŞOK", "PTT", "ZİRAAT BANKASI", "SİMİT SARAYI",
            "FIRIN", "KASAP", "TURKCELL", "LOKANTA", "KIRTASİYE", "ÇAY OCAĞI", "KUAFÖR", "BÜFE",
            "BAKKAL", "BERBER", "DÖNER KEBAP", "BAKLAVACI", "MANAV", "KUYUMCU", "PİDE SALONU", "TERZİ",
            "EMLAK", "BALIKÇI", "KÖFTECİ", "LOKUMCU", "NALBUR", "OPTİK", "PASTANE", "KAHVEHANE"};
    /** {band colour, text colour} per shop. */
    static final int[][] SHOP_COLORS = {
            {0xFFF47B20, 0xFFFFFFFF}, {0xFF2E7D32, 0xFFFFFFFF}, {0xFFFFFFFF, 0xFFE30613}, {0xFF0067B1, 0xFFFFFFFF},
            {0xFFFFD200, 0xFFE2001A}, {0xFFFFCC00, 0xFF1B2A6B}, {0xFFE30A17, 0xFFFFFFFF}, {0xFFC8102E, 0xFFFFFFFF},
            {0xFF8D5524, 0xFFFFF3E0}, {0xFFB71C1C, 0xFFFFFFFF}, {0xFF1D3A6E, 0xFFFFD100}, {0xFF4E342E, 0xFFFFE0B2},
            {0xFF6A1B9A, 0xFFFFFFFF}, {0xFF2E4A3B, 0xFFFFE082}, {0xFFAD1457, 0xFFFFFFFF}, {0xFF00838F, 0xFFFFFFFF},
            {0xFF1B5E20, 0xFFFFFFFF}, {0xFFFFFFFF, 0xFFC62828}, {0xFFBF360C, 0xFFFFF59D}, {0xFF33691E, 0xFFFFD54F},
            {0xFF558B2F, 0xFFFFFFFF}, {0xFF212121, 0xFFFFD54F}, {0xFFE65100, 0xFFFFFFFF}, {0xFF37474F, 0xFFFFFFFF},
            {0xFF0D47A1, 0xFFFFFFFF}, {0xFF01579B, 0xFFFFFFFF}, {0xFF8D2B0B, 0xFFFFE0B2}, {0xFFF8BBD0, 0xFF880E4F},
            {0xFF455A64, 0xFFFFCC80}, {0xFF283593, 0xFFFFFFFF}, {0xFFFCE4EC, 0xFFAD1457}, {0xFF3E2723, 0xFFFFCC80}};
    private final Random rnd = new Random(3);

    public void init() {
        white = upload(solid(0xFFFFFFFF), true);
        asphalt = upload(asphalt(), true);
        sidewalk = upload(sidewalk(), true);
        grass = upload(grass(), true);
        roofTile = upload(roof(), true);
        concrete = upload(concrete(), true);
        int[][] fac = {{0xFFF2E6CF, 0xFFE0D2B8}, {0xFFE8C4A4, 0xFFC99A7A}, {0xFFDCDCDC, 0xFFBFC4C8}, {0xFFF6EFA8, 0xFFE2D98A}, {0xFFCFE3EE, 0xFFAFC9D8}};
        for (int i = 0; i < facades.length; i++) facades[i] = upload(facade(fac[i][0], fac[i][1], i), true);
        signs = upload(signAtlas(), false);
        shops = upload(shopAtlas(), false);
    }

    private static int upload(Bitmap b, boolean repeat) {
        int[] id = new int[1];
        GLES20.glGenTextures(1, id, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, id[0]);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        int wrap = repeat ? GLES20.GL_REPEAT : GLES20.GL_CLAMP_TO_EDGE;
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, wrap);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, wrap);
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, b, 0);
        GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D);
        b.recycle();
        return id[0];
    }

    private static Bitmap solid(int c) {
        Bitmap b = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888);
        b.eraseColor(c);
        return b;
    }

    private Bitmap noise(int size, int base, int var, float density) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        int[] px = new int[size * size];
        int br = (base >> 16) & 255, bg = (base >> 8) & 255, bb = base & 255;
        for (int i = 0; i < px.length; i++) {
            int d = (int) ((rnd.nextFloat() - 0.5f) * var);
            if (rnd.nextFloat() < density) d -= var / 2;
            px[i] = 0xFF000000 | (clamp(br + d) << 16) | (clamp(bg + d) << 8) | clamp(bb + d);
        }
        b.setPixels(px, 0, size, 0, 0, size, size);
        return b;
    }

    private static int clamp(int v) { return v < 0 ? 0 : Math.min(255, v); }

    private Bitmap asphalt() {
        Bitmap b = noise(256, 0xFF55585C, 26, 0.06f);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.2f);
        p.setColor(0x33000000);
        for (int i = 0; i < 6; i++) {
            float x = rnd.nextFloat() * 256, y = rnd.nextFloat() * 256;
            android.graphics.Path path = new android.graphics.Path();
            path.moveTo(x, y);
            for (int k = 0; k < 5; k++) { x += (rnd.nextFloat() - 0.5f) * 30; y += (rnd.nextFloat() - 0.5f) * 30; path.lineTo(x, y); }
            c.drawPath(path, p);
        }
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 12; i++) {
            p.setColor(rnd.nextBoolean() ? 0x16000000 : 0x10FFFFFF);
            c.drawCircle(rnd.nextFloat() * 256, rnd.nextFloat() * 256, 6 + rnd.nextFloat() * 22, p);
        }
        return b;
    }

    private Bitmap sidewalk() {
        // interlocking paving stones (kilit taşı) in two tones
        Bitmap b = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.drawColor(0xFF8D8A84);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int y = 0; y < 8; y++)
            for (int x = 0; x < 4; x++) {
                int col = (x + y) % 3 == 0 ? 0xFFB9A79A : 0xFFC8C3BA;
                int v = rnd.nextInt(14) - 7;
                p.setColor(0xFF000000 | (clamp(((col >> 16) & 255) + v) << 16) | (clamp(((col >> 8) & 255) + v) << 8) | clamp((col & 255) + v));
                float ox = (y % 2) * 16;
                c.drawRoundRect(new RectF(x * 32 + ox + 1, y * 16 + 1, x * 32 + ox + 31, y * 16 + 15), 3, 3, p);
                if (ox > 0 && x == 3) c.drawRoundRect(new RectF(-15, y * 16 + 1, 15, y * 16 + 15), 3, 3, p);
            }
        return b;
    }

    private Bitmap grass() {
        Bitmap b = noise(256, 0xFF5E8C3A, 34, 0.1f);
        Canvas c = new Canvas(b);
        Paint p = new Paint();
        for (int i = 0; i < 40; i++) {
            p.setColor(rnd.nextBoolean() ? 0x1A2E5010 : 0x14FFF0A0);
            c.drawCircle(rnd.nextFloat() * 256, rnd.nextFloat() * 256, 8 + rnd.nextFloat() * 24, p);
        }
        return b;
    }

    private Bitmap concrete() { return noise(128, 0xFFB8B6B0, 14, 0.02f); }

    private Bitmap roof() {
        Bitmap b = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.drawColor(0xFFA4442C);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                int v = rnd.nextInt(30) - 15;
                p.setColor(0xFF000000 | (clamp(0xC0 + v) << 16) | (clamp(0x58 + v) << 8) | clamp(0x38 + v / 2));
                float ox = (y % 2) * 8;
                c.drawRoundRect(new RectF(x * 16 + ox, y * 16, x * 16 + ox + 15, y * 16 + 13), 6, 6, p);
            }
            p.setColor(0x55401008);
            c.drawRect(0, y * 16 + 13, 128, y * 16 + 16, p);
        }
        return b;
    }

    /** One storey x one bay: wall, window with frame, optional balcony (typical Turkish apartment). */
    private Bitmap facade(int wall, int wall2, int style) {
        Bitmap b = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, 0, 128, wall, wall2, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 128, 128, p);
        p.setShader(null);
        // floor slab line
        p.setColor(0x33000000);
        c.drawRect(0, 120, 128, 128, p);
        if (style == 2) {
            // modern glass office
            p.setColor(0xFF3E5868);
            c.drawRect(6, 10, 122, 112, p);
            p.setShader(new LinearGradient(0, 10, 128, 112, 0xFF7FA4BC, 0xFF2D4656, Shader.TileMode.CLAMP));
            c.drawRect(10, 14, 62, 108, p);
            c.drawRect(66, 14, 118, 108, p);
            p.setShader(null);
            return b;
        }
        // window
        p.setColor(0xFFF5F5F0);
        c.drawRect(30, 18, 98, 98, p);
        boolean lit = rnd.nextInt(4) == 0;
        p.setShader(new LinearGradient(0, 22, 0, 94, lit ? 0xFFE8D79A : 0xFF8DB2C8, lit ? 0xFFB59850 : 0xFF3B5466, Shader.TileMode.CLAMP));
        c.drawRect(35, 23, 93, 93, p);
        p.setShader(null);
        p.setColor(0xFFF5F5F0);
        c.drawRect(62, 23, 66, 93, p);
        c.drawRect(35, 52, 93, 55, p);
        // curtains
        p.setColor(0x66FFFFFF);
        c.drawRect(35, 23, 44, 93, p);
        c.drawRect(84, 23, 93, 93, p);
        if (style == 0 || style == 3) {
            // balcony railing
            p.setColor(0xFFDAD6CC);
            c.drawRect(14, 86, 114, 112, p);
            p.setColor(0xFF555555);
            for (int x = 18; x < 112; x += 8) c.drawRect(x, 88, x + 2, 112, p);
            c.drawRect(14, 86, 114, 89, p);
        }
        if (style == 1) {
            // shutters
            p.setColor(0xFF6D4C41);
            c.drawRect(18, 18, 30, 98, p);
            c.drawRect(98, 18, 110, 98, p);
        }
        return b;
    }

    /** 2 x 8 grid of shop fronts, each 256x64 (sign band + shop window). */
    private Bitmap shopAtlas() {
        Bitmap b = Bitmap.createBitmap(512, 1024, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        int[] colors = {0xFFC62828, 0xFF2E7D32, 0xFF1565C0, 0xFFEF6C00, 0xFF6A1B9A, 0xFF00838F, 0xFF4E342E, 0xFFAD1457};
        for (int i = 0; i < SHOPS.length; i++) {
            int x = (i % 2) * 256, y = (i / 2) * 64;
            int col = SHOP_COLORS[i][0];
            p.setColor(0xFFE0DCD2);
            c.drawRect(x, y, x + 256, y + 64, p);
            // window
            p.setShader(new LinearGradient(0, y + 22, 0, y + 64, 0xFF9CC0D0, 0xFF2F4552, Shader.TileMode.CLAMP));
            c.drawRect(x + 8, y + 24, x + 180, y + 62, p);
            p.setShader(null);
            p.setColor(0xFF5D4037);
            c.drawRect(x + 190, y + 24, x + 240, y + 64, p);
            // sign band
            p.setColor(col);
            c.drawRect(x, y, x + 256, y + 22, p);
            if (col == 0xFFFFFFFF) {   // white band: thin coloured underline
                p.setColor(0xFF1E3A8A);
                c.drawRect(x, y + 19, x + 256, y + 22, p);
            }
            p.setColor(SHOP_COLORS[i][1]);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC));
            p.setTextSize(SHOPS[i].length() > 10 ? 15 : 19);
            c.drawText(SHOPS[i], x + 128, y + 17, p);
            // awning stripes
            for (int k = 0; k < 8; k++) {
                p.setColor(k % 2 == 0 ? (col == 0xFFFFFFFF ? SHOP_COLORS[i][1] : col) : 0xFFF5F5F5);
                c.drawRect(x + 8 + k * 21.5f, y + 22, x + 8 + (k + 1) * 21.5f, y + 28, p);
            }
        }
        return b;
    }

    private Bitmap signAtlas() {
        int cell = 128;
        Bitmap b = Bitmap.createBitmap(cell * SIGN_GRID, cell * SIGN_GRID, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        for (int id = 0; id < SignArt.COUNT; id++) {
            int x = (id % SIGN_GRID) * cell, y = (id / SIGN_GRID) * cell;
            SignArt.draw(c, id, x + 4, y + 4, cell - 8);
        }
        // cell 63: sign back (grey) ; cell 62: plain white ; cell 61: hospital sign text ; 60: school text ; 59: mosque crescent
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        int bx = (63 % SIGN_GRID) * cell, by = (63 / SIGN_GRID) * cell;
        p.setColor(0xFF9EA3A8);
        c.drawRect(bx, by, bx + cell, by + cell, p);
        bx = (62 % SIGN_GRID) * cell; by = (62 / SIGN_GRID) * cell;
        p.setColor(0xFFFFFFFF);
        c.drawRect(bx, by, bx + cell, by + cell, p);
        label(c, 61, "HASTANE", 0xFFC62828, 0xFFFFFFFF);
        label(c, 60, "İLKOKULU", 0xFF1565C0, 0xFFFFFFFF);
        // Turkish flag
        bx = (59 % SIGN_GRID) * cell; by = (59 / SIGN_GRID) * cell;
        p.setColor(0xFFE30A17);
        c.drawRect(bx, by + 24, bx + cell, by + 104, p);
        p.setColor(0xFFFFFFFF);
        c.drawCircle(bx + 46, by + 64, 22, p);
        p.setColor(0xFFE30A17);
        c.drawCircle(bx + 52, by + 64, 18, p);
        p.setColor(0xFFFFFFFF);
        star(c, p, bx + 78, by + 64, 11);
        label(c, 58, "TAKSİ", 0xFF111111, 0xFFFFD000);
        label(c, 57, "112 ACİL", 0xFFFFFFFF, 0xFFD32F2F);
        return b;
    }

    private static void star(Canvas c, Paint p, float cx, float cy, float r) {
        android.graphics.Path path = new android.graphics.Path();
        for (int i = 0; i < 10; i++) {
            double a = Math.PI * i / 5 - Math.PI;
            float rr = i % 2 == 0 ? r : r * 0.42f;
            float x = cx + (float) Math.cos(a) * rr, y = cy + (float) Math.sin(a) * rr;
            if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
        }
        path.close();
        c.drawPath(path, p);
    }

    private static void label(Canvas c, int cellId, String t, int bg, int fg) {
        int cell = 128;
        int x = (cellId % SIGN_GRID) * cell, y = (cellId / SIGN_GRID) * cell;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(bg);
        c.drawRect(x, y + 34, x + cell, y + 94, p);
        p.setColor(fg);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        p.setTextSize(t.length() > 6 ? 22 : 30);
        c.drawText(t, x + 64, y + 74, p);
    }

    /** UV rectangle {u0, vTop, u1, vBottom} of a sign atlas cell. */
    public static float[] signUV(int id) {
        float s = 1f / SIGN_GRID, e = 0.004f;
        float u = (id % SIGN_GRID) * s, v = (id / SIGN_GRID) * s;
        return new float[]{u + e, v + e, u + s - e, v + s - e};
    }

    public static float[] shopUV(int i) {
        float u = (i % 2) * 0.5f, v = (i / 2) * 0.0625f;
        return new float[]{u + 0.002f, v + 0.001f, u + 0.498f, v + 0.0615f};
    }
}
