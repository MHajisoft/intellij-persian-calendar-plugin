package com.example.persiancalendar.settings;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.util.xmlb.XmlSerializerUtil;

/**
 * Application-level (IDE-wide) settings, independent of any single project.
 */
@State(
        name = "PersianCalendarSettings",
        storages = @Storage("persian-calendar-plugin.xml")
)
public class PersianCalendarSettings implements PersistentStateComponent<PersianCalendarSettings> {

    public enum DisplayStyle {NUMERIC, LONG, FULL}

    public boolean usePersianDigits = true;
    public String dateSeparator = "/";
    public DisplayStyle displayStyle = DisplayStyle.NUMERIC;

    public boolean enableStatusBarWidget = true;
    public boolean enableEditorInlayHints = true;

    public static PersianCalendarSettings getInstance() {
        return ApplicationManager.getApplication().getService(PersianCalendarSettings.class);
    }

    @Override
    public PersianCalendarSettings getState() {
        return this;
    }

    @Override
    public void loadState(PersianCalendarSettings state) {
        XmlSerializerUtil.copyBean(state, this);
    }
}
