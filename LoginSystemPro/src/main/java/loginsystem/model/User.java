package loginsystem.model;

/** User account (mutable so the service layer can update profile, lock state, etc.). */
public class User {
    private final String username;
    private String fullName;
    private String email;
    private String salt;
    private String passwordHash;
    private Role role;
    private long createdAt;
    private long lastLogin;
    private int failedAttempts;
    private long lockedUntil;
    private String securityQuestion = "";
    private String answerSalt = "";
    private String answerHash = "";

    public User(String username, String fullName, String email, String salt, String passwordHash, Role role) {
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.salt = salt;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public String getUsername()         { return username; }
    public String getFullName()         { return fullName; }
    public void setFullName(String v)   { fullName = v; }
    public String getEmail()            { return email; }
    public void setEmail(String v)      { email = v; }
    public String getSalt()             { return salt; }
    public String getPasswordHash()     { return passwordHash; }
    public void setPassword(String salt, String hash) { this.salt = salt; this.passwordHash = hash; }
    public Role getRole()               { return role; }
    public void setRole(Role r)         { role = r; }
    public boolean isAdmin()            { return role == Role.ADMIN; }
    public long getCreatedAt()          { return createdAt; }
    public void setCreatedAt(long v)    { createdAt = v; }
    public long getLastLogin()          { return lastLogin; }
    public void setLastLogin(long v)    { lastLogin = v; }
    public int getFailedAttempts()      { return failedAttempts; }
    public void setFailedAttempts(int v){ failedAttempts = v; }
    public long getLockedUntil()        { return lockedUntil; }
    public void setLockedUntil(long v)  { lockedUntil = v; }
    public boolean isLocked()           { return System.currentTimeMillis() < lockedUntil; }

    public String getSecurityQuestion() { return securityQuestion; }
    public String getAnswerSalt()       { return answerSalt; }
    public String getAnswerHash()       { return answerHash; }
    public boolean hasSecurityQuestion(){ return !securityQuestion.isEmpty(); }
    public void setSecurity(String question, String salt, String hash) {
        this.securityQuestion = question;
        this.answerSalt = salt;
        this.answerHash = hash;
    }
}
