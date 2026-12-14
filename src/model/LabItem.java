//Student ID: 252-35-088

package model;

public abstract class LabItem {
    private final String assetTag;
    private String name;
    private String location;

    public LabItem(String assetTag, String name, String location) {
        this.assetTag = assetTag;
        this.name = name;
        this.location = location;
    }

    public String getAssetTag() {
        return assetTag;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public abstract String getItemType();

    public abstract String getSpecification();

    public abstract String getStatusSummary();

    public abstract boolean isAlertState();

    public abstract String toCsvRow();
}
