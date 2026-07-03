package com.example.persiancalendar.statusbar;

import com.example.persiancalendar.PersianCalendarConverter;
import com.example.persiancalendar.PersianDateFormatter;
import com.example.persiancalendar.settings.PersianCalendarSettings;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.wm.StatusBar;
import com.intellij.openapi.wm.StatusBarWidget;
import com.intellij.util.Alarm;
import com.intellij.util.Consumer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.event.MouseEvent;
import java.time.LocalDateTime;

/**
 * Live-updating status bar entry that always shows the current Persian date/time,
 * computed straight from the JVM clock ({@link LocalDateTime#now()}) and converted
 * algorithmically - it never asks the OS or JRE for a "Persian calendar", since
 * neither reliably provides one.
 */
public class PersianDateStatusBarWidget implements StatusBarWidget, StatusBarWidget.TextPresentation {

    public static final String ID = "PersianDateStatusBarWidget";

    private final Project project;
    private final Alarm alarm;
    private StatusBar statusBar;
    private volatile String text = "";

    public PersianDateStatusBarWidget(@NotNull Project project) {
        this.project = project;
        this.alarm = new Alarm(Alarm.ThreadToUse.SWING_THREAD, project);
        updateText();
    }

    @Override
    public @NotNull String ID() {
        return ID;
    }

    @Override
    public void install(@NotNull StatusBar statusBar) {
        this.statusBar = statusBar;
        scheduleUpdate();
    }

    private void scheduleUpdate() {
        if (alarm.isDisposed()) return;
        updateText();
        if (statusBar != null) {
            statusBar.updateWidget(ID);
        }
        alarm.addRequest(this::scheduleUpdate, 1000);
    }

    private void updateText() {
        PersianCalendarSettings settings = PersianCalendarSettings.getInstance();
        text = PersianDateFormatter.formatDateTime(LocalDateTime.now(), settings);
    }

    @Override
    public @NotNull String getText() {
        return text;
    }

    @Override
    public float getAlignment() {
        return java.awt.Component.CENTER_ALIGNMENT;
    }

    @Override
    public @Nullable String getTooltipText() {
        PersianCalendarSettings settings = PersianCalendarSettings.getInstance();
        PersianCalendarConverter.JalaliDate today =
                PersianCalendarConverter.toJalali(java.time.LocalDate.now());
        return "Persian calendar: " + PersianDateFormatter.formatFull(today, settings);
    }

    @Override
    public @Nullable Consumer<MouseEvent> getClickConsumer() {
        return e -> {
            com.intellij.openapi.wm.ToolWindowManager twm =
                    com.intellij.openapi.wm.ToolWindowManager.getInstance(project);
            com.intellij.openapi.wm.ToolWindow tw = twm.getToolWindow("Persian Calendar");
            if (tw != null) {
                tw.activate(null);
            }
        };
    }

    @Override
    public void dispose() {
        Disposer.dispose(alarm);
    }
}
