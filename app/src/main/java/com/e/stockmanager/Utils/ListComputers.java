package com.e.stockmanager.Utils;

public class ListComputers {
    private final long id;
    private final String name;
    private final String model;
    private final String serialNumber;
    private final String description;
    private final int quantity;

    public ListComputers(long id, String name, String model,
                         String serialNumber, String description, int quantity) {
        this.id = id;
        this.name = name;
        this.model = model;
        this.serialNumber = serialNumber;
        this.description = description;
        this.quantity = quantity;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getModel() {
        return model;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public String getDescription() {
        return description;
    }

    public int getQuantity() {
        return quantity;
    }
}
