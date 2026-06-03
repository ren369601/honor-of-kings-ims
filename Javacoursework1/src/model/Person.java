package model;

import java.util.Objects;

public abstract class Person implements Searchable, Reportable {
    private String id;
    private String name;
    private String password;
    private Role role;

    protected Person(String id, String name, String password, Role role) {
        setId(id);
        setName(name);
        setPassword(password);
        this.role = Objects.requireNonNull(role, "role cannot be null");
    }

    public boolean authenticate(String inputPassword) {
        return password.equals(inputPassword);
    }

    public String getBasicInfo() {
        return String.format("[%s] %s (%s)", id, name, role);
    }

    @Override
    public boolean matches(String keyword) {
        if (keyword == null) {
            return false;
        }
        String normalizedKeyword = keyword.trim().toLowerCase();
        return id.toLowerCase().contains(normalizedKeyword)
                || name.toLowerCase().contains(normalizedKeyword)
                || role.name().toLowerCase().contains(normalizedKeyword);
    }

    @Override
    public String generateReport() {
        return getBasicInfo();
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public boolean isPlayer() {
        return role == Role.PLAYER;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = requireText(id, "id");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireText(name, "name");
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = requireText(password, "password");
    }

    public Role getRole() {
        return role;
    }

    protected void setRole(Role role) {
        this.role = Objects.requireNonNull(role, "role cannot be null");
    }

    protected static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return getBasicInfo();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Person)) {
            return false;
        }
        Person person = (Person) other;
        return id.equalsIgnoreCase(person.id);
    }

    @Override
    public int hashCode() {
        return id.toLowerCase().hashCode();
    }
}
