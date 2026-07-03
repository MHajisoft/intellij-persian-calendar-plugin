package com.example.persiancalendar.statusbar;

import com.example.persiancalendar.settings.PersianCalendarSettings;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.StatusBar;
import com.intellij.openapi.wm.StatusBarWidget;
import com.intellij.openapi.wm.StatusBarWidgetFactory;
import org.jetbrains.annotations.NotNull;

public class PersianDateStatusBarWidgetFactory implements StatusBarWidgetFactory {

    @Override
    public @NotNull String getId() {
        return PersianDateStatusBarWidget.ID;
    }

    @Override
    public @NotNull String getDisplayName() {
        return "Persian (Jalali) Date";
    }

    @Override
    public boolean isAvailable(@NotNull Project project) {
        return PersianCalendarSettings.getInstance().enableStatusBarWidget;
    }

    @Override
    public @NotNull StatusBarWidget createWidget(@NotNull Project project) {
        return new PersianDateStatusBarWidget(project);
    }

    @Override
    public void disposeWidget(@NotNull StatusBarWidget widget) {
        widget.dispose();
    }

    @Override
    public boolean canBeEnabledOn(@NotNull StatusBar statusBar) {
        return true;
    }
}
