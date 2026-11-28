package com.dompetdeadline.service;

import com.dompetdeadline.model.Tugas;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TugasService {

    public List<Tugas> ambilTigaTenggatTerdekat(List<Tugas> daftarTugas) {
        return daftarTugas.stream()
                .filter(t -> !t.isSelesai())
                .sorted(Comparator.comparing(Tugas::getTenggat))
                .limit(3)
                .collect(Collectors.toList());
    }

    public long hitungTotalBiayaTugasAktif(List<Tugas> daftarTugas) {
        return daftarTugas.stream()
                .filter(t -> !t.isSelesai())
                .mapToLong(Tugas::getTotalBiaya)
                .sum();
    }

    public List<Tugas> cariTugasMendesak24Jam(List<Tugas> daftarTugas, LocalDateTime waktuSekarang) {
        return daftarTugas.stream()
                .filter(t -> !t.isSelesai())
                .filter(t -> {
                    long jamTersisa = Duration.between(waktuSekarang, t.getTenggat()).toMinutes();
                    return jamTersisa >= 0 && jamTersisa <= 24 * 60;
                })
                .collect(Collectors.toList());
    }
}
