package com.e.stockmanager.Utils;

public class ListComponents {
    private final long id;
    private final String partNumber;
    private final String type;
    private final String packageName;
    private final String packageBeside;
    private final String description;
    private final String imagePath;
    private final String dataSheetPath;
    private final int qty;

    public ListComponents(String partNumber, String packageBeside, String description, int qty) {
        this(0, partNumber, "", "", packageBeside, description, "", "", qty);
    }

    public ListComponents(long id, String partNumber, String type, String packageName,
                          String packageBeside, String description, String imagePath,
                          String dataSheetPath, int qty) {
        this.id = id;
        this.partNumber = partNumber;
        this.type = type;
        this.packageName = packageName;
        this.packageBeside = packageBeside;
        this.description = description;
        this.imagePath = imagePath;
        this.dataSheetPath = dataSheetPath;
        this.qty = qty;
    }

    public long getId() {
        return id;
    }

    public String getPartNumber() {
        return partNumber;
    }

    public String getType() {
        return type;
    }

    public String getPackageName() {
        return packageName;
    }

    public String getDescription() {
        return description;
    }

    public String getPackage_Beside() {
        return packageBeside;
    }

    public String getDataSheetPath() {
        return dataSheetPath;
    }

    public String getImagePath() {
        return imagePath;
    }

    public int getQty() {
        return qty;
    }
}
