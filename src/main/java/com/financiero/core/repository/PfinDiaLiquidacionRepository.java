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
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findDiasActivos(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca un día específico
     */
    Optional<PfinDiaLiquidacion> findByCveGpoEmpresaAndCveEmpresaAndFecha(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha);

    /**
     * Busca días hábiles por empresa
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.esHabil = true AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findDiasHabiles(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días no hábiles por empresa
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.esHabil = false AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findDiasNoHabiles(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días por tipo
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.tipoDia = :tipo AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findByTipoDia(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                          @Param("empresa") String cveEmpresa, 
                                          @Param("tipo") String tipoDia);

    /**
     * Busca días normales (tipo N)
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.tipoDia = 'N' AND dl.esHabil = true AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findDiasNormales(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días festivos (tipo F)
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.tipoDia = 'F' AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findDiasFestivos(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca fines de semana (tipo S)
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.tipoDia = 'S' AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findFinesDeSemana(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días especiales (tipo E)
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.tipoDia = 'E' AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findDiasEspeciales(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días en un rango de fechas
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fecha BETWEEN :fechaInicio AND :fechaFin AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findByRangoFechas(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                              @Param("empresa") String cveEmpresa, 
                                              @Param("fechaInicio") LocalDate fechaInicio, 
                                              @Param("fechaFin") LocalDate fechaFin);

    /**
     * Busca días hábiles en un rango de fechas
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fecha BETWEEN :fechaInicio AND :fechaFin AND dl.esHabil = true AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findDiasHabilesEnRango(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                   @Param("empresa") String cveEmpresa, 
                                                   @Param("fechaInicio") LocalDate fechaInicio, 
                                                   @Param("fechaFin") LocalDate fechaFin);

    /**
     * Verifica si una fecha es día hábil
     */
    @Query("SELECT CASE WHEN COUNT(dl) > 0 THEN true ELSE false END FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fecha = :fecha AND dl.esHabil = true AND dl.activo = true")
    boolean esDiaHabil(@Param("gpoEmpresa") String cveGpoEmpresa, 
                      @Param("empresa") String cveEmpresa, 
                      @Param("fecha") LocalDate fecha);

    /**
     * Busca próximo día hábil después de una fecha
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fecha > :fecha AND dl.esHabil = true AND dl.activo = true ORDER BY dl.fecha ASC")
    Optional<PfinDiaLiquidacion> findProximoDiaHabilDespuesDe(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                             @Param("empresa") String cveEmpresa, 
                                                             @Param("fecha") LocalDate fecha);

    /**
     * Busca anterior día hábil antes de una fecha
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fecha < :fecha AND dl.esHabil = true AND dl.activo = true ORDER BY dl.fecha DESC")
    Optional<PfinDiaLiquidacion> findAnteriorDiaHabilAntesDe(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                            @Param("empresa") String cveEmpresa, 
                                                            @Param("fecha") LocalDate fecha);

    /**
     * Cuenta días hábiles en un rango
     */
    @Query("SELECT COUNT(dl) FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fecha BETWEEN :fechaInicio AND :fechaFin AND dl.esHabil = true AND dl.activo = true")
    Long countDiasHabilesEnRango(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                @Param("empresa") String cveEmpresa, 
                                @Param("fechaInicio") LocalDate fechaInicio, 
                                @Param("fechaFin") LocalDate fechaFin);

    /**
     * Busca días con horario extendido
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.permiteFueraHorario = true AND dl.esHabil = true AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findConHorarioExtendido(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días por día de la semana
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.diaSemana = :diaSemana AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findByDiaSemana(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                            @Param("empresa") String cveEmpresa, 
                                            @Param("diaSemana") Integer diaSemana);

    /**
     * Busca días con capacidad limitada
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.capacidadMaxima IS NOT NULL AND dl.capacidadMaxima > 0 AND dl.esHabil = true AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findConCapacidadLimitada(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Verifica si existe el día
     */
    boolean existsByCveGpoEmpresaAndCveEmpresaAndFecha(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha);

    /**
     * Busca días que requieren procesamiento especial
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.observaciones IS NOT NULL AND dl.observaciones != '' AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findConProcesamientoEspecial(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Obtiene horarios de operación
     */
    @Query("SELECT dl.fecha, dl.horaInicio, dl.horaFin, dl.horaLimite FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fecha BETWEEN :fechaInicio AND :fechaFin AND dl.esHabil = true AND dl.activo = true ORDER BY dl.fecha")
    List<Object[]> getHorariosOperacion(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                       @Param("empresa") String cveEmpresa,
                                       @Param("fechaInicio") LocalDate fechaInicio,
                                       @Param("fechaFin") LocalDate fechaFin);

    /**
     * Estadísticas por tipo de día
     */
    @Query("SELECT dl.tipoDia, COUNT(dl), SUM(CASE WHEN dl.esHabil = true THEN 1 ELSE 0 END) as habiles FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.activo = true GROUP BY dl.tipoDia ORDER BY dl.tipoDia")
    List<Object[]> getEstadisticasPorTipo(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Estadísticas por día de la semana
     */
    @Query("SELECT dl.diaSemana, COUNT(dl), SUM(CASE WHEN dl.esHabil = true THEN 1 ELSE 0 END) as habiles FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.activo = true GROUP BY dl.diaSemana ORDER BY dl.diaSemana")
    List<Object[]> getEstadisticasPorDiaSemana(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca próximos días hábiles (N días)
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fecha >= :fechaActual AND dl.esHabil = true AND dl.activo = true ORDER BY dl.fecha ASC")
    List<PfinDiaLiquidacion> findProximosDiasHabiles(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                    @Param("empresa") String cveEmpresa, 
                                                    @Param("fechaActual") LocalDate fechaActual);

    /**
     * Calcula fecha de liquidación agregando días hábiles
     */
    @Query("SELECT dl.fecha FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa " +
           "AND dl.fecha > :fechaBase AND dl.esHabil = true AND dl.activo = true " +
           "ORDER BY dl.fecha ASC")
    List<LocalDate> calcularFechaLiquidacion(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                           @Param("empresa") String cveEmpresa, 
                                           @Param("fechaBase") LocalDate fechaBase);

    /**
     * Busca días con horario especial
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND " +
           "(dl.horaInicio != '0900' OR dl.horaFin != '1700' OR dl.horaLimite != '1630') " +
           "AND dl.esHabil = true AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findConHorarioEspecial(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días del año actual
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND YEAR(dl.fecha) = :anio AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findByAnio(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                       @Param("empresa") String cveEmpresa, 
                                       @Param("anio") Integer anio);

    /**
     * Busca días del mes actual
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND YEAR(dl.fecha) = :anio AND MONTH(dl.fecha) = :mes AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findByAnioYMes(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                           @Param("empresa") String cveEmpresa, 
                                           @Param("anio") Integer anio, 
                                           @Param("mes") Integer mes);

    /**
     * Valida consistencia de días consecutivos (simplificado)
     */
    @Query("SELECT dl FROM PfinDiaLiquidacion dl WHERE dl.cveGpoEmpresa = :gpoEmpresa AND dl.cveEmpresa = :empresa AND dl.fecha < :fechaLimite AND dl.activo = true ORDER BY dl.fecha")
    List<PfinDiaLiquidacion> findDiasConInconsistencia(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                      @Param("empresa") String cveEmpresa, 
                                                      @Param("fechaLimite") LocalDate fechaLimite);
}