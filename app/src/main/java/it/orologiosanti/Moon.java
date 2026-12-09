package it.orologiosanti;

import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * Fase lunare di un giorno, calcolata (senza rete e senza file) con le formule di Jean Meeus,
 * "Astronomical Algorithms", cap. 49: errore di pochi minuti su luna nuova e piena.
 */
final class Moon {
    private Moon() {}

    private static final double SYNODIC = 29.530588861;
    private static final double JD_REF = 2451550.09766;      // luna nuova del 6/1/2000
    private static final long DAY_MS = 86400000L;

    static final class Info {
        boolean waxing;        // true = crescente (si va verso la luna piena)
        boolean targetFull;    // true = la prossima fase indicata e' la luna piena
        int days;              // giorni (di calendario) alla prossima luna piena / nuova; 0 = oggi
        Calendar targetDay;    // giorno della luna piena / nuova indicata
        int illuminated;       // percentuale illuminata (circa), 0-100
    }

    /** Fase lunare per il giorno indicato (fuso orario del telefono). */
    static Info forDay(Calendar day) {
        Calendar s = (Calendar) day.clone();
        s.set(Calendar.HOUR_OF_DAY, 0);
        s.set(Calendar.MINUTE, 0);
        s.set(Calendar.SECOND, 0);
        s.set(Calendar.MILLISECOND, 0);
        long t0 = s.getTimeInMillis();
        long noon = t0 + 12L * 3600000L;

        double jd0 = t0 / (double) DAY_MS + 2440587.5;
        int k0 = (int) Math.floor((jd0 - JD_REF) / SYNODIC) - 1;

        long nextNew = Long.MAX_VALUE;
        long nextFull = Long.MAX_VALUE;
        long lastNewNoon = Long.MIN_VALUE;
        long nextNewNoon = Long.MAX_VALUE;
        for (int k = k0; k <= k0 + 3; k++) {
            long n = toMillis(phaseJd(k, false));
            long f = toMillis(phaseJd(k + 0.5, true));
            if (dayStart(n) >= t0 && n < nextNew) {
                nextNew = n;
            }
            if (dayStart(f) >= t0 && f < nextFull) {
                nextFull = f;
            }
            if (n <= noon && n > lastNewNoon) {
                lastNewNoon = n;
            }
            if (n > noon && n < nextNewNoon) {
                nextNewNoon = n;
            }
        }

        int dNew = (int) Math.round((dayStart(nextNew) - t0) / (double) DAY_MS);
        int dFull = (int) Math.round((dayStart(nextFull) - t0) / (double) DAY_MS);

        Info info = new Info();
        info.targetFull = dFull < dNew;
        info.waxing = info.targetFull;
        info.days = info.targetFull ? dFull : dNew;
        Calendar target = new GregorianCalendar();
        target.setTimeInMillis(info.targetFull ? dayStart(nextFull) : dayStart(nextNew));
        info.targetDay = target;

        double frac = (noon - lastNewNoon) / (double) (nextNewNoon - lastNewNoon);
        info.illuminated = (int) Math.round(50.0 * (1.0 - Math.cos(2.0 * Math.PI * frac)));
        return info;
    }

    private static long dayStart(long ms) {
        Calendar c = new GregorianCalendar();
        c.setTimeInMillis(ms);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    private static long toMillis(double jd) {
        return Math.round((jd - 2440587.5) * DAY_MS);
    }

    /** Istante (giorno giuliano) della luna nuova (k intero) o piena (k + 0,5). */
    private static double phaseJd(double k, boolean full) {
        double t = k / 1236.85;
        double jde = JD_REF + SYNODIC * k + 0.00015437 * t * t
                - 0.000000150 * t * t * t + 0.00000000073 * t * t * t * t;
        double e = 1 - 0.002516 * t - 0.0000074 * t * t;
        double m = Math.toRadians(mod360(2.5534 + 29.10535670 * k - 0.0000014 * t * t));
        double mp = Math.toRadians(mod360(201.5643 + 385.81693528 * k + 0.0107582 * t * t));
        double f = Math.toRadians(mod360(160.7108 + 390.67050284 * k - 0.0016118 * t * t));
        double c;
        if (!full) {
            c = -0.40720 * Math.sin(mp) + 0.17241 * e * Math.sin(m) + 0.01608 * Math.sin(2 * mp)
                    + 0.01039 * Math.sin(2 * f) + 0.00739 * e * Math.sin(mp - m)
                    - 0.00514 * e * Math.sin(mp + m) + 0.00208 * e * e * Math.sin(2 * m);
        } else {
            c = -0.40614 * Math.sin(mp) + 0.17302 * e * Math.sin(m) + 0.01614 * Math.sin(2 * mp)
                    + 0.01043 * Math.sin(2 * f) + 0.00734 * e * Math.sin(mp - m)
                    - 0.00515 * e * Math.sin(mp + m) + 0.00209 * e * e * Math.sin(2 * m);
        }
        return jde + c;
    }

    private static double mod360(double d) {
        double r = d % 360.0;
        return r < 0 ? r + 360.0 : r;
    }
}
