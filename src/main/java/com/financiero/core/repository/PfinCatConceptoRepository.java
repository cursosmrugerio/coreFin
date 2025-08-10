package com.financiero.core.repository;

import com.financiero.core.entity.PfinCatConcepto;
import com.financiero.core.entity.PfinCatConceptoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones del catálogo de conceptos financieros.
 */
@Repository
public interface PfinCatConceptoRepository extends JpaRepository<PfinCatConcepto, PfinCatConceptoId> {

    /**
     * Busca conceptos por empresa
     */
    List<PfinCatConcepto> findByCveGpoEmpresaAndCveEmpresa(String cveGpoEmpresa, String cveEmpresa);

    /**
     * Busca conceptos activos por empresa
     */
    @Query("SELECT c FROM PfinCatConcepto c WHERE c.cveGpoEmpresa = :gpoEmpresa AND c.cveEmpresa = :empresa AND c.bActivo = 'S' ORDER BY c.descConcepto")
    List<PfinCatConcepto> findConceptosActivos(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca conceptos por tipo
     */
    @Query("SELECT c FROM PfinCatConcepto c WHERE c.cveGpoEmpresa = :gpoEmpresa AND c.cveEmpresa = :empresa AND c.tipoConcepto = :tipo AND c.bActivo = 'S'")
    List<PfinCatConcepto> findByTipoConcepto(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                            @Param("empresa") String cveEmpresa, 
                                            @Param("tipo") String tipoConcepto);

    /**
     * Busca conceptos principales
     */
    @Query("SELECT c FROM PfinCatConcepto c WHERE c.cveGpoEmpresa = :gpoEmpresa AND c.cveEmpresa = :empresa AND c.tipoConcepto = 'PRINCIPAL' AND c.bActivo = 'S'")
    List<PfinCatConcepto> findConceptosPrincipales(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca conceptos accesorios
     */
    @Query("SELECT c FROM PfinCatConcepto c WHERE c.cveGpoEmpresa = :gpoEmpresa AND c.cveEmpresa = :empresa AND c.tipoConcepto = 'ACCESORIO' AND c.bActivo = 'S'")
    List<PfinCatConcepto> findConceptosAccesorios(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca conceptos de impuesto
     */
    @Query("SELECT c FROM PfinCatConcepto c WHERE c.cveGpoEmpresa = :gpoEmpresa AND c.cveEmpresa = :empresa AND c.tipoConcepto = 'IMPUESTO' AND c.bActivo = 'S'")
    List<PfinCatConcepto> findConceptosImpuesto(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca un concepto específico
     */
    Optional<PfinCatConcepto> findByCveGpoEmpresaAndCveEmpresaAndCveConcepto(String cveGpoEmpresa, String cveEmpresa, String cveConcepto);

    /**
     * Busca conceptos por descripción (like)
     */
    @Query("SELECT c FROM PfinCatConcepto c WHERE c.cveGpoEmpresa = :gpoEmpresa AND c.cveEmpresa = :empresa AND UPPER(c.descConcepto) LIKE UPPER(CONCAT('%', :descripcion, '%')) AND c.bActivo = 'S'")
    List<PfinCatConcepto> findByDescripcionContaining(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                     @Param("empresa") String cveEmpresa, 
                                                     @Param("descripcion") String descripcion);

    /**
     * Busca conceptos por cuenta contable
     */
    @Query("SELECT c FROM PfinCatConcepto c WHERE c.cveGpoEmpresa = :gpoEmpresa AND c.cveEmpresa = :empresa AND c.bActivo = 'S'")
    List<PfinCatConcepto> findByCuentaContable(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                              @Param("empresa") String cveEmpresa);

    /**
     * Busca conceptos que afectan saldo
     */
    @Query("SELECT c FROM PfinCatConcepto c WHERE c.cveGpoEmpresa = :gpoEmpresa AND c.cveEmpresa = :empresa AND c.bActivo = 'S'")
    List<PfinCatConcepto> findConceptosQueAfectanSaldo(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca conceptos que no afectan saldo
     */
    @Query("SELECT c FROM PfinCatConcepto c WHERE c.cveGpoEmpresa = :gpoEmpresa AND c.cveEmpresa = :empresa AND c.bActivo = 'S'")
    List<PfinCatConcepto> findConceptosQueNoAfectanSaldo(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Cuenta conceptos activos por empresa
     */
    @Query("SELECT COUNT(c) FROM PfinCatConcepto c WHERE c.cveGpoEmpresa = :gpoEmpresa AND c.cveEmpresa = :empresa AND c.bActivo = 'S'")
    Long countConceptosActivos(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Verifica si existe un concepto
     */
    boolean existsByCveGpoEmpresaAndCveEmpresaAndCveConcepto(String cveGpoEmpresa, String cveEmpresa, String cveConcepto);

    /**
     * Busca conceptos configurados para cálculo automático
     */
    @Query("SELECT DISTINCT c FROM PfinCatConcepto c JOIN PfinCatOperacionConcepto oc ON " +
           "c.cveGpoEmpresa = oc.cveGpoEmpresa AND c.cveEmpresa = oc.cveEmpresa AND c.cveConcepto = oc.cveConcepto " +
           "WHERE c.cveGpoEmpresa = :gpoEmpresa AND c.cveEmpresa = :empresa AND c.bActivo = 'S'")
    List<PfinCatConcepto> findConceptosConCalculoAutomatico(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca el concepto de capital principal
     */
    @Query("SELECT c FROM PfinCatConcepto c WHERE c.cveGpoEmpresa = :gpoEmpresa AND c.cveEmpresa = :empresa AND " +
           "c.cveConcepto = 'CAPITAL' AND c.tipoConcepto = 'PRINCIPAL' AND c.bActivo = 'S'")
    Optional<PfinCatConcepto> findConceptoCapital(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca conceptos de interés
     */
    @Query("SELECT c FROM PfinCatConcepto c WHERE c.cveGpoEmpresa = :gpoEmpresa AND c.cveEmpresa = :empresa AND " +
           "UPPER(c.cveConcepto) LIKE '%INTERES%' AND c.bActivo = 'S'")
    List<PfinCatConcepto> findConceptosInteres(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca conceptos de comisión
     */
    @Query("SELECT c FROM PfinCatConcepto c WHERE c.cveGpoEmpresa = :gpoEmpresa AND c.cveEmpresa = :empresa AND " +
           "UPPER(c.cveConcepto) LIKE '%COMISION%' AND c.bActivo = 'S'")
    List<PfinCatConcepto> findConceptosComision(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);
}