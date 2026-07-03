package com.example.persiancalendar.inlay;

import com.example.persiancalendar.PersianCalendarConverter;
import com.example.persiancalendar.PersianDateFormatter;
import com.example.persiancalendar.settings.PersianCalendarSettings;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.Inlay;
import com.intellij.openapi.editor.event.DocumentEvent;
import com.intellij.openapi.editor.event.DocumentListener;
import com.intellij.openapi.editor.event.EditorFactoryEvent;
import com.intellij.openapi.editor.event.EditorFactoryListener;
import com.intellij.openapi.editor.markup.TextAttributes;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.util.Key;
import com.intellij.util.Alarm;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Scans open editors for Gregorian-looking date literals (ISO "yyyy-MM-dd",
 * "yyyy/MM/dd", and "dd/MM/yyyy") and renders a small inline hint right after
 * each one showing the equivalent Persian (Jalali) date, e.g.:
 * <pre>
 *   val releaseDate = "2026-07-02" [= ۱۴۰۵/۰۴/۱۱]
 * </pre>
 * Purely additive/visual - never modifies the underlying file.
 */
public class DateInEditorInlayCollector implements EditorFactoryListener {

    // yyyy-MM-dd or yyyy/MM/dd
    private static final Pattern ISO_LIKE = Pattern.compile("\\b(\\d{4})[-/](\\d{1,2})[-/](\\d{1,2})\\b");
    // dd/MM/yyyy or dd-MM-yyyy
    private static final Pattern DMY_LIKE = Pattern.compile("\\b(\\d{1,2})[-/](\\d{1,2})[-/](\\d{4})\\b");

    private static final Key<DocumentListener> LISTENER_KEY = Key.create("persian.calendar.doc.listener");
    private static final Key<Alarm> ALARM_KEY = Key.create("persian.calendar.alarm");

    @Override
    public void editorCreated(@NotNull EditorFactoryEvent event) {
        Editor editor = event.getEditor();
        if (editor.getProject() == null) return;

        Alarm alarm = new Alarm(Alarm.ThreadToUse.SWING_THREAD);
        editor.putUserData(ALARM_KEY, alarm);

        Runnable rescan = () -> {
            if (editor.isDisposed()) return;
            rescan(editor);
        };

        DocumentListener listener = new DocumentListener() {
            @Override
            public void documentChanged(@NotNull DocumentEvent docEvent) {
                alarm.cancelAllRequests();
                alarm.addRequest(rescan, 400);
            }
        };
        editor.getDocument().addDocumentListener(listener);
        editor.putUserData(LISTENER_KEY, listener);

        ApplicationManager.getApplication().invokeLater(rescan);
    }

    @Override
    public void editorReleased(@NotNull EditorFactoryEvent event) {
        Editor editor = event.getEditor();
        DocumentListener listener = editor.getUserData(LISTENER_KEY);
        if (listener != null) {
            editor.getDocument().removeDocumentListener(listener);
        }
        Alarm alarm = editor.getUserData(ALARM_KEY);
        if (alarm != null) {
            Disposer.dispose(alarm);
        }
    }

    private void rescan(Editor editor) {
        PersianCalendarSettings settings = PersianCalendarSettings.getInstance();
        if (!settings.enableEditorInlayHints) {
            clearInlays(editor);
            return;
        }
        clearInlays(editor);

        CharSequence text = editor.getDocument().getCharsSequence();
        List<int[]> found = new ArrayList<>(); // [offsetAfterMatch, y, m, d]

        Matcher iso = ISO_LIKE.matcher(text);
        while (iso.find()) {
            tryAdd(found, iso.end(), Integer.parseInt(iso.group(1)), Integer.parseInt(iso.group(2)), Integer.parseInt(iso.group(3)));
        }
        Matcher dmy = DMY_LIKE.matcher(text);
        while (dmy.find()) {
            tryAdd(found, dmy.end(), Integer.parseInt(dmy.group(3)), Integer.parseInt(dmy.group(2)), Integer.parseInt(dmy.group(1)));
        }

        for (int[] m : found) {
            int offset = m[0];
            try {
                PersianCalendarConverter.JalaliDate jd = PersianCalendarConverter.toJalali(m[1], m[2], m[3]);
                String hint = "  [\u200E" + PersianDateFormatter.formatNumeric(jd, settings) + "]";
                editor.getInlayModel().addInlineElement(offset, true, new TextInlayRenderer(hint));
            } catch (Exception ignored) {
                // not a plausible calendar date (e.g. month/day out of range) - skip silently
            }
        }
    }

    private void tryAdd(List<int[]> found, int endOffset, int y, int m, int d) {
        if (y < 1000 || y > 3000 || m < 1 || m > 12 || d < 1 || d > 31) return;
        found.add(new int[]{endOffset, y, m, d});
    }

    private void clearInlays(Editor editor) {
        List<Inlay<? extends TextInlayRenderer>> all = editor.getInlayModel().getInlineElementsInRange(
                0, Math.max(0, editor.getDocument().getTextLength()), TextInlayRenderer.class);
        for (Inlay<?> inlay : all) {
            inlay.dispose();
        }
    }

    /** Minimal renderer that draws a fixed piece of text right in the editor line. */
    static class TextInlayRenderer implements com.intellij.openapi.editor.EditorCustomElementRenderer {
        private final String text;

        TextInlayRenderer(String text) {
            this.text = text;
        }

        @Override
        public int calcWidthInPixels(@NotNull Inlay inlay) {
            Editor editor = inlay.getEditor();
            FontMetrics fm = editor.getContentComponent().getFontMetrics(editor.getColorsScheme().getFont(com.intellij.openapi.editor.colors.EditorFontType.PLAIN));
            return fm.stringWidth(text) + 4;
        }

        @Override
        public void paint(@NotNull Inlay inlay, @NotNull Graphics g, @NotNull Rectangle targetRegion, @NotNull TextAttributes textAttributes) {
            Editor editor = inlay.getEditor();
            g.setColor(new Color(128, 128, 128, 180));
            g.setFont(editor.getColorsScheme().getFont(com.intellij.openapi.editor.colors.EditorFontType.PLAIN));
            g.drawString(text, targetRegion.x + 2, targetRegion.y + targetRegion.height - 4);
        }
    }
}
