package it.orologiosanti;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Legge feste-variabili.json (cartella assets): feste con data diversa ogni anno
 * (Pasqua e dintorni, Avvento, ora legale, solstizi...). Si associano al santo fisso del giorno.
 * Formato: [{"data":"2026-04-05","nome":"Pasqua"}, ...]  (altri campi, es. "tipo", sono ignorati).
 */
final class Feasts {
    private Feasts() {}

    private static Map<String, List<String>> cache;

    /** Eventi variabili del giorno indicato (lista vuota se non ce ne sono). */
    static synchronized List<String> get(Context ctx, Calendar day) {
        if (cache == null) {
            cache = load(ctx.getApplicationContext());
        }
        List<String> l = cache.get(Dates.key(day));
        return l == null ? new ArrayList<String>() : l;
    }

    private static Map<String, List<String>> load(Context ctx) {
        Map<String, List<String>> map = new HashMap<String, List<String>>();
        try {
            InputStream in = ctx.getAssets().open("feste-variabili.json");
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
                    String data = o.getString("data").trim();
                    String nome = o.getString("nome").trim();
                    if (nome.length() == 0) {
                        continue;
                    }
                    List<String> l = map.get(data);
                    if (l == null) {
                        l = new ArrayList<String>();
                        map.put(data, l);
                    }
                    l.add(nome);
                } catch (Exception e) {
                    // voce malformata: saltata
                }
            }
        } catch (Exception e) {
            // file mancante o malformato: nessuna festa variabile
        }
        return map;
    }
}
