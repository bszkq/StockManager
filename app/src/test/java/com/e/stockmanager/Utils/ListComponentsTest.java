package com.e.stockmanager.Utils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ListComponentsTest {
    @Test
    public void componentRetainsStockFields() {
        ListComponents component = new ListComponents(
                7, "STM32", "MCU", "LQFP",
                "32-bit", "ARM Cortex-M", "stm32.img", "", 12);

        assertEquals(7, component.getId());
        assertEquals("STM32", component.getPartNumber());
        assertEquals("MCU", component.getType());
        assertEquals("LQFP", component.getPackageName());
        assertEquals("32-bit", component.getPackage_Beside());
        assertEquals("ARM Cortex-M", component.getDescription());
        assertEquals("stm32.img", component.getImagePath());
        assertEquals(12, component.getQty());
    }
}
