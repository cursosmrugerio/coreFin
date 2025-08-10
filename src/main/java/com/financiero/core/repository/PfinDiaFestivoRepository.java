package com.financiero.core.repository;

import com.financiero.core.entity.PfinDiaFestivo;
import com.financiero.core.entity.PfinDiaFestivoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para días festivos del calendario.
 */
@Repository
public interface PfinDiaFestivoRepository extends JpaRepository<PfinDiaFestivo, PfinDiaFestivoId> {

    /**
     * Busca días festivos por empresa
     */
    List<PfinDiaFestivo> findByCveGpoEmpresaAndCveEmpresa(String cveGpoEmpresa, String cveEmpresa);

    /**
     * Busca días festivos activos por empresa
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.activo = true ORDER BY df.fecha")
    List<PfinDiaFestivo> findFestivosActivos(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca un día festivo específico
     */
    Optional<PfinDiaFestivo> findByCveGpoEmpresaAndCveEmpresaAndFecha(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha);

    /**
     * Busca días festivos por año
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.anio = :anio AND df.activo = true ORDER BY df.fecha")
    List<PfinDiaFestivo> findByAnio(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                   @Param("empresa") String cveEmpresa, 
                                   @Param("anio") Integer anio);

    /**
     * Busca días festivos del año actual
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.anio = :anioActual AND df.activo = true ORDER BY df.fecha")
    List<PfinDiaFestivo> findDelAnioActual(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                          @Param("empresa") String cveEmpresa, 
                                          @Param("anioActual") Integer anioActual);

    /**
     * Busca días festivos por tipo
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.tipoFestivo = :tipo AND df.activo = true ORDER BY df.fecha")
    List<PfinDiaFestivo> findByTipoFestivo(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                          @Param("empresa") String cveEmpresa, 
                                          @Param("tipo") String tipoFestivo);

    /**
     * Busca días festivos nacionales
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.tipoFestivo = 'N' AND df.activo = true ORDER BY df.fecha")
    List<PfinDiaFestivo> findFestivosNacionales(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días festivos locales
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.tipoFestivo = 'L' AND df.activo = true ORDER BY df.fecha")
    List<PfinDiaFestivo> findFestivosLocales(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días festivos bancarios
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.tipoFestivo = 'B' AND df.activo = true ORDER BY df.fecha")
    List<PfinDiaFestivo> findFestivosBancarios(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días festivos fijos
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.esFijo = true AND df.activo = true ORDER BY df.mes, df.dia")
    List<PfinDiaFestivo> findFestivosFijos(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días festivos móviles
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.esFijo = false AND df.activo = true ORDER BY df.fecha")
    List<PfinDiaFestivo> findFestivosMoviles(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días festivos en un rango de fechas
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.fecha BETWEEN :fechaInicio AND :fechaFin AND df.activo = true ORDER BY df.fecha")
    List<PfinDiaFestivo> findByRangoFechas(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                          @Param("empresa") String cveEmpresa, 
                                          @Param("fechaInicio") LocalDate fechaInicio, 
                                          @Param("fechaFin") LocalDate fechaFin);

    /**
     * Busca días festivos de un mes específico
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.mes = :mes AND df.activo = true ORDER BY df.dia")
    List<PfinDiaFestivo> findByMes(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                  @Param("empresa") String cveEmpresa, 
                                  @Param("mes") Integer mes);

    /**
     * Verifica si una fecha es festiva
     */
    @Query("SELECT CASE WHEN COUNT(df) > 0 THEN true ELSE false END FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.fecha = :fecha AND df.activo = true")
    boolean esFechaFestiva(@Param("gpoEmpresa") String cveGpoEmpresa, 
                          @Param("empresa") String cveEmpresa, 
                          @Param("fecha") LocalDate fecha);

    /**
     * Verifica si una fecha es festiva por mes y día (para festivos fijos)
     */
    @Query("SELECT CASE WHEN COUNT(df) > 0 THEN true ELSE false END FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.mes = :mes AND df.dia = :dia AND df.esFijo = true AND df.activo = true")
    boolean esFechaFestivaFija(@Param("gpoEmpresa") String cveGpoEmpresa, 
                              @Param("empresa") String cveEmpresa, 
                              @Param("mes") Integer mes, 
                              @Param("dia") Integer dia);

    /**
     * Cuenta días festivos por año
     */
    @Query("SELECT COUNT(df) FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.anio = :anio AND df.activo = true")
    Long countByAnio(@Param("gpoEmpresa") String cveGpoEmpresa, 
                    @Param("empresa") String cveEmpresa, 
                    @Param("anio") Integer anio);

    /**
     * Busca por nombre del festivo (like)
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND UPPER(df.nombreFestivo) LIKE UPPER(CONCAT('%', :nombre, '%')) AND df.activo = true ORDER BY df.fecha")
    List<PfinDiaFestivo> findByNombreContaining(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                               @Param("empresa") String cveEmpresa, 
                                               @Param("nombre") String nombreFestivo);

    /**
     * Busca próximos días festivos
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.fecha >= :fechaActual AND df.activo = true ORDER BY df.fecha ASC")
    List<PfinDiaFestivo> findProximosFestivos(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                             @Param("empresa") String cveEmpresa, 
                                             @Param("fechaActual") LocalDate fechaActual);

    /**
     * Busca días festivos pasados del año actual
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.fecha < :fechaActual AND df.anio = :anioActual AND df.activo = true ORDER BY df.fecha DESC")
    List<PfinDiaFestivo> findFestivosPasadosDelAnio(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                   @Param("empresa") String cveEmpresa, 
                                                   @Param("fechaActual") LocalDate fechaActual, 
                                                   @Param("anioActual") Integer anioActual);

    /**
     * Verifica si existe el festivo
     */
    boolean existsByCveGpoEmpresaAndCveEmpresaAndFecha(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha);

    /**
     * Estadísticas por tipo de festivo
     */
    @Query("SELECT df.tipoFestivo, COUNT(df) FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.activo = true GROUP BY df.tipoFestivo ORDER BY df.tipoFestivo")
    List<Object[]> getEstadisticasPorTipo(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Estadísticas por mes
     */
    @Query("SELECT df.mes, COUNT(df) FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.activo = true GROUP BY df.mes ORDER BY df.mes")
    List<Object[]> getEstadisticasPorMes(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días festivos que coinciden en fin de semana
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.activo = true AND FUNCTION('DAYOFWEEK', df.fecha) IN (1, 7) ORDER BY df.fecha")
    List<PfinDiaFestivo> findFestivosEnFinDeSemana(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca próximo día festivo después de una fecha
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.fecha > :fecha AND df.activo = true ORDER BY df.fecha ASC")
    Optional<PfinDiaFestivo> findProximoFestivoDepuesDe(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                       @Param("empresa") String cveEmpresa, 
                                                       @Param("fecha") LocalDate fecha);

    /**
     * Busca festivos para generar calendario del próximo año
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.esFijo = true AND df.activo = true ORDER BY df.mes, df.dia")
    List<PfinDiaFestivo> findFestivosParaGenerarAnio(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Lista todos los años con festivos configurados
     */
    @Query("SELECT DISTINCT df.anio FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.activo = true ORDER BY df.anio")
    List<Integer> findAniosConFestivos(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca festivos duplicados (mismo mes/día pero diferentes años)
     */
    @Query("SELECT df.mes, df.dia, COUNT(df) FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.esFijo = true AND df.activo = true GROUP BY df.mes, df.dia HAVING COUNT(df) > 1 ORDER BY df.mes, df.dia")
    List<Object[]> findFestivosDuplicados(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);
}