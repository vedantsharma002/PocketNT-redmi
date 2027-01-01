package com.pocketnt.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

/**
 * Asks for a star on GitHub: with a card in the menu, then, once that was closed, with the last line of the menu's other page, and no more
 * once the user has given one. Nothing of it comes by itself, except the question after the way to GitHub.
 */
final class Star {
    private static final String PAGE = "https://github.com/vedantsharma002/PocketNT-redmi";
    private static final int STARTS = 3;  // who sees the card has had the desktop this often

    private static boolean went;  // to GitHub, and is not back yet

    private Star() { }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences("app", Context.MODE_PRIVATE);
    }

    static void countStart(Context ctx) {
        int n = prefs(ctx).getInt("desktops seen", 0);
        if (n < STARTS) prefs(ctx).edit().putInt("desktops seen", n + 1).apply();
    }

    static boolean given(Context ctx) {
        return prefs(ctx).getBoolean("star given", false);
    }

    static boolean asLine(Context ctx) {
        return !given(ctx) && prefs(ctx).getBoolean("star card closed", false);
    }

    static boolean asCard(Context ctx) {
        return !given(ctx) && !asLine(ctx) && prefs(ctx).getInt("desktops seen", 0) >= STARTS;
    }

    static void closeCard(Context ctx) {
        prefs(ctx).edit().putBoolean("star card closed", true).apply();
    }

    static void give(Activity a) {
        if (!Help.open(a, PAGE)) return;
        closeCard(a);
        went = true;
    }

    static void thank(Context ctx) {
        prefs(ctx).edit().putBoolean("star given", true).apply();
        Toast.makeText(ctx, R.string.star_thanks, Toast.LENGTH_LONG).show();
    }

    /** Back from GitHub. The app cannot see there whether a star was given, so it asks. */
    static void back(Activity a, Runnable changed) {
        if (!went) return;
        went = false;
        new AlertDialog.Builder(a).setTitle(R.string.star_asked)
                .setPositiveButton(R.string.star_given, (d, w) -> {
                    thank(a);
                    changed.run();
                })
                .setNegativeButton(R.string.star_not_yet, null).show();
    }
}
