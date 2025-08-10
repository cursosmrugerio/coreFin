package com.financiero.core.repository;

import com.financiero.core.entity.PfinPreMovimientoDet;
import com.financiero.core.entity.PfinPreMovimientoDetId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para detalles de pre-movimientos (conceptos).
 */
@Repository
public interface PfinPreMovimientoDetRepository extends JpaRepository<PfinPreMovimientoDet, PfinPreMovimientoDetId> {

    /**
     * Busca detalles por pre-movimiento
     */
    @Query("SELECT pmd FROM PfinPreMovimientoDet pmd WHERE pmd.cveGpoEmpresa = :gpoEmpresa AND pmd.cveEmpresa = :empresa AND pmd.idPreMovimiento = :idPreMovimiento ORDER BY pmd.cveConcepto")
    List<PfinPreMovimientoDet> findByPreMovimiento(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                   @Param("empresa") String cveEmpresa, 
                                                   @Param("idPreMovimiento") Long idPreMovimiento);

    /**
     * Busca un detalle específico
     */
    Optional<PfinPreMovimientoDet> findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimientoAndCveConcepto(
        String cveGpoEmpresa, String cveEmpresa, Long idPreMovimiento, String cveConcepto);

    /**
     * Busca detalles por concepto
     */
    @Query("SELECT pmd FROM PfinPreMovimientoDet pmd WHERE pmd.cveGpoEmpresa = :gpoEmpresa AND pmd.cveEmpresa = :empresa AND pmd.cveConcepto = :concepto ORDER BY pmd.fCreacion DESC")
    List<PfinPreMovimientoDet> findByConcepto(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                             @Param("empresa") String cveEmpresa, 
                                             @Param("concepto") String cveConcepto);

    /**
     * Suma total de conceptos por pre-movimiento
     */
    @Query("SELECT COALESCE(SUM(pmd.impConcepto), 0) FROM PfinPreMovimientoDet pmd WHERE pmd.cveGpoEmpresa = :gpoEmpresa AND pmd.cveEmpresa = :empresa AND pmd.idPreMovimiento = :idPreMovimiento")
    BigDecimal sumImportesByPreMovimiento(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                         @Param("empresa") String cveEmpresa, 
                                         @Param("idPreMovimiento") Long idPreMovimiento);

    /**
     * Busca detalles con cargos (importes positivos)
     */
    @Query("SELECT pmd FROM PfinPreMovimientoDet pmd WHERE pmd.cveGpoEmpresa = :gpoEmpresa AND pmd.cveEmpresa = :empresa AND pmd.idPreMovimiento = :idPreMovimiento AND pmd.impConcepto > 0 ORDER BY pmd.impConcepto DESC")
    List<PfinPreMovimientoDet> findCargos(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                         @Param("empresa") String cveEmpresa, 
                                         @Param("idPreMovimiento") Long idPreMovimiento);

    /**
     * Busca detalles con abonos (importes negativos)
     */
    @Query("SELECT pmd FROM PfinPreMovimientoDet pmd WHERE pmd.cveGpoEmpresa = :gpoEmpresa AND pmd.cveEmpresa = :empresa AND pmd.idPreMovimiento = :idPreMovimiento AND pmd.impConcepto < 0 ORDER BY pmd.impConcepto ASC")
    List<PfinPreMovimientoDet> findAbonos(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                         @Param("empresa") String cveEmpresa, 
                                         @Param("idPreMovimiento") Long idPreMovimiento);

    /**
     * Busca detalles calculados automáticamente
     */
    @Query("SELECT pmd FROM PfinPreMovimientoDet pmd WHERE pmd.cveGpoEmpresa = :gpoEmpresa AND pmd.cveEmpresa = :empresa AND pmd.idPreMovimiento = :idPreMovimiento AND pmd.porcentaje IS NOT NULL AND pmd.impBaseCalculo IS NOT NULL")
    List<PfinPreMovimientoDet> findCalculadosAutomaticamente(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                            @Param("empresa") String cveEmpresa, 
                                                            @Param("idPreMovimiento") Long idPreMovimiento);

    /**
     * Busca detalles por usuario creador
     */
    @Query("SELECT pmd FROM PfinPreMovimientoDet pmd WHERE pmd.cveGpoEmpresa = :gpoEmpresa AND pmd.cveEmpresa = :empresa AND pmd.cveUsuarioCreacion = :usuario ORDER BY pmd.fCreacion DESC")
    List<PfinPreMovimientoDet> findByUsuarioCreador(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                   @Param("empresa") String cveEmpresa, 
                                                   @Param("usuario") String cveUsuarioCreacion);

