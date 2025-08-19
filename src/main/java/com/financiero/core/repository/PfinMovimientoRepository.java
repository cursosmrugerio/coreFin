package com.financiero.core.repository;

import com.financiero.core.entity.PfinMovimiento;
import com.financiero.core.entity.PfinMovimientoId;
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
 * Repositorio simplificado para movimientos definitivos.
 */
@Repository
public interface PfinMovimientoRepository extends JpaRepository<PfinMovimiento, PfinMovimientoId> {

    /**
     * Busca un movimiento por ID
     */
    Optional<PfinMovimiento> findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(String cveGpoEmpresa, String cveEmpresa, Long idMovimiento);

    /**
     * Busca movimientos con conceptos (sin JOIN FETCH por ahora)
     */
    @Query("SELECT m FROM PfinMovimiento m WHERE m.cveGpoEmpresa = :gpoEmpresa AND m.cveEmpresa = :empresa AND m.idMovimiento = :idMovimiento")
    Optional<PfinMovimiento> findWithConceptos(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                              @Param("empresa") String cveEmpresa, 
                                              @Param("idMovimiento") Long idMovimiento);

    /**
     * Busca movimientos con filtros
     */
    @Query("SELECT m FROM PfinMovimiento m WHERE m.cveGpoEmpresa = :gpoEmpresa AND m.cveEmpresa = :empresa " +
           "AND (:estado IS NULL OR m.sitMovimiento = :estado) " +
           "AND (:idCuenta IS NULL OR m.idCuenta = :idCuenta) " +
           "AND (:fechaInicio IS NULL OR m.fOperacion >= :fechaInicio) " +
           "AND (:fechaFin IS NULL OR m.fOperacion <= :fechaFin) " +
           "ORDER BY m.fOperacion DESC, m.idMovimiento DESC")
    Page<PfinMovimiento> findWithFilters(@Param("gpoEmpresa") String cveGpoEmpresa,
                                        @Param("empresa") String cveEmpresa,
                                        @Param("estado") String estado,
                                        @Param("idCuenta") Long idCuenta,
                                        @Param("fechaInicio") LocalDate fechaInicio,
                                        @Param("fechaFin") LocalDate fechaFin,
                                        Pageable pageable);

    /**
     * Busca movimientos por cuenta
     */
    @Query("SELECT m FROM PfinMovimiento m WHERE m.cveGpoEmpresa = :gpoEmpresa AND m.cveEmpresa = :empresa AND m.idCuenta = :idCuenta ORDER BY m.fOperacion DESC")
    List<PfinMovimiento> findByCuenta(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                     @Param("empresa") String cveEmpresa, 
                                     @Param("idCuenta") Long idCuenta);

    /**
     * Busca próximo ID de movimiento
     */
    @Query("SELECT COALESCE(MAX(m.idMovimiento), 0) + 1 FROM PfinMovimiento m WHERE m.cveGpoEmpresa = :gpoEmpresa AND m.cveEmpresa = :empresa")
    Long findNextId(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Obtiene estadísticas por fecha
     */
    @Query("SELECT COUNT(m), COALESCE(SUM(m.impNeto), 0) FROM PfinMovimiento m WHERE m.cveGpoEmpresa = :gpoEmpresa AND m.cveEmpresa = :empresa AND m.fOperacion BETWEEN :fechaInicio AND :fechaFin")
    Object[] getEstadisticasPorFecha(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                    @Param("empresa") String cveEmpresa, 
                                    @Param("fechaInicio") LocalDate fechaInicio, 
                                    @Param("fechaFin") LocalDate fechaFin);

    /**
     * Cuenta movimientos por estado
     */
    @Query("SELECT COUNT(m) FROM PfinMovimiento m WHERE m.cveGpoEmpresa = :gpoEmpresa AND m.cveEmpresa = :empresa AND m.sitMovimiento = :estado")
    Long countByEstado(@Param("gpoEmpresa") String cveGpoEmpresa, 
                      @Param("empresa") String cveEmpresa, 
                      @Param("estado") String estado);

    /**
     * Suma importes por estado
     */
    @Query("SELECT COALESCE(SUM(m.impNeto), 0) FROM PfinMovimiento m WHERE m.cveGpoEmpresa = :gpoEmpresa AND m.cveEmpresa = :empresa AND m.sitMovimiento = :estado")
    java.math.BigDecimal sumImportesByEstado(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                            @Param("empresa") String cveEmpresa, 
                                            @Param("estado") String estado);

    /**
     * Busca todos los movimientos por empresa
     */
    @Query("SELECT m FROM PfinMovimiento m WHERE m.cveGpoEmpresa = :gpoEmpresa AND m.cveEmpresa = :empresa ORDER BY m.fOperacion DESC, m.idMovimiento DESC")
    List<PfinMovimiento> findByCveGpoEmpresaAndCveEmpresa(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                         @Param("empresa") String cveEmpresa);
}