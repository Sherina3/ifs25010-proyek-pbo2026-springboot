package org.delcom.ifs25010springboot.adapter.storage;

import org.delcom.ifs25010springboot.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class FileStorageTest {
    @TempDir Path temporary;

    @Test void menyimpanFileDenganNamaAcakDanEkstensiAsli() {
        var storage = new FileStorage(temporary.toString());
        String url = storage.save("Foto Profil.PNG", new byte[]{1, 2, 3});
        assertTrue(url.startsWith("/uploads/"));
        assertTrue(url.endsWith(".png"));
        assertTrue(Files.exists(storage.resolve(url)));
        assertEquals(3L, assertDoesNotThrow(() -> Files.size(storage.resolve(url))));
    }

    @Test void menanganiNamaTanpaEkstensiDanFileKosong() {
        var storage = new FileStorage(temporary.toString());
        String url = storage.save("gambar", new byte[]{7});
        assertTrue(url.endsWith(".png"));
        assertThrows(ValidationException.class, () -> storage.save("kosong.png", new byte[0]));
        assertThrows(ValidationException.class, () -> storage.save("null.png", null));
    }

    @Test void direktoriDefaultDanResolve() {
        var storage = new FileStorage(" ");
        assertTrue(storage.getRootDir().isAbsolute());
        assertEquals(storage.getRootDir().resolve("contoh.jpg"), storage.resolve("/uploads/contoh.jpg"));
        assertEquals(storage.getRootDir().resolve("contoh.jpg"), storage.resolve("contoh.jpg"));
    }

    @Test void direktoriNullMemakaiFolderDefault() {
        var storage = new FileStorage(null);
        assertTrue(storage.getRootDir().isAbsolute());
        assertEquals("uploads", storage.getRootDir().getFileName().toString());
    }

    @Test void namaFileNullAtauBerakhirTitikMemakaiEkstensiPng() {
        var storage = new FileStorage(temporary.toString());
        assertTrue(storage.save(null, new byte[]{1}).endsWith(".png"));
        assertTrue(storage.save("foto.", new byte[]{1}).endsWith(".png"));
    }

    @Test void gagalMenulisFileMenjadiUncheckedIOException() throws Exception {
        Path berkas = Files.createFile(temporary.resolve("bukan-folder"));
        var storage = new FileStorage(berkas.resolve("anak").toString());
        assertThrows(UncheckedIOException.class, () -> storage.save("a.png", new byte[]{1}));
    }
}
