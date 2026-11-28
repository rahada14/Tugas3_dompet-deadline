package com.dompetdeadline.service;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;

import java.text.NumberFormat;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class KeuanganService {

    public long hitungSisaUangBulan(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        long pemasukan = 0;
        long pengeluaran = 0;
        for (Transaksi t : daftarTransaksi) {
            if (YearMonth.from(t.getTanggal()).equals(bulan)) {
                if ("PEMASUKAN".equalsIgnoreCase(t.getJenisKategori())) {
                    pemasukan += t.getJumlah();
                } else if ("PENGELUARAN".equalsIgnoreCase(t.getJenisKategori())) {
                    pengeluaran += t.getJumlah();
                }
            }
        }
        return pemasukan - pengeluaran;
    }

    public Map<String, Long> hitungPengeluaranPerKategori(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        Map<String, Long> hasil = new LinkedHashMap<>();
        for (Transaksi t : daftarTransaksi) {
            if (YearMonth.from(t.getTanggal()).equals(bulan)
                    && "PENGELUARAN".equalsIgnoreCase(t.getJenisKategori())) {
                hasil.merge(t.getNamaKategori(), t.getJumlah(), Long::sum);
            }
        }
        return hasil;
    }

    public List<String> cekPeringatanAnggaran(List<Transaksi> daftarTransaksi, List<Kategori> daftarKategori, YearMonth bulan) {
        Map<String, Long> terpakai = hitungPengeluaranPerKategori(daftarTransaksi, bulan);
        List<String> peringatan = new ArrayList<>();
        NumberFormat rp = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

        for (Kategori k : daftarKategori) {
            if ("PENGELUARAN".equalsIgnoreCase(k.getJenis()) && k.getAnggaranBulanan() > 0) {
                long pakai = terpakai.getOrDefault(k.getNama(), 0L);
                double rasio = (double) pakai / k.getAnggaranBulanan();
                if (rasio >= 1.0) {
                    peringatan.add(String.format("[MELEBIHI BATAS] %s: %s / %s (%.0f%%)",
                            k.getNama(), rp.format(pakai), rp.format(k.getAnggaranBulanan()), rasio * 100));
                } else if (rasio >= 0.8) {
                    peringatan.add(String.format("[HAMPIR HABIS] %s: %s / %s (%.0f%%)",
                            k.getNama(), rp.format(pakai), rp.format(k.getAnggaranBulanan()), rasio * 100));
                }
            }
        }
        return peringatan;
    }
}
