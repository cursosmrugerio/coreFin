package com.financiero.core.repository;

import com.financiero.core.entity.PfinCatOperacionConcepto;
import com.financiero.core.entity.PfinCatOperacionConceptoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Minimal repositorio para configuración de conceptos automáticos por operación.
 * Solo incluye métodos básicos sin consultas complejas.
 */
@Repository
public interface PfinCatOperacionConceptoRepositoryMinimal extends JpaRepository<PfinCatOperacionConcepto, PfinCatOperacionConceptoId> {

    /**
     * Busca configuraciones por operación usando método derivado de Spring Data
     */
    List<PfinCatOperacionConcepto> findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
        String cveGpoEmpresa, String cveEmpresa, String cveOperacion);

    /**
     * Busca configuraciones por concepto usando método derivado
     */
    List<PfinCatOperacionConcepto> findByCveGpoEmpresaAndCveEmpresaAndCveConcepto(
        String cveGpoEmpresa, String cveEmpresa, String cveConcepto);

    /**
     * Busca una configuración específica
     */
    Optional<PfinCatOperacionConcepto> findByCveGpoEmpresaAndCveEmpresaAndCveOperacionAndCveConcepto(
        String cveGpoEmpresa, String cveEmpresa, String cveOperacion, String cveConcepto);

    /**
     * Verifica si existe la configuración
     */
    boolean existsByCveGpoEmpresaAndCveEmpresaAndCveOperacionAndCveConcepto(
        String cveGpoEmpresa, String cveEmpresa, String cveOperacion, String cveConcepto);
}