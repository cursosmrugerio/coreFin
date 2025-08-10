package com.financiero.core.repository;

import com.financiero.core.entity.PfinSaldoHistorico;
import com.financiero.core.entity.PfinSaldoHistoricoId;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio simplificado para histórico de saldos.
 */
@Repository
public interface PfinSaldoHistoricoRepository extends JpaRepository<PfinSaldoHistorico, PfinSaldoHistoricoId> {

    /**
     * Busca histórico por cuenta y concepto
     */
    @Query("SELECT h FROM PfinSaldoHistorico h WHERE h.cveGpoEmpresa = :gpoEmpresa AND h.cveEmpresa = :empresa AND h.idCuenta = :idCuenta AND h.cveConcepto = :concepto ORDER BY h.fAplicacion DESC, h.numSecuencia DESC")
    List<PfinSaldoHistorico> findByCuentaYConcepto(@Param("gpoEmpresa") String cveGpoEmpresa,
                                                   @Param("empresa") String cveEmpresa,
                                                   @Param("idCuenta") Long idCuenta,
                                                   @Param("concepto") String cveConcepto);

    /**
     * Busca saldo en una fecha específica
     */
    @Query("SELECT h FROM PfinSaldoHistorico h WHERE h.cveGpoEmpresa = :gpoEmpresa AND h.cveEmpresa = :empresa AND h.idCuenta = :idCuenta AND h.cveConcepto = :concepto AND h.fAplicacion <= :fecha ORDER BY h.fAplicacion DESC, h.numSecuencia DESC")
    List<PfinSaldoHistorico> findSaldoEnFecha(@Param("gpoEmpresa") String cveGpoEmpresa,
                                             @Param("empresa") String cveEmpresa,
                                             @Param("idCuenta") Long idCuenta,
                                             @Param("concepto") String cveConcepto,
                                             @Param("fecha") LocalDate fecha,
                                             PageRequest pageRequest);

    /**
     * Busca primer registro histórico
     */
    @Query("SELECT h FROM PfinSaldoHistorico h WHERE h.cveGpoEmpresa = :gpoEmpresa AND h.cveEmpresa = :empresa AND h.idCuenta = :idCuenta AND h.cveConcepto = :concepto ORDER BY h.fAplicacion ASC, h.numSecuencia ASC")
    Optional<PfinSaldoHistorico> findPrimerRegistro(@Param("gpoEmpresa") String cveGpoEmpresa,
                                                    @Param("empresa") String cveEmpresa,
                                                    @Param("idCuenta") Long idCuenta,
                                                    @Param("concepto") String cveConcepto);

    /**
     * Suma movimientos por período
     */
    @Query("SELECT COALESCE(SUM(h.importeMovimiento), 0) FROM PfinSaldoHistorico h WHERE h.cveGpoEmpresa = :gpoEmpresa AND h.cveEmpresa = :empresa AND h.idCuenta = :idCuenta AND h.cveConcepto = :concepto AND h.fAplicacion BETWEEN :fechaInicio AND :fechaFin")
    BigDecimal sumMovimientosPorPeriodo(@Param("gpoEmpresa") String cveGpoEmpresa,
                                       @Param("empresa") String cveEmpresa,
                                       @Param("idCuenta") Long idCuenta,
                                       @Param("concepto") String cveConcepto,
                                       @Param("fechaInicio") LocalDate fechaInicio,
                                       @Param("fechaFin") LocalDate fechaFin);

    /**
     * Encuentra máxima secuencia
     */
    @Query("SELECT MAX(h.numSecuencia) FROM PfinSaldoHistorico h WHERE h.cveGpoEmpresa = :gpoEmpresa AND h.cveEmpresa = :empresa AND h.idCuenta = :idCuenta")
    Integer findMaxSecuencia(@Param("gpoEmpresa") String cveGpoEmpresa,
                            @Param("empresa") String cveEmpresa,
                            @Param("idCuenta") Long idCuenta);
}