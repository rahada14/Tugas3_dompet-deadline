package com.dompetdeadline.service;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.KategoriRepository;
import com.dompetdeadline.repository.TransaksiRepository;
import com.dompetdeadline.repository.TugasRepository;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CsvImportService {
    private final KategoriRepository kategoriRepo = new KategoriRepository();
    private final TugasRepository tugasRepo = new TugasRepository();
    private final TransaksiRepository transaksiRepo = new TransaksiRepository();

    public int importTransaksi(File file) throws Exception {
        List<Kategori> kategoriList = kategoriRepo.findAll();
        List<Tugas> tugasList = tugasRepo.findAllWithTotalBiaya();
        int berhasil = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Lewati header
            if (line == null) return 0;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                List<String> cols = parseCsvLine(line);
                if (cols.size() < 4) continue;

                LocalDate tanggal = LocalDate.parse(cols.get(0).trim());
                String namaKat = cols.get(1).trim();
                String jenis = cols.get(2).trim().toUpperCase();
                long jumlah = Long.parseLong(cols.get(3).trim());
                String judulTugas = cols.size() > 4 ? cols.get(4).trim() : "";
                String catatan = cols.size() > 5 ? cols.get(5).trim() : "";

                if (!jenis.equals("PEMASUKAN") && !jenis.equals("PENGELUARAN")) {
                    jenis = "PENGELUARAN";
                }

                // Cari atau buat kategori baru secara otomatis
                int kategoriId = -1;
                for (Kategori k : kategoriList) {
                    if (k.getNama().equalsIgnoreCase(namaKat) && k.getJenis().equalsIgnoreCase(jenis)) {
                        kategoriId = k.getId();
                        break;
                    }
                }
                if (kategoriId == -1) {
                    Kategori baru = new Kategori(0, namaKat, jenis, 0);
                    kategoriId = kategoriRepo.insert(baru);
                    baru.setId(kategoriId);
                    kategoriList.add(baru);
                }

                // Cocokkan tugas terkait jika ada
                Integer tugasId = null;
                if (!judulTugas.isEmpty() && !judulTugas.equals("-")) {
                    for (Tugas tg : tugasList) {
                        if (tg.getJudul().equalsIgnoreCase(judulTugas)) {
                            tugasId = tg.getId();
                            break;
                        }
                    }
                }

                Transaksi tr = new Transaksi();
                tr.setTanggal(tanggal);
                tr.setJumlah(jumlah);
                tr.setKategoriId(kategoriId);
                tr.setTugasId(tugasId);
                tr.setCatatan(catatan);
                transaksiRepo.insert(tr);
                berhasil++;
            }
        }
        return berhasil;
    }

    private List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    sb.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        result.add(sb.toString());
        return result;
    }
}
