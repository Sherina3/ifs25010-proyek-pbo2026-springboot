package org.delcom.ifs25010springboot.domain.entity;

import org.delcom.ifs25010springboot.domain.exception.ValidationException;

public record Materi(Integer id, String judul, Bangun bangun, String isi, String imagePath) {
    public Materi {
        Cek.isi(judul, isi);
        if (bangun == null) throw new ValidationException("Pilih bangun ruang");
    }
}
