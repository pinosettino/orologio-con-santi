package it.orologiosanti;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Legge altri-santi.json (cartella assets): gli altri santi ricordati nello stesso giorno,
 * oltre a quello mostrato nel widget. Formato: [{"data":"12-20","santi":["S. ...","S. ..."]}, ...]
 * ("data" e' MM-GG, uguale per tutti gli anni).
 */
final class MoreSaints {
    private MoreSaints() {}

    private static Map<String, List<String>> cache;

    /** month: 0-11 (come Calendar.MONTH), day: 1-31. Lista vuota se non ce ne sono. */
    static synchronized List<String> get(Context ctx, int month, int day) {
        if (cache == null) {
            cache = load(ctx.getApplicationContext());
        }
        List<String> l = cache.get(String.format(Locale.US, "%02d-%02d", month + 1, day));
        return l == null ? new ArrayList<String>() : l;
    }

    private static Map<String, List<String>> load(Context ctx) {
        Map<String, List<String>> map = new HashMap<String, List<String>>();
        try {
            InputStream in = ctx.getAssets().open("altri-santi.json");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            in.close();
            String json = out.toString("UTF-8");
            if (json.length() > 0 && json.charAt(0) == '\uFEFF') {
                json = json.substring(1);
            }
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                try {
                    JSONObject o = arr.getJSONObject(i);
                    JSONArray names = o.getJSONArray("santi");
                    List<String> l = new ArrayList<String>();
                    for (int j = 0; j < names.length(); j++) {
                        String s = names.getString(j).trim();
                        if (s.length() > 0) {
                            l.add(s);
                        }
                    }
                    map.put(o.getString("data").trim(), l);
                } catch (Exception e) {
                    // voce malformata: saltata
                }
            }
        } catch (Exception e) {
            // file mancante o malformato: nessun altro santo
        }
        return map;
    }
}
