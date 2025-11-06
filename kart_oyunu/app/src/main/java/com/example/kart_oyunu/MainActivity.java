package com.example.kart_oyunu;

import static android.content.ContentValues.TAG;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import okhttp3.RequestBody;
import okhttp3.MediaType;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import android.app.DownloadManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.GridLayout;
import android.Manifest;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;

import java.io.IOException;

public class MainActivity extends AppCompatActivity {
    dbHelper oyundb;
    int zorlukSeviye = 0;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    Log.d("FBMesaj", "izin verilmiş durumda ");
                } else {
                    Toast.makeText(this, "bildirim izni vermelisiniz", Toast.LENGTH_LONG).show();
                }
            });

    public int zorlukSeviyesi;
    TextView bilgiTxtv;

    @Override

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        oyundb = new dbHelper(this);
        zorlukSeviye = oyundb.zorlukSeviyesiOku();
        bilgiTxtv = findViewById(R.id.bilgiTv);

        Cursor cr = oyundb.ayarlarOku();
        for (int i = 0; i < cr.getCount(); i++) {
            cr.moveToNext();
            Toast.makeText(this, "ayar", Toast.LENGTH_SHORT).show();
        }
        askNotificationPermission();

        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(new OnCompleteListener<String>() {
                    @Override
                    public void onComplete(@NonNull Task<String> task) {
                        if (!task.isSuccessful()) {
                            Log.w("FBMesaj", "Fetching FCM registration token failed", task.getException());
                            return;
                        }

                        // Get new FCM registration token
                        String token = task.getResult();

                        // Log and toast
                        Log.d("FBMesaj", token);

                    }
                });

        zorlukSeviyesi = 0;
        Button oynabutton = findViewById(R.id.oyunaBaslabutton);
        EditText isimtxt = findViewById(R.id.isimeditText2);
        isimtxt.setText(oyundb.isimOku());
        oynabutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (zorlukSeviyesi == 0) {
                    Toast.makeText(getApplicationContext(), "ZORLUK SEVİYESİ SEÇİNİZ", Toast.LENGTH_SHORT).show();
                    return;
                }

                String oyuncuIsim = isimtxt.getText().toString();
                if (oyuncuIsim.length() > 3) {
                    oyundb.isimKaydet(oyuncuIsim);
                } else {
                    Toast.makeText(MainActivity.this, "oyuncu ismi 3 karakterden az olamaz", Toast.LENGTH_SHORT).show();
                    return;
                }

                httpPost();
               /* Intent actInt = new Intent(MainActivity.this, oyunActivity.class);
                actInt.putExtra("oyuncuIsm", oyuncuIsim);
                actInt.putExtra("zorlukSeviyesi", zorlukSeviyesi);
                startActivity(actInt);*/
            }
        });
        Button kolay = findViewById(R.id.KOLAY);
        kolay.setBackgroundColor(Color.CYAN);
        Button orta = findViewById(R.id.ORTA);
        orta.setBackgroundColor(Color.CYAN);
        Button zor = findViewById(R.id.ZOR);
        zor.setBackgroundColor(Color.CYAN);
        kolay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                zorlukSeviyesi = 1;
                v.setBackgroundColor(Color.BLUE);
                orta.setBackgroundColor(Color.CYAN);
                zor.setBackgroundColor(Color.CYAN);
                oyundb.zorlukSeviyesiKaydet(1);
            }
        });
        orta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                zorlukSeviyesi = 2;
                v.setBackgroundColor(Color.BLUE);
                kolay.setBackgroundColor(Color.CYAN);
                zor.setBackgroundColor(Color.CYAN);
                oyundb.zorlukSeviyesiKaydet(2);
            }
        });
        zor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                zorlukSeviyesi = 3;
                v.setBackgroundColor(Color.BLUE);
                orta.setBackgroundColor(Color.CYAN);
                kolay.setBackgroundColor(Color.CYAN);
                oyundb.zorlukSeviyesiKaydet(13);
            }
        });
        if (zorlukSeviye == 1) {
            kolay.performClick();
        }
        if (zorlukSeviye == 2) {
            orta.performClick();
        }
        if (zorlukSeviye == 3) {
            zor.performClick();
        }


    }

    private void askNotificationPermission() {
        // This is only necessary for API level >= 33 (TIRAMISU)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED) {
                // FCM SDK (and your app) can post notifications.
            } else if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {

            } else {

                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    public void kullaniciOku() {
        OkHttpClient istemci = new OkHttpClient();
        Request req = new Request.Builder().url("https://dbs.atauni.edu.tr/yazilim.php").build();
        istemci.newCall(req).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                Log.d("hata", "istek başarısız");
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                String cevap = response.body().string();
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        bilgiTxtv.setText(cevap);
                    }
                });
            }
        });
    }

    public void httpPost() {
        OkHttpClient istemci = new OkHttpClient();
        String content = "{\"name\":\"test\"}"; // JSON içeriği
        RequestBody govde = RequestBody.create(content, MediaType.get("application/json")); // OkHttp 4.x yöntemiyle düzeltildi
        Request istek = new Request.Builder()
                .url("https://dbs.atauni.edu.tr/yazilim.php")
                .post(govde) // post metodunu doğru kullanma
                .build();

        istemci.newCall(istek).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                Log.d("hata", "istek başarısız");
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                String cevap = response.body().string();
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        bilgiTxtv.setText(cevap);
                    }
                });
            }
        });
    }
}
