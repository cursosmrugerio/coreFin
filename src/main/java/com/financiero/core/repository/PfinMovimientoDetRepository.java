package com.financiero.core.repository;

import com.financiero.core.entity.PfinMovimientoDet;
import com.financiero.core.entity.PfinMovimientoDetId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para detalles de movimientos definitivos (conceptos que afectan saldos).
 */
@Repository
public interface PfinMovimientoDetRepository extends JpaRepository<PfinMovimientoDet, PfinMovimientoDetId> {

    /**
     * Busca detalles por movimiento
     */
    @Query("SELECT md FROM PfinMovimientoDet md WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa AND md.idMovimiento = :idMovimiento ORDER BY md.cveConcepto")
    List<PfinMovimientoDet> findByMovimiento(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                            @Param("empresa") String cveEmpresa, 
                                            @Param("idMovimiento") Long idMovimiento);

    /**
     * Busca un detalle específico
     */
    Optional<PfinMovimientoDet> findByCveGpoEmpresaAndCveEmpresaAndIdMovimientoAndCveConcepto(
        String cveGpoEmpresa, String cveEmpresa, Long idMovimiento, String cveConcepto);

    /**
     * Busca detalles por concepto
     */
    @Query("SELECT md FROM PfinMovimientoDet md WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa AND md.cveConcepto = :concepto ORDER BY md.fAplicacion DESC")
    List<PfinMovimientoDet> findByConcepto(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                          @Param("empresa") String cveEmpresa, 
                                          @Param("concepto") String cveConcepto);

    /**
     * Busca detalles por cuenta afectada
     */
    @Query("SELECT md FROM PfinMovimientoDet md WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa AND md.idCuentaAfectada = :idCuenta ORDER BY md.fAplicacion DESC")
    List<PfinMovimientoDet> findByCuentaAfectada(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                @Param("empresa") String cveEmpresa, 
                                                @Param("idCuenta") Long idCuentaAfectada);

    /**
     * Suma total de conceptos por movimiento
     */
    @Query("SELECT COALESCE(SUM(md.impConcepto), 0) FROM PfinMovimientoDet md WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa AND md.idMovimiento = :idMovimiento")
    BigDecimal sumImportesByMovimiento(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                      @Param("empresa") String cveEmpresa, 
                                      @Param("idMovimiento") Long idMovimiento);

    /**
     * Busca detalles que incrementan saldo (importes positivos)
     */
    @Query("SELECT md FROM PfinMovimientoDet md WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa AND md.idMovimiento = :idMovimiento AND md.impConcepto > 0 ORDER BY md.impConcepto DESC")
    List<PfinMovimientoDet> findIncrementosSaldo(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                @Param("empresa") String cveEmpresa, 
                                                @Param("idMovimiento") Long idMovimiento);

    /**
     * Busca detalles que decrementan saldo (importes negativos)
     */
    @Query("SELECT md FROM PfinMovimientoDet md WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa AND md.idMovimiento = :idMovimiento AND md.impConcepto < 0 ORDER BY md.impConcepto DESC")
    List<PfinMovimientoDet> findDecrementosSaldo(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                @Param("empresa") String cveEmpresa, 
                                                @Param("idMovimiento") Long idMovimiento);

    /**
     * Busca detalles calculados automáticamente
     */
    @Query("SELECT md FROM PfinMovimientoDet md WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa AND md.idMovimiento = :idMovimiento AND md.porcentaje IS NOT NULL AND md.impBaseCalculo IS NOT NULL")
    List<PfinMovimientoDet> findCalculadosAutomaticamente(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                         @Param("empresa") String cveEmpresa, 
                                                         @Param("idMovimiento") Long idMovimiento);

    /**
     * Busca detalles por usuario aplicador
     */
    @Query("SELECT md FROM PfinMovimientoDet md WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa AND md.cveUsuarioAplicacion = :usuario ORDER BY md.fAplicacion DESC")
    List<PfinMovimientoDet> findByUsuarioAplicacion(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                   @Param("empresa") String cveEmpresa, 
                                                   @Param("usuario") String cveUsuarioAplicacion);

    /**
     * Busca detalles por fecha de aplicación
     */
    @Query("SELECT md FROM PfinMovimientoDet md WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa AND md.fAplicacion = :fecha ORDER BY md.impConcepto DESC")
    List<PfinMovimientoDet> findByFechaAplicacion(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                 @Param("empresa") String cveEmpresa, 
                                                 @Param("fecha") LocalDate fAplicacion);

    /**
     * Cuenta detalles por movimiento
     */
    @Query("SELECT COUNT(md) FROM PfinMovimientoDet md WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa AND md.idMovimiento = :idMovimiento")
    Long countByMovimiento(@Param("gpoEmpresa") String cveGpoEmpresa, 
                          @Param("empresa") String cveEmpresa, 
                          @Param("idMovimiento") Long idMovimiento);