    /**
     * Cuenta detalles por pre-movimiento
     */
    @Query("SELECT COUNT(pmd) FROM PfinPreMovimientoDet pmd WHERE pmd.cveGpoEmpresa = :gpoEmpresa AND pmd.cveEmpresa = :empresa AND pmd.idPreMovimiento = :idPreMovimiento")
    Long countByPreMovimiento(@Param("gpoEmpresa") String cveGpoEmpresa, 
                             @Param("empresa") String cveEmpresa, 
                             @Param("idPreMovimiento") Long idPreMovimiento);

    /**
     * Verifica si existe el detalle
     */
    boolean existsByCveGpoEmpresaAndCveEmpresaAndIdPreMovimientoAndCveConcepto(String cveGpoEmpresa, String cveEmpresa, Long idPreMovimiento, String cveConcepto);

    /**
     * Busca detalles con concepto (sin JOIN FETCH por ahora)
     */
    @Query("SELECT pmd FROM PfinPreMovimientoDet pmd WHERE pmd.cveGpoEmpresa = :gpoEmpresa AND pmd.cveEmpresa = :empresa AND pmd.idPreMovimiento = :idPreMovimiento ORDER BY pmd.cveConcepto")
    List<PfinPreMovimientoDet> findByPreMovimientoWithConcepto(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                              @Param("empresa") String cveEmpresa, 
                                                              @Param("idPreMovimiento") Long idPreMovimiento);

    /**
     * Busca el detalle de capital principal
     */
    @Query("SELECT pmd FROM PfinPreMovimientoDet pmd WHERE pmd.cveGpoEmpresa = :gpoEmpresa AND pmd.cveEmpresa = :empresa AND pmd.idPreMovimiento = :idPreMovimiento AND pmd.cveConcepto = 'CAPITAL'")
    Optional<PfinPreMovimientoDet> findCapitalPrincipal(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                       @Param("empresa") String cveEmpresa, 
                                                       @Param("idPreMovimiento") Long idPreMovimiento);

    /**
     * Busca detalles de interés
     */
    @Query("SELECT pmd FROM PfinPreMovimientoDet pmd WHERE pmd.cveGpoEmpresa = :gpoEmpresa AND pmd.cveEmpresa = :empresa AND pmd.idPreMovimiento = :idPreMovimiento AND UPPER(pmd.cveConcepto) LIKE '%INTERES%'")
    List<PfinPreMovimientoDet> findIntereses(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                            @Param("empresa") String cveEmpresa, 
                                            @Param("idPreMovimiento") Long idPreMovimiento);

    /**
     * Busca detalles de impuestos (IVA)
     */
    @Query("SELECT pmd FROM PfinPreMovimientoDet pmd WHERE pmd.cveGpoEmpresa = :gpoEmpresa AND pmd.cveEmpresa = :empresa AND pmd.idPreMovimiento = :idPreMovimiento AND (UPPER(pmd.cveConcepto) LIKE '%IVA%' OR UPPER(pmd.cveConcepto) LIKE '%IMPUESTO%')")
    List<PfinPreMovimientoDet> findImpuestos(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                            @Param("empresa") String cveEmpresa, 
                                            @Param("idPreMovimiento") Long idPreMovimiento);

    /**
     * Estadísticas de conceptos más utilizados
     */
    @Query("SELECT pmd.cveConcepto, COUNT(pmd), SUM(pmd.impConcepto), AVG(pmd.impConcepto) FROM PfinPreMovimientoDet pmd " +
           "WHERE pmd.cveGpoEmpresa = :gpoEmpresa AND pmd.cveEmpresa = :empresa " +
           "GROUP BY pmd.cveConcepto ORDER BY COUNT(pmd) DESC")
    List<Object[]> getEstadisticasConceptos(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Elimina todos los detalles de un pre-movimiento
     */
    @Query("DELETE FROM PfinPreMovimientoDet pmd WHERE pmd.cveGpoEmpresa = :gpoEmpresa AND pmd.cveEmpresa = :empresa AND pmd.idPreMovimiento = :idPreMovimiento")
    void deleteByPreMovimiento(@Param("gpoEmpresa") String cveGpoEmpresa, 
                              @Param("empresa") String cveEmpresa, 
                              @Param("idPreMovimiento") Long idPreMovimiento);
}