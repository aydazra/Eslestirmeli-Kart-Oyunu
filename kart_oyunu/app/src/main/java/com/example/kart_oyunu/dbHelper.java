package com.example.kart_oyunu;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class dbHelper extends SQLiteOpenHelper {

    public static  String DB_NAME = "oyun_db";
    public static int versiyon = 3;
    public dbHelper(Context cntx){
        super (cntx,DB_NAME,null,versiyon);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE ayarlar (ID INTEGER PRIMARY KEY AUTOINCREMENT,name STRING , value STRING)");
        db.execSQL("CREATE TABLE skorlar (ID INTEGER PRIMARY KEY AUTOINCREMENT,username STRING , value INT)");
        db.execSQL("INSERT INTO ayarlar (name,value) VALUES('isim','Oyuncu')");
        db.execSQL("INSERT INTO ayarlar(name,value) VALUES('zorlukSeviyesi','2')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if(oldVersion==2 && newVersion==3){
            db.execSQL("INSERT INTO ayarlar (name,value) VALUES('zorlukSeviyesi', '2')");
        }

    }

    public String isimOku(){
        SQLiteDatabase db = getReadableDatabase();
        String sorgu = "SELECT id,name,value FROM ayarlar WHERE name='isim'";
        Cursor crs = db.rawQuery(sorgu, null);
        crs.moveToFirst();
        return crs.getString(2);
    }

    public void isimKaydet(String oyuncuIsim){
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("UPDATE ayarlar SET value=' "+oyuncuIsim+"' WHERE name = 'isim'");
    }
    public int zorlukSeviyesiOku(){
        SQLiteDatabase db= getWritableDatabase();
        Cursor crs = db.rawQuery("SELECT value FROM ayarlar WHERE name='zorlukSeviyesi'",null);
        crs.moveToFirst();
        return crs.getInt(0);
    }
    public void zorlukSeviyesiKaydet(int seviye){
        SQLiteDatabase db = getWritableDatabase();
        String svy = String.valueOf(seviye);
        db.execSQL("UPDATE ayarlar SET value ='"+svy+"'WHERE name='zorlukSeviyesi'");
    }

    public Cursor ayarlarOku(){
        SQLiteDatabase db = getReadableDatabase();
        Cursor crs = db.rawQuery("SELECT * FROM ayarlar",null);
        return crs;
    }
}
