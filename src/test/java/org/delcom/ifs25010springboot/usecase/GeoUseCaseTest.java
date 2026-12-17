package org.delcom.ifs25010springboot.usecase;

import org.delcom.ifs25010springboot.domain.entity.*;
import org.delcom.ifs25010springboot.domain.exception.ValidationException;
import org.delcom.ifs25010springboot.domain.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class GeoUseCaseTest {
    private FakeRepo repo;
    private GeoUseCase useCase;
    private final User admin = new User(1, "admin", "hash:admin12345", "Administrator", "ADMIN", null);
    private final User member = new User(2, "sherina", "hash:password123", "Sherina", "USER", null);
    private final Materi kubus = new Materi(10, "Volume Kubus", Bangun.KUBUS, "Rumus volume kubus", null);

    @BeforeEach void setUp() {
        repo = new FakeRepo();
        repo.users.put("admin", admin);
        repo.users.put("sherina", member);
        repo.materials.add(kubus);
        repo.questions.put(10, new ArrayList<>(List.of(
                new Soal(1, 10, "2 pangkat 3?", "4", "6", "8", "10", "C"),
                new Soal(2, 10, "3 pangkat 3?", "9", "18", "27", "36", "C"))));
        useCase = new GeoUseCase(repo, new FakeHasher(), prompt -> List.of(new AiSoal("Soal AI", "A", "B", "C", "D", "A")));
    }

    @Test void daftarMembuatAkunDenganRoleUser() {
        useCase.daftar("baru", "Pengguna Baru", "password8");
        assertEquals("USER", repo.users.get("baru").role());
        assertTrue(repo.users.get("baru").passwordHash().startsWith("hash:"));
    }
    @Test void daftarMenolakInputKosongPasswordPendekDanUsernameGanda() {
        assertThrows(ValidationException.class, () -> useCase.daftar("", "Nama", "password8"));
        assertThrows(ValidationException.class, () -> useCase.daftar("baru", "Nama", "123"));
        assertThrows(ValidationException.class, () -> useCase.daftar("sherina", "Nama", "password8"));
    }
    @Test void masukMemeriksaPassword() {
        assertEquals(member, useCase.masuk("sherina", "password123"));
        assertThrows(ValidationException.class, () -> useCase.masuk("sherina", "salah"));
        assertThrows(ValidationException.class, () -> useCase.masuk("tidak-ada", "salah"));
    }
    @Test void buatAdminTidakMenduplikasi() {
        useCase.buatAdmin("operator", "password123");
        assertTrue(repo.users.get("operator").admin());
        useCase.buatAdmin("operator", "password123");
        assertEquals(3, repo.users.size());
    }
    @Test void ubahProfilDanPassword() {
        User changed = useCase.ubahProfil(member, "Nama Baru", "/uploads/foto.png");
        assertEquals("Nama Baru", changed.fullName());
        assertEquals("/uploads/foto.png", changed.photoPath());
        assertThrows(ValidationException.class, () -> useCase.ubahProfil(member, " ", null));
        User passwordChanged = useCase.ubahPassword(changed, "password123", "newpassword");
        assertTrue(passwordChanged.passwordHash().contains("newpassword"));
        assertThrows(ValidationException.class, () -> useCase.ubahPassword(changed, "salah", "newpassword"));
        assertThrows(ValidationException.class, () -> useCase.ubahPassword(changed, "password123", "short"));
        assertThrows(ValidationException.class, () -> useCase.ubahPassword(changed, "password123", null));
    }
    @Test void materiDapatDicariDanDiurutkan() {
        repo.materials.add(new Materi(11, "Balok", Bangun.BALOK, "Materi balok", null));
        assertEquals(2, useCase.materi("", UrutMateri.TERBARU).size());
        assertEquals("Balok", useCase.materi("balok", UrutMateri.JUDUL).getFirst().judul());
        assertEquals(2, useCase.materi("", UrutMateri.BANGUN).size());
        assertEquals(2, useCase.materi(null, null).size());
    }
    @Test void operasiMateriSoalDanRiwayat() {
        useCase.simpan(admin, new Materi(null, "Tabung", Bangun.TABUNG, "Isi", null));
        useCase.simpan(admin, new Soal(null, 10, "Pertanyaan", "A", "B", "C", "D", "A"));
        assertEquals(3, useCase.soal(10).size());
        useCase.hapusSoal(admin, 1);
        assertEquals(2, useCase.soal(10).size());
        useCase.hapusMateri(admin, 10);
        assertTrue(repo.materials.stream().noneMatch(m -> Objects.equals(m.id(), 10)));
        assertTrue(useCase.riwayat(member).isEmpty());
    }
    @Test void semuaOperasiAdminMenolakPenggunaBiasaDanNull() {
        assertThrows(ValidationException.class, () -> useCase.simpan(member, kubus));
        assertThrows(ValidationException.class, () -> useCase.simpan((User) null, kubus));
        assertThrows(ValidationException.class, () -> useCase.simpan(member, new Soal(null, 10, "Q", "A", "B", "C", "D", "A")));
        assertThrows(ValidationException.class, () -> useCase.hapusMateri(member, 10));
        assertThrows(ValidationException.class, () -> useCase.hapusSoal(member, 1));
        assertThrows(ValidationException.class, () -> useCase.buatSoalAi(member, "buat soal"));
        assertThrows(ValidationException.class, () -> useCase.simpanSoalAi(member, 10, List.of()));
    }
    @Test void aiMenghasilkanDrafDanMenyimpannya() {
        List<AiSoal> draf = useCase.buatSoalAi(admin, "Buat soal kubus");
        assertEquals(1, draf.size());
        useCase.simpanSoalAi(admin, 10, draf);
        assertEquals(3, useCase.soal(10).size());
        assertThrows(ValidationException.class, () -> useCase.buatSoalAi(admin, " "));
        assertThrows(ValidationException.class, () -> useCase.simpanSoalAi(admin, 10, List.of()));
        assertThrows(ValidationException.class, () -> useCase.simpanSoalAi(admin, 10, null));
    }
    @Test void nilaiKuisDihitungDanDisimpan() {
        assertEquals(100, useCase.nilai(member, kubus, List.of("C", "C")));
        assertEquals(50, useCase.nilai(member, kubus, List.of("A", "C")));
        assertEquals(2, useCase.riwayat(member).size());
        assertThrows(ValidationException.class, () -> useCase.nilai(member, kubus, List.of("C")));
        assertThrows(ValidationException.class, () -> useCase.nilai(member, kubus, Arrays.asList("C", null)));
        assertThrows(ValidationException.class, () -> useCase.nilai(member, kubus, null));
        assertThrows(ValidationException.class, () -> useCase.nilai(member,
                new Materi(99, "Materi kosong", Bangun.BOLA, "Isi", null), List.of()));
    }

    private static final class FakeHasher implements IPasswordHasher {
        public String hash(String raw) { return "hash:" + raw; }
        public boolean matches(String raw, String hash) { return hash != null && hash.equals(hash(raw)); }
    }
    private static final class FakeRepo implements IGeoRepository {
        final Map<String, User> users = new HashMap<>();
        final List<Materi> materials = new ArrayList<>();
        final Map<Integer, List<Soal>> questions = new HashMap<>();
        final List<Hasil> results = new ArrayList<>();
        int nextMateri = 20; int nextSoal = 20; int nextHasil = 1;
        public Optional<User> cariUser(String username) { return Optional.ofNullable(users.get(username)); }
        public void tambahUser(User u) { users.put(u.username(), new User(users.size()+1, u.username(), u.passwordHash(), u.fullName(), u.role(), u.photoPath())); }
        public void ubahUser(User u) { users.put(u.username(), u); }
        public List<Materi> semuaMateri() { return new ArrayList<>(materials); }
        public void simpan(Materi m) { materials.add(new Materi(m.id() == null ? nextMateri++ : m.id(), m.judul(), m.bangun(), m.isi(), m.imagePath())); }
        public void hapusMateri(int id) { materials.removeIf(m -> Objects.equals(m.id(), id)); questions.remove(id); }
        public List<Soal> soal(int materiId) { return new ArrayList<>(questions.getOrDefault(materiId, List.of())); }
        public void simpan(Soal s) { questions.computeIfAbsent(s.materiId(), k -> new ArrayList<>()).add(new Soal(s.id() == null ? nextSoal++ : s.id(), s.materiId(), s.pertanyaan(), s.opsiA(), s.opsiB(), s.opsiC(), s.opsiD(), s.jawaban())); }
        public void hapusSoal(int id) { questions.values().forEach(q -> q.removeIf(s -> Objects.equals(s.id(), id))); }
        public void simpan(Hasil h) { results.add(new Hasil(nextHasil++, h.userId(), h.judul(), h.nilai())); }
        public List<Hasil> riwayat(int userId) { return results.stream().filter(h -> h.userId() == userId).toList(); }
    }
}
