package com.example.kart_oyunu;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.appcompat.widget.AppCompatButton;

public class kart extends AppCompatButton{

    public static enum Durum{
        açık,kapalı;
    }

    public Durum mevcutDurum;
    public int resId;
    private Drawable onPlan;
    private Drawable arkaPlan;

    public kart(Context cnt, int kartId,int resimId) {
        super(cnt);
       arkaPlan=cnt.getDrawable(R.drawable.arka_plan);
        setBackground(arkaPlan);
        mevcutDurum=Durum.kapalı;
        setId(kartId);
        resId=resimId;
        if(resimId==0){
            onPlan=cnt.getDrawable(R.drawable.kart1);
        }
        if(resimId==2){
            onPlan=cnt.getDrawable(R.drawable.kart2);
        }
        if(resimId==4) {
            onPlan = cnt.getDrawable(R.drawable.kart3);
        }
        if(resimId==6){
            onPlan=cnt.getDrawable(R.drawable.kart4);
        }
        if(resimId==8){
            onPlan=cnt.getDrawable(R.drawable.kart5);
        }
        if(resimId==10){
            onPlan=cnt.getDrawable(R.drawable.kart6);
        }
        if(resimId==12){
            onPlan=cnt.getDrawable(R.drawable.kart7);
        }
        if(resimId==14){
            onPlan=cnt.getDrawable(R.drawable.kart8);
        }
        if(resimId==16){
            onPlan=cnt.getDrawable(R.drawable.kart9);
        }
        if(resimId==18){
            onPlan=cnt.getDrawable(R.drawable.kart10);
        }
        if(resimId==20){
            onPlan=cnt.getDrawable(R.drawable.kart11);
        }




    }
    public void dondur (){
        if(mevcutDurum==Durum.kapalı){
            setBackground(onPlan);
            mevcutDurum=Durum.açık;
        }else{
            setBackground(arkaPlan);
            mevcutDurum=Durum.kapalı;
        }

    }
}
