package ru.mirea.ivanovrr.lapka.presentation;

import android.view.View;
import android.view.ViewGroup;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Отступы для экранов с тёмной шапкой: шапка заходит под статус-бар и растёт на его высоту,
 * а низ экрана поднимается над навигацией и клавиатурой.
 */
final class InkHeader {

    private InkHeader() {
    }

    static void applyInsets(View root, View header) {
        int headerMinHeight = header.getMinimumHeight();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            header.setMinimumHeight(headerMinHeight + bars.top);
            header.setPadding(header.getPaddingLeft(), bars.top,
                    header.getPaddingRight(), header.getPaddingBottom());
            v.setPadding(bars.left, 0, bars.right, Math.max(bars.bottom, ime.bottom));
            return insets;
        });
    }

    /**
     * Опускает всю вью под статус-бар. Внутренний отступ не меняется,
     * поэтому иконка остаётся по центру круглой кнопки.
     */
    static void marginTop(View view) {
        ViewGroup.LayoutParams raw = view.getLayoutParams();
        int baseTop = raw instanceof ViewGroup.MarginLayoutParams
                ? ((ViewGroup.MarginLayoutParams) raw).topMargin : 0;
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            int next = baseTop + bars.top;
            if (params.topMargin != next) {
                params.topMargin = next;
                v.setLayoutParams(params);
            }
            return insets;
        });
        ViewCompat.requestApplyInsets(view);
    }

    /** Отступ сверху под статус-бар. Коралловая шапка при этом остаётся на весь край. */
    static void padTop(View view) {
        int top = view.getPaddingTop();
        int left = view.getPaddingLeft();
        int right = view.getPaddingRight();
        int bottom = view.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(left, top + bars.top, right, bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(view);
    }
}
