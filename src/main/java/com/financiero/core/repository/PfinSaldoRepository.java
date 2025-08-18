package com.financiero.core.repository;

import com.financiero.core.entity.PfinSaldo;
import com.financiero.core.entity.PfinSaldoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio simplificado para control de saldos actuales.
 */
@Repository
public interface PfinSaldoRepository extends JpaRepository<PfinSaldo, PfinSaldoId> {

    /**
     * Busca saldos por empresa
     */
    List<PfinSaldo> findByCveGpoEmpresaAndCveEmpresa(String cveGpoEmpresa, String cveEmpresa);

    /**
     * Busca un saldo específico
     */
    Optional<PfinSaldo> findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisa(
        String cveGpoEmpresa, String cveEmpresa, Long idCuenta, String cveDivisa);

    /**
     * Busca un saldo específico con concepto
     */
    Optional<PfinSaldo> findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
        String cveGpoEmpresa, String cveEmpresa, Long idCuenta, String cveDivisa, String cveConcepto);

    /**
     * Busca saldos por cuenta
     */
    @Query("SELECT s FROM PfinSaldo s WHERE s.cveGpoEmpresa = :gpoEmpresa AND s.cveEmpresa = :empresa AND s.idCuenta = :idCuenta ORDER BY s.cveDivisa")
    List<PfinSaldo> findByCuenta(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                @Param("empresa") String cveEmpresa, 
                                @Param("idCuenta") Long idCuenta);

    /**
     * Suma total de saldos por cuenta
     */
    @Query("SELECT COALESCE(SUM(s.saldoActual), 0) FROM PfinSaldo s WHERE s.cveGpoEmpresa = :gpoEmpresa AND s.cveEmpresa = :empresa AND s.idCuenta = :idCuenta")
    BigDecimal sumSaldosByCuenta(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                @Param("empresa") String cveEmpresa, 
                                @Param("idCuenta") Long idCuenta);

    /**
     * Resumen de saldos por cuenta
     */
    @Query("SELECT s.idCuenta, COUNT(s), SUM(s.saldoActual), SUM(s.saldoBloqueado), SUM(s.saldoDisponible) FROM PfinSaldo s WHERE s.cveGpoEmpresa = :gpoEmpresa AND s.cveEmpresa = :empresa GROUP BY s.idCuenta ORDER BY s.idCuenta")
    List<Object[]> getResumenPorCuenta(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Alertas de saldos (negativos, límites excedidos, etc.)
     */
    @Query("SELECT s FROM PfinSaldo s WHERE s.cveGpoEmpresa = :gpoEmpresa AND s.cveEmpresa = :empresa AND " +
           "(s.saldoActual < 0 OR " +
           " s.saldoBloqueado > s.saldoActual) " +
           "ORDER BY s.saldoActual ASC")
    List<PfinSaldo> findSaldosConAlerta(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca saldos por cuenta (simplificado temporalmente)
     */
    @Query("SELECT s FROM PfinSaldo s WHERE s.cveGpoEmpresa = :gpoEmpresa AND s.cveEmpresa = :empresa AND s.idCuenta = :idCuenta ORDER BY s.cveDivisa")
    List<PfinSaldo> findByCuentaWithConcepto(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                            @Param("empresa") String cveEmpresa, 
                                            @Param("idCuenta") Long idCuenta);
}