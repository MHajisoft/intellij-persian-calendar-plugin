package com.example.persiancalendar.toolwindow;

import com.example.persiancalendar.PersianCalendarConverter;
import com.example.persiancalendar.PersianCalendarConverter.JalaliDate;
import com.example.persiancalendar.PersianDateFormatter;
import com.example.persiancalendar.settings.PersianCalendarSettings;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class PersianCalendarPanel extends JPanel {

    private int viewYear;
    private int viewMonth;

    private final JPanel gridPanel = new JPanel(new GridLayout(0, 7, 4, 4));
    private final JBLabel titleLabel = new JBLabel("", SwingConstants.CENTER);
    private final JBLabel todayLabel = new JBLabel("", SwingConstants.CENTER);
    private final JBLabel gregLabel = new JBLabel("", SwingConstants.CENTER);

    public PersianCalendarPanel() {
        super(new BorderLayout(0, 8));
        setBorder(JBUI.Borders.empty(10));

        JalaliDate today = PersianCalendarConverter.toJalali(LocalDate.now());
        viewYear = today.year;
        viewMonth = today.month;

        add(buildHeader(), BorderLayout.NORTH);
        add(gridPanel, BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        render();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());

        JButton prev = new JButton("\u25C0"); // left triangle
        JButton next = new JButton("\u25B6"); // right triangle
        prev.addActionListener(e -> {
            viewMonth--;
            if (viewMonth < 1) {
                viewMonth = 12;
                viewYear--;
            }
            render();
        });
        next.addActionListener(e -> {
            viewMonth++;
            if (viewMonth > 12) {
                viewMonth = 1;
                viewYear++;
            }
            render();
        });

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 15f));

        JButton todayBtn = new JButton("Today");
        todayBtn.addActionListener(e -> {
            JalaliDate today = PersianCalendarConverter.toJalali(LocalDate.now());
            viewYear = today.year;
            viewMonth = today.month;
            render();
        });

        JPanel navRow = new JPanel(new BorderLayout());
        navRow.add(prev, BorderLayout.WEST);
        navRow.add(titleLabel, BorderLayout.CENTER);
        navRow.add(next, BorderLayout.EAST);

        header.add(navRow, BorderLayout.NORTH);
        header.add(todayBtn, BorderLayout.SOUTH);
        return header;
    }

    private JComponent buildFooter() {
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        todayLabel.setFont(todayLabel.getFont().deriveFont(Font.BOLD));
        footer.add(todayLabel);
        footer.add(gregLabel);
        return footer;
    }

    private void render() {
        PersianCalendarSettings settings = PersianCalendarSettings.getInstance();
        gridPanel.removeAll();

        titleLabel.setText(PersianCalendarConverter.PERSIAN_MONTH_NAMES[viewMonth - 1]
                + "  " + PersianDateFormatter.digits(viewYear, settings));

        for (String w : PersianCalendarConverter.PERSIAN_WEEKDAY_NAMES) {
            JBLabel wl = new JBLabel(w, SwingConstants.CENTER);
            wl.setFont(wl.getFont().deriveFont(Font.BOLD, 11f));
            gridPanel.add(wl);
        }

        int firstDow = PersianCalendarConverter.dayOfWeek(viewYear, viewMonth, 1);
        int daysInMonth = PersianCalendarConverter.daysInJalaliMonth(viewYear, viewMonth);

        JalaliDate today = PersianCalendarConverter.toJalali(LocalDate.now());

        for (int i = 0; i < firstDow; i++) {
            gridPanel.add(new JLabel(""));
        }

        for (int day = 1; day <= daysInMonth; day++) {
            JButton dayBtn = new JButton(PersianDateFormatter.digits(day, settings));
            dayBtn.setMargin(JBUI.emptyInsets());
            boolean isToday = today.year == viewYear && today.month == viewMonth && today.day == day;
            if (isToday) {
                dayBtn.setBackground(JBColor.BLUE);
                dayBtn.setForeground(JBColor.WHITE);
                dayBtn.setOpaque(true);
            }
            final int d = day;
            dayBtn.addActionListener(e -> showGregorianFor(d));
            gridPanel.add(dayBtn);
        }

        showGregorianFor(today.year == viewYear && today.month == viewMonth ? today.day : -1);

        revalidate();
        repaint();
    }

    private void showGregorianFor(int day) {
        PersianCalendarSettings settings = PersianCalendarSettings.getInstance();
        if (day <= 0) {
            gregLabel.setText(" ");
            todayLabel.setText(" ");
            return;
        }
        JalaliDate jd = new JalaliDate(viewYear, viewMonth, day);
        PersianCalendarConverter.GregorianDate g = PersianCalendarConverter.toGregorian(jd.year, jd.month, jd.day);
        todayLabel.setText("Selected: " + PersianDateFormatter.formatFull(jd, settings));
        gregLabel.setText(String.format("Gregorian: %04d-%02d-%02d", g.year, g.month, g.day));
    }
}
