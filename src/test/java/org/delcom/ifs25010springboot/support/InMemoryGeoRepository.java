package org.delcom.ifs25010springboot.support;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.delcom.ifs25010springboot.domain.entity.Hasil;
import org.delcom.ifs25010springboot.domain.entity.Materi;
import org.delcom.ifs25010springboot.domain.entity.Soal;
import org.delcom.ifs25010springboot.domain.entity.User;
import org.delcom.ifs25010springboot.domain.repository.IGeoRepository;

/** Repository sederhana berbasis memori untuk kebutuhan unit test. */
public class InMemoryGeoRepository implements IGeoRepository {
    public final Map<String, User> users = new HashMap<>();
    public final List<Materi> materials = new ArrayList<>();
    public final List<Soal> questions = new ArrayList<>();
    public final List<Hasil> results = new ArrayList<>();
    private int nextUser = 1;
    private int nextMateri = 1;
    private int nextSoal = 1;
    private int nextHasil = 1;

    @Override public Optional<User> cariUser(String username) { return Optional.ofNullable(users.get(username)); }

    @Override public void tambahUser(User u) {
        users.put(u.username(), new User(nextUser++, u.username(), u.passwordHash(), u.fullName(), u.role(), u.photoPath()));
    }

    @Override public void ubahUser(User u) { users.put(u.username(), u); }

    @Override public List<Materi> semuaMateri() { return new ArrayList<>(materials); }

    @Override public void simpan(Materi m) {
        materials.removeIf(x -> Objects.equals(x.id(), m.id()));
        materials.add(new Materi(m.id() == null ? nextMateri++ : m.id(), m.judul(), m.bangun(), m.isi(), m.imagePath()));
    }

    @Override public void hapusMateri(int id) { materials.removeIf(m -> m.id() == id); }

    @Override public List<Soal> soal(int materiId) {
        return questions.stream().filter(s -> s.materiId() == materiId).toList();
    }

    @Override public void simpan(Soal s) {
        questions.add(new Soal(s.id() == null ? nextSoal++ : s.id(), s.materiId(), s.pertanyaan(), s.opsiA(),
                s.opsiB(), s.opsiC(), s.opsiD(), s.jawaban()));
    }

    @Override public void hapusSoal(int id) { questions.removeIf(s -> s.id() == id); }

    @Override public void simpan(Hasil h) { results.add(new Hasil(nextHasil++, h.userId(), h.judul(), h.nilai())); }

    @Override public List<Hasil> riwayat(int userId) { return results.stream().filter(h -> h.userId() == userId).toList(); }
}
