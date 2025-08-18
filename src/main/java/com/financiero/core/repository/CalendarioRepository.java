package com.financiero.core.repository;

import com.financiero.core.entity.PfinDiaLiquidacion;
import com.financiero.core.entity.PfinDiaLiquidacionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio simplificado para calendario operativo con nueva estructura
 */
@Repository
public interface CalendarioRepository extends JpaRepository<PfinDiaLiquidacion, PfinDiaLiquidacionId> {

    /**
     * Busca todas las liquidaciones por empresa
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findByEmpresa(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca liquidaciones por fecha de información
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion = :fecha ORDER BY dl.cveLiquidacion")
    List<PfinDiaLiquidacion> findByFechaInformacion(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                   @Param("empresa") String cveEmpresa, 
                                                   @Param("fecha") LocalDate fecha);

    /**
     * Busca liquidación T+0 para una fecha específica
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion = :fecha AND dl.cveLiquidacion = 'T+0'")
    Optional<PfinDiaLiquidacion> findLiquidacionT0(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                  @Param("empresa") String cveEmpresa, 
                                                  @Param("fecha") LocalDate fecha);

    /**
     * Busca liquidaciones en un rango de fechas
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion BETWEEN :fechaInicio AND :fechaFin ORDER BY dl.fechaInformacion, dl.cveLiquidacion")
    List<PfinDiaLiquidacion> findByRangoFechas(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                              @Param("empresa") String cveEmpresa, 
                                              @Param("fechaInicio") LocalDate fechaInicio, 
                                              @Param("fechaFin") LocalDate fechaFin);

    /**
     * Cuenta días hábiles (que tienen T+0) en un rango
     */
    @Query("SELECT COUNT(DISTINCT dl.fechaInformacion) FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion BETWEEN :fechaInicio AND :fechaFin AND dl.cveLiquidacion = 'T+0'")
    Long countDiasHabilesEnRango(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                @Param("empresa") String cveEmpresa, 
                                @Param("fechaInicio") LocalDate fechaInicio, 
                                @Param("fechaFin") LocalDate fechaFin);

    /**
     * Busca próximos días hábiles desde una fecha
     */
    @Query("SELECT DISTINCT dl.fechaInformacion FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion > :fecha AND dl.cveLiquidacion = 'T+0' ORDER BY dl.fechaInformacion ASC")
    List<LocalDate> findProximosDiasHabiles(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                           @Param("empresa") String cveEmpresa, 
                                           @Param("fecha") LocalDate fecha);

    /**
     * Verifica si una fecha es día hábil
     */
    @Query("SELECT CASE WHEN COUNT(dl) > 0 THEN true ELSE false END FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion = :fecha AND dl.cveLiquidacion = 'T+0'")
    boolean esDiaHabil(@Param("gpoEmpresa") String cveGpoEmpresa, 
                      @Param("empresa") String cveEmpresa, 
                      @Param("fecha") LocalDate fecha);

    /**
     * Busca liquidaciones por año
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND YEAR(dl.fechaInformacion) = :anio ORDER BY dl.fechaInformacion, dl.cveLiquidacion")
    List<PfinDiaLiquidacion> findByAnio(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                       @Param("empresa") String cveEmpresa, 
                                       @Param("anio") Integer anio);

    /**
     * Busca liquidaciones por año y mes
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND YEAR(dl.fechaInformacion) = :anio AND MONTH(dl.fechaInformacion) = :mes ORDER BY dl.fechaInformacion, dl.cveLiquidacion")
    List<PfinDiaLiquidacion> findByAnioYMes(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                           @Param("empresa") String cveEmpresa, 
                                           @Param("anio") Integer anio, 
                                           @Param("mes") Integer mes);
}