package com.financiero.core.repository;

import com.financiero.core.entity.PfinCatOperacion;
import com.financiero.core.entity.PfinCatOperacionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones del catálogo de operaciones financieras.
 */
@Repository
public interface PfinCatOperacionRepository extends JpaRepository<PfinCatOperacion, PfinCatOperacionId> {

    /**
     * Busca operaciones por empresa
     */
    List<PfinCatOperacion> findByCveGpoEmpresaAndCveEmpresa(String cveGpoEmpresa, String cveEmpresa);

    /**
     * Busca operaciones activas por empresa
     */
    @Query("SELECT o FROM PfinCatOperacion o WHERE o.cveGpoEmpresa = :gpoEmpresa AND o.cveEmpresa = :empresa AND o.bActivo = 'S' ORDER BY o.descOperacion")
    List<PfinCatOperacion> findOperacionesActivas(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca operaciones por tipo
     */
    @Query("SELECT o FROM PfinCatOperacion o WHERE o.cveGpoEmpresa = :gpoEmpresa AND o.cveEmpresa = :empresa AND o.cveTipOperacion = :tipo AND o.bActivo = 'S'")
    List<PfinCatOperacion> findByTipoOperacion(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                               @Param("empresa") String cveEmpresa, 
                                               @Param("tipo") String tipoOperacion);

    /**
     * Busca operaciones de ingreso
     */
    @Query("SELECT o FROM PfinCatOperacion o WHERE o.cveGpoEmpresa = :gpoEmpresa AND o.cveEmpresa = :empresa AND o.cveTipOperacion = 'I' AND o.bActivo = 'S'")
    List<PfinCatOperacion> findOperacionesIngreso(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca operaciones de débito
     */
    @Query("SELECT o FROM PfinCatOperacion o WHERE o.cveGpoEmpresa = :gpoEmpresa AND o.cveEmpresa = :empresa AND o.cveTipOperacion = 'D' AND o.bActivo = 'S'")
    List<PfinCatOperacion> findOperacionesDebito(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca operaciones que no afectan saldo
     */
    @Query("SELECT o FROM PfinCatOperacion o WHERE o.cveGpoEmpresa = :gpoEmpresa AND o.cveEmpresa = :empresa AND o.cveTipOperacion = 'N' AND o.bActivo = 'S'")
    List<PfinCatOperacion> findOperacionesNoAfectaSaldo(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca una operación específica
     */
    Optional<PfinCatOperacion> findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(String cveGpoEmpresa, String cveEmpresa, String cveOperacion);

    /**
     * Busca operaciones por descripción (like)
     */
    @Query("SELECT o FROM PfinCatOperacion o WHERE o.cveGpoEmpresa = :gpoEmpresa AND o.cveEmpresa = :empresa AND UPPER(o.descOperacion) LIKE UPPER(CONCAT('%', :descripcion, '%')) AND o.bActivo = 'S'")
    List<PfinCatOperacion> findByDescripcionContaining(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                      @Param("empresa") String cveEmpresa, 
                                                      @Param("descripcion") String descripcion);

    /**
     * Cuenta operaciones activas por empresa
     */
    @Query("SELECT COUNT(o) FROM PfinCatOperacion o WHERE o.cveGpoEmpresa = :gpoEmpresa AND o.cveEmpresa = :empresa AND o.bActivo = 'S'")
    Long countOperacionesActivas(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Verifica si existe una operación
     */
    boolean existsByCveGpoEmpresaAndCveEmpresaAndCveOperacion(String cveGpoEmpresa, String cveEmpresa, String cveOperacion);

    /**
     * Busca operaciones por categoría
     */
    @Query("SELECT o FROM PfinCatOperacion o WHERE o.cveGpoEmpresa = :gpoEmpresa AND o.cveEmpresa = :empresa AND o.bActivo = 'S'")
    List<PfinCatOperacion> findByCategoria(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                          @Param("empresa") String cveEmpresa);

    /**
     * Busca operaciones que requieren autorización
     */
    @Query("SELECT o FROM PfinCatOperacion o WHERE o.cveGpoEmpresa = :gpoEmpresa AND o.cveEmpresa = :empresa AND o.bActivo = 'S'")
    List<PfinCatOperacion> findOperacionesQueRequierenAutorizacion(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca operaciones configuradas para generar conceptos automáticamente
     */
    @Query("SELECT DISTINCT o FROM PfinCatOperacion o JOIN PfinCatOperacionConcepto oc ON " +
           "o.cveGpoEmpresa = oc.cveGpoEmpresa AND o.cveEmpresa = oc.cveEmpresa AND o.cveOperacion = oc.cveOperacion " +
           "WHERE o.cveGpoEmpresa = :gpoEmpresa AND o.cveEmpresa = :empresa AND o.bActivo = 'S'")
    List<PfinCatOperacion> findOperacionesConConceptosAutomaticos(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);
}