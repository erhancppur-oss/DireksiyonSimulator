package com.maximasoft.direksiyon;

import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.maximasoft.direksiyon.render.SignArt;
import com.maximasoft.direksiyon.engine.T;
import com.maximasoft.direksiyon.ui.SignView;

/** Sign guide grouped by category (T / TT / B). */
public class SignsActivity extends Screen {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        root.addView(Ui.header(this, T.t("Levha Rehberi", "Road Sign Guide")));
        ScrollView sv = new ScrollView(this);
        LinearLayout list = Ui.vbox(this);
        list.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 14));
        TextView intro = Ui.text(this, T.t("Levha kodları ve tam liste için KGM 'Trafik İşaretleri El Kitabı'na bakın (Kaynaklar ekranı). "
                + "Kırmızı üçgen: tehlike uyarı · Daire: tanzim (yasak/mecburiyet) · Mavi dikdörtgen: bilgi.",
                "Turkish road signs (KGM handbook, see Sources). Red triangle: warning · Circle: regulatory (ban/mandatory) · Blue rectangle: information."), 13, Ui.SUB, false);
        intro.setPadding(0, 0, 0, Ui.dp(this, 6));
        list.addView(intro);
        int[] cats = {SignArt.CAT_TT, SignArt.CAT_T, SignArt.CAT_B};
        for (int cat : cats) {
            TextView h = Ui.text(this, SignArt.category(cat), 18, Ui.YELLOW, true);
            h.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 4));
            list.addView(h);
            LinearLayout row = null;
            int n = 0;
            for (int gi = 0; gi < SignArt.GUIDE.length; gi++) {
                Object[] g = SignArt.GUIDE[gi];
                if ((int) g[1] != cat) continue;
                if (n % 2 == 0) {
                    row = Ui.hbox(this);
                    list.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                }
                LinearLayout item = Ui.hbox(this);
                item.setGravity(Gravity.CENTER_VERTICAL);
                item.setBackground(Ui.round(Ui.CARD, Ui.dp(this, 12)));
                item.setPadding(Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8));
                item.addView(new SignView(this, (int) g[0]), new LinearLayout.LayoutParams(Ui.dp(this, 64), Ui.dp(this, 64)));
                LinearLayout col = Ui.vbox(this);
                col.setPadding(Ui.dp(this, 10), 0, 0, 0);
                col.addView(Ui.text(this, SignArt.guideName(gi), 15, Ui.TEXT, true));
                col.addView(Ui.text(this, SignArt.guideDesc(gi), 12, Ui.SUB, false));
                item.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
                p.setMargins(Ui.dp(this, 3), Ui.dp(this, 3), Ui.dp(this, 3), Ui.dp(this, 3));
                row.addView(item, p);
                n++;
            }
            if (n % 2 == 1 && row != null) row.addView(new android.view.View(this), new LinearLayout.LayoutParams(0, 1, 1));
        }
        sv.addView(list);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        addBanner();
    }
}
