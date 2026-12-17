package org.delcom.ifs25010springboot.domain.repository;

import java.util.*;
import org.delcom.ifs25010springboot.domain.entity.*;

public interface IGeoRepository {
    Optional<User> cariUser(String username);
    void tambahUser(User user);
    void ubahUser(User user);
    List<Materi> semuaMateri();
    void simpan(Materi m);
    void hapusMateri(int id);
    List<Soal> soal(int materiId);
    void simpan(Soal s);
    void hapusSoal(int id);
    void simpan(Hasil h);
    List<Hasil> riwayat(int userId);
}
