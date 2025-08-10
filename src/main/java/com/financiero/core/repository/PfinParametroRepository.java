package com.financiero.core.repository;

import com.financiero.core.entity.PfinParametro;
import com.financiero.core.entity.PfinParametroId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio simplificado para parámetros de configuración del sistema.
 */
@Repository
public interface PfinParametroRepository extends JpaRepository<PfinParametro, PfinParametroId> {

    /**
     * Busca parámetros por empresa ordenados
     */
    List<PfinParametro> findByCveGpoEmpresaAndCveEmpresaOrderByCveParametro(String cveGpoEmpresa, String cveEmpresa);

    /**
     * Busca un parámetro específico
     */
    Optional<PfinParametro> findByCveGpoEmpresaAndCveEmpresaAndCveParametro(String cveGpoEmpresa, String cveEmpresa, String cveParametro);

    /**
     * Busca parámetros por empresa
     */
    List<PfinParametro> findByCveGpoEmpresaAndCveEmpresa(String cveGpoEmpresa, String cveEmpresa);

    /**
     * Verifica si existe el parámetro
     */
    boolean existsByCveGpoEmpresaAndCveEmpresaAndCveParametro(String cveGpoEmpresa, String cveEmpresa, String cveParametro);
}