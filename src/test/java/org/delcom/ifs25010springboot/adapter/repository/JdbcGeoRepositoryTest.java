package org.delcom.ifs25010springboot.adapter.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.UUID;
import org.delcom.ifs25010springboot.domain.entity.Bangun;
import org.delcom.ifs25010springboot.domain.entity.Hasil;
import org.delcom.ifs25010springboot.domain.entity.Materi;
import org.delcom.ifs25010springboot.domain.entity.Soal;
import org.delcom.ifs25010springboot.domain.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

class JdbcGeoRepositoryTest {
    private JdbcGeoRepository repo;

    @BeforeEach void setUp() {
        var ds = new DriverManagerDataSource("jdbc:h2:mem:repo_" + UUID.randomUUID().toString().replace("-", "")
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
        var populator = new ResourceDatabasePopulator(new ClassPathResource("schema.sql"));
        populator.setContinueOnError(true);
        populator.execute(ds);
        repo = new JdbcGeoRepository(new JdbcTemplate(ds));
    }

    @Test void menambahMencariDanMengubahUser() {
        assertTrue(repo.cariUser("budi").isEmpty());
        repo.tambahUser(new User(null, "budi", "hash1", "Budi", "USER", null));

        User tersimpan = repo.cariUser("budi").orElseThrow();
        assertNotNull(tersimpan.id());
        assertEquals("Budi", tersimpan.fullName());
        assertEquals("USER", tersimpan.role());

        repo.ubahUser(new User(tersimpan.id(), "budi", "hash2", "Budi Baru", "USER", "/uploads/budi.png"));
        User diubah = repo.cariUser("budi").orElseThrow();
        assertEquals("hash2", diubah.passwordHash());
        assertEquals("Budi Baru", diubah.fullName());
        assertEquals("/uploads/budi.png", diubah.photoPath());
    }

    @Test void menyimpanMengubahDanMenghapusMateri() {
        assertTrue(repo.semuaMateri().isEmpty());
        repo.simpan(new Materi(null, "Kubus", Bangun.KUBUS, "Isi kubus", "/uploads/kubus.png"));
        Materi tersimpan = repo.semuaMateri().getFirst();
        assertNotNull(tersimpan.id());
        assertEquals(Bangun.KUBUS, tersimpan.bangun());
        assertEquals("/uploads/kubus.png", tersimpan.imagePath());

        repo.simpan(new Materi(tersimpan.id(), "Balok", Bangun.BALOK, "Isi balok", null));
        List<Materi> semua = repo.semuaMateri();
        assertEquals(1, semua.size());
        assertEquals("Balok", semua.getFirst().judul());
        assertEquals(Bangun.BALOK, semua.getFirst().bangun());

        repo.hapusMateri(tersimpan.id());
        assertTrue(repo.semuaMateri().isEmpty());
    }

    @Test void menyimpanMengubahDanMenghapusSoal() {
        repo.simpan(new Materi(null, "Kubus", Bangun.KUBUS, "Isi", null));
        int materiId = repo.semuaMateri().getFirst().id();
        assertTrue(repo.soal(materiId).isEmpty());

        repo.simpan(new Soal(null, materiId, "Soal 1", "a", "b", "c", "d", "A"));
        repo.simpan(new Soal(null, materiId, "Soal 2", "a", "b", "c", "d", "B"));
        List<Soal> daftar = repo.soal(materiId);
        assertEquals(List.of("Soal 1", "Soal 2"), daftar.stream().map(Soal::pertanyaan).toList());

        Soal pertama = daftar.getFirst();
        repo.simpan(new Soal(pertama.id(), materiId, "Soal 1 revisi", "w", "x", "y", "z", "D"));
        Soal diubah = repo.soal(materiId).getFirst();
        assertEquals("Soal 1 revisi", diubah.pertanyaan());
        assertEquals("D", diubah.jawaban());
        assertEquals("z", diubah.opsiD());

        repo.hapusSoal(pertama.id());
        assertEquals(1, repo.soal(materiId).size());
    }

    @Test void menyimpanRiwayatDariTerbaruKeTerlama() {
        repo.tambahUser(new User(null, "budi", "hash", "Budi", "USER", null));
        int userId = repo.cariUser("budi").orElseThrow().id();
        assertTrue(repo.riwayat(userId).isEmpty());

        repo.simpan(new Hasil(null, userId, "Kubus", 50));
        repo.simpan(new Hasil(null, userId, "Balok", 100));

        List<Hasil> riwayat = repo.riwayat(userId);
        assertEquals(List.of("Balok", "Kubus"), riwayat.stream().map(Hasil::judul).toList());
        assertEquals(100, riwayat.getFirst().nilai());
    }
}
