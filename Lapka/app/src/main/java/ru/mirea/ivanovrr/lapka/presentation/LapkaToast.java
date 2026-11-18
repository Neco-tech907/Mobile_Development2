package ru.mirea.ivanovrr.lapka.presentation;

import android.app.Activity;

import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

/**
 * Единая точка для коротких уведомлений внутри окна приложения.
 * Рисуется собственным TextView со шрифтом Nunito вместо системного Toast (SystemUI),
 * чтобы не зависеть от багов рендеринга глифов в системном окне эмулятора
 * и не перекрывать нижние кнопки.
 */
public final class LapkaToast {

    private LapkaToast() {}

    public static void show(Fragment fragment, @StringRes int resId) {
        if (fragment == null || !fragment.isAdded()) return;
        show(fragment.getActivity(), fragment.getString(resId));
    }

    public static void show(Fragment fragment, CharSequence message) {
        if (fragment == null || !fragment.isAdded()) return;
        show(fragment.getActivity(), message);
    }

    public static void show(Activity activity, CharSequence message) {
        if (activity instanceof MainActivity && message != null) {
            ((MainActivity) activity).showMessage(message);
        }
    }
}
