package me.yokkkoso.tiktokkk.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.TypedValue;
import android.widget.Switch;

import me.yokkkoso.tiktokkk.Prefs;

public final class Theme {
    // Делаем сочный ежевичный неон главным цветом мода по умолчанию
    public static int ACCENT = 0xFFD81B60; 
    
    public static final int[] ACCENTS = {
            0xFFD81B60, 0xFF25F4EE, 0xFF7B2FF7, 0xFF25D366,
            0xFFFF7A00, 0xFFFF3B30, 0xFFFFCC00, 0xFFFFFFFF};
    public static final String[] ACCENT_NAMES = {
            "Blackberry", "Cyan", "Purple", "Green", "Orange", "Red", "Yellow", "White"};
            
    // Глубокие AMOLED-черные цвета для дизайна заднего фона кнопок и карточек
    public static final int CARD = 0xFF0A0A0A; 
    public static final int GROUP = 0xFF121214;
    public static final int DIVIDER = 0xFF1F1F24;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int MUTED = 0xFF9A9AA2;
    public static final int TRACK_OFF = 0xFF2A2A30;
    public static final int FAB_BG = 0x40000000;

    public static void tint(Switch sw) {
        int on = sw.isChecked() ? ACCENT : TRACK_OFF;
        sw.setThumbTintList(ColorStateList.valueOf(sw.isChecked() ? ACCENT : 0xFFCFCFD4));
        sw.setTrackTintList(ColorStateList.valueOf(on));
    }

    public static int dp(Context a, int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                a.getResources().getDisplayMetrics());
    }

    private Theme() {}
}
