package com.financiero.core.repository;

import com.financiero.core.entity.PfinLimiteCredito;
import com.financiero.core.entity.PfinLimiteCreditoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para límites de crédito por cuenta.
 */
@Repository
public interface PfinLimiteCreditoRepository extends JpaRepository<PfinLimiteCredito, PfinLimiteCreditoId> {

    /**
     * Busca límites por empresa
     */
    List<PfinLimiteCredito> findByCveGpoEmpresaAndCveEmpresa(String cveGpoEmpresa, String cveEmpresa);

    /**
     * Busca límites por cuenta
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.idCuenta = :idCuenta ORDER BY lc.cveDivisa")
    List<PfinLimiteCredito> findByCuenta(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                        @Param("empresa") String cveEmpresa, 
                                        @Param("idCuenta") Long idCuenta);

    /**
     * Busca un límite específico
     */
    Optional<PfinLimiteCredito> findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisa(
        String cveGpoEmpresa, String cveEmpresa, Long idCuenta, String cveDivisa);

    /**
     * Busca límites activos por empresa
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = 'A' ORDER BY lc.idCuenta, lc.cveDivisa")
    List<PfinLimiteCredito> findLimitesActivos(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca límites suspendidos
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = 'S' ORDER BY lc.idCuenta, lc.cveDivisa")
    List<PfinLimiteCredito> findLimitesSuspendidos(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca límites cancelados
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = 'C' ORDER BY lc.idCuenta, lc.cveDivisa")
    List<PfinLimiteCredito> findLimitesCancelados(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca límites por estado
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = :estado ORDER BY lc.idCuenta, lc.cveDivisa")
    List<PfinLimiteCredito> findByEstado(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                        @Param("empresa") String cveEmpresa, 
                                        @Param("estado") String estado);

    /**
     * Busca límites por tipo
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.tipoLimite = :tipo AND lc.estado = 'A' ORDER BY lc.limiteAutorizado DESC")
    List<PfinLimiteCredito> findByTipoLimite(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                            @Param("empresa") String cveEmpresa, 
                                            @Param("tipo") String tipoLimite);

    /**
     * Busca límites permanentes
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.tipoLimite = 'P' AND lc.estado = 'A' ORDER BY lc.limiteAutorizado DESC")
    List<PfinLimiteCredito> findLimitesPermanentes(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca límites temporales
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.tipoLimite = 'T' AND lc.estado = 'A' ORDER BY lc.fFinVigencia ASC")
    List<PfinLimiteCredito> findLimitesTemporales(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca límites vigentes
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = 'A' " +
           "AND lc.fInicioVigencia <= :fechaActual " +
           "AND (lc.fFinVigencia IS NULL OR lc.fFinVigencia >= :fechaActual) " +
           "ORDER BY lc.idCuenta, lc.cveDivisa")
    List<PfinLimiteCredito> findLimitesVigentes(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                               @Param("empresa") String cveEmpresa, 
                                               @Param("fechaActual") LocalDate fechaActual);

    /**
     * Busca límites vencidos
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa " +
           "AND lc.fFinVigencia IS NOT NULL AND lc.fFinVigencia < :fechaActual " +
           "ORDER BY lc.fFinVigencia ASC")
    List<PfinLimiteCredito> findLimitesVencidos(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                               @Param("empresa") String cveEmpresa, 
                                               @Param("fechaActual") LocalDate fechaActual);

    /**
     * Busca límites por próximos a vencer
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = 'A' " +
           "AND lc.fFinVigencia IS NOT NULL " +
           "AND lc.fFinVigencia BETWEEN :fechaActual AND :fechaLimite " +
           "ORDER BY lc.fFinVigencia ASC")
    List<PfinLimiteCredito> findProximosAVencer(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                               @Param("empresa") String cveEmpresa, 
                                               @Param("fechaActual") LocalDate fechaActual,
                                               @Param("fechaLimite") LocalDate fechaLimite);

    /**
     * Busca límites con línea temporal vigente
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = 'A' " +
           "AND lc.lineaTemporal IS NOT NULL AND lc.lineaTemporal > 0 " +
           "AND (lc.fVencimientoTemporal IS NULL OR lc.fVencimientoTemporal >= :fechaActual) " +
           "ORDER BY lc.fVencimientoTemporal ASC")
    List<PfinLimiteCredito> findConLineaTemporalVigente(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                       @Param("empresa") String cveEmpresa, 
                                                       @Param("fechaActual") LocalDate fechaActual);

    /**
     * Busca límites por rango de monto autorizado
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = 'A' " +
           "AND lc.limiteAutorizado BETWEEN :montoMin AND :montoMax " +
           "ORDER BY lc.limiteAutorizado DESC")
    List<PfinLimiteCredito> findByRangoLimite(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                             @Param("empresa") String cveEmpresa, 
                                             @Param("montoMin") BigDecimal montoMin, 
                                             @Param("montoMax") BigDecimal montoMax);

    /**
     * Busca límites con alta utilización
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = 'A' " +
           "AND lc.limiteAutorizado > 0 " +
           "AND (lc.limiteUtilizado * 100 / lc.limiteAutorizado) >= :porcentajeMinimo " +
           "ORDER BY (lc.limiteUtilizado * 100 / lc.limiteAutorizado) DESC")
    List<PfinLimiteCredito> findConAltaUtilizacion(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                  @Param("empresa") String cveEmpresa, 
                                                  @Param("porcentajeMinimo") BigDecimal porcentajeMinimo);

    /**
     * Busca límites sobreutilizados (exceden el límite)
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa " +
           "AND lc.limiteUtilizado > lc.limiteAutorizado " +
           "ORDER BY (lc.limiteUtilizado - lc.limiteAutorizado) DESC")
    List<PfinLimiteCredito> findSobreutilizados(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca límites con fondos bloqueados
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = 'A' " +
           "AND lc.limiteBloqueado > 0 " +
           "ORDER BY lc.limiteBloqueado DESC")
    List<PfinLimiteCredito> findConFondosBloqueados(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Suma total de límites autorizados por empresa
     */
    @Query("SELECT COALESCE(SUM(lc.limiteAutorizado), 0) FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = 'A'")
    BigDecimal sumLimitesAutorizados(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Suma total de límites utilizados por empresa
     */
    @Query("SELECT COALESCE(SUM(lc.limiteUtilizado), 0) FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = 'A'")
    BigDecimal sumLimitesUtilizados(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Verifica si existe el límite
     */
    boolean existsByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisa(String cveGpoEmpresa, String cveEmpresa, Long idCuenta, String cveDivisa);

    /**
     * Busca límites por divisa
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.cveDivisa = :divisa AND lc.estado = 'A' ORDER BY lc.limiteAutorizado DESC")
    List<PfinLimiteCredito> findByDivisa(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                        @Param("empresa") String cveEmpresa, 
                                        @Param("divisa") String cveDivisa);

    /**
     * Busca límites que requieren revisión
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = 'A' " +
           "AND lc.fProximaRevision IS NOT NULL AND lc.fProximaRevision <= :fechaActual " +
           "ORDER BY lc.fProximaRevision ASC")
    List<PfinLimiteCredito> findQueRequierenRevision(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                    @Param("empresa") String cveEmpresa, 
                                                    @Param("fechaActual") LocalDate fechaActual);

    /**
     * Estadísticas por tipo de límite
     */
    @Query("SELECT lc.tipoLimite, COUNT(lc), SUM(lc.limiteAutorizado), SUM(lc.limiteUtilizado), AVG(lc.limiteAutorizado) " +
           "FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = 'A' " +
           "GROUP BY lc.tipoLimite ORDER BY lc.tipoLimite")
    List<Object[]> getEstadisticasPorTipo(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Estadísticas por divisa
     */
    @Query("SELECT lc.cveDivisa, COUNT(lc), SUM(lc.limiteAutorizado), SUM(lc.limiteUtilizado) " +
           "FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = 'A' " +
           "GROUP BY lc.cveDivisa ORDER BY SUM(lc.limiteAutorizado) DESC")
    List<Object[]> getEstadisticasPorDivisa(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Resumen de utilización por cuenta
     */
    @Query("SELECT lc.idCuenta, COUNT(lc), SUM(lc.limiteAutorizado), SUM(lc.limiteUtilizado), SUM(lc.limiteDisponible) " +
           "FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = 'A' " +
           "GROUP BY lc.idCuenta ORDER BY lc.idCuenta")
    List<Object[]> getResumenUtilizacionPorCuenta(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Alertas de límites (vencidos, sobreutilizados, etc.)
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND " +
           "(lc.limiteUtilizado > lc.limiteAutorizado OR " +
           " (lc.fFinVigencia IS NOT NULL AND lc.fFinVigencia < :fechaActual) OR " +
           " (lc.fProximaRevision IS NOT NULL AND lc.fProximaRevision <= :fechaActual) OR " +
           " (lc.fVencimientoTemporal IS NOT NULL AND lc.fVencimientoTemporal < :fechaActual)) " +
           "ORDER BY lc.idCuenta")
    List<PfinLimiteCredito> findLimitesConAlerta(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                @Param("empresa") String cveEmpresa, 
                                                @Param("fechaActual") LocalDate fechaActual);

    /**
     * Top cuentas por límite autorizado
     */
    @Query("SELECT lc FROM PfinLimiteCredito lc WHERE lc.cveGpoEmpresa = :gpoEmpresa AND lc.cveEmpresa = :empresa AND lc.estado = 'A' " +
           "ORDER BY lc.limiteAutorizado DESC")
    List<PfinLimiteCredito> findTopPorLimiteAutorizado(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);
}