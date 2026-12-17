package org.delcom.ifs25010springboot.adapter.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.delcom.ifs25010springboot.domain.repository.IPasswordHasher;

public class BcryptHasher implements IPasswordHasher {
    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();
    public String hash(String raw) { return bcrypt.encode(raw); }
    public boolean matches(String raw, String hash) { return bcrypt.matches(raw, hash); }
}
