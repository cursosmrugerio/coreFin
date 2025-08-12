package com.financiero.core.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PfinPreMovimientoTest {

    private PfinPreMovimiento preMovimiento;
    private List<PfinPreMovimientoDet> conceptos;

    @BeforeEach
    void setUp() {
        preMovimiento = new PfinPreMovimiento();
        preMovimiento.setSitPreMovimiento("NP");
        preMovimiento.setImpNeto(BigDecimal.valueOf(1000));

        conceptos = new ArrayList<>();
        
        PfinPreMovimientoDet concepto1 = new PfinPreMovimientoDet();
        concepto1.setImpConcepto(BigDecimal.valueOf(800));
        conceptos.add(concepto1);
        
        PfinPreMovimientoDet concepto2 = new PfinPreMovimientoDet();
        concepto2.setImpConcepto(BigDecimal.valueOf(200));
        conceptos.add(concepto2);
        
        preMovimiento.setConceptos(conceptos);
    }

    @Test
    void esNoProcesado_ConEstadoNP_DebeRetornarTrue() {
        // Arrange
        preMovimiento.setSitPreMovimiento("NP");

        // Act & Assert
        assertTrue(preMovimiento.esNoProcesado());
    }

    @Test
    void esNoProcesado_ConEstadoPV_DebeRetornarFalse() {
        // Arrange
        preMovimiento.setSitPreMovimiento("PV");

        // Act & Assert
        assertFalse(preMovimiento.esNoProcesado());
    }

    @Test
    void esProcesadoVirtual_ConEstadoPV_DebeRetornarTrue() {
        // Arrange
        preMovimiento.setSitPreMovimiento("PV");

        // Act & Assert
        assertTrue(preMovimiento.esProcesadoVirtual());
    }

    @Test
    void esProcesadoReal_ConEstadoPR_DebeRetornarTrue() {
        // Arrange
        preMovimiento.setSitPreMovimiento("PR");

        // Act & Assert
        assertTrue(preMovimiento.esProcesadoReal());
    }

    @Test
    void esCancelado_ConEstadoCA_DebeRetornarTrue() {
        // Arrange
        preMovimiento.setSitPreMovimiento("CA");

        // Act & Assert
        assertTrue(preMovimiento.esCancelado());
    }

    @Test
    void puedeModificarse_ConEstadoNP_DebeRetornarTrue() {
        // Arrange
        preMovimiento.setSitPreMovimiento("NP");

        // Act & Assert
        assertTrue(preMovimiento.puedeModificarse());
    }

    @Test
    void puedeModificarse_ConEstadoPV_DebeRetornarFalse() {
        // Arrange
        preMovimiento.setSitPreMovimiento("PV");

        // Act & Assert
        assertFalse(preMovimiento.puedeModificarse());
    }

    @Test
    void puedeProcesarse_ConEstadoNP_DebeRetornarTrue() {
        // Arrange
        preMovimiento.setSitPreMovimiento("NP");

        // Act & Assert
        assertTrue(preMovimiento.puedeProcesarse());
    }

    @Test
    void puedeProcesarse_ConEstadoPV_DebeRetornarTrue() {
        // Arrange
        preMovimiento.setSitPreMovimiento("PV");

        // Act & Assert
        assertTrue(preMovimiento.puedeProcesarse());
    }

    @Test
    void puedeCancelarse_ConEstadoCA_DebeRetornarFalse() {
        // Arrange
        preMovimiento.setSitPreMovimiento("CA");

        // Act & Assert
        assertFalse(preMovimiento.puedeCancelarse());
    }

    @Test
    void puedeTransicionarA_DeNPaPV_DebeRetornarTrue() {
        // Arrange
        preMovimiento.setSitPreMovimiento("NP");

        // Act & Assert
        assertTrue(preMovimiento.puedeTransicionarA("PV"));
    }

    @Test
    void puedeTransicionarA_DeNPaPR_DebeRetornarTrue() {
        // Arrange
        preMovimiento.setSitPreMovimiento("NP");

        // Act & Assert
        assertTrue(preMovimiento.puedeTransicionarA("PR"));
    }

    @Test
    void puedeTransicionarA_DeNPaCA_DebeRetornarTrue() {
        // Arrange
        preMovimiento.setSitPreMovimiento("NP");

        // Act & Assert
        assertTrue(preMovimiento.puedeTransicionarA("CA"));
    }

    @Test
    void puedeTransicionarA_DePVaNP_DebeRetornarFalse() {
        // Arrange
        preMovimiento.setSitPreMovimiento("PV");

        // Act & Assert
        assertFalse(preMovimiento.puedeTransicionarA("NP"));
    }

    @Test
    void puedeTransicionarA_DePVaPR_DebeRetornarTrue() {
        // Arrange
        preMovimiento.setSitPreMovimiento("PV");

        // Act & Assert
        assertTrue(preMovimiento.puedeTransicionarA("PR"));
    }

    @Test
    void puedeTransicionarA_DeCAaCualquier_DebeRetornarFalse() {
        // Arrange
        preMovimiento.setSitPreMovimiento("CA");

        // Act & Assert
        assertFalse(preMovimiento.puedeTransicionarA("NP"));
        assertFalse(preMovimiento.puedeTransicionarA("PV"));
        assertFalse(preMovimiento.puedeTransicionarA("PR"));
    }

    @Test
    void puedeTransicionarA_AlMismoEstado_DebeRetornarFalse() {
        // Arrange
        preMovimiento.setSitPreMovimiento("NP");

        // Act & Assert
        assertFalse(preMovimiento.puedeTransicionarA("NP"));
    }

    @Test
    void puedeTransicionarA_ConEstadoNull_DebeRetornarFalse() {
        // Arrange
        preMovimiento.setSitPreMovimiento("NP");

        // Act & Assert
        assertFalse(preMovimiento.puedeTransicionarA(null));
    }

    @Test
    void calcularTotalConceptos_ConConceptosValidos_DebeCalcularCorrectamente() {
        // Act
        BigDecimal total = preMovimiento.calcularTotalConceptos();

        // Assert
        assertEquals(BigDecimal.valueOf(1000), total);
    }

    @Test
    void calcularTotalConceptos_SinConceptos_DebeRetornarCero() {
        // Arrange
        preMovimiento.setConceptos(null);

        // Act
        BigDecimal total = preMovimiento.calcularTotalConceptos();

        // Assert
        assertEquals(BigDecimal.ZERO, total);
    }

    @Test
    void calcularTotalConceptos_ConListaVacia_DebeRetornarCero() {
        // Arrange
        preMovimiento.setConceptos(new ArrayList<>());

        // Act
        BigDecimal total = preMovimiento.calcularTotalConceptos();

        // Assert
        assertEquals(BigDecimal.ZERO, total);
    }

    @Test
    void validarCuadreConceptos_ConConceptosCuadrados_DebeRetornarTrue() {
        // Act
        boolean cuadra = preMovimiento.validarCuadreConceptos();

        // Assert
        assertTrue(cuadra);
    }

    @Test
    void validarCuadreConceptos_ConConceptosNoCuadrados_DebeRetornarFalse() {
        // Arrange
        preMovimiento.setImpNeto(BigDecimal.valueOf(1500)); // Diferente al total de conceptos

        // Act
        boolean cuadra = preMovimiento.validarCuadreConceptos();

        // Assert
        assertFalse(cuadra);
    }

    @Test
    void validarCuadreConceptos_ConImporteNetoNull_DebeRetornarFalse() {
        // Arrange
        preMovimiento.setImpNeto(null);

        // Act
        boolean cuadra = preMovimiento.validarCuadreConceptos();

        // Assert
        assertFalse(cuadra);
    }

    @Test
    void fueProcesado_ConIdMovimientoAsignado_DebeRetornarTrue() {
        // Arrange
        preMovimiento.setIdMovimiento(123L);

        // Act & Assert
        assertTrue(preMovimiento.fueProcesado());
    }

    @Test
    void fueProcesado_SinIdMovimiento_DebeRetornarFalse() {
        // Arrange
        preMovimiento.setIdMovimiento(null);

        // Act & Assert
        assertFalse(preMovimiento.fueProcesado());
    }

    @Test
    void getDescripcionEstado_ConTodosLosEstados_DebeRetornarDescripcionCorrecta() {
        // Test NP
        preMovimiento.setSitPreMovimiento("NP");
        assertEquals("No Procesado", preMovimiento.getDescripcionEstado());

        // Test PV
        preMovimiento.setSitPreMovimiento("PV");
        assertEquals("Procesado Virtual", preMovimiento.getDescripcionEstado());

        // Test PR
        preMovimiento.setSitPreMovimiento("PR");
        assertEquals("Procesado Real", preMovimiento.getDescripcionEstado());

        // Test CA
        preMovimiento.setSitPreMovimiento("CA");
        assertEquals("Cancelado", preMovimiento.getDescripcionEstado());

        // Test estado desconocido
        preMovimiento.setSitPreMovimiento("XX");
        assertEquals("Estado Desconocido", preMovimiento.getDescripcionEstado());
    }
}