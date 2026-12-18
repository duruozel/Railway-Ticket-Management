package com.duru.railway.business.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.duru.railway.business.DatabaseExplorerService;
import com.duru.railway.business.exception.NotFoundException;
import com.duru.railway.dataaccess.DatabaseExplorerRepository;
import com.duru.railway.dataaccess.TableInfo;
import com.duru.railway.dto.DatabaseRowsResponse;
import com.duru.railway.dto.DatabaseTableResponse;

@Service
public class DatabaseExplorerServiceImpl implements DatabaseExplorerService {

    // Bu kolonlar hiçbir tabloda gösterilmez (şifreler BCrypt'li olsa bile dışarı verilmez)
    private static final List<String> HIDDEN_COLUMNS = List.of("password");

    private static final int MAX_LIMIT = 200;

    private final DatabaseExplorerRepository databaseExplorerRepository;

    public DatabaseExplorerServiceImpl(DatabaseExplorerRepository databaseExplorerRepository) {
        this.databaseExplorerRepository = databaseExplorerRepository;
    }

    @Override
    public List<DatabaseTableResponse> getTables() {
        List<DatabaseTableResponse> result = new ArrayList<>();
        for (TableInfo table : databaseExplorerRepository.findAllTables()) {
            // information_schema "BASE TABLE" der, biz sade "TABLE" gösteriyoruz
            String type = table.type().equals("VIEW") ? "VIEW" : "TABLE";
            result.add(new DatabaseTableResponse(table.name(), type, table.rowCount()));
        }
        return result;
    }

    @Override
    public DatabaseRowsResponse getRows(String tableName, int limit) {
        // Sadece gerçekten var olan tablo adlarına izin ver (SQL injection koruması)
        List<String> allColumns = databaseExplorerRepository.findColumns(tableName);
        if (allColumns.isEmpty()) {
            throw new NotFoundException("Tablo bulunamadı: " + tableName);
        }

        List<String> visibleColumns = new ArrayList<>();
        List<String> hiddenColumns = new ArrayList<>();
        for (String column : allColumns) {
            if (HIDDEN_COLUMNS.contains(column)) {
                hiddenColumns.add(column);
            } else {
                visibleColumns.add(column);
            }
        }

        int safeLimit = Math.max(1, Math.min(limit, MAX_LIMIT));
        List<Map<String, Object>> rows = databaseExplorerRepository.findRows(tableName, visibleColumns, safeLimit);

        return new DatabaseRowsResponse(tableName, visibleColumns, hiddenColumns,
                databaseExplorerRepository.countRows(tableName), rows.size(), rows);
    }
}
