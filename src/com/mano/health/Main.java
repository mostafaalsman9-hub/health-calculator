package com.mano.health;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.*;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;

public class Main extends Activity {
    static final int BG = Color.parseColor("#06151A"), CARD = Color.parseColor("#0E2B33"), PK = Color.parseColor("#F9A8D4"), TXT = Color.parseColor("#EAFBFF"), SUB = Color.parseColor("#85B2BC"), GRN = Color.parseColor("#4ADE80"), AMB = Color.parseColor("#FBBF24"), RED = Color.parseColor("#F87171");
    SharedPreferences sp; boolean male = true; int act = 1; EditText age, wt, ht; TextView out; LinearLayout sexRow, actRow;
    static final double[] AF = {1.2, 1.375, 1.55, 1.725}; static final String[] AN = {"خامل (مكتب)", "خفيف (١-٣ أيام)", "متوسط (٣-٥ أيام)", "عالي (يومياً)"};

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    TextWatcher w = new TextWatcher() { public void beforeTextChanged(CharSequence s, int a, int b, int d) {} public void onTextChanged(CharSequence s, int a, int b, int d) {} public void afterTextChanged(Editable e) { sp.edit().putString("a", age.getText().toString()).putString("w", wt.getText().toString()).putString("h", ht.getText().toString()).apply(); calc(); } };
    EditText num(String hint, String key) { EditText e = new EditText(this); e.setHint(hint); e.setHintTextColor(SUB); e.setTextColor(TXT); e.setTextSize(17); e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); e.setSingleLine(true); e.setGravity(Gravity.CENTER); e.setBackground(bg(CARD, 12)); e.setPadding(dp(8), dp(10), dp(8), dp(10)); e.setText(sp.getString(key, "")); e.addTextChangedListener(w); return e; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0); male = sp.getBoolean("m", true); act = sp.getInt("act", 1);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("💗 حاسبة صحتي", 28, PK, true)); c.addView(tv("كتلة الجسم والسعرات والماء والبروتين من بياناتك", 14, SUB, false));
        sexRow = new LinearLayout(this); c.addView(sexRow, lp(12));
        LinearLayout r = new LinearLayout(this); r.setWeightSum(3); age = num("العمر", "a"); wt = num("الوزن كجم", "w"); ht = num("الطول سم", "h");
        for (EditText e : new EditText[]{age, wt, ht}) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(dp(3), 0, dp(3), 0); r.addView(e, p); } c.addView(r, lp(10));
        c.addView(tv("النشاط البدني", 13, SUB, true), lp(12)); actRow = new LinearLayout(this); actRow.setOrientation(LinearLayout.VERTICAL); c.addView(actRow, lp(4));
        out = tv("", 15, TXT, false); out.setPadding(dp(16), dp(16), dp(16), dp(16)); out.setBackground(bg(CARD, 20)); c.addView(out, lp(14));
        c.addView(tv("أرقام تقديرية بمعادلات عامة (ميفلين-سانت جيور). لا تصلح للحوامل أو الأطفال أو الرياضيين المحترفين أو مرضى الأمراض المزمنة. استشر طبيباً أو أخصائي تغذية قبل أي نظام.", 12, SUB, false), lp(12));
        setContentView(sv); draw(); calc();
    }

    void draw() {
        sexRow.removeAllViews(); String[] s = {"👨 ذكر", "👩 أنثى"}; for (int i = 0; i < 2; i++) { final boolean m = i == 0; boolean on = male == m; TextView t = tv(s[i], 15, on ? Color.BLACK : TXT, true); t.setGravity(Gravity.CENTER); t.setPadding(dp(16), dp(10), dp(16), dp(10)); t.setBackground(bg(on ? PK : CARD, 14));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(dp(3), 0, dp(3), 0); t.setOnClickListener(v -> { male = m; sp.edit().putBoolean("m", m).apply(); draw(); calc(); }); sexRow.addView(t, p); }
        actRow.removeAllViews(); for (int i = 0; i < 4; i++) { final int k = i; boolean on = act == i; TextView t = tv((on ? "🔘  " : "⚪  ") + AN[i], 14, on ? TXT : SUB, on); t.setPadding(dp(14), dp(10), dp(14), dp(10)); t.setBackground(bg(CARD, 12)); t.setOnClickListener(v -> { act = k; sp.edit().putInt("act", k).apply(); draw(); calc(); }); actRow.addView(t, lp(5)); }
    }

    double n(EditText e) { try { return Double.parseDouble(e.getText().toString()); } catch (Exception x) { return 0; } }

    void calc() {
        if (out == null || ht == null) return; double a = n(age), w = n(wt), h = n(ht);
        if (a < 15 || w < 25 || w > 300 || h < 120 || h > 230) { out.setText("ادخل العمر (١٥ سنة فأكثر) والوزن والطول لتظهر النتائج."); return; }
        double m = h / 100, bmi = w / (m * m), bmr = 10 * w + 6.25 * h - 5 * a + (male ? 5 : -161), tdee = bmr * AF[act];
        String cat = bmi < 18.5 ? "نحافة 🔵" : bmi < 25 ? "وزن طبيعي 🟢" : bmi < 30 ? "وزن زائد 🟡" : "سمنة 🔴"; double lo = 18.5 * m * m, hi = 24.9 * m * m;
        double floor = male ? 1500 : 1200;
        StringBuilder s = new StringBuilder();
        s.append("⚖️ مؤشر كتلة الجسم: ").append(String.format(Locale.US, "%.1f", bmi)).append(" — ").append(cat).append("\nالوزن الطبيعي لطولك: ").append((int) Math.round(lo)).append(" إلى ").append((int) Math.round(hi)).append(" كجم\n\n");
        s.append("🔥 حرق الراحة (BMR): ").append((int) bmr).append(" سعر\n⚡ احتياجك اليومي: ").append((int) tdee).append(" سعر\n\n");
        s.append("📉 للتنحيف التدريجي: ").append((int) Math.max(floor, tdee - 500)).append(" سعر/يوم\n📈 لزيادة الوزن: ").append((int) (tdee + 300)).append(" سعر/يوم\n\n");
        s.append("💧 ماء يومياً: ≈ ").append(String.format(Locale.US, "%.1f", w * 0.035)).append(" لتر\n🥩 بروتين: ").append((int) (w * 0.8)).append(" إلى ").append((int) (w * 1.6)).append(" جم/يوم");
        out.setText(s.toString());
    }
}
