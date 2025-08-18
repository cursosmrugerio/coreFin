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
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.activo = 'S' ORDER BY df.fechaFestivo")
    List<PfinDiaFestivo> findFestivosActivos(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca un día festivo específico
     */
    Optional<PfinDiaFestivo> findByCveGpoEmpresaAndCveEmpresaAndFechaFestivo(String cveGpoEmpresa, String cveEmpresa, LocalDate fechaFestivo);

    /**
     * Busca días festivos por año
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND YEAR(df.fechaFestivo) = :anio AND df.activo = 'S' ORDER BY df.fechaFestivo")
    List<PfinDiaFestivo> findByAnio(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                   @Param("empresa") String cveEmpresa, 
                                   @Param("anio") Integer anio);

    /**
     * Busca días festivos del año actual
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND YEAR(df.fechaFestivo) = :anioActual AND df.activo = 'S' ORDER BY df.fechaFestivo")
    List<PfinDiaFestivo> findDelAnioActual(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                          @Param("empresa") String cveEmpresa, 
                                          @Param("anioActual") Integer anioActual);

    /**
     * Busca días festivos por país
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.cvePais = :pais AND df.activo = 'S' ORDER BY df.fechaFestivo")
    List<PfinDiaFestivo> findByTipoFestivo(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                          @Param("empresa") String cveEmpresa, 
                                          @Param("pais") String cvePais);

    /**
     * Busca días festivos de México
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.cvePais = 'MX' AND df.activo = 'S' ORDER BY df.fechaFestivo")
    List<PfinDiaFestivo> findFestivosNacionales(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días festivos de Estados Unidos
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.cvePais = 'US' AND df.activo = 'S' ORDER BY df.fechaFestivo")
    List<PfinDiaFestivo> findFestivosLocales(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días festivos de Canadá
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.cvePais = 'CA' AND df.activo = 'S' ORDER BY df.fechaFestivo")
    List<PfinDiaFestivo> findFestivosBancarios(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días festivos ordenados por mes
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.activo = 'S' ORDER BY MONTH(df.fechaFestivo), DAY(df.fechaFestivo)")
    List<PfinDiaFestivo> findFestivosFijos(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días festivos activos ordenados por fecha
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.activo = 'S' ORDER BY df.fechaFestivo")
    List<PfinDiaFestivo> findFestivosMoviles(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días festivos en un rango de fechas
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.fechaFestivo BETWEEN :fechaInicio AND :fechaFin AND df.activo = 'S' ORDER BY df.fechaFestivo")
    List<PfinDiaFestivo> findByRangoFechas(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                          @Param("empresa") String cveEmpresa, 
                                          @Param("fechaInicio") LocalDate fechaInicio, 
                                          @Param("fechaFin") LocalDate fechaFin);

    /**
     * Busca días festivos de un mes específico
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND MONTH(df.fechaFestivo) = :mes AND df.activo = 'S' ORDER BY DAY(df.fechaFestivo)")
    List<PfinDiaFestivo> findByMes(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                  @Param("empresa") String cveEmpresa, 
                                  @Param("mes") Integer mes);

    /**
     * Verifica si una fecha es festiva
     */
    @Query("SELECT CASE WHEN COUNT(df) > 0 THEN true ELSE false END FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.fechaFestivo = :fecha AND df.activo = 'S'")
    boolean esFechaFestiva(@Param("gpoEmpresa") String cveGpoEmpresa, 
                          @Param("empresa") String cveEmpresa, 
                          @Param("fecha") LocalDate fecha);

    /**
     * Verifica si una fecha es festiva por mes y día
     */
    @Query("SELECT CASE WHEN COUNT(df) > 0 THEN true ELSE false END FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND MONTH(df.fechaFestivo) = :mes AND DAY(df.fechaFestivo) = :dia AND df.activo = 'S'")
    boolean esFechaFestivaFija(@Param("gpoEmpresa") String cveGpoEmpresa, 
                              @Param("empresa") String cveEmpresa, 
                              @Param("mes") Integer mes, 
                              @Param("dia") Integer dia);

    /**
     * Cuenta días festivos por año
     */
    @Query("SELECT COUNT(df) FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND YEAR(df.fechaFestivo) = :anio AND df.activo = 'S'")
    Long countByAnio(@Param("gpoEmpresa") String cveGpoEmpresa, 
                    @Param("empresa") String cveEmpresa, 
                    @Param("anio") Integer anio);

    /**
     * Busca por descripción del festivo (like)
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND UPPER(df.descripcionFestividad) LIKE UPPER(CONCAT('%', :nombre, '%')) AND df.activo = 'S' ORDER BY df.fechaFestivo")
    List<PfinDiaFestivo> findByNombreContaining(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                               @Param("empresa") String cveEmpresa, 
                                               @Param("nombre") String nombreFestivo);

    /**
     * Busca próximos días festivos
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.fechaFestivo >= :fechaActual AND df.activo = 'S' ORDER BY df.fechaFestivo ASC")
    List<PfinDiaFestivo> findProximosFestivos(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                             @Param("empresa") String cveEmpresa, 
                                             @Param("fechaActual") LocalDate fechaActual);

    /**
     * Busca días festivos pasados del año actual
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.fechaFestivo < :fechaActual AND YEAR(df.fechaFestivo) = :anioActual AND df.activo = 'S' ORDER BY df.fechaFestivo DESC")
    List<PfinDiaFestivo> findFestivosPasadosDelAnio(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                   @Param("empresa") String cveEmpresa, 
                                                   @Param("fechaActual") LocalDate fechaActual, 
                                                   @Param("anioActual") Integer anioActual);

    /**
     * Verifica si existe el festivo
     */
    boolean existsByCveGpoEmpresaAndCveEmpresaAndFechaFestivo(String cveGpoEmpresa, String cveEmpresa, LocalDate fechaFestivo);

    /**
     * Estadísticas por país
     */
    @Query("SELECT df.cvePais, COUNT(df) FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.activo = 'S' GROUP BY df.cvePais ORDER BY df.cvePais")
    List<Object[]> getEstadisticasPorTipo(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Estadísticas por mes
     */
    @Query("SELECT MONTH(df.fechaFestivo), COUNT(df) FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.activo = 'S' GROUP BY MONTH(df.fechaFestivo) ORDER BY MONTH(df.fechaFestivo)")
    List<Object[]> getEstadisticasPorMes(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca días festivos que coinciden en fin de semana
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.activo = 'S' AND FUNCTION('DAYOFWEEK', df.fechaFestivo) IN (1, 7) ORDER BY df.fechaFestivo")
    List<PfinDiaFestivo> findFestivosEnFinDeSemana(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca próximo día festivo después de una fecha
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.fechaFestivo > :fecha AND df.activo = 'S' ORDER BY df.fechaFestivo ASC")
    Optional<PfinDiaFestivo> findProximoFestivoDepuesDe(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                                       @Param("empresa") String cveEmpresa, 
                                                       @Param("fecha") LocalDate fecha);

    /**
     * Busca festivos para generar calendario del próximo año
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.activo = 'S' ORDER BY MONTH(df.fechaFestivo), DAY(df.fechaFestivo)")
    List<PfinDiaFestivo> findFestivosParaGenerarAnio(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Lista todos los años con festivos configurados
     */
    @Query("SELECT DISTINCT YEAR(df.fechaFestivo) FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.activo = 'S' ORDER BY YEAR(df.fechaFestivo)")
    List<Integer> findAniosConFestivos(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca festivos duplicados (mismo mes/día pero diferentes años)
     */
    @Query("SELECT MONTH(df.fechaFestivo), DAY(df.fechaFestivo), COUNT(df) FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.activo = 'S' GROUP BY MONTH(df.fechaFestivo), DAY(df.fechaFestivo) HAVING COUNT(df) > 1 ORDER BY MONTH(df.fechaFestivo), DAY(df.fechaFestivo)")
    List<Object[]> findFestivosDuplicados(@Param("gpoEmpresa") String cveGpoEmpresa, @Param("empresa") String cveEmpresa);

    /**
     * Busca festivos por fecha específica y país
     */
    @Query("SELECT df FROM PfinDiaFestivo df WHERE df.cveGpoEmpresa = :gpoEmpresa AND df.cveEmpresa = :empresa AND df.fechaFestivo = :fecha AND df.cvePais = :pais AND df.activo = 'S'")
    List<PfinDiaFestivo> findByFechaAndPais(@Param("gpoEmpresa") String cveGpoEmpresa, 
                                           @Param("empresa") String cveEmpresa, 
                                           @Param("fecha") LocalDate fecha, 
                                           @Param("pais") String cvePais);
}