package com.digdaya.resepku.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.activity.result.ActivityResultLauncher;
import androidx.core.app.NotificationChannelCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.app.TaskStackBuilder;
import androidx.core.content.ContextCompat;

import com.digdaya.resepku.R;

/**
 * Notifikasi "resep tersimpan". Ketuk notifikasi untuk membuka resepnya.
 * Android 13+ butuh izin POST_NOTIFICATIONS yang diminta saat runtime.
 */
public final class RecipeNotifications {

    private static final String CHANNEL_ID = "recipe_saved";
    private static final String PREFS = "resepku_prefs";
    private static final String KEY_PERMISSION_ASKED = "notification_permission_asked";

    private RecipeNotifications() {
    }

    /** Minta izin notifikasi sekali saja (Android 13+). Kalau user menolak, tidak ditanya lagi. */
    static void requestPermissionOnce(Context context, ActivityResultLauncher<String> launcher) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || hasPermission(context)) return;
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (prefs.getBoolean(KEY_PERMISSION_ASKED, false)) return;
        prefs.edit().putBoolean(KEY_PERMISSION_ASKED, true).apply();
        launcher.launch(Manifest.permission.POST_NOTIFICATIONS);
    }

    /** Menampilkan notifikasi setelah resep disimpan. Diam saja kalau izin notifikasi tidak ada. */
    @SuppressLint("MissingPermission") // sudah dicek lewat canNotify()
    static void showRecipeSaved(Context context, long recipeId, String recipeName, boolean isNew) {
        if (!canNotify(context)) return;
        createChannel(context);

        // Back dari halaman resep kembali ke beranda (parentActivityName di manifest).
        Intent intent = new Intent(context, DetailActivity.class)
                .putExtra(DetailActivity.EXTRA_RECIPE_ID, recipeId);
        PendingIntent pendingIntent = TaskStackBuilder.create(context)
                .addNextIntentWithParentStack(intent)
                .getPendingIntent((int) recipeId,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String text = context.getString(R.string.notif_text, recipeName);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(ContextCompat.getColor(context, R.color.brand_primary))
                .setContentTitle(context.getString(isNew ? R.string.notif_title_new : R.string.notif_title_updated))
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        // Id notifikasi = id resep, jadi menyimpan resep yang sama cukup memperbarui notifikasinya.
        NotificationManagerCompat.from(context).notify((int) recipeId, builder.build());
    }

    /** Menghapus notifikasi resep yang sudah dihapus, supaya tidak membuka resep yang tidak ada. */
    static void cancel(Context context, long recipeId) {
        NotificationManagerCompat.from(context).cancel((int) recipeId);
    }

    private static boolean hasPermission(Context context) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    private static boolean canNotify(Context context) {
        return hasPermission(context) && NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    /** Channel wajib untuk Android 8+; aman dipanggil berkali-kali. */
    private static void createChannel(Context context) {
        NotificationManagerCompat.from(context).createNotificationChannel(
                new NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                        .setName(context.getString(R.string.notif_channel_name))
                        .setDescription(context.getString(R.string.notif_channel_description))
                        .build());
    }
}
