package com.dompetdeadline.view;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class GrafikPanel extends JPanel {
    private Map<String, Long> data = new LinkedHashMap<>();

    public GrafikPanel() {
        setPreferredSize(new Dimension(500, 260));
        setBorder(UITheme.createCardBorder("Pengeluaran per Kategori"));
    }

    public void setData(Map<String, Long> data) {
        this.data = data != null ? data : new LinkedHashMap<>();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Color textColor = UIManager.getColor("Label.foreground");
        if (textColor == null) textColor = Color.DARK_GRAY;
        Color gridColor = UIManager.getColor("Component.borderColor");
        if (gridColor == null) gridColor = Color.LIGHT_GRAY;

        if (data.isEmpty()) {
            g2.setFont(UITheme.FONT_BODY);
            g2.setColor(textColor);
            String emptyMsg = "Belum ada transaksi pengeluaran pada periode bulan ini.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(emptyMsg, (getWidth() - fm.stringWidth(emptyMsg)) / 2, getHeight() / 2);
            return;
        }

        int padLeft = 82, padRight = 30, padTop = 45, padBottom = 55;
        int chartW = getWidth() - padLeft - padRight;
        int chartH = getHeight() - padTop - padBottom;
        if (chartW <= 0 || chartH <= 0) return;

        long maxVal = data.values().stream().mapToLong(Long::longValue).max().orElse(1L);
        if (maxVal == 0) maxVal = 1L;

        g2.setFont(UITheme.FONT_BODY.deriveFont(11f));
        for (int i = 0; i <= 3; i++) {
            int y = padTop + chartH - (i * chartH / 3);
            long val = maxVal * i / 3;
            g2.setColor(gridColor);
            g2.drawLine(padLeft, y, padLeft + chartW, y);
            g2.setColor(textColor);
            String labelY = formatRingkas(val);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(labelY, padLeft - fm.stringWidth(labelY) - 10, y + 4);
        }

        int count = data.size();
        int slotWidth = chartW / count;
        int barWidth = Math.min(64, Math.max(22, slotWidth - 28));

        // Palet Grafik Harmonis Maroon & Gold
        Color[] palette = {
            new Color(159, 18, 57),   // Royal Maroon
            new Color(217, 119, 6),   // Champagne Gold
            new Color(225, 29, 72),   // Crimson Rose
            new Color(126, 34, 206),  // Deep Plum
            new Color(194, 65, 12),   // Warm Terracotta
            new Color(21, 128, 61)    // Forest Emerald
        };

        int idx = 0;
        for (Map.Entry<String, Long> entry : data.entrySet()) {
            int barHeight = (int) ((double) entry.getValue() / maxVal * chartH);
            int x = padLeft + idx * slotWidth + (slotWidth - barWidth) / 2;
            int y = padTop + chartH - barHeight;

            g2.setColor(palette[idx % palette.length]);
            if (barHeight > 6) {
                g2.fillRoundRect(x, y, barWidth, barHeight, 10, 10);
                g2.fillRect(x, y + barHeight - 5, barWidth, 5);
            } else if (barHeight > 0) {
                g2.fillRect(x, y, barWidth, barHeight);
            }

            g2.setFont(UITheme.FONT_BOLD.deriveFont(11f));
            g2.setColor(textColor);
            String valText = formatRingkas(entry.getValue());
            FontMetrics fm = g2.getFontMetrics();
            int valX = x + (barWidth - fm.stringWidth(valText)) / 2;
            g2.drawString(valText, Math.max(padLeft, valX), y - 6);

            g2.setFont(UITheme.FONT_BODY.deriveFont(12f));
            String catName = entry.getKey();
            fm = g2.getFontMetrics();
            if (fm.stringWidth(catName) > slotWidth - 8) {
                while (catName.length() > 3 && fm.stringWidth(catName + "..") > slotWidth - 8) {
                    catName = catName.substring(0, catName.length() - 1);
                }
                catName += "..";
            }
            int catX = x + (barWidth - fm.stringWidth(catName)) / 2;
            g2.drawString(catName, catX, padTop + chartH + 22);
            idx++;
        }
    }

    private String formatRingkas(long rupiah) {
        if (rupiah >= 1_000_000) return String.format("Rp%.1fjt", rupiah / 1_000_000.0);
        if (rupiah >= 1_000) return "Rp" + (rupiah / 1_000) + "rb";
        return "Rp" + rupiah;
    }
}
