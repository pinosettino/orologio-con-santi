package it.orologiosanti;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Contenuto della finestra che si apre toccando il santo: santi, feste e luna del giorno. */
final class DayInfo {
    private DayInfo() {}

    private static final String[] GIORNI_ESTESI = {"Domenica", "Lunedì", "Martedì", "Mercoledì",
            "Giovedì", "Venerdì", "Sabato"};
    private static final String[] MESI = {"gennaio", "febbraio", "marzo", "aprile", "maggio",
            "giugno", "luglio", "agosto", "settembre", "ottobre", "novembre", "dicembre"};

    static View build(final Activity act, Calendar day) {
        final float d = act.getResources().getDisplayMetrics().density;
        int pad = (int) (16 * d);

        LinearLayout root = new LinearLayout(act);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        // ---- titolo: data per esteso
        TextView title = new TextView(act);
        title.setText(longDate(day));
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        // ---- santi
        String main = Saints.get(act, day.get(Calendar.MONTH), day.get(Calendar.DAY_OF_MONTH));
        List<String> others = MoreSaints.get(act, day.get(Calendar.MONTH), day.get(Calendar.DAY_OF_MONTH));
        root.addView(heading(act, "Santi del giorno", d));
        if (main.length() > 0) {
            root.addView(line(act, main, 15, true));
        }
        int shown = 0;
        for (String o : others) {
            if (main.length() > 0 && sameSaint(main, o)) {
                continue;
            }
            root.addView(line(act, "\u2022 " + o, 14, false));
            shown++;
        }
        if (main.length() == 0 && shown == 0) {
            root.addView(line(act, "Nessun santo registrato per questo giorno.", 14, false));
        }

        // ---- feste variabili
        List<String> feasts = Feasts.get(act, day);
        if (!feasts.isEmpty()) {
            root.addView(heading(act, "Festa del giorno", d));
            for (String f : feasts) {
                root.addView(line(act, f, 15, true));
            }
        }

        // ---- luna
        root.addView(heading(act, "Luna", d));
        Moon.Info m = Moon.forDay(day);
        String phase;
        String next;
        if (m.days == 0) {
            phase = m.targetFull ? "Luna piena" : "Luna nuova";
            next = "Oggi";
        } else {
            phase = m.waxing ? "Luna crescente" : "Luna calante";
            String quando = m.days == 1 ? "domani" : "tra " + m.days + " giorni";
            next = (m.targetFull ? "Luna piena " : "Luna nuova ") + quando
                    + " (" + Dates.widgetLabel(m.targetDay).toLowerCase(Locale.ITALIAN) + ")";
        }
        root.addView(line(act, phase + ", illuminata al " + m.illuminated + "%", 15, true));
        if (m.days != 0) {
            root.addView(line(act, next, 14, false));
        }

        // ---- chiudi
        LinearLayout buttons = new LinearLayout(act);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.END);
        buttons.setPadding(0, (int) (10 * d), 0, 0);
        Button close = new Button(act);
        close.setText("Chiudi");
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.finish();
            }
        });
        buttons.addView(close);
        root.addView(buttons);

        ScrollView sv = new ScrollView(act);
        sv.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return sv;
    }

    /** Es. "Domenica 20 dicembre 2026". */
    private static String longDate(Calendar c) {
        return GIORNI_ESTESI[c.get(Calendar.DAY_OF_WEEK) - 1] + " " + c.get(Calendar.DAY_OF_MONTH)
                + " " + MESI[c.get(Calendar.MONTH)] + " " + c.get(Calendar.YEAR);
    }

    private static TextView heading(Activity act, String text, float d) {
        TextView t = new TextView(act);
        t.setText(text);
        t.setTextSize(13);
        t.setTypeface(null, Typeface.BOLD);
        t.setTextColor(Color.DKGRAY);
        t.setPadding(0, (int) (14 * d), 0, (int) (2 * d));
        return t;
    }

    private static TextView line(Activity act, String text, int sp, boolean bold) {
        TextView t = new TextView(act);
        t.setText(text);
        t.setTextSize(sp);
        if (bold) {
            t.setTypeface(null, Typeface.BOLD);
        }
        return t;
    }

    /** True se "other" e' gia' contenuto nel santo principale (confronto senza S./SS. e maiuscole). */
    private static boolean sameSaint(String main, String other) {
        String a = norm(main);
        String b = norm(other);
        return b.length() > 0 && a.contains(b);
    }

    private static String norm(String s) {
        return s.toLowerCase(Locale.ITALIAN)
                .replaceAll("\\b(ss|s|santo|santa|san|beata|beato|b)\\.?\\s", " ")
                .replaceAll("[^a-zà-ú0-9 ]", " ")
                .replaceAll("\\s+", " ").trim();
    }
}
