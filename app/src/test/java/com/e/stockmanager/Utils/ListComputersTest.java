package com.e.stockmanager.Utils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ListComputersTest {
    @Test
    public void computerRetainsInventoryFields() {
        ListComputers computer = new ListComputers(
                3, "Assembly PC", "B650", "SN-100", "Primary workstation", 1);

        assertEquals(3, computer.getId());
        assertEquals("Assembly PC", computer.getName());
        assertEquals("B650", computer.getModel());
        assertEquals("SN-100", computer.getSerialNumber());
        assertEquals("Primary workstation", computer.getDescription());
        assertEquals(1, computer.getQuantity());
    }
}
