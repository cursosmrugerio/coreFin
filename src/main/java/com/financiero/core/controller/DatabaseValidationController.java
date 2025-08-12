package com.financiero.core.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/database")
@Tag(name = "Utilidades", description = "Herramientas de validación y diagnóstico del sistema")
public class DatabaseValidationController {

    @Autowired
    private DataSource dataSource;

    @Operation(
        summary = "Validar Base de Datos",
        description = "Ejecuta una validación completa de la base de datos incluyendo: " +
                     "verificación de tablas, conteo de registros, estado de secuencias y datos de ejemplo. " +
                     "🔧 **Herramienta de diagnóstico** para verificar la integridad del sistema."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Validación completada (revisar campo status)")
    })
    @GetMapping("/validate")
    public Map<String, Object> validateDatabase() {
        Map<String, Object> result = new HashMap<>();
        
        try (Connection conn = dataSource.getConnection()) {
            
            // Verificar tablas
            result.put("tables", getTableInfo(conn));
            
            // Contar registros
            result.put("record_counts", getRecordCounts(conn));
            
            // Verificar secuencias
            result.put("sequences", getSequenceInfo(conn));
            
            // Mostrar datos de ejemplo
            result.put("sample_data", getSampleData(conn));
            
            result.put("status", "SUCCESS");
            result.put("message", "Database validation completed successfully");
            
        } catch (Exception e) {
            result.put("status", "ERROR");
            result.put("message", "Database validation failed: " + e.getMessage());
        }
        
        return result;
    }

    private List<Map<String, String>> getTableInfo(Connection conn) throws Exception {
        List<Map<String, String>> tables = new ArrayList<>();
        String sql = "SELECT TABLE_NAME, TABLE_TYPE FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'PUBLIC' AND TABLE_NAME LIKE 'PFIN_%' ORDER BY TABLE_NAME";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Map<String, String> table = new HashMap<>();
                table.put("name", rs.getString("TABLE_NAME"));
                table.put("type", rs.getString("TABLE_TYPE"));
                tables.add(table);
            }
        }
        return tables;
    }

    private List<Map<String, Object>> getRecordCounts(Connection conn) throws Exception {
        List<Map<String, Object>> counts = new ArrayList<>();
        
        String[] tables = {
            "PFIN_CAT_OPERACION", "PFIN_CAT_CONCEPTO", "PFIN_CAT_OPERACION_CONCEPTO",
            "PFIN_PARAMETRO", "PFIN_DIA_FESTIVO", "PFIN_DIA_LIQUIDACION",
            "PFIN_PRE_MOVIMIENTO", "PFIN_PRE_MOVIMIENTO_DET", "PFIN_SALDO",
            "PFIN_LIMITE_CREDITO", "PFIN_PLANTILLA_CONCEPTO"
        };
        
        for (String tableName : tables) {
            try {
                String sql = "SELECT COUNT(*) as count FROM " + tableName;
                try (PreparedStatement stmt = conn.prepareStatement(sql);
                     ResultSet rs = stmt.executeQuery()) {
                    
                    if (rs.next()) {
                        Map<String, Object> count = new HashMap<>();
                        count.put("table", tableName);
                        count.put("records", rs.getInt("count"));
                        counts.add(count);
                    }
                }
            } catch (Exception e) {
                Map<String, Object> count = new HashMap<>();
                count.put("table", tableName);
                count.put("records", "ERROR: " + e.getMessage());
                counts.add(count);
            }
        }
        
        return counts;
    }

    private List<Map<String, String>> getSequenceInfo(Connection conn) throws Exception {
        List<Map<String, String>> sequences = new ArrayList<>();
        String sql = "SELECT SEQUENCE_NAME, START_VALUE, INCREMENT FROM INFORMATION_SCHEMA.SEQUENCES WHERE SEQUENCE_NAME LIKE 'SQ01_%' ORDER BY SEQUENCE_NAME";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Map<String, String> seq = new HashMap<>();
                seq.put("name", rs.getString("SEQUENCE_NAME"));
                seq.put("start_value", rs.getString("START_VALUE"));
                seq.put("increment", rs.getString("INCREMENT"));
                sequences.add(seq);
            }
        }
        return sequences;
    }

    private Map<String, List<Map<String, String>>> getSampleData(Connection conn) throws Exception {
        Map<String, List<Map<String, String>>> sampleData = new HashMap<>();
        
        // Operaciones
        sampleData.put("operaciones", executeSampleQuery(conn, 
            "SELECT CVE_OPERACION, DESC_OPERACION, CVE_TIP_OPERACION FROM PFIN_CAT_OPERACION LIMIT 5",
            new String[]{"CVE_OPERACION", "DESC_OPERACION", "CVE_TIP_OPERACION"}));
        
        // Conceptos
        sampleData.put("conceptos", executeSampleQuery(conn,
            "SELECT CVE_CONCEPTO, DESC_CONCEPTO, TIPO_CONCEPTO FROM PFIN_CAT_CONCEPTO LIMIT 5",
            new String[]{"CVE_CONCEPTO", "DESC_CONCEPTO", "TIPO_CONCEPTO"}));
        
        // Pre-movimientos
        sampleData.put("pre_movimientos", executeSampleQuery(conn,
            "SELECT ID_PRE_MOVIMIENTO, ID_CUENTA, CVE_OPERACION, IMP_NETO, SIT_PRE_MOVIMIENTO FROM PFIN_PRE_MOVIMIENTO LIMIT 5",
            new String[]{"ID_PRE_MOVIMIENTO", "ID_CUENTA", "CVE_OPERACION", "IMP_NETO", "SIT_PRE_MOVIMIENTO"}));
        
        // Saldos
        sampleData.put("saldos", executeSampleQuery(conn,
            "SELECT ID_CUENTA, CVE_DIVISA, SDO_EFECTIVO, F_FOTO FROM PFIN_SALDO LIMIT 5",
            new String[]{"ID_CUENTA", "CVE_DIVISA", "SDO_EFECTIVO", "F_FOTO"}));
        
        return sampleData;
    }

    private List<Map<String, String>> executeSampleQuery(Connection conn, String sql, String[] columns) throws Exception {
        List<Map<String, String>> results = new ArrayList<>();
        
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Map<String, String> row = new HashMap<>();
                for (String column : columns) {
                    row.put(column, String.valueOf(rs.getObject(column)));
                }
                results.add(row);
            }
        }
        
        return results;
    }
}