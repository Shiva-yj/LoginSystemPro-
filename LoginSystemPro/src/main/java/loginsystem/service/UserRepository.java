package loginsystem.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import loginsystem.model.Role;
import loginsystem.model.User;

/** File-based persistence (users.db, tab separated, atomic writes). */
public class UserRepository {
    private final Path file;
    private final Map<String, User> users = new LinkedHashMap<>();

    public UserRepository(Path file) throws IOException {
        this.file = file;
        if (file.getParent() != null) Files.createDirectories(file.getParent());
        load();
    }

    private void load() throws IOException {
        if (!Files.exists(file)) return;
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            User u = parse(line);
            if (u != null) users.put(u.getUsername().toLowerCase(), u);
        }
    }

    private static User parse(String line) {
        String[] p = line.split("\t", -1);
        try {
            if (p.length == 5) { // legacy format: migrate with defaults
                User u = new User(p[0], p[1], p[2], p[3], p[4], Role.USER);
                u.setCreatedAt(System.currentTimeMillis());
                return u;
            }
            if (p.length == 13) {
                User u = new User(p[0], p[1], p[2], p[3], p[4], Role.valueOf(p[5]));
                u.setCreatedAt(Long.parseLong(p[6]));
                u.setLastLogin(Long.parseLong(p[7]));
                u.setFailedAttempts(Integer.parseInt(p[8]));
                u.setLockedUntil(Long.parseLong(p[9]));
                u.setSecurity(p[10], p[11], p[12]);
                return u;
            }
        } catch (IllegalArgumentException ignored) { }
        return null;
    }

    private static String format(User u) {
        return String.join("\t", u.getUsername(), u.getFullName(), u.getEmail(), u.getSalt(),
                u.getPasswordHash(), u.getRole().name(), String.valueOf(u.getCreatedAt()),
                String.valueOf(u.getLastLogin()), String.valueOf(u.getFailedAttempts()),
                String.valueOf(u.getLockedUntil()), u.getSecurityQuestion(),
                u.getAnswerSalt(), u.getAnswerHash());
    }

    private void persist() throws IOException {
        List<String> lines = new ArrayList<>();
        for (User u : users.values()) lines.add(format(u));
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(tmp, lines, StandardCharsets.UTF_8);
        try {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public synchronized int count() { return users.size(); }
    public synchronized boolean exists(String username) { return users.containsKey(username.toLowerCase()); }
    public synchronized User find(String username) { return users.get(username.toLowerCase()); }

    public synchronized boolean emailTaken(String email, String exceptUsername) {
        for (User u : users.values()) {
            if (u.getEmail().equalsIgnoreCase(email) && !u.getUsername().equalsIgnoreCase(exceptUsername)) return true;
        }
        return false;
    }

    public synchronized List<User> all() { return new ArrayList<>(users.values()); }

    public synchronized void save(User u) throws IOException {
        users.put(u.getUsername().toLowerCase(), u);
        persist();
    }

    public synchronized void delete(String username) throws IOException {
        users.remove(username.toLowerCase());
        persist();
    }
}
