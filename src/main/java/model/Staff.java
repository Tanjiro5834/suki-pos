package model;

public class Staff {
    private Long id;
    private String name;
    private String pinHash;
    private String role;
    private boolean active;

    public Staff() {}

    public Staff(Long id, String name, String pinHash, String role, boolean active) {
        this.id = id;
        this.name = name;
        this.pinHash = pinHash;
        this.role = role;
        this.active = active;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPinHash() { return pinHash; }
    public void setPinHash(String pinHash) { this.pinHash = pinHash; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(role); }

    @Override
    public String toString() { return name + " (" + role + ")"; }
}