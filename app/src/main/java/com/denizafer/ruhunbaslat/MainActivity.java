package com.denizafer.ruhunbaslat;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Açılışta başlatılacak uygulamayı seçme ekranı. */
public class MainActivity extends Activity {

    private TextView durum;
    private final List<String> paketler = new ArrayList<>();
    private final List<String> isimler = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout kok = new LinearLayout(this);
        kok.setOrientation(LinearLayout.VERTICAL);
        kok.setBackgroundColor(Color.rgb(24, 32, 48));
        int p = dp(32);
        kok.setPadding(p, p, p, p);

        TextView baslik = metin("Açılışta otomatik başlat", 30, Color.WHITE);
        kok.addView(baslik);

        durum = metin("", 20, Color.rgb(140, 200, 255));
        durum.setPadding(0, dp(8), 0, dp(16));
        kok.addView(durum);

        Button test = new Button(this);
        test.setText("Şimdi aç (deneme)");
        test.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        test.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String pkg = Launcher.savedPackage(MainActivity.this);
                if (pkg == null) {
                    Toast.makeText(MainActivity.this, "Önce listeden bir uygulama seçin", Toast.LENGTH_LONG).show();
                } else if (!Launcher.launch(MainActivity.this, pkg)) {
                    Toast.makeText(MainActivity.this, "Uygulama açılamadı", Toast.LENGTH_LONG).show();
                }
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(16);
        kok.addView(test, lp);

        kok.addView(metin("Başlatılacak uygulamayı seçin:", 18, Color.LTGRAY));

        ListView liste = new ListView(this);
        uygulamalariYukle();
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_list_item_1, isimler) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.WHITE);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                return tv;
            }
        };
        liste.setAdapter(adapter);
        liste.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Launcher.save(MainActivity.this, paketler.get(position), isimler.get(position));
                durumuGuncelle();
                Toast.makeText(MainActivity.this,
                        isimler.get(position) + " seçildi. Cihaz açılınca kendiliğinden başlayacak.",
                        Toast.LENGTH_LONG).show();
            }
        });
        kok.addView(liste, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(kok);
        durumuGuncelle();

        // İlk kurulumda adı "Ruhun" ile başlayan uygulamayı otomatik seç.
        if (Launcher.savedPackage(this) == null) {
            for (int i = 0; i < isimler.size(); i++) {
                if (isimler.get(i).toLowerCase(new Locale("tr")).startsWith("ruhun")) {
                    Launcher.save(this, paketler.get(i), isimler.get(i));
                    durumuGuncelle();
                    break;
                }
            }
        }
    }

    private void durumuGuncelle() {
        String isim = Launcher.savedLabel(this);
        durum.setText(isim == null
                ? "Henüz seçilmedi"
                : "Seçili: " + isim + "  (açılıştan ~6 sn sonra başlar)");
    }

    private void uygulamalariYukle() {
        PackageManager pm = getPackageManager();
        final List<ResolveInfo> hepsi = new ArrayList<>();
        Intent tv = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        Intent normal = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        hepsi.addAll(pm.queryIntentActivities(tv, 0));
        hepsi.addAll(pm.queryIntentActivities(normal, 0));

        Set<String> gorulen = new HashSet<>();
        final List<String[]> satirlar = new ArrayList<>();
        for (ResolveInfo ri : hepsi) {
            String pkg = ri.activityInfo.packageName;
            if (pkg.equals(getPackageName()) || !gorulen.add(pkg)) continue;
            satirlar.add(new String[]{String.valueOf(ri.loadLabel(pm)), pkg});
        }
        final Collator col = Collator.getInstance(new Locale("tr"));
        Collections.sort(satirlar, new Comparator<String[]>() {
            @Override
            public int compare(String[] a, String[] b) {
                return col.compare(a[0], b[0]);
            }
        });
        for (String[] s : satirlar) {
            isimler.add(s[0]);
            paketler.add(s[1]);
        }
    }

    private TextView metin(String s, int sp, int renk) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(renk);
        t.setGravity(Gravity.START);
        return t;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
