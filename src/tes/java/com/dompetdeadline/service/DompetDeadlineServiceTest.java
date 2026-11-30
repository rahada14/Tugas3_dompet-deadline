package com.dompetdeadline.service;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DompetDeadlineServiceTest {

    private final KeuanganService keuanganService = new KeuanganService();
    private final TugasService tugasService = new TugasService();

    @Test
    void testHitungSisaUangBulan() {
        YearMonth nov2026 = YearMonth.of(2026, 11);

        Transaksi masuk = new Transaksi();
        masuk.setTanggal(LocalDate.of(2026, 11, 1));
        masuk.setJenisKategori("PEMASUKAN");
        masuk.setJumlah(1_500_000L);

        Transaksi keluar = new Transaksi();
        keluar.setTanggal(LocalDate.of(2026, 11, 10));
        keluar.setJenisKategori("PENGELUARAN");
        keluar.setJumlah(450_000L);

        // Transaksi bulan lain tidak boleh ikut terhitung
        Transaksi bulanLain = new Transaksi();
        bulanLain.setTanggal(LocalDate.of(2026, 10, 25));
        bulanLain.setJenisKategori("PENGELUARAN");
        bulanLain.setJumlah(300_000L);

        long sisa = keuanganService.hitungSisaUangBulan(List.of(masuk, keluar, bulanLain), nov2026);
        assertEquals(1_050_000L, sisa);
    }

    @Test
    void testHitungPengeluaranPerKategoriDanPeringatanAnggaran() {
        YearMonth nov2026 = YearMonth.of(2026, 11);

        Transaksi makan = new Transaksi();
        makan.setTanggal(LocalDate.of(2026, 11, 5));
        makan.setNamaKategori("Makan & Minum");
        makan.setJenisKategori("PENGELUARAN");
        makan.setJumlah(650_000L); // 86.7% dari anggaran 750.000 (>= 80% -> HAMPIR HABIS)

        Transaksi kuota = new Transaksi();
        kuota.setTanggal(LocalDate.of(2026, 11, 12));
        kuota.setNamaKategori("Kuota & Internet");
        kuota.setJenisKategori("PENGELUARAN");
        kuota.setJumlah(120_000L); // 120% dari anggaran 100.000 (>= 100% -> MELEBIHI BATAS)

        Kategori katMakan = new Kategori();
        katMakan.setNama("Makan & Minum");
        katMakan.setJenis("PENGELUARAN");
        katMakan.setAnggaranBulanan(750_000L);

        Kategori katKuota = new Kategori();
        katKuota.setNama("Kuota & Internet");
        katKuota.setJenis("PENGELUARAN");
        katKuota.setAnggaranBulanan(100_000L);

        Map<String, Long> perKategori = keuanganService.hitungPengeluaranPerKategori(List.of(makan, kuota), nov2026);
        assertEquals(650_000L, perKategori.get("Makan & Minum"));
        assertEquals(120_000L, perKategori.get("Kuota & Internet"));

        List<String> peringatan = keuanganService.cekPeringatanAnggaran(
                List.of(makan, kuota), List.of(katMakan, katKuota), nov2026
        );
        assertEquals(2, peringatan.size());
        assertTrue(peringatan.get(0).contains("HAMPIR HABIS"));
        assertTrue(peringatan.get(1).contains("MELEBIHI BATAS"));
    }

    @Test
    void testTotalBiayaTugasAktifDanTigaTenggatTerdekat() {
        Tugas t1 = new Tugas();
        t1.setJudul("Laporan PBO");
        t1.setTenggat(LocalDateTime.of(2026, 11, 30, 23, 59));
        t1.setSelesai(false);
        t1.setTotalBiaya(50_000L);

        Tugas t2 = new Tugas();
        t2.setJudul("Presentasi Basis Data");
        t2.setTenggat(LocalDateTime.of(2026, 11, 28, 10, 0));
        t2.setSelesai(false);
        t2.setTotalBiaya(75_000L);

        Tugas t3 = new Tugas();
        t3.setJudul("Tugas Selesai");
        t3.setTenggat(LocalDateTime.of(2026, 11, 27, 8, 0));
        t3.setSelesai(true);
        t3.setTotalBiaya(200_000L); // Tidak dihitung karena sudah selesai

        List<Tugas> semuaTugas = List.of(t1, t2, t3);

        assertEquals(125_000L, tugasService.hitungTotalBiayaTugasAktif(semuaTugas));

        List<Tugas> terdekat = tugasService.ambilTigaTenggatTerdekat(semuaTugas);
        assertEquals(2, terdekat.size());
        assertEquals("Presentasi Basis Data", terdekat.get(0).getJudul());
        assertEquals("Laporan PBO", terdekat.get(1).getJudul());
    }
}

