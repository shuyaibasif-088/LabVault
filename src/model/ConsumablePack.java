//Student ID: 252-35-088

package model;

public class ConsumablePack extends LabItem {
    private int quantity;
    private int reorderThreshold;

    public ConsumablePack(String assetTag, String name, String location,
                          int quantity, int reorderThreshold) {
        super(assetTag, name, location);
        this.quantity = quantity;
        this.reorderThreshold = reorderThreshold;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getReorderThreshold() {
        return reorderThreshold;
    }

    public void setReorderThreshold(int reorderThreshold) {
        this.reorderThreshold = reorderThreshold;
    }

    @Override
    public String getItemType() {
        return "Consumable Pack";
    }

    @Override
    public String getSpecification() {
        return "Min Alert: " + reorderThreshold + " units";
    }

    @Override
    public String getStatusSummary() {
        if (quantity <= reorderThreshold) {
            return "Low Stock (" + quantity + " left)";
        }
        return "In Stock (" + quantity + " units)";
    }

    @Override
    public boolean isAlertState() {
        return quantity <= reorderThreshold;
    }

    @Override
    public String toCsvRow() {
        return String.join(",",
                "CON",
                escape(getAssetTag()),
                escape(getName()),
                escape(getLocation()),
                String.valueOf(quantity),
                String.valueOf(reorderThreshold),
                ""
        );
    }

    private String escape(String val) {
        if (val == null) return "";
        return val.replace(",", ";").trim();
    }
}
