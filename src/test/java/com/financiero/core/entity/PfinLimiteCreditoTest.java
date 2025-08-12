package com.financiero.core.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PfinLimiteCredito - Pruebas unitarias completas")
class PfinLimiteCreditoTest {

    private PfinLimiteCredito limite;
    private String cveGpoEmpresa = "001";
    private String cveEmpresa = "001";
    private Long idCuenta = 12345L;
    private String cveDivisa = "USD";

    @BeforeEach
    void setUp() {
        limite = new PfinLimiteCredito();
        limite.setCveGpoEmpresa(cveGpoEmpresa);
        limite.setCveEmpresa(cveEmpresa);
        limite.setIdCuenta(idCuenta);
        limite.setCveDivisa(cveDivisa);
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteDisponible(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(BigDecimal.ZERO);
        limite.setLimiteBloqueado(BigDecimal.ZERO);
        limite.setEstado("A");
        limite.setTipoLimite("P");
        limite.setFInicioVigencia(LocalDate.now().minusDays(30));
        limite.setCveUsuarioCreacion("TESTUSER");
    }

    // ============ TESTS DE ESTADO ============

    @Test
    @DisplayName("estaActivo - Límite activo y vigente")
    void estaActivo_LimiteActivoYVigente() {
        limite.setEstado("A");
        limite.setFInicioVigencia(LocalDate.now().minusDays(1));
        limite.setFFinVigencia(LocalDate.now().plusDays(30));
        
        assertTrue(limite.estaActivo());
    }

    @Test
    @DisplayName("estaActivo - Límite activo pero no vigente")
    void estaActivo_LimiteActivoPeroNoVigente() {
        limite.setEstado("A");
        limite.setFInicioVigencia(LocalDate.now().plusDays(1)); // Aún no inicia
        
        assertFalse(limite.estaActivo());
    }

    @Test
    @DisplayName("estaSuspendido - Límite suspendido")
    void estaSuspendido_LimiteSuspendido() {
        limite.setEstado("S");
        
        assertTrue(limite.estaSuspendido());
    }

    @Test
    @DisplayName("estaSuspendido - Límite activo")
    void estaSuspendido_LimiteActivo() {
        limite.setEstado("A");
        
        assertFalse(limite.estaSuspendido());
    }

    @Test
    @DisplayName("estaCancelado - Límite cancelado")
    void estaCancelado_LimiteCancelado() {
        limite.setEstado("C");
        
        assertTrue(limite.estaCancelado());
    }

    // ============ TESTS DE VIGENCIA ============

    @Test
    @DisplayName("estaVigente - Fechas válidas")
    void estaVigente_FechasValidas() {
        limite.setFInicioVigencia(LocalDate.now().minusDays(10));
        limite.setFFinVigencia(LocalDate.now().plusDays(10));
        
        assertTrue(limite.estaVigente());
    }

    @Test
    @DisplayName("estaVigente - Aún no inicia")
    void estaVigente_AunNoInicia() {
        limite.setFInicioVigencia(LocalDate.now().plusDays(1));
        
        assertFalse(limite.estaVigente());
    }

    @Test
    @DisplayName("estaVigente - Ya venció")
    void estaVigente_YaVencio() {
        limite.setFInicioVigencia(LocalDate.now().minusDays(30));
        limite.setFFinVigencia(LocalDate.now().minusDays(1));
        
        assertFalse(limite.estaVigente());
    }

    @Test
    @DisplayName("estaVigente - Sin fecha fin")
    void estaVigente_SinFechaFin() {
        limite.setFInicioVigencia(LocalDate.now().minusDays(1));
        limite.setFFinVigencia(null);
        
        assertTrue(limite.estaVigente());
    }

    // ============ TESTS DE LÍNEA TEMPORAL ============

    @Test
    @DisplayName("lineaTemporalVigente - Con línea temporal válida")
    void lineaTemporalVigente_ConLineaTemporalValida() {
        limite.setLineaTemporal(BigDecimal.valueOf(50000));
        limite.setFVencimientoTemporal(LocalDate.now().plusDays(15));
        
        assertTrue(limite.lineaTemporalVigente());
    }

    @Test
    @DisplayName("lineaTemporalVigente - Sin línea temporal")
    void lineaTemporalVigente_SinLineaTemporal() {
        limite.setLineaTemporal(BigDecimal.ZERO);
        
        assertFalse(limite.lineaTemporalVigente());
    }

    @Test
    @DisplayName("lineaTemporalVigente - Línea temporal vencida")
    void lineaTemporalVigente_LineaTemporalVencida() {
        limite.setLineaTemporal(BigDecimal.valueOf(50000));
        limite.setFVencimientoTemporal(LocalDate.now().minusDays(1));
        
        assertFalse(limite.lineaTemporalVigente());
    }

    @Test
    @DisplayName("lineaTemporalVigente - Línea temporal null")
    void lineaTemporalVigente_LineaTemporalNull() {
        limite.setLineaTemporal(null);
        
        assertFalse(limite.lineaTemporalVigente());
    }

    // ============ TESTS DE CÁLCULOS ============

    @Test
    @DisplayName("calcularLimiteTotal - Solo límite autorizado")
    void calcularLimiteTotal_SoloLimiteAutorizado() {
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLineaTemporal(BigDecimal.ZERO);
        
        BigDecimal total = limite.calcularLimiteTotal();
        
        assertEquals(BigDecimal.valueOf(100000), total);
    }

    @Test
    @DisplayName("calcularLimiteTotal - Con línea temporal vigente")
    void calcularLimiteTotal_ConLineaTemporalVigente() {
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLineaTemporal(BigDecimal.valueOf(50000));
        limite.setFVencimientoTemporal(LocalDate.now().plusDays(15));
        
        BigDecimal total = limite.calcularLimiteTotal();
        
        assertEquals(BigDecimal.valueOf(150000), total);
    }

    @Test
    @DisplayName("calcularLimiteTotal - Con límite autorizado null")
    void calcularLimiteTotal_ConLimiteAutorizadoNull() {
        limite.setLimiteAutorizado(null);
        limite.setLineaTemporal(BigDecimal.valueOf(50000));
        limite.setFVencimientoTemporal(LocalDate.now().plusDays(15));
        
        BigDecimal total = limite.calcularLimiteTotal();
        
        assertEquals(BigDecimal.valueOf(50000), total);
    }

    @Test
    @DisplayName("recalcularDisponible - Cálculo correcto")
    void recalcularDisponible_CalculoCorrecto() {
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(BigDecimal.valueOf(30000));
        limite.setLimiteBloqueado(BigDecimal.valueOf(10000));
        
        limite.recalcularDisponible();
        
        assertEquals(BigDecimal.valueOf(60000), limite.getLimiteDisponible());
    }

    @Test
    @DisplayName("recalcularDisponible - Con valores null")
    void recalcularDisponible_ConValoresNull() {
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(null);
        limite.setLimiteBloqueado(null);
        
        limite.recalcularDisponible();
        
        assertEquals(BigDecimal.valueOf(100000), limite.getLimiteDisponible());
    }

    // ============ TESTS DE VERIFICACIÓN DE LÍMITE ============

    @Test
    @DisplayName("hayLimiteDisponible - Monto válido")
    void hayLimiteDisponible_MontoValido() {
        limite.setEstado("A");
        limite.setFInicioVigencia(LocalDate.now().minusDays(1));
        limite.setLimiteDisponible(BigDecimal.valueOf(50000));
        
        assertTrue(limite.hayLimiteDisponible(BigDecimal.valueOf(30000)));
    }

    @Test
    @DisplayName("hayLimiteDisponible - Monto excede límite")
    void hayLimiteDisponible_MontoExcedeLimite() {
        limite.setEstado("A");
        limite.setFInicioVigencia(LocalDate.now().minusDays(1));
        limite.setLimiteDisponible(BigDecimal.valueOf(50000));
        
        assertFalse(limite.hayLimiteDisponible(BigDecimal.valueOf(60000)));
    }

    @Test
    @DisplayName("hayLimiteDisponible - Límite inactivo")
    void hayLimiteDisponible_LimiteInactivo() {
        limite.setEstado("S"); // Suspendido
        limite.setLimiteDisponible(BigDecimal.valueOf(50000));
        
        assertFalse(limite.hayLimiteDisponible(BigDecimal.valueOf(30000)));
    }

    @Test
    @DisplayName("hayLimiteDisponible - Monto null")
    void hayLimiteDisponible_MontoNull() {
        limite.setEstado("A");
        limite.setFInicioVigencia(LocalDate.now().minusDays(1));
        
        assertFalse(limite.hayLimiteDisponible(null));
    }

    // ============ TESTS DE UTILIZACIÓN ============

    @Test
    @DisplayName("utilizarLimite - Utilización exitosa")
    void utilizarLimite_UtilizacionExitosa() {
        limite.setEstado("A");
        limite.setFInicioVigencia(LocalDate.now().minusDays(1));
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteDisponible(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(BigDecimal.ZERO);
        
        boolean resultado = limite.utilizarLimite(BigDecimal.valueOf(30000));
        
        assertTrue(resultado);
        assertEquals(BigDecimal.valueOf(30000), limite.getLimiteUtilizado());
        assertEquals(BigDecimal.valueOf(70000), limite.getLimiteDisponible());
    }

    @Test
    @DisplayName("utilizarLimite - Con límite utilizado null")
    void utilizarLimite_ConLimiteUtilizadoNull() {
        limite.setEstado("A");
        limite.setFInicioVigencia(LocalDate.now().minusDays(1));
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteDisponible(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(null);
        
        boolean resultado = limite.utilizarLimite(BigDecimal.valueOf(30000));
        
        assertTrue(resultado);
        assertEquals(BigDecimal.valueOf(30000), limite.getLimiteUtilizado());
    }

    @Test
    @DisplayName("utilizarLimite - Monto excede disponible")
    void utilizarLimite_MontoExcedeDisponible() {
        limite.setEstado("A");
        limite.setFInicioVigencia(LocalDate.now().minusDays(1));
        limite.setLimiteDisponible(BigDecimal.valueOf(20000));
        
        boolean resultado = limite.utilizarLimite(BigDecimal.valueOf(30000));
        
        assertFalse(resultado);
    }

    // ============ TESTS DE LIBERACIÓN ============

    @Test
    @DisplayName("liberarLimite - Liberación exitosa")
    void liberarLimite_LiberacionExitosa() {
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(BigDecimal.valueOf(50000));
        limite.setLimiteBloqueado(BigDecimal.ZERO);
        
        limite.liberarLimite(BigDecimal.valueOf(20000));
        
        assertEquals(BigDecimal.valueOf(30000), limite.getLimiteUtilizado());
        assertEquals(BigDecimal.valueOf(70000), limite.getLimiteDisponible());
    }

    @Test
    @DisplayName("liberarLimite - Con límite utilizado null")
    void liberarLimite_ConLimiteUtilizadoNull() {
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(null);
        limite.setLimiteBloqueado(BigDecimal.ZERO);
        
        limite.liberarLimite(BigDecimal.valueOf(20000));
        
        assertEquals(BigDecimal.ZERO, limite.getLimiteUtilizado());
    }

    @Test
    @DisplayName("liberarLimite - Monto null")
    void liberarLimite_MontoNull() {
        BigDecimal utilizadoOriginal = BigDecimal.valueOf(50000);
        limite.setLimiteUtilizado(utilizadoOriginal);
        
        limite.liberarLimite(null);
        
        assertEquals(utilizadoOriginal, limite.getLimiteUtilizado());
    }

    @Test
    @DisplayName("liberarLimite - Monto negativo")
    void liberarLimite_MontoNegativo() {
        BigDecimal utilizadoOriginal = BigDecimal.valueOf(50000);
        limite.setLimiteUtilizado(utilizadoOriginal);
        
        limite.liberarLimite(BigDecimal.valueOf(-10000));
        
        assertEquals(utilizadoOriginal, limite.getLimiteUtilizado());
    }

    @Test
    @DisplayName("liberarLimite - Monto mayor al utilizado")
    void liberarLimite_MontoMayorAlUtilizado() {
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(BigDecimal.valueOf(30000));
        limite.setLimiteBloqueado(BigDecimal.ZERO);
        
        limite.liberarLimite(BigDecimal.valueOf(50000));
        
        assertEquals(BigDecimal.ZERO, limite.getLimiteUtilizado()); // No puede ser negativo
    }

    // ============ TESTS DE BLOQUEO ============

    @Test
    @DisplayName("bloquearLimite - Bloqueo exitoso")
    void bloquearLimite_BloqueoExitoso() {
        limite.setEstado("A");
        limite.setFInicioVigencia(LocalDate.now().minusDays(1));
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteDisponible(BigDecimal.valueOf(100000));
        limite.setLimiteBloqueado(BigDecimal.ZERO);
        
        boolean resultado = limite.bloquearLimite(BigDecimal.valueOf(30000));
        
        assertTrue(resultado);
        assertEquals(BigDecimal.valueOf(30000), limite.getLimiteBloqueado());
        assertEquals(BigDecimal.valueOf(70000), limite.getLimiteDisponible());
    }

    @Test
    @DisplayName("bloquearLimite - Con límite bloqueado null")
    void bloquearLimite_ConLimiteBloqueadoNull() {
        limite.setEstado("A");
        limite.setFInicioVigencia(LocalDate.now().minusDays(1));
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteDisponible(BigDecimal.valueOf(100000));
        limite.setLimiteBloqueado(null);
        
        boolean resultado = limite.bloquearLimite(BigDecimal.valueOf(30000));
        
        assertTrue(resultado);
        assertEquals(BigDecimal.valueOf(30000), limite.getLimiteBloqueado());
    }

    @Test
    @DisplayName("bloquearLimite - Monto excede disponible")
    void bloquearLimite_MontoExcedeDisponible() {
        limite.setEstado("A");
        limite.setFInicioVigencia(LocalDate.now().minusDays(1));
        limite.setLimiteDisponible(BigDecimal.valueOf(20000));
        
        boolean resultado = limite.bloquearLimite(BigDecimal.valueOf(30000));
        
        assertFalse(resultado);
    }

    // ============ TESTS DE DESBLOQUEO ============

    @Test
    @DisplayName("desbloquearLimite - Desbloqueo exitoso")
    void desbloquearLimite_DesbloqueoExitoso() {
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(BigDecimal.ZERO);
        limite.setLimiteBloqueado(BigDecimal.valueOf(40000));
        
        limite.desbloquearLimite(BigDecimal.valueOf(15000));
        
        assertEquals(BigDecimal.valueOf(25000), limite.getLimiteBloqueado());
        assertEquals(BigDecimal.valueOf(75000), limite.getLimiteDisponible());
    }

    @Test
    @DisplayName("desbloquearLimite - Con límite bloqueado null")
    void desbloquearLimite_ConLimiteBloqueadoNull() {
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(BigDecimal.ZERO);
        limite.setLimiteBloqueado(null);
        
        limite.desbloquearLimite(BigDecimal.valueOf(15000));
        
        assertEquals(BigDecimal.ZERO, limite.getLimiteBloqueado());
    }

    @Test
    @DisplayName("desbloquearLimite - Monto null")
    void desbloquearLimite_MontoNull() {
        BigDecimal bloqueadoOriginal = BigDecimal.valueOf(40000);
        limite.setLimiteBloqueado(bloqueadoOriginal);
        
        limite.desbloquearLimite(null);
        
        assertEquals(bloqueadoOriginal, limite.getLimiteBloqueado());
    }

    @Test
    @DisplayName("desbloquearLimite - Monto mayor al bloqueado")
    void desbloquearLimite_MontoMayorAlBloqueado() {
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(BigDecimal.ZERO);
        limite.setLimiteBloqueado(BigDecimal.valueOf(20000));
        
        limite.desbloquearLimite(BigDecimal.valueOf(30000));
        
        assertEquals(BigDecimal.ZERO, limite.getLimiteBloqueado()); // No puede ser negativo
    }

    // ============ TESTS DE PORCENTAJE DE USO ============

    @Test
    @DisplayName("calcularPorcentajeUso - Cálculo normal")
    void calcularPorcentajeUso_CalculoNormal() {
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(BigDecimal.valueOf(30000));
        limite.setLineaTemporal(BigDecimal.ZERO);
        
        BigDecimal porcentaje = limite.calcularPorcentajeUso();
        
        assertEquals(new BigDecimal("30.00"), porcentaje);
    }

    @Test
    @DisplayName("calcularPorcentajeUso - Con línea temporal")
    void calcularPorcentajeUso_ConLineaTemporal() {
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(BigDecimal.valueOf(45000));
        limite.setLineaTemporal(BigDecimal.valueOf(50000));
        limite.setFVencimientoTemporal(LocalDate.now().plusDays(15));
        
        BigDecimal porcentaje = limite.calcularPorcentajeUso();
        
        assertEquals(new BigDecimal("30.00"), porcentaje); // 45000 / 150000 * 100
    }

    @Test
    @DisplayName("calcularPorcentajeUso - Límite total cero")
    void calcularPorcentajeUso_LimiteTotalCero() {
        limite.setLimiteAutorizado(BigDecimal.ZERO);
        limite.setLimiteUtilizado(BigDecimal.valueOf(10000));
        
        BigDecimal porcentaje = limite.calcularPorcentajeUso();
        
        assertEquals(0, porcentaje.compareTo(BigDecimal.ZERO));
    }

    @Test
    @DisplayName("calcularPorcentajeUso - Con límite utilizado null")
    void calcularPorcentajeUso_ConLimiteUtilizadoNull() {
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(null);
        
        BigDecimal porcentaje = limite.calcularPorcentajeUso();
        
        assertEquals(0, porcentaje.compareTo(BigDecimal.ZERO));
    }

    // ============ TESTS DE REVISIÓN ============

    @Test
    @DisplayName("necesitaRevision - Requiere revisión")
    void necesitaRevision_RequiereRevision() {
        limite.setFProximaRevision(LocalDate.now().minusDays(5));
        
        assertTrue(limite.necesitaRevision());
    }

    @Test
    @DisplayName("necesitaRevision - No requiere revisión")
    void necesitaRevision_NoRequiereRevision() {
        limite.setFProximaRevision(LocalDate.now().plusDays(30));
        
        assertFalse(limite.necesitaRevision());
    }

    @Test
    @DisplayName("necesitaRevision - Sin fecha programada")
    void necesitaRevision_SinFechaProgramada() {
        limite.setFProximaRevision(null);
        
        assertFalse(limite.necesitaRevision());
    }

    // ============ TESTS DE DESCRIPCIÓN ============

    @Test
    @DisplayName("getDescripcionEstado - Estado activo y vigente")
    void getDescripcionEstado_EstadoActivoYVigente() {
        limite.setEstado("A");
        limite.setFInicioVigencia(LocalDate.now().minusDays(1));
        limite.setFFinVigencia(LocalDate.now().plusDays(30));
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(BigDecimal.valueOf(30000));
        limite.setLimiteDisponible(BigDecimal.valueOf(70000));
        
        String descripcion = limite.getDescripcionEstado();
        
        assertNotNull(descripcion);
        assertTrue(descripcion.contains("$100000"));
        assertTrue(descripcion.contains("$30000"));
        assertTrue(descripcion.contains("$70000"));
        assertTrue(descripcion.contains("30.00% usado"));
        assertTrue(descripcion.contains("[ACTIVO]"));
    }

    @Test
    @DisplayName("getDescripcionEstado - Estado vencido")
    void getDescripcionEstado_EstadoVencido() {
        limite.setEstado("A");
        limite.setFInicioVigencia(LocalDate.now().minusDays(30));
        limite.setFFinVigencia(LocalDate.now().minusDays(1));
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(BigDecimal.valueOf(30000));
        limite.setLimiteDisponible(BigDecimal.valueOf(70000));
        
        String descripcion = limite.getDescripcionEstado();
        
        assertTrue(descripcion.contains("[VENCIDO]"));
    }

    @Test
    @DisplayName("getDescripcionEstado - Estado suspendido")
    void getDescripcionEstado_EstadoSuspendido() {
        limite.setEstado("S");
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(BigDecimal.valueOf(30000));
        limite.setLimiteDisponible(BigDecimal.valueOf(70000));
        
        String descripcion = limite.getDescripcionEstado();
        
        assertTrue(descripcion.contains("[SUSPENDIDO]"));
    }

    @Test
    @DisplayName("getDescripcionEstado - Estado cancelado")
    void getDescripcionEstado_EstadoCancelado() {
        limite.setEstado("C");
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(BigDecimal.valueOf(30000));
        limite.setLimiteDisponible(BigDecimal.valueOf(70000));
        
        String descripcion = limite.getDescripcionEstado();
        
        assertTrue(descripcion.contains("[CANCELADO]"));
    }

    @Test
    @DisplayName("getDescripcionEstado - Con línea temporal")
    void getDescripcionEstado_ConLineaTemporal() {
        limite.setEstado("A");
        limite.setFInicioVigencia(LocalDate.now().minusDays(1));
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLineaTemporal(BigDecimal.valueOf(50000));
        limite.setFVencimientoTemporal(LocalDate.now().plusDays(15));
        limite.setLimiteUtilizado(BigDecimal.valueOf(30000));
        limite.setLimiteDisponible(BigDecimal.valueOf(120000));
        
        String descripcion = limite.getDescripcionEstado();
        
        assertTrue(descripcion.contains("Temporal: $50000"));
    }

    @Test
    @DisplayName("getDescripcionEstado - Requiere revisión")
    void getDescripcionEstado_RequiereRevision() {
        limite.setEstado("A");
        limite.setFInicioVigencia(LocalDate.now().minusDays(1));
        limite.setLimiteAutorizado(BigDecimal.valueOf(100000));
        limite.setLimiteUtilizado(BigDecimal.valueOf(30000));
        limite.setLimiteDisponible(BigDecimal.valueOf(70000));
        limite.setFProximaRevision(LocalDate.now().minusDays(5));
        
        String descripcion = limite.getDescripcionEstado();
        
        assertTrue(descripcion.contains("[REQUIERE REVISIÓN]"));
    }

    // ============ TESTS DE MODIFICACIÓN ============

    @Test
    @DisplayName("marcarModificacion - Actualiza información")
    void marcarModificacion_ActualizaInformacion() {
        String usuario = "ADMIN";
        String motivo = "Incremento de límite";
        
        limite.marcarModificacion(usuario, motivo);
        
        assertEquals(usuario, limite.getCveUsuarioModif());
        assertEquals(motivo, limite.getMotivoModificacion());
        assertNotNull(limite.getFhModificacion());
        assertTrue(limite.getFhModificacion().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    // ============ TESTS DE PROGRAMACIÓN DE REVISIÓN ============

    @Test
    @DisplayName("programarProximaRevision - Programa correctamente")
    void programarProximaRevision_ProgramaCorrectamente() {
        int mesesAdelante = 12;
        
        limite.programarProximaRevision(mesesAdelante);
        
        assertNotNull(limite.getFUltimaRevision());
        assertNotNull(limite.getFProximaRevision());
        assertEquals(LocalDate.now(), limite.getFUltimaRevision());
        assertEquals(LocalDate.now().plusMonths(mesesAdelante), limite.getFProximaRevision());
    }

    @Test
    @DisplayName("programarProximaRevision - Diferentes períodos")
    void programarProximaRevision_DiferentesPeriodos() {
        limite.programarProximaRevision(6);
        
        assertEquals(LocalDate.now().plusMonths(6), limite.getFProximaRevision());
    }
}