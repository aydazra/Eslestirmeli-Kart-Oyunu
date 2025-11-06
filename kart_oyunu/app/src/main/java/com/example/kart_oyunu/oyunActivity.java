package com.example.kart_oyunu;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.util.Log;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.Button;
import android.widget.EditText;
import androidx.gridlayout.widget.GridLayout;

import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;


public class oyunActivity extends AppCompatActivity {
    String oyuncuIsim;
    TextView bilgiTv;
    kart [] kartlar;
    GridLayout grd;
    int suankiKart;
    kart oncekiKart;
    boolean bekle;
    int zorlukSeviyesi;
    int hataHakkı;
    int kalanSure;

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("kalanSure",kalanSure);

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        if(savedInstanceState!=null){
            kalanSure=savedInstanceState.getInt("kalanSure");

            Log.d("kalanSure",String.valueOf(kalanSure));
        }
        setContentView(R.layout.activity_oyun);
        Intent in = getIntent();
        oyuncuIsim = in.getStringExtra("oyuncuIsm");
        zorlukSeviyesi=in.getIntExtra("zorlukSeviyesi",1);
        bilgiTv = findViewById(R.id.bilgiTxt);
        bilgiTv.setText(oyuncuIsim + "  hoşgeldin");
       grd=findViewById(R.id.grdLyt);
       int satirSayisi=2;
       int sütunSayısı=2;
       hataHakkı=10;
       if(zorlukSeviyesi==1){
           satirSayisi=2;
           sütunSayısı=3;
           sureBaslat(15);
       }
       if(zorlukSeviyesi==2){
           satirSayisi=3;
           sütunSayısı=4;
           hataHakkı=15;
           sureBaslat(30);
       }
       if(zorlukSeviyesi==3){
           satirSayisi=8;
           sütunSayısı=3;
           hataHakkı=25;
           sureBaslat(50);
       }
       grd.setColumnCount(sütunSayısı);
       grd.setRowCount(satirSayisi);
        int toplamSayı=satirSayisi*sütunSayısı;
        kartlar=new kart[toplamSayı];
        suankiKart=0;


        for(int i=0;i<toplamSayı;i++){
            kart krt;
            if(i%2==0)
            krt = new kart(this, i+100, i);
            else
                krt=new kart(this,i+100,i-1);
            krt.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (suankiKart == 0) {
                        krt.dondur();
                        suankiKart = krt.getId();
                    } else {
                        if(bekle==true){
                            return;
                        }
                        bekle=true;
                        oncekiKart = findViewById(suankiKart);
                        if (oncekiKart.mevcutDurum == kart.Durum.açık && krt.mevcutDurum == kart.Durum.açık) {
                            return;
                        }
                        if (krt.mevcutDurum != kart.Durum.açık) {
                            krt.dondur();

                        }
                        if (oncekiKart.resId == krt.resId) {
                            Toast.makeText(getApplicationContext(), "eşleşme bulundu", Toast.LENGTH_SHORT).show();
                            bekle=false;
                            suankiKart = 0;
                        } else {
                            hataHakkı--;
                            if(hataHakkı<0){
                               bilgiTv.setText("kaybettiniz");
                               return;
                            }
                            Handler h1=new Handler();
                            h1.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    oncekiKart.dondur();
                                    krt.dondur();
                                    suankiKart = 0;
                                    bekle=false;
                                }
                            }, 1000);

                        }

                    }
                  }

            });
            kartlar[i]=krt;

        }
        kartlarıKarıstır();
    }
    public void kartlarıKarıstır(){
        List<kart> kartDizisi=new ArrayList<kart>(Arrays.asList(kartlar));
        Collections.shuffle(kartDizisi);
        for (View v: kartDizisi) {
            grd.addView(v);
        }
    }
    public void sureBaslat(int zaman) {
        ProgressBar sureBar = findViewById(R.id.süreBar2);
        sureBar.setMax(zaman);
        sureBar.setProgress(kalanSure);
        if(kalanSure>0){
            zaman=kalanSure;
        }
        CountDownTimer timer = new CountDownTimer(zaman * 1000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int sure = (int) millisUntilFinished / 1000;
                kalanSure=sure;
                sureBar.setProgress(sure, true);
            }

            @Override
            public void onFinish() {
                Toast.makeText(getApplicationContext(), "süre doldu", Toast.LENGTH_SHORT).show();
                bilgiTv.setText("süre doldu kaybettiniz");
                bekle=true;
            }

        };
        timer.start();
    }
}





