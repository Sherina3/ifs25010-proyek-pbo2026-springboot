package org.delcom.ifs25010springboot.config;

import static org.junit.jupiter.api.Assertions.*;

import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.delcom.ifs25010springboot.adapter.storage.FileStorage;
import org.delcom.ifs25010springboot.domain.entity.Materi;
import org.delcom.ifs25010springboot.support.InMemoryGeoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.ApplicationRunner;

class DataAwalTest {
    @TempDir Path temporary;

    @Test void mengisiMateriDanSoalLaluMelewatiMateriYangSudahAda() throws Exception {
        var repo = new InMemoryGeoRepository();
        ApplicationRunner runner = new DataAwal().isiDataAwal(repo, new FileStorage(temporary.toString()));

        runner.run(null);

        List<Materi> materi = repo.semuaMateri();
        assertEquals(36, materi.size());
        for (Materi m : materi) {
            assertTrue(repo.soal(m.id()).size() >= 3, m.judul());
            assertNotNull(m.imagePath(), m.judul());
        }
        assertEquals(122, repo.questions.size());
        try (Stream<Path> berkas = Files.list(temporary)) {
            assertEquals(36, berkas.count());
        }

        runner.run(null);
        assertEquals(36, repo.semuaMateri().size());
        assertEquals(122, repo.questions.size());
    }

    @Test void gagalMembacaGambarSeedMenjadiUncheckedIOException() {
        var repo = new InMemoryGeoRepository();
        ApplicationRunner runner = new DataAwal().isiDataAwal(repo, new FileStorage(temporary.toString()));
        Thread thread = Thread.currentThread();
        ClassLoader asli = thread.getContextClassLoader();
        thread.setContextClassLoader(new ClassLoader(asli) {
            @Override public InputStream getResourceAsStream(String name) {
                return name.startsWith("seed/") ? null : super.getResourceAsStream(name);
            }
        });
        try {
            assertThrows(UncheckedIOException.class, () -> runner.run(null));
        } finally {
            thread.setContextClassLoader(asli);
        }
        assertTrue(repo.semuaMateri().isEmpty());
    }

    @Test void memulihkanGambarYangHilangTanpaMenggandakanMateriDanSoal() throws Exception {
        var repo = new InMemoryGeoRepository();
        var storage = new FileStorage(temporary.toString());
        ApplicationRunner runner = new DataAwal().isiDataAwal(repo, storage);
        runner.run(null);
        int jumlahSoal = repo.questions.size();

        Materi pertama = repo.semuaMateri().get(0);
        Materi kedua = repo.semuaMateri().get(1);
        Files.delete(storage.resolve(pertama.imagePath()));              // file upload hilang
        repo.simpan(new Materi(kedua.id(), kedua.judul(), kedua.bangun(), kedua.isi(), null)); // path kosong

        runner.run(null);

        assertEquals(36, repo.semuaMateri().size());
        assertEquals(jumlahSoal, repo.questions.size());
        for (Materi m : repo.semuaMateri()) {
            assertNotNull(m.imagePath(), m.judul());
            assertTrue(Files.exists(storage.resolve(m.imagePath())), m.judul());
        }
    }
}
