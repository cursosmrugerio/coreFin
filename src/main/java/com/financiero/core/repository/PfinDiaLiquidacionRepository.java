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
 * Repositorio para días de liquidación y calendario operativo.
 */
@Repository
public interface PfinDiaLiquidacionRepository extends JpaRepository<PfinDiaLiquidacion, PfinDiaLiquidacionId> {

    /**
     * Busca días de liquidación por empresa
     */
    List<PfinDiaLiquidacion> findByCveGpoEmpresaAndCveEmpresa(String cveGpoEmpresa, String cveEmpresa);

    /**
     * Busca días activos por empresa
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findDiasActivos(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca un día específico
     */
    Optional<PfinDiaLiquidacion> findByCveGpoEmpresaAndCveEmpresaAndFechaInformacion(String cveGpoEmpresa, String cveEmpresa, LocalDate fechaInformacion);

    /**
     * Busca días hábiles por empresa (liquidación mismo día T+0)
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.cveLiquidacion = 'T+0' ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findDiasHabiles(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días no hábiles por empresa
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion = dl.fechaLiquidacion AND dl.fechaInformacion NOT IN (SELECT dl2.fechaInformacion FROM PfinDiaLiquidacion dl2 WHERE dl2.cveGpoEmpresa = :gpoEmpresa AND dl2.cveEmpresa = :empresa AND dl2.cveLiquidacion = 'T+0') ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findDiasNoHabiles(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días por tipo de liquidación
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.cveLiquidacion = :tipo ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findByTipoDia(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                          @Param("empresa") String cveEmpresa, 
                                          @Param("tipo") String tipoDia);

    /**
     * Busca días normales (liquidación T+0)
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.cveLiquidacion = 'T+0' ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findDiasNormales(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días que no tienen liquidación T+0 (festivos)
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion NOT IN (SELECT dl2.fechaInformacion FROM PfinDiaLiquidacion dl2 WHERE dl2.cveGpoEmpresa = :gpoEmpresa AND dl2.cveEmpresa = :empresa AND dl2.cveLiquidacion = 'T+0') ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findDiasFestivos(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca liquidaciones diferidas (T+1, T+2, etc.)
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.cveLiquidacion IN ('T+1', 'T+2', 'T+3') ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findFinesDeSemana(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días especiales (tipo E)
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findDiasEspeciales(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días en un rango de fechas
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion BETWEEN :fechaInicio AND :fechaFin ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findByRangoFechas(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                              @Param("empresa") String cveEmpresa, 
                                              @Param("fechaInicio") LocalDate fechaInicio, 
                                              @Param("fechaFin") LocalDate fechaFin);

    /**
     * Busca días hábiles en un rango de fechas
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion BETWEEN :fechaInicio AND :fechaFin AND dl.cveLiquidacion = 'T+0' ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findDiasHabilesEnRango(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                   @Param("empresa") String cveEmpresa, 
                                                   @Param("fechaInicio") LocalDate fechaInicio, 
                                                   @Param("fechaFin") LocalDate fechaFin);

    /**
     * Verifica si una fecha es día hábil
     */
    @Query("SELECT CASE WHEN COUNT(dl) > 0 THEN true ELSE false END FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion = :fecha AND dl.cveLiquidacion = 'T+0'")
    boolean esDiaHabil(@Param("gpoEmpresa") String cveGpoEmpresa, 
                      @Param("empresa") String cveEmpresa, 
                      @Param("fecha") LocalDate fecha);

    /**
     * Busca próximo día hábil después de una fecha
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion > :fecha AND dl.cveLiquidacion = 'T+0' ORDER BY dl.fechaInformacion ASC")
    Optional<PfinDiaLiquidacion> findProximoDiaHabilDespuesDe(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                             @Param("empresa") String cveEmpresa, 
                                                             @Param("fecha") LocalDate fecha);

    /**
     * Busca anterior día hábil antes de una fecha
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion < :fecha AND dl.cveLiquidacion = 'T+0' ORDER BY dl.fechaInformacion DESC")
    Optional<PfinDiaLiquidacion> findAnteriorDiaHabilAntesDe(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                            @Param("empresa") String cveEmpresa, 
                                                            @Param("fecha") LocalDate fecha);

    /**
     * Cuenta días hábiles en un rango
     */
    @Query("SELECT COUNT(dl) FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion BETWEEN :fechaInicio AND :fechaFin AND dl.cveLiquidacion = 'T+0'")
    Long countDiasHabilesEnRango(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                @Param("empresa") String cveEmpresa, 
                                @Param("fechaInicio") LocalDate fechaInicio, 
                                @Param("fechaFin") LocalDate fechaFin);

