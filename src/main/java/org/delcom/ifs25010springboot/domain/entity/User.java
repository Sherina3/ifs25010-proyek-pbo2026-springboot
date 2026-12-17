package org.delcom.ifs25010springboot.domain.entity;


public record User(Integer id, String username, String passwordHash, String fullName, String role, String photoPath) {
    public User {
        Cek.isi(username, passwordHash, fullName, role);
    }
    public boolean admin() { return "ADMIN".equals(role); }
}
