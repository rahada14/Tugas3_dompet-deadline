package com.dompetdeadline;

import com.dompetdeadline.service.ReminderService;
import com.dompetdeadline.view.MainFrame;
import com.dompetdeadline.view.UITheme;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        UITheme.applySavedTheme();

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);

            ReminderService reminder = new ReminderService();
            reminder.start();
        });
    }
}
