package com.duru.railway.dto;

import java.util.List;
import java.util.Map;

// Bir tablonun kayıtları: hangi kolonlar gösteriliyor, hangileri gizlendi, toplam/gösterilen kayıt sayısı
public record DatabaseRowsResponse(
        String table,
        List<String> columns,
        List<String> hiddenColumns,
        long totalRows,
        int shownRows,
        List<Map<String, Object>> rows) {
}
