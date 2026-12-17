package loginsystem.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Append-only audit trail of security events (activity.log). */
public class ActivityLog {
    public static final class Entry {
        public final long time;
        public final String user, event, detail;
        Entry(long time, String user, String event, String detail) {
            this.time = time; this.user = user; this.event = event; this.detail = detail;
        }
    }

    private final Path file;

    public ActivityLog(Path file) { this.file = file; }

    private static String clean(String s) {
        return s == null ? "" : s.replaceAll("[\\t\\r\\n]", " ");
    }

    public synchronized void log(String user, String event, String detail) {
        String line = System.currentTimeMillis() + "\t" + clean(user) + "\t" + event + "\t" + clean(detail);
        try {
            Files.write(file, Collections.singletonList(line), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
            // logging must never break the app
        }
    }

    /** Newest first. userFilter == null returns every entry. */
    public synchronized List<Entry> read(String userFilter) {
        List<Entry> out = new ArrayList<>();
        if (!Files.exists(file)) return out;
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] p = line.split("\t", -1);
                if (p.length != 4) continue;
                if (userFilter != null && !p[1].equalsIgnoreCase(userFilter)) continue;
                try { out.add(new Entry(Long.parseLong(p[0]), p[1], p[2], p[3])); }
                catch (NumberFormatException ignored) { }
            }
        } catch (IOException ignored) { }
        Collections.reverse(out);
        return out;
    }
}
