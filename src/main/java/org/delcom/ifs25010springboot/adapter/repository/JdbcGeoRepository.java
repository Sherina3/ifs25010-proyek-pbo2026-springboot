package org.delcom.ifs25010springboot.adapter.repository;

import java.util.*;
import org.springframework.jdbc.core.*;
import org.delcom.ifs25010springboot.domain.entity.*;
import org.delcom.ifs25010springboot.domain.repository.IGeoRepository;

public class JdbcGeoRepository implements IGeoRepository {
    private final JdbcTemplate db;
    public JdbcGeoRepository(JdbcTemplate db) { this.db = db; }

    private <T> List<T> ambil(Class<T> tipe, String sql, Object... p) {
        return db.query(sql, new DataClassRowMapper<>(tipe), p);
    }

    public Optional<User> cariUser(String n) { return ambil(User.class, "SELECT * FROM users WHERE username=?", n).stream().findFirst(); }
    public void tambahUser(User u) {
        db.update("INSERT INTO users(username,password_hash,full_name,role,photo_path) VALUES(?,?,?,?,?)",
                u.username(), u.passwordHash(), u.fullName(), u.role(), u.photoPath());
    }
    public void ubahUser(User u) {
        db.update("UPDATE users SET password_hash=?, full_name=?, photo_path=? WHERE id=?",
                u.passwordHash(), u.fullName(), u.photoPath(), u.id());
    }
    public List<Materi> semuaMateri() { return ambil(Materi.class, "SELECT * FROM materi"); }
    public void simpan(Materi m) {
        if (m.id() == null) db.update("INSERT INTO materi(judul,bangun,isi,image_path) VALUES(?,?,?,?)", m.judul(), m.bangun().name(), m.isi(), m.imagePath());
        else db.update("UPDATE materi SET judul=?,bangun=?,isi=?,image_path=? WHERE id=?", m.judul(), m.bangun().name(), m.isi(), m.imagePath(), m.id());
    }
    public void hapusMateri(int id) { db.update("DELETE FROM materi WHERE id=?", id); }
    public List<Soal> soal(int id) { return ambil(Soal.class, "SELECT * FROM soal WHERE materi_id=? ORDER BY id", id); }
    public void simpan(Soal s) {
        if (s.id() == null) db.update("INSERT INTO soal(materi_id,pertanyaan,opsi_a,opsi_b,opsi_c,opsi_d,jawaban) VALUES(?,?,?,?,?,?,?)",
                s.materiId(), s.pertanyaan(), s.opsiA(), s.opsiB(), s.opsiC(), s.opsiD(), s.jawaban());
        else db.update("UPDATE soal SET pertanyaan=?,opsi_a=?,opsi_b=?,opsi_c=?,opsi_d=?,jawaban=? WHERE id=?",
                s.pertanyaan(), s.opsiA(), s.opsiB(), s.opsiC(), s.opsiD(), s.jawaban(), s.id());
    }
    public void hapusSoal(int id) { db.update("DELETE FROM soal WHERE id=?", id); }
    public void simpan(Hasil h) { db.update("INSERT INTO hasil(user_id,judul,nilai) VALUES(?,?,?)", h.userId(), h.judul(), h.nilai()); }
    public List<Hasil> riwayat(int u) { return ambil(Hasil.class, "SELECT * FROM hasil WHERE user_id=? ORDER BY id DESC", u); }
}
