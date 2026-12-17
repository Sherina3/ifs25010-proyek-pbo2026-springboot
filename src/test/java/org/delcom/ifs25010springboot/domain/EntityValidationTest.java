package org.delcom.ifs25010springboot.domain;

import org.delcom.ifs25010springboot.domain.entity.*;
import org.delcom.ifs25010springboot.domain.exception.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EntityValidationTest {
    @Test void validasiMateriDanBangun() {
        assertDoesNotThrow(() -> new Materi(null, "Kubus", Bangun.KUBUS, "Isi materi", null));
        assertThrows(ValidationException.class, () -> new Materi(null, "", Bangun.KUBUS, "Isi", null));
        assertThrows(ValidationException.class, () -> new Materi(null, "Judul", null, "Isi", null));
    }
    @Test void validasiSoalDanKunciJawaban() {
        assertDoesNotThrow(() -> new Soal(null, 1, "Pertanyaan", "A", "B", "C", "D", "A"));
        assertThrows(ValidationException.class, () -> new Soal(null, 1, "", "A", "B", "C", "D", "A"));
        assertThrows(ValidationException.class, () -> new Soal(null, 1, "Q", "A", "B", "C", "D", "E"));
        assertDoesNotThrow(() -> new AiSoal("Q", "A", "B", "C", "D", "D"));
        assertThrows(ValidationException.class, () -> new AiSoal("Q", "A", "B", "C", "D", "a"));
    }
    @Test void validasiPenggunaDanRole() {
        assertTrue(new User(1, "root", "hash", "Root", "ADMIN", null).admin());
        assertFalse(new User(2, "user", "hash", "User", "USER", null).admin());
        assertThrows(ValidationException.class, () -> new User(2, "", "hash", "User", "USER", null));
    }
    @Test void cekSemuaKolomDanPengecualianDomain() {
        assertDoesNotThrow(() -> Cek.isi("judul", "isi"));
        assertThrows(ValidationException.class, () -> Cek.isi("judul", null));
        assertDoesNotThrow(() -> new DomainException("Pesan"));
        assertDoesNotThrow(() -> new DomainException("Pesan", new IllegalStateException()));
        assertDoesNotThrow(() -> new ValidationException("Validasi"));
        assertDoesNotThrow(() -> new EntityNotFoundException("Tidak ditemukan"));
    }
}