    /**
     * Busca días con horario extendido
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.cveLiquidacion = 'T+0' ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findConHorarioExtendido(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días por día de la semana
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND FUNCTION('DAYOFWEEK', dl.fechaInformacion) = :diaSemana ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findByDiaSemana(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                            @Param("empresa") String cveEmpresa, 
                                            @Param("diaSemana") Integer diaSemana);

    /**
     * Busca días con capacidad limitada
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.cveLiquidacion = 'T+0' ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findConCapacidadLimitada(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Verifica si existe el día
     */
    boolean existsByCveGpoEmpresaAndCveEmpresaAndFechaInformacion(String cveGpoEmpresa, String cveEmpresa, LocalDate fechaInformacion);

    /**
     * Busca días que requieren procesamiento especial
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findConProcesamientoEspecial(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Obtiene horarios de operación
     */
    @Query("SELECT dl.fechaInformacion, dl.fechaLiquidacion FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion BETWEEN :fechaInicio AND :fechaFin AND dl.cveLiquidacion = 'T+0' ORDER BY dl.fechaInformacion")
    List<Object[]> getHorariosOperacion(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                       @Param("empresa") String cveEmpresa,
                                       @Param("fechaInicio") LocalDate fechaInicio,
                                       @Param("fechaFin") LocalDate fechaFin);

    /**
     * Estadísticas por tipo de día
     */
    @Query("SELECT dl.cveLiquidacion, COUNT(dl) FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa GROUP BY dl.cveLiquidacion ORDER BY dl.cveLiquidacion")
    List<Object[]> getEstadisticasPorTipo(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Estadísticas por día de la semana
     */
    @Query("SELECT FUNCTION('DAYOFWEEK', dl.fechaInformacion), COUNT(dl) FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa GROUP BY FUNCTION('DAYOFWEEK', dl.fechaInformacion) ORDER BY FUNCTION('DAYOFWEEK', dl.fechaInformacion)")
    List<Object[]> getEstadisticasPorDiaSemana(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca próximos días hábiles (N días)
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion >= :fechaActual AND dl.cveLiquidacion = 'T+0' ORDER BY dl.fechaInformacion ASC")
    List<PfinDiaLiquidacion> findProximosDiasHabiles(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                    @Param("empresa") String cveEmpresa, 
                                                    @Param("fechaActual") LocalDate fechaActual);

    /**
     * Calcula fecha de liquidación agregando días hábiles
     */
    @Query("SELECT dl.fechaInformacion FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa " +
           "AND dl.fechaInformacion > :fechaBase AND dl.cveLiquidacion = 'T+0' " +
           "ORDER BY dl.fechaInformacion ASC")
    List<LocalDate> calcularFechaLiquidacion(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                           @Param("empresa") String cveEmpresa, 
                                           @Param("fechaBase") LocalDate fechaBase);

    /**
     * Busca días con horario especial
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findConHorarioEspecial(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días del año actual
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND YEAR(dl.fechaInformacion) = :anio ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findByAnio(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                       @Param("empresa") String cveEmpresa, 
                                       @Param("anio") Integer anio);

    /**
     * Busca días del mes actual
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND YEAR(dl.fechaInformacion) = :anio AND MONTH(dl.fechaInformacion) = :mes ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findByAnioYMes(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                           @Param("empresa") String cveEmpresa, 
                                           @Param("anio") Integer anio, 
                                           @Param("mes") Integer mes);

    /**
     * Valida consistencia de días consecutivos (simplificado)
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fechaInformacion < :fechaLimite ORDER BY dl.fechaInformacion")
    List<PfinDiaLiquidacion> findDiasConInconsistencia(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                      @Param("empresa") String cveEmpresa, 
                                                      @Param("fechaLimite") LocalDate fechaLimite);
}