package com.financiero.core.repository;

import com.financiero.core.entity.PfinParametro;
import com.financiero.core.entity.PfinParametroId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para parámetros de configuración del sistema.
 * Maneja especialmente el parámetro de fecha del sistema (CVE_MEDIO = 'SYSTEM')
 */
@Repository
public interface PfinParametroRepository extends JpaRepository<PfinParametro, PfinParametroId> {

    /**
     * Busca parámetros por empresa ordenados
     */
    List<PfinParametro> findByCveGpoEmpresaAndCveEmpresaOrderByCveMedio(String cveGpoEmpresa, String cveEmpresa);

    /**
     * Busca un parámetro específico
     */
    Optional<PfinParametro> findByCveGpoEmpresaAndCveEmpresaAndCveMedio(String cveGpoEmpresa, String cveEmpresa, String cveMedio);

    /**
     * Busca parámetros por empresa
     */
    List<PfinParametro> findByCveGpoEmpresaAndCveEmpresa(String cveGpoEmpresa, String cveEmpresa);

    /**
     * Busca parámetros activos por empresa
     */
    @Query("SELECT p FROM PfinParametro p WHERE p.cveGpoEmpresa = :cveGpoEmpresa " +
           "AND p.cveEmpresa = :cveEmpresa AND p.bActivo = :bActivo")
    List<PfinParametro> findByCveGpoEmpresaAndCveEmpresaAndBActivo(@Param("cveGpoEmpresa") String cveGpoEmpresa, 
                                                                   @Param("cveEmpresa") String cveEmpresa, 
                                                                   @Param("bActivo") String bActivo);

    /**
     * Verifica si existe el parámetro
     */
    boolean existsByCveGpoEmpresaAndCveEmpresaAndCveMedio(String cveGpoEmpresa, String cveEmpresa, String cveMedio);

    /**
     * Obtiene la fecha del sistema (parámetro SYSTEM)
     */
    @Query("SELECT p.fMedio FROM PfinParametro p WHERE p.cveGpoEmpresa = :cveGpoEmpresa " +
           "AND p.cveEmpresa = :cveEmpresa AND p.cveMedio = 'SYSTEM' AND p.bActivo = 'S'")
    Optional<LocalDate> findFechaSistema(@Param("cveGpoEmpresa") String cveGpoEmpresa, 
                                        @Param("cveEmpresa") String cveEmpresa);

    /**
     * Obtiene el parámetro de fecha del sistema
     */
    @Query("SELECT p FROM PfinParametro p WHERE p.cveGpoEmpresa = :cveGpoEmpresa " +
           "AND p.cveEmpresa = :cveEmpresa AND p.cveMedio = 'SYSTEM' AND p.bActivo = 'S'")
    Optional<PfinParametro> findParametroFechaSistema(@Param("cveGpoEmpresa") String cveGpoEmpresa,
                                                     @Param("cveEmpresa") String cveEmpresa);

    /**
     * Busca parámetros por tipo (texto, fecha, número)
     */
    @Query("SELECT p FROM PfinParametro p WHERE p.cveGpoEmpresa = :cveGpoEmpresa " +
           "AND p.cveEmpresa = :cveEmpresa AND p.bActivo = 'S' " +
           "AND (:tipoValor = 'FECHA' AND p.fMedio IS NOT NULL " +
           "OR :tipoValor = 'TEXTO' AND p.txMedio IS NOT NULL " +
           "OR :tipoValor = 'NUMERO' AND p.numMedio IS NOT NULL)")
    List<PfinParametro> findByTipoValor(@Param("cveGpoEmpresa") String cveGpoEmpresa,
                                       @Param("cveEmpresa") String cveEmpresa,
                                       @Param("tipoValor") String tipoValor);
}