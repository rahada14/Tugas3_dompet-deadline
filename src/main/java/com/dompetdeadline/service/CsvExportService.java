package com.dompetdeadline.service;

import com.dompetdeadline.model.Transaksi;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CsvExportService {
    public void exportTransaksi(List<Transaksi> list, File file) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("Tanggal,Kategori,Jenis,Jumlah,Tugas Terkait,Catatan");
            writer.newLine();
            for (Transaksi t : list) {
                String tugas = (t.getJudulTugas() != null) ? escapeCsv(t.getJudulTugas()) : "-";
                String catatan = (t.getCatatan() != null) ? escapeCsv(t.getCatatan()) : "";
                String line = String.format("%s,%s,%s,%d,%s,%s",
                        t.getTanggal(),
                        escapeCsv(t.getNamaKategori()),
                        t.getJenisKategori(),
                        t.getJumlah(),
                        tugas,
                        catatan);
                writer.write(line);
                writer.newLine();
            }
        }
    }

    private String escapeCsv(String val) {
        if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }
}
