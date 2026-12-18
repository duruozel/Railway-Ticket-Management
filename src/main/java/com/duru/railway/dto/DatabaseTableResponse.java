package com.duru.railway.dto;

// Veritabanındaki bir tablo veya view: adı, türü (TABLE / VIEW) ve kaç kaydı olduğu
public record DatabaseTableResponse(String name, String type, long rowCount) {
}
