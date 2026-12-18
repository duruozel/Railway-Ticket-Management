package com.duru.railway.dataaccess;

// Veritabanındaki bir tablo veya view: adı, türü (BASE TABLE / VIEW) ve kayıt sayısı
public record TableInfo(String name, String type, long rowCount) {
}
