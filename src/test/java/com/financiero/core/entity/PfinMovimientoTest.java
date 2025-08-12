package com.financiero.core.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PfinMovimientoTest {

    private PfinMovimiento movimiento;
    private PfinCatOperacion operacion;
    private List<PfinMovimientoDet> conceptos;

    @BeforeEach
    void setUp() {
        movimiento = new PfinMovimiento();
        movimiento.setSitMovimiento("PV");
        movimiento.setImpNeto(BigDecimal.valueOf(1000));

        operacion = new PfinCatOperacion();
        operacion.setCveTipOperacion("I"); // Ingreso
        movimiento.setOperacion(operacion);

        conceptos = new ArrayList<>();
        
        PfinMovimientoDet concepto1 = new PfinMovimientoDet();
        concepto1.setImpConcepto(BigDecimal.valueOf(800));
        conceptos.add(concepto1);
        
        PfinMovimientoDet concepto2 = new PfinMovimientoDet();
        concepto2.setImpConcepto(BigDecimal.valueOf(200));
        conceptos.add(concepto2);
        
        movimiento.setConceptos(conceptos);
    }

    @Test
    void esProcesadoVirtual_ConEstadoPV_DebeRetornarTrue() {
        // Arrange
        movimiento.setSitMovimiento("PV");

        // Act & Assert
        assertTrue(movimiento.esProcesadoVirtual());
    }

    @Test
    void esProcesadoVirtual_ConEstadoPR_DebeRetornarFalse() {
        // Arrange
        movimiento.setSitMovimiento("PR");

        // Act & Assert
        assertFalse(movimiento.esProcesadoVirtual());
    }

    @Test
    void esProcesadoReal_ConEstadoPR_DebeRetornarTrue() {
        // Arrange
        movimiento.setSitMovimiento("PR");

        // Act & Assert
        assertTrue(movimiento.esProcesadoReal());
    }

    @Test
    void esCancelado_ConEstadoCA_DebeRetornarTrue() {
        // Arrange
        movimiento.setSitMovimiento("CA");

        // Act & Assert
        assertTrue(movimiento.esCancelado());
    }

    @Test
    void esReversible_ConEstadoPV_DebeRetornarTrue() {
        // Arrange
        movimiento.setSitMovimiento("PV");

        // Act & Assert
        assertTrue(movimiento.esReversible());
    }

    @Test
    void esReversible_ConEstadoPR_DebeRetornarFalse() {
        // Arrange
        movimiento.setSitMovimiento("PR");

        // Act & Assert
        assertFalse(movimiento.esReversible());
    }

    @Test
    void esDefinitivo_ConEstadoPR_DebeRetornarTrue() {
        // Arrange
        movimiento.setSitMovimiento("PR");

        // Act & Assert
        assertTrue(movimiento.esDefinitivo());
    }

    @Test
    void puedeCancelarse_ConEstadoCA_DebeRetornarFalse() {
        // Arrange
        movimiento.setSitMovimiento("CA");

        // Act & Assert
        assertFalse(movimiento.puedeCancelarse());
    }

    @Test
    void puedeTransicionarA_DePVaPR_DebeRetornarTrue() {
        // Arrange
        movimiento.setSitMovimiento("PV");

        // Act & Assert
        assertTrue(movimiento.puedeTransicionarA("PR"));
    }

    @Test
    void puedeTransicionarA_DePVaCA_DebeRetornarTrue() {
        // Arrange
        movimiento.setSitMovimiento("PV");

        // Act & Assert
        assertTrue(movimiento.puedeTransicionarA("CA"));
    }

    @Test
    void puedeTransicionarA_DePRaCA_DebeRetornarTrue() {
        // Arrange
        movimiento.setSitMovimiento("PR");

        // Act & Assert
        assertTrue(movimiento.puedeTransicionarA("CA"));
    }

    @Test
    void puedeTransicionarA_DeCAaCualquier_DebeRetornarFalse() {
        // Arrange
        movimiento.setSitMovimiento("CA");

        // Act & Assert
        assertFalse(movimiento.puedeTransicionarA("PV"));
        assertFalse(movimiento.puedeTransicionarA("PR"));
    }

    @Test
    void puedeTransicionarA_AlMismoEstado_DebeRetornarFalse() {
        // Arrange
        movimiento.setSitMovimiento("PV");

        // Act & Assert
        assertFalse(movimiento.puedeTransicionarA("PV"));
    }

    @Test
    void calcularTotalConceptos_ConConceptosValidos_DebeCalcularCorrectamente() {
        // Act
        BigDecimal total = movimiento.calcularTotalConceptos();

        // Assert
        assertEquals(BigDecimal.valueOf(1000), total);
    }

    @Test
    void calcularTotalConceptos_SinConceptos_DebeRetornarCero() {
        // Arrange
        movimiento.setConceptos(null);

        // Act
        BigDecimal total = movimiento.calcularTotalConceptos();

        // Assert
        assertEquals(BigDecimal.ZERO, total);
    }

    @Test
    void validarCuadreConceptos_ConConceptosCuadrados_DebeRetornarTrue() {
        // Act
        boolean cuadra = movimiento.validarCuadreConceptos();

        // Assert
        assertTrue(cuadra);
    }

    @Test
    void validarCuadreConceptos_ConImporteNetoNull_DebeRetornarFalse() {
        // Arrange
        movimiento.setImpNeto(null);

        // Act
        boolean cuadra = movimiento.validarCuadreConceptos();

        // Assert
        assertFalse(cuadra);
    }

    @Test
    void getDescripcionEstado_ConTodosLosEstados_DebeRetornarDescripcionCorrecta() {
        // Test PV
        movimiento.setSitMovimiento("PV");
        assertEquals("Procesado Virtual", movimiento.getDescripcionEstado());

        // Test PR
        movimiento.setSitMovimiento("PR");
        assertEquals("Procesado Real", movimiento.getDescripcionEstado());

        // Test CA
        movimiento.setSitMovimiento("CA");
        assertEquals("Cancelado", movimiento.getDescripcionEstado());

        // Test estado desconocido
        movimiento.setSitMovimiento("XX");
        assertEquals("Estado Desconocido", movimiento.getDescripcionEstado());
    }

    @Test
    void afectaSaldos_ConMovimientoPRYOperacionValida_DebeRetornarTrue() {
        // Arrange
        movimiento.setSitMovimiento("PR");
        operacion.setCveTipOperacion("I"); // Operación que afecta saldo

        // Act & Assert
        assertTrue(movimiento.afectaSaldos());
    }

    @Test
    void afectaSaldos_ConMovimientoPVYOperacionValida_DebeRetornarFalse() {
        // Arrange
        movimiento.setSitMovimiento("PV");
        operacion.setCveTipOperacion("I"); // Operación que afecta saldo

        // Act & Assert
        assertFalse(movimiento.afectaSaldos());
    }

    @Test
    void afectaSaldos_ConMovimientoPRYOperacionNoAfectaSaldo_DebeRetornarFalse() {
        // Arrange
        movimiento.setSitMovimiento("PR");
        operacion.setCveTipOperacion("N"); // Operación que NO afecta saldo

        // Act & Assert
        assertFalse(movimiento.afectaSaldos());
    }

    @Test
    void getSignoMovimiento_ConOperacionIngreso_DebeRetornarUno() {
        // Arrange
        operacion.setCveTipOperacion("I");

        // Act
        int signo = movimiento.getSignoMovimiento();

        // Assert
        assertEquals(1, signo);
    }

    @Test
    void getSignoMovimiento_ConOperacionDebito_DebeRetornarMenosUno() {
        // Arrange
        operacion.setCveTipOperacion("D");

        // Act
        int signo = movimiento.getSignoMovimiento();

        // Assert
        assertEquals(-1, signo);
    }

    @Test
    void getSignoMovimiento_ConOperacionOtro_DebeRetornarCero() {
        // Arrange
        operacion.setCveTipOperacion("N");

        // Act
        int signo = movimiento.getSignoMovimiento();

        // Assert
        assertEquals(0, signo);
    }

    @Test
    void getSignoMovimiento_SinOperacion_DebeRetornarCero() {
        // Arrange
        movimiento.setOperacion(null);

        // Act
        int signo = movimiento.getSignoMovimiento();

        // Assert
        assertEquals(0, signo);
    }

    @Test
    void calcularImpactoSaldo_ConMovimientoQueAfectaSaldosYIngreso_DebeRetornarPositivo() {
        // Arrange
        movimiento.setSitMovimiento("PR");
        operacion.setCveTipOperacion("I");
        movimiento.setImpNeto(BigDecimal.valueOf(1000));

        // Act
        BigDecimal impacto = movimiento.calcularImpactoSaldo();

        // Assert
        assertEquals(BigDecimal.valueOf(1000), impacto);
    }

    @Test
    void calcularImpactoSaldo_ConMovimientoQueAfectaSaldosYDebito_DebeRetornarNegativo() {
        // Arrange
        movimiento.setSitMovimiento("PR");
        operacion.setCveTipOperacion("D");
        movimiento.setImpNeto(BigDecimal.valueOf(1000));

        // Act
        BigDecimal impacto = movimiento.calcularImpactoSaldo();

        // Assert
        assertEquals(BigDecimal.valueOf(-1000), impacto);
    }

    @Test
    void calcularImpactoSaldo_ConMovimientoQueNoAfectaSaldos_DebeRetornarCero() {
        // Arrange
        movimiento.setSitMovimiento("PV");

        // Act
        BigDecimal impacto = movimiento.calcularImpactoSaldo();

        // Assert
        assertEquals(BigDecimal.ZERO, impacto);
    }
}