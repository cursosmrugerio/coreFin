package com.financiero.core.repository;

import com.financiero.core.entity.PfinPreMovimiento;
import com.financiero.core.entity.PfinPreMovimientoId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio simplificado para pre-movimientos.
 */
@Repository
public interface PfinPreMovimientoRepository extends JpaRepository<PfinPreMovimiento, PfinPreMovimientoId> {

    /**
     * Busca un pre-movimiento por ID
     */
    Optional<PfinPreMovimiento> findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(String cveGpoEmpresa, String cveEmpresa, Long idPreMovimiento);

    /**
     * Busca pre-movimientos con conceptos (sin JOIN FETCH por ahora)
     */
    @Query("SELECT p FROM PfinPreMovimiento p WHERE p.cveGpoEmpresa = :gpoEmpresa AND p.cveEmpresa = :empresa AND p.idPreMovimiento = :idPreMovimiento")
    Optional<PfinPreMovimiento> findWithConceptos(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                 @Param("empresa") String cveEmpresa, 
                                                 @Param("idPreMovimiento") Long idPreMovimiento);

    /**
     * Lista pre-movimientos con filtros
     */
    @Query("SELECT p FROM PfinPreMovimiento p WHERE p.cveGpoEmpresa = :gpoEmpresa AND p.cveEmpresa = :empresa " +
           "AND (:estado IS NULL OR p.sitPreMovimiento = :estado) " +
           "AND (:idCuenta IS NULL OR p.idCuenta = :idCuenta) " +
           "AND (:fechaInicio IS NULL OR p.fOperacion >= :fechaInicio) " +
           "AND (:fechaFin IS NULL OR p.fOperacion <= :fechaFin) " +
           "ORDER BY p.fOperacion DESC, p.idPreMovimiento DESC")
    Page<PfinPreMovimiento> findWithFilters(@Param("gpoEmpresa") String cveGpoEmpresa,
                                           @Param("empresa") String cveEmpresa,
                                           @Param("estado") String estado,
                                           @Param("idCuenta") Long idCuenta,
                                           @Param("fechaInicio") LocalDate fechaInicio,
                                           @Param("fechaFin") LocalDate fechaFin,
                                           Pageable pageable);

    /**
     * Obtiene pre-movimientos pendientes de procesamiento
     */
    @Query("SELECT p FROM PfinPreMovimiento p WHERE p.cveGpoEmpresa = :gpoEmpresa AND p.cveEmpresa = :empresa AND p.sitPreMovimiento = 'NP' ORDER BY p.fOperacion ASC")
    List<PfinPreMovimiento> findPendientesDeProcesamientos(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                           @Param("empresa") String cveEmpresa);

    /**
     * Busca próximo ID de pre-movimiento
     */
    @Query("SELECT COALESCE(MAX(p.idPreMovimiento), 0) + 1 FROM PfinPreMovimiento p WHERE p.cveGpoEmpresa = :gpoEmpresa AND p.cveEmpresa = :empresa")
    Long findNextId(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Obtiene estadísticas por fecha
     */
    @Query("SELECT COUNT(p), COALESCE(SUM(p.impNeto), 0), p.sitPreMovimiento FROM PfinPreMovimiento p WHERE p.cveGpoEmpresa = :gpoEmpresa AND p.cveEmpresa = :empresa AND p.fOperacion BETWEEN :fechaInicio AND :fechaFin GROUP BY p.sitPreMovimiento")
    Object[] obtenerEstadisticasPorFecha(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                        @Param("empresa") String cveEmpresa, 
                                        @Param("fechaInicio") LocalDate fechaInicio, 
                                        @Param("fechaFin") LocalDate fechaFin);

    /**
     * Busca pre-movimientos no procesados
     */
    @Query("SELECT p FROM PfinPreMovimiento p WHERE p.cveGpoEmpresa = :gpoEmpresa AND p.cveEmpresa = :empresa AND p.sitPreMovimiento = 'NP' ORDER BY p.fOperacion ASC")
    List<PfinPreMovimiento> findNoProcesados(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                            @Param("empresa") String cveEmpresa);

    /**
     * Obtiene estadísticas por fecha (sobrecarga)
     */
    @Query("SELECT p FROM PfinPreMovimiento p WHERE p.cveGpoEmpresa = :gpoEmpresa AND p.cveEmpresa = :empresa AND p.fOperacion BETWEEN :fechaInicio AND :fechaFin")
    Object[] getEstadisticasPorFecha(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                    @Param("empresa") String cveEmpresa, 
                                    @Param("fechaInicio") LocalDate fechaInicio, 
                                    @Param("fechaFin") LocalDate fechaFin);

    /**
     * Cuenta por estado
     */
    @Query("SELECT COUNT(p) FROM PfinPreMovimiento p WHERE p.cveGpoEmpresa = :gpoEmpresa AND p.cveEmpresa = :empresa AND p.sitPreMovimiento = :estado")
    Long countByEstado(@Param("gpoEmpresa") String cveGpoEmpresa, 
                      @Param("empresa") String cveEmpresa, 
                      @Param("estado") String estado);

    /**
     * Suma importes por estado
     */
    @Query("SELECT COALESCE(SUM(p.impNeto), 0) FROM PfinPreMovimiento p WHERE p.cveGpoEmpresa = :gpoEmpresa AND p.cveEmpresa = :empresa AND p.sitPreMovimiento = :estado")
    java.math.BigDecimal sumImportesByEstado(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                            @Param("empresa") String cveEmpresa, 
                                            @Param("estado") String estado);

    /**
     * Busca todos los pre-movimientos por empresa
     */
    @Query("SELECT p FROM PfinPreMovimiento p WHERE p.cveGpoEmpresa = :gpoEmpresa AND p.cveEmpresa = :empresa ORDER BY p.fOperacion DESC, p.idPreMovimiento DESC")
    List<PfinPreMovimiento> findByCveGpoEmpresaAndCveEmpresa(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                            @Param("empresa") String cveEmpresa);
}