package com.example.kart_oyunu;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.example.kart_oyunu.R;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.util.Log;

import java.util.Random;


public class Bildirim extends FirebaseMessagingService {

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d("FBToken", token);
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        super.onMessageReceived(message);
        Log.d("FBMesaj", message.getNotification().getBody());
        Log.d("FBMesaj", message.getNotification().getTitle());
        String icerik = message.getNotification().getBody();
        String baslik = message.getNotification().getTitle();

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationChannel kanal = new NotificationChannel("bildiri", "bildiri", NotificationManager.IMPORTANCE_HIGH);
            kanal.enableVibration(true);
            kanal.setVibrationPattern(new long[]{1000, 1000, 0, 0, 1000, 0, 1000});

            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.createNotificationChannel(kanal);
            }
        }

        Notification bildiri = new NotificationCompat.Builder(this, "bildiri")
                .setSmallIcon(R.drawable.ic_launcher_background)
                .setContentTitle(baslik)
                .setContentText(icerik)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build();


        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.notify(new Random().nextInt(), bildiri);
        }

    }
}