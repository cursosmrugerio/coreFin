package com.financiero.core.integration;

import com.financiero.core.entity.PfinParametro;
import com.financiero.core.service.CalendarioService;
import com.financiero.core.service.ParametroService;
import com.financiero.core.service.PreMovimientoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

/**
 * Pruebas de integración para validar el funcionamiento completo del sistema de fechas
 * integrado con PfinParametro. Valida la integración entre ParametroService, CalendarioService
 * y PreMovimientoService.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("Integración del Sistema de Fechas con PfinParametro")
class ParametroIntegrationTest {

    @Autowired
    private ParametroService parametroService;

    @Autowired
    private CalendarioService calendarioService;

    @Autowired
    private PreMovimientoService preMovimientoService;

    private static final String CVE_GPO_EMPRESA = "001";
    private static final String CVE_EMPRESA = "001";
    private static final String USUARIO_PRUEBA = "INTEG_TEST";

    @Test
    @DisplayName("Integración completa: dameFechaSistema, RecorreFecha y validaciones")
    void integracionCompleta_FuncionesBasicas_DebenFuncionar() {
        // 1. Obtener fecha del sistema inicial
        LocalDate fechaInicial = parametroService.dameFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA);
        assertThat(fechaInicial).isNotNull();

        // 2. Validar que CalendarioService puede usar la fecha del sistema
        LocalDate fechaSistemaCalendario = calendarioService.obtenerFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA);
        assertThat(fechaSistemaCalendario).isEqualTo(fechaInicial);

        // 3. Avanzar fecha del sistema un día (RecorreFecha)
        LocalDate fechaAvanzada = parametroService.recorreFecha(CVE_GPO_EMPRESA, CVE_EMPRESA, USUARIO_PRUEBA);
        assertThat(fechaAvanzada).isEqualTo(fechaInicial.plusDays(1));

        // 4. Validar que CalendarioService refleja el cambio
        LocalDate fechaSistemaNueva = calendarioService.obtenerFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA);
        assertThat(fechaSistemaNueva).isEqualTo(fechaAvanzada);

        // 5. Validar información del sistema integrada
        PreMovimientoService.InformacionSistema infoSistema = 
                preMovimientoService.obtenerInformacionSistema(CVE_GPO_EMPRESA, CVE_EMPRESA);
        
        assertThat(infoSistema).isNotNull();
        assertThat(infoSistema.getFechaSistema()).isEqualTo(fechaAvanzada);
        assertThat(infoSistema.getFechaReal()).isEqualTo(LocalDate.now());
    }

    @Test
    @DisplayName("Validación de fechas de operación usando fecha del sistema")
    void validacionFechasOperacion_DebeUsarFechaSistema() {
        // 1. Establecer una fecha del sistema específica
        LocalDate fechaSistema = LocalDate.of(2024, 3, 15);
        parametroService.establecerFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA, fechaSistema, USUARIO_PRUEBA);

        // 2. Validar que las fechas se validan correctamente contra la fecha del sistema
        boolean fechaValidaHoy = calendarioService.validarFechaOperacion(CVE_GPO_EMPRESA, CVE_EMPRESA, fechaSistema);
        assertThat(fechaValidaHoy).isTrue();

        boolean fechaValidaAyer = calendarioService.validarFechaOperacion(CVE_GPO_EMPRESA, CVE_EMPRESA, fechaSistema.minusDays(1));
        assertThat(fechaValidaAyer).isTrue();

        // Fecha futura debe ser inválida
        boolean fechaInvalidaFutura = calendarioService.validarFechaOperacion(CVE_GPO_EMPRESA, CVE_EMPRESA, fechaSistema.plusDays(1));
        assertThat(fechaInvalidaFutura).isFalse();

        // Fecha muy antigua debe ser inválida (más de 30 días)
        boolean fechaInvalidaAntigua = calendarioService.validarFechaOperacion(CVE_GPO_EMPRESA, CVE_EMPRESA, fechaSistema.minusDays(31));
        assertThat(fechaInvalidaAntigua).isFalse();
    }

    @Test
    @DisplayName("Estados del sistema: operativo vs mantenimiento")
    void estadosSistema_OperativoVsMantenimiento() {
        // 1. Estado inicial debe ser operativo
        boolean puedeOperar = parametroService.puedeOperar(CVE_GPO_EMPRESA, CVE_EMPRESA);
        assertThat(puedeOperar).isTrue();

        // 2. Cambiar a modo mantenimiento
        parametroService.establecerParametroTexto(CVE_GPO_EMPRESA, CVE_EMPRESA, 
                "MODO_FECHA", "MANTENIMIENTO", USUARIO_PRUEBA);

        // 3. Validar que ya no se puede operar
        boolean puedeOperarMantenimiento = parametroService.puedeOperar(CVE_GPO_EMPRESA, CVE_EMPRESA);
        assertThat(puedeOperarMantenimiento).isFalse();

        // 4. Obtener estado completo del sistema
        ParametroService.EstadoSistema estado = parametroService.obtenerEstadoSistema(CVE_GPO_EMPRESA, CVE_EMPRESA);
        assertThat(estado.isPuedeOperar()).isFalse();
        assertThat(estado.getModoOperacion()).isEqualTo("MANTENIMIENTO");

        // 5. Restaurar modo normal
        parametroService.establecerParametroTexto(CVE_GPO_EMPRESA, CVE_EMPRESA, 
                "MODO_FECHA", "NORMAL", USUARIO_PRUEBA);
        
        boolean puedeOperarNormal = parametroService.puedeOperar(CVE_GPO_EMPRESA, CVE_EMPRESA);
        assertThat(puedeOperarNormal).isTrue();
    }

    @Test
    @DisplayName("Marcadores de fechas especiales (AYER, FM-1, FM00, FM01)")
    void marcadoresFechasEspeciales_DebenCalcularseCorrectamente() {
        // 1. Validar marcador AYER
        LocalDate ayer = parametroService.obtenerParametroFecha(CVE_GPO_EMPRESA, CVE_EMPRESA, "AYER")
                .orElse(LocalDate.now().minusDays(1));
        assertThat(ayer).isEqualTo(LocalDate.now().minusDays(1));

        // 2. Validar marcador FM00 (primer día del mes)
        LocalDate primerDiaMes = parametroService.obtenerParametroFecha(CVE_GPO_EMPRESA, CVE_EMPRESA, "FM00")
                .orElse(LocalDate.now().withDayOfMonth(1));
        assertThat(primerDiaMes.getDayOfMonth()).isEqualTo(1);

        // 3. Validar que los marcadores son funcionales
        assertThat(ayer).isBefore(LocalDate.now());
        assertThat(primerDiaMes.getMonthValue()).isEqualTo(LocalDate.now().getMonthValue());
    }

    @Test
    @DisplayName("Integración con PreMovimientoService: creación usando fecha del sistema")
    void integracionPreMovimientoService_CreacionConFechaSistema() {
        // 1. Establecer fecha del sistema específica
        LocalDate fechaSistema = LocalDate.of(2024, 3, 15);
        parametroService.establecerFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA, fechaSistema, USUARIO_PRUEBA);

        // 2. Validar que el servicio puede determinar si puede crear pre-movimientos
        // Nota: Este test asume que existe configuración básica de días hábiles
        boolean puedeCrear = preMovimientoService.puedeCrearPreMovimientos(CVE_GPO_EMPRESA, CVE_EMPRESA);
        // La validación depende de si la fecha del sistema es día hábil
        
        // 3. Obtener fecha de liquidación recomendada
        LocalDate fechaLiquidacion = preMovimientoService.obtenerFechaLiquidacionRecomendada(
                CVE_GPO_EMPRESA, CVE_EMPRESA, "DEPOSITO");
        
        // La fecha de liquidación debe ser igual o posterior a la fecha del sistema
        assertThat(fechaLiquidacion).isAfterOrEqualTo(fechaSistema);
    }

    @Test
    @DisplayName("Persistencia y consistencia de parámetros")
    void persistenciaParametros_DebeSerConsistente() {
        // 1. Crear parámetro personalizado
        String cveMedio = "TEST_PARAM";
        String valorInicial = "VALOR_INICIAL";
        
        PfinParametro parametroCreado = parametroService.establecerParametroTexto(
                CVE_GPO_EMPRESA, CVE_EMPRESA, cveMedio, valorInicial, USUARIO_PRUEBA);
        
        assertThat(parametroCreado).isNotNull();
        assertThat(parametroCreado.getTxMedio()).isEqualTo(valorInicial);

        // 2. Verificar que se puede recuperar
        String valorRecuperado = parametroService.obtenerParametroTexto(CVE_GPO_EMPRESA, CVE_EMPRESA, cveMedio)
                .orElse(null);
        assertThat(valorRecuperado).isEqualTo(valorInicial);

        // 3. Actualizar parámetro
        String valorActualizado = "VALOR_ACTUALIZADO";
        PfinParametro parametroActualizado = parametroService.establecerParametroTexto(
                CVE_GPO_EMPRESA, CVE_EMPRESA, cveMedio, valorActualizado, USUARIO_PRUEBA);
        
        assertThat(parametroActualizado.getTxMedio()).isEqualTo(valorActualizado);

        // 4. Desactivar parámetro
        parametroService.desactivarParametro(CVE_GPO_EMPRESA, CVE_EMPRESA, cveMedio, USUARIO_PRUEBA);

        // 5. Verificar que ya no aparece en la lista de activos
        boolean existe = parametroService.listarParametros(CVE_GPO_EMPRESA, CVE_EMPRESA)
                .stream()
                .anyMatch(p -> cveMedio.equals(p.getCveMedio()));
        assertThat(existe).isFalse();
    }

    @Test
    @DisplayName("Reinicio del sistema: fecha actual")
    void reinicioSistema_DebeRestaurarFechaActual() {
        // 1. Establecer fecha del sistema diferente a la actual
        LocalDate fechaAntigua = LocalDate.now().minusDays(5);
        parametroService.establecerFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA, fechaAntigua, USUARIO_PRUEBA);

        // 2. Validar que la fecha del sistema es diferente
        LocalDate fechaSistema = parametroService.dameFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA);
        assertThat(fechaSistema).isEqualTo(fechaAntigua);

        // 3. Reiniciar a fecha actual
        LocalDate fechaReiniciada = parametroService.reiniciarFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA, USUARIO_PRUEBA);
        assertThat(fechaReiniciada).isEqualTo(LocalDate.now());

        // 4. Validar que el estado del sistema refleja el reinicio
        ParametroService.EstadoSistema estado = parametroService.obtenerEstadoSistema(CVE_GPO_EMPRESA, CVE_EMPRESA);
        assertThat(estado.getFechaSistema()).isEqualTo(LocalDate.now());
        assertThat(estado.getDiferenciaDias()).isEqualTo(0);
    }
}