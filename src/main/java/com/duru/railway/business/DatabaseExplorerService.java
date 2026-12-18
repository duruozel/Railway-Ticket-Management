package com.duru.railway.business;

import java.util.List;

import com.duru.railway.dto.DatabaseRowsResponse;
import com.duru.railway.dto.DatabaseTableResponse;

public interface DatabaseExplorerService {

    List<DatabaseTableResponse> getTables();

    DatabaseRowsResponse getRows(String tableName, int limit);
}
