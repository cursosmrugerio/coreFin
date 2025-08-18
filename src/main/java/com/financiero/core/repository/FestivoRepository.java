package com.financiero.core.repository;

import com.financiero.core.entity.PfinDiaFestivo;
import com.financiero.core.entity.PfinDiaFestivoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repositorio simplificado para días festivos con nueva estructura
 */
@Repository
public interface FestivoRepository extends JpaRepository<PfinDiaFestivo, PfinDiaFestivoId> {

    /**
     * Busca todos los festivos por empresa
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa ORDER BY df.fechaFestivo")
    List<PfinDiaFestivo> findByEmpresa(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca festivos por fecha específica
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.fechaFestivo = :fecha AND df.activo = 'S'")
    List<PfinDiaFestivo> findByFecha(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                    @Param("empresa") String cveEmpresa, 
                                    @Param("fecha") LocalDate fecha);

    /**
     * Busca festivos por año
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND YEAR(df.fechaFestivo) = :anio AND df.activo = 'S' ORDER BY df.fechaFestivo")
    List<PfinDiaFestivo> findByAnio(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                   @Param("empresa") String cveEmpresa, 
                                   @Param("anio") Integer anio);

    /**
     * Busca festivos en un rango de fechas
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.fechaFestivo BETWEEN :fechaInicio AND :fechaFin AND df.activo = 'S' ORDER BY df.fechaFestivo")
    List<PfinDiaFestivo> findByRangoFechas(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                          @Param("empresa") String cveEmpresa, 
                                          @Param("fechaInicio") LocalDate fechaInicio, 
                                          @Param("fechaFin") LocalDate fechaFin);

    /**
     * Verifica si una fecha es festiva
     */
    @Query("SELECT CASE WHEN COUNT(df) > 0 THEN true ELSE false END FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.fechaFestivo = :fecha AND df.activo = 'S'")
    boolean esFechaFestiva(@Param("gpoEmpresa") String cveGpoEmpresa, 
                          @Param("empresa") String cveEmpresa, 
                          @Param("fecha") LocalDate fecha);

    /**
     * Busca festivos por país
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.cvePais = :pais AND df.activo = 'S' ORDER BY df.fechaFestivo")
    List<PfinDiaFestivo> findByPais(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                   @Param("empresa") String cveEmpresa, 
                                   @Param("pais") String cvePais);
}