package org.delcom.ifs25010springboot.usecase;

import java.util.*;
import org.delcom.ifs25010springboot.domain.entity.*;
import org.delcom.ifs25010springboot.domain.exception.ValidationException;
import org.delcom.ifs25010springboot.domain.repository.*;

public class GeoUseCase {
    private final IGeoRepository repo;
    private final IPasswordHasher hasher;
    private final IGeoAiService ai;

    public GeoUseCase(IGeoRepository repo, IPasswordHasher hasher, IGeoAiService ai) {
        this.repo = repo;
        this.hasher = hasher;
        this.ai = ai;
    }

    public void daftar(String username, String fullName, String password) {
        Cek.isi(username, fullName, password);
        cekPassword(password);
        if (repo.cariUser(username).isPresent()) throw new ValidationException("Username sudah dipakai");
        repo.tambahUser(new User(null, username, hasher.hash(password), fullName, "USER", null));
    }

    public User masuk(String username, String password) {
        return repo.cariUser(username).filter(u -> hasher.matches(password, u.passwordHash()))
                .orElseThrow(() -> new ValidationException("Username atau password salah"));
    }

    public void buatAdmin(String username, String password) {
        if (repo.cariUser(username).isEmpty())
            repo.tambahUser(new User(null, username, hasher.hash(password), "Administrator", "ADMIN", null));
    }

    public User ubahProfil(User u, String fullName, String foto) {
        Cek.isi(fullName);
        User baru = new User(u.id(), u.username(), u.passwordHash(), fullName, u.role(), foto);
        repo.ubahUser(baru);
        return baru;
    }

    public User ubahPassword(User u, String lama, String baru) {
        if (!hasher.matches(lama, u.passwordHash())) throw new ValidationException("Password lama salah");
        cekPassword(baru);
        User hasil = new User(u.id(), u.username(), hasher.hash(baru), u.fullName(), u.role(), u.photoPath());
        repo.ubahUser(hasil);
        return hasil;
    }

    public List<Materi> materi(String kata, UrutMateri urut) {
        String k = kata == null ? "" : kata.toLowerCase();
        Comparator<Materi> cmp = switch (urut == null ? UrutMateri.TERBARU : urut) {
            case TERBARU -> Comparator.comparing(Materi::id).reversed();
            case JUDUL -> Comparator.comparing(Materi::judul, String.CASE_INSENSITIVE_ORDER);
            case BANGUN -> Comparator.comparing(Materi::bangun).thenComparing(Materi::judul);
        };
        return repo.semuaMateri().stream()
                .filter(m -> (m.judul() + " " + m.bangun()).toLowerCase().contains(k)).sorted(cmp).toList();
    }

    public List<Soal> soal(int materiId) { return repo.soal(materiId); }
    public List<Hasil> riwayat(User u) { return repo.riwayat(u.id()); }
    public void simpan(User u, Materi m) { wajibAdmin(u); repo.simpan(m); }
    public void simpan(User u, Soal s) { wajibAdmin(u); repo.simpan(s); }
    public void hapusMateri(User u, int id) { wajibAdmin(u); repo.hapusMateri(id); }
    public void hapusSoal(User u, int id) { wajibAdmin(u); repo.hapusSoal(id); }

    public List<AiSoal> buatSoalAi(User u, String prompt) {
        wajibAdmin(u);
        Cek.isi(prompt);
        return ai.buatSoal(prompt.trim());
    }

    public void simpanSoalAi(User u, int materiId, List<AiSoal> draf) {
        wajibAdmin(u);
        if (draf == null || draf.isEmpty()) throw new ValidationException("Belum ada soal hasil AI");
        for (AiSoal a : draf)
            repo.simpan(new Soal(null, materiId, a.pertanyaan(), a.opsiA(), a.opsiB(), a.opsiC(), a.opsiD(), a.jawaban()));
    }

    public int nilai(User u, Materi m, List<String> jawaban) {
        List<Soal> daftar = repo.soal(m.id());
        if (jawaban == null || daftar.isEmpty() || daftar.size() != jawaban.size()
                || jawaban.stream().anyMatch(Objects::isNull))
            throw new ValidationException("Soal belum ada atau jawaban belum lengkap");
        int benar = 0;
        for (int i = 0; i < daftar.size(); i++) if (daftar.get(i).jawaban().equals(jawaban.get(i))) benar++;
        int nilai = benar * 100 / daftar.size();
        repo.simpan(new Hasil(null, u.id(), m.judul(), nilai));
        return nilai;
    }

    private void cekPassword(String p) {
        if (p == null || p.length() < 8) throw new ValidationException("Password minimal 8 karakter");
    }

    private void wajibAdmin(User u) {
        if (u == null || !u.admin()) throw new ValidationException("Khusus admin");
    }
}
