package com.example.persiancalendar.settings;

import com.intellij.openapi.options.Configurable;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;

public class PersianCalendarConfigurable implements Configurable {

    private JCheckBox persianDigitsBox;
    private JCheckBox statusBarBox;
    private JCheckBox inlayHintsBox;
    private JComboBox<PersianCalendarSettings.DisplayStyle> styleCombo;
    private JTextField separatorField;

    @Nls(capitalization = Nls.Capitalization.Title)
    @Override
    public String getDisplayName() {
        return "Persian Calendar";
    }

    @Nullable
    @Override
    public JComponent createComponent() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        persianDigitsBox = new JCheckBox("Use Persian (Farsi) digits, e.g. ۱۴۰۳");
        statusBarBox = new JCheckBox("Show live Persian date/time in status bar");
        inlayHintsBox = new JCheckBox("Show inline Persian date hints next to Gregorian dates in editor");

        styleCombo = new JComboBox<>(PersianCalendarSettings.DisplayStyle.values());

        separatorField = new JTextField(3);

        JPanel stylePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        stylePanel.add(new JLabel("Date format: "));
        stylePanel.add(styleCombo);

        JPanel sepPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        sepPanel.add(new JLabel("Numeric date separator: "));
        sepPanel.add(separatorField);

        panel.add(persianDigitsBox);
        panel.add(Box.createVerticalStrut(6));
        panel.add(stylePanel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(sepPanel);
        panel.add(Box.createVerticalStrut(12));
        panel.add(statusBarBox);
        panel.add(inlayHintsBox);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    @Override
    public boolean isModified() {
        PersianCalendarSettings s = PersianCalendarSettings.getInstance();
        return persianDigitsBox.isSelected() != s.usePersianDigits
                || statusBarBox.isSelected() != s.enableStatusBarWidget
                || inlayHintsBox.isSelected() != s.enableEditorInlayHints
                || styleCombo.getSelectedItem() != s.displayStyle
                || !separatorField.getText().equals(s.dateSeparator);
    }

    @Override
    public void apply() {
        PersianCalendarSettings s = PersianCalendarSettings.getInstance();
        s.usePersianDigits = persianDigitsBox.isSelected();
        s.enableStatusBarWidget = statusBarBox.isSelected();
        s.enableEditorInlayHints = inlayHintsBox.isSelected();
        s.displayStyle = (PersianCalendarSettings.DisplayStyle) styleCombo.getSelectedItem();
        s.dateSeparator = separatorField.getText().isEmpty() ? "/" : separatorField.getText();
    }

    @Override
    public void reset() {
        PersianCalendarSettings s = PersianCalendarSettings.getInstance();
        persianDigitsBox.setSelected(s.usePersianDigits);
        statusBarBox.setSelected(s.enableStatusBarWidget);
        inlayHintsBox.setSelected(s.enableEditorInlayHints);
        styleCombo.setSelectedItem(s.displayStyle);
        separatorField.setText(s.dateSeparator);
    }
}