    /**
     * Verifica si existe el detalle
     */
    boolean existsByCveGpoEmpresaAndCveEmpresaAndIdMovimientoAndCveConcepto(String cveGpoEmpresa, String cveEmpresa, Long idMovimiento, String cveConcepto);

    /**
     * Busca detalles con fetch de concepto
     */
    @Query("SELECT md FROM PfinMovimientoDet md WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa AND md.idMovimiento = :idMovimiento ORDER BY md.cveConcepto")
    List<PfinMovimientoDet> findByMovimientoWithConcepto(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                        @Param("empresa") String cveEmpresa, 
                                                        @Param("idMovimiento") Long idMovimiento);

    /**
     * Busca el detalle de capital principal
     */
    @Query("SELECT md FROM PfinMovimientoDet md WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa AND md.idMovimiento = :idMovimiento AND md.cveConcepto = 'CAPITAL'")
    Optional<PfinMovimientoDet> findCapitalPrincipal(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                    @Param("empresa") String cveEmpresa, 
                                                    @Param("idMovimiento") Long idMovimiento);

    /**
     * Busca detalles de interés
     */
    @Query("SELECT md FROM PfinMovimientoDet md WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa AND md.idMovimiento = :idMovimiento AND UPPER(md.cveConcepto) LIKE '%INTERES%'")
    List<PfinMovimientoDet> findIntereses(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                         @Param("empresa") String cveEmpresa, 
                                         @Param("idMovimiento") Long idMovimiento);

    /**
     * Busca detalles de impuestos (IVA)
     */
    @Query("SELECT md FROM PfinMovimientoDet md WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa AND md.idMovimiento = :idMovimiento AND (UPPER(md.cveConcepto) LIKE '%IVA%' OR UPPER(md.cveConcepto) LIKE '%IMPUESTO%')")
    List<PfinMovimientoDet> findImpuestos(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                         @Param("empresa") String cveEmpresa, 
                                         @Param("idMovimiento") Long idMovimiento);

    /**
     * Busca detalles con inconsistencias en saldos
     */
    @Query("SELECT md FROM PfinMovimientoDet md WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa " +
           "AND md.saldoAnterior IS NOT NULL AND md.saldoNuevo IS NOT NULL " +
           "AND ABS((md.saldoNuevo - md.saldoAnterior) - md.impConcepto) > 0.01")
    List<PfinMovimientoDet> findConInconsistenciasSaldo(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Estadísticas de impacto en saldos por concepto
     */
    @Query("SELECT md.cveConcepto, COUNT(md), SUM(md.impConcepto), AVG(md.impConcepto), " +
           "SUM(CASE WHEN md.saldoNuevo > md.saldoAnterior THEN 1 ELSE 0 END) as incrementos, " +
           "SUM(CASE WHEN md.saldoNuevo < md.saldoAnterior THEN 1 ELSE 0 END) as decrementos " +
           "FROM PfinMovimientoDet md " +
           "WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa " +
           "AND md.fAplicacion BETWEEN :fechaInicio AND :fechaFin " +
           "GROUP BY md.cveConcepto ORDER BY SUM(md.impConcepto) DESC")
    List<Object[]> getEstadisticasImpactoSaldo(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                              @Param("empresa") String cveEmpresa,
                                              @Param("fechaInicio") LocalDate fechaInicio,
                                              @Param("fechaFin") LocalDate fechaFin);

    /**
     * Histórico de una cuenta por concepto específico
     */
    @Query("SELECT md FROM PfinMovimientoDet md WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa " +
           "AND md.idCuentaAfectada = :idCuenta AND md.cveConcepto = :concepto " +
           "ORDER BY md.fAplicacion DESC, md.impConcepto DESC")
    List<PfinMovimientoDet> findHistoricoCuentaConcepto(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                       @Param("empresa") String cveEmpresa, 
                                                       @Param("idCuenta") Long idCuentaAfectada,
                                                       @Param("concepto") String cveConcepto);

    /**
     * Impacto total por cuenta y concepto en periodo
     */
    @Query("SELECT md.idCuentaAfectada, md.cveConcepto, SUM(md.impConcepto), COUNT(md) " +
           "FROM PfinMovimientoDet md " +
           "WHERE md.cveGpoEmpresa = :gpoEmpresa AND md.cveEmpresa = :empresa " +
           "AND md.fAplicacion BETWEEN :fechaInicio AND :fechaFin " +
           "GROUP BY md.idCuentaAfectada, md.cveConcepto " +
           "ORDER BY md.idCuentaAfectada, SUM(md.impConcepto) DESC")
    List<Object[]> getImpactoTotalPorCuentaYConcepto(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                    @Param("empresa") String cveEmpresa,
                                                    @Param("fechaInicio") LocalDate fechaInicio,
                                                    @Param("fechaFin") LocalDate fechaFin);
}