package com.duru.railway.presentation.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.duru.railway.business.DatabaseExplorerService;
import com.duru.railway.dto.DatabaseRowsResponse;
import com.duru.railway.dto.DatabaseTableResponse;

// Veritabanındaki tabloları ve kayıtları gösterir. /api/admin/** altında: sadece ADMIN.
@RestController
@RequestMapping("/api/admin/database")
public class DatabaseExplorerController {

    private final DatabaseExplorerService databaseExplorerService;

    public DatabaseExplorerController(DatabaseExplorerService databaseExplorerService) {
        this.databaseExplorerService = databaseExplorerService;
    }

    // Tüm tablolar ve view'lar, kayıt sayılarıyla
    @GetMapping("/tables")
    public List<DatabaseTableResponse> getTables() {
        return databaseExplorerService.getTables();
    }

    // Örnek: GET /api/admin/database/tables/users?limit=10  (password kolonu gelmez)
    @GetMapping("/tables/{tableName}")
    public DatabaseRowsResponse getRows(@PathVariable String tableName,
                                        @RequestParam(defaultValue = "20") int limit) {
        return databaseExplorerService.getRows(tableName, limit);
    }
}
