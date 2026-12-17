package org.delcom.ifs25010springboot.domain.entity;

import org.delcom.ifs25010springboot.domain.exception.ValidationException;

public final class Cek {
    private Cek() { }
    public static void isi(String... nilai) {
        for (String n : nilai) if (n == null || n.isBlank()) throw new ValidationException("Semua kolom wajib diisi");
    }
}
