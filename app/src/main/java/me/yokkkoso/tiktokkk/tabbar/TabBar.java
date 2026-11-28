package me.yokkkoso.tiktokkk.tabbar;

import me.yokkkoso.tiktokkk.Ids;
import me.yokkkoso.tiktokkk.Prefs;
import me.yokkkoso.tiktokkk.TikToKKK;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayDeque;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;

public final class TabBar {
    public static void install(ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod(Activity.class, "onResume", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Activity a = (Activity) param.thisObject;
                        if (!a.getClass().getName().contains("MainActivity")) return;
                        View decor = a.getWindow().getDecorView();
                        decor.post(() -> apply(a));
                        decor.postDelayed(() -> apply(a), 600);
                    } catch (Throwable ignored) {}
                }
            });
            TikToKKK.log("tab bar hook installed");
        } catch (Throwable t) {
            TikToKKK.log("tab bar install failed: " + t);
        }
    }

    static void apply(Activity a) {
        boolean labels = Prefs.is(Prefs.HIDE_TAB_LABELS);
        boolean friendsB = Prefs.is(Prefs.HIDE_FRIENDS_BADGE);
        boolean inboxB = Prefs.is(Prefs.HIDE_INBOX_BADGE);
        boolean isBerryTab = Prefs.is("berry_floating_tabbar"); // Наша ягодная опция

        try {
            View decor = a.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup bar = findTabBar((ViewGroup) decor);
            if (bar == null) return;

            // СТЕКЛЯННЫЙ ПАРЯЩИЙ ЭФФЕКТ (BERRY-ДИЗАЙН)
            if (isBerryTab) {
                a.runOnUiThread(() -> {
                    try {
                        // 1. Создаем красивый скругленный полупрозрачный фон с ежевичной обводкой
                        GradientDrawable glassBg = new GradientDrawable();
                        glassBg.setColor(Color.parseColor("#E60A0A0A")); // Глубокий черный 90% прозрачности
                        glassBg.setCornerRadius(dp(a, 28)); // Сильное скругление углов
                        glassBg.setStroke(dp(a, 2), Color.parseColor("#FFD81B60")); // Неоновый ежевичный кант (2dp)

                        bar.setBackground(glassBg);

                        // 2. Превращаем панель в парящий остров (задаем отступы от краев экрана)
                        ViewGroup.LayoutParams lp = bar.getLayoutParams();
                        if (lp instanceof ViewGroup.MarginLayoutParams) {
                            ViewGroup.MarginLayoutParams marginLp = (ViewGroup.MarginLayoutParams) lp;
                            int sideMargin = dp(a, 20); // Отступы по бокам
                            int bottomMargin = dp(a, 16); // Отступ снизу, чтобы панель парила
                            marginLp.setMargins(sideMargin, marginLp.topMargin, sideMargin, bottomMargin);
                            bar.setLayoutParams(marginLp);
                        }
                        
                        // Добавляем внутренние отступы кнопкам для красоты
                        bar.setPadding(dp(a, 8), dp(a, 6), dp(a, 8), dp(a, 6));
                    } catch (Throwable ignored) {}
                });
            }

            // Обработка скрытия текста и значков
            for (int i = 0; i < bar.getChildCount(); i++) {
                View tab = bar.getChildAt(i);
                CharSequence dsc = tab.getContentDescription();
                if (dsc == null || !(tab instanceof ViewGroup)) continue;
                String tid = Ids.nameOf(tab);
                boolean friends = Ids.FRIENDS_TAB.contains(tid);
                boolean inbox = Ids.INBOX_TAB.contains(tid);
                processTab((ViewGroup) tab, dsc.toString(), labels,
                        (friends && friendsB) || (inbox && inboxB));
            }
        } catch (Throwable ignored) {}
    }

    private static ViewGroup findTabBar(ViewGroup root) {
        ArrayDeque<ViewGroup> q = new ArrayDeque<>();
        q.add(root);
        int scanned = 0;
        while (!q.isEmpty() && scanned < 5000) {
            ViewGroup g = q.poll();
            scanned++;
            int kids = g.getChildCount();
            int desc = 0;
            for (int i = 0; i < kids; i++) {
                View c = g.getChildAt(i);
                if (c.getContentDescription() != null) desc++;
                if (c instanceof ViewGroup) q.add((ViewGroup) c);
            }
            if (kids >= 4 && kids <= 6 && desc >= 4) return g;
        }
        return null;
    }

    private static void processTab(ViewGroup tab, String name, boolean hideLabel, boolean hideBadge) {
        for (int i = 0; i < tab.getChildCount(); i++) {
            View c = tab.getChildAt(i);
            if (c instanceof TextView) {
                CharSequence t = ((TextView) c).getText();
                String s = t == null ? "" : t.toString();
                if (s.equals(name)) {
                    c.setVisibility(hideLabel ? View.GONE : View.VISIBLE);
                } else if (!s.isEmpty() && hideBadge) {
                    c.setVisibility(View.GONE);
                }
            } else if (c instanceof ViewGroup) {
                processTab((ViewGroup) c, name, hideLabel, hideBadge);
            }
        }
    }

    private static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    private TabBar() {}
}
