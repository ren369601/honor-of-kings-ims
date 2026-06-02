package model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class Admin extends Person {
    private final Set<String> permissions;

    public Admin(String id, String name, String password) {
        super(id, name, password, Role.ADMIN);
        this.permissions = new LinkedHashSet<>();
        addDefaultPermissions();
    }

    private void addDefaultPermissions() {
        permissions.add("ADD_DATA");
        permissions.add("EDIT_DATA");
        permissions.add("DELETE_DATA");
        permissions.add("VIEW_REPORTS");
    }

    public boolean hasPermission(String permission) {
        if (permission == null) {
            return false;
        }
        return permissions.contains(permission.trim().toUpperCase());
    }

    public void grantPermission(String permission) {
        permissions.add(requireText(permission, "permission").toUpperCase());
    }

    public boolean revokePermission(String permission) {
        if (permission == null) {
            return false;
        }
        return permissions.remove(permission.trim().toUpperCase());
    }

    public Set<String> getPermissions() {
        return Collections.unmodifiableSet(permissions);
    }

    public boolean canManageData() {
        return hasPermission("ADD_DATA") && hasPermission("EDIT_DATA") && hasPermission("DELETE_DATA");
    }

    @Override
    public String toString() {
        return "Admin{" +
                "id='" + getId() + '\'' +
                ", name='" + getName() + '\'' +
                ", permissions=" + permissions +
                '}';
    }
}
