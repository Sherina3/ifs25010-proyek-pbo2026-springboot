package org.delcom.ifs25010springboot.domain.entity;

import org.delcom.ifs25010springboot.domain.exception.ValidationException;

public record Soal(Integer id, Integer materiId, String pertanyaan, String opsiA, String opsiB,
                   String opsiC, String opsiD, String jawaban) {
    public Soal {
        Cek.isi(pertanyaan, opsiA, opsiB, opsiC, opsiD, jawaban);
        if (!jawaban.matches("[ABCD]")) throw new ValidationException("Jawaban harus A, B, C, atau D");
    }
}
