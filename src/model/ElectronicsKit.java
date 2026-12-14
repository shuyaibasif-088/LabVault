//Student ID: 252-35-088

package model;

public class ElectronicsKit extends LabItem {
    private String serialNumber;
    private boolean loanedOut;
    private String borrowerName;

    public ElectronicsKit(String assetTag, String name, String location,
                          String serialNumber, boolean loanedOut, String borrowerName) {
        super(assetTag, name, location);
        this.serialNumber = serialNumber;
        this.loanedOut = loanedOut;
        this.borrowerName = loanedOut ? borrowerName : "";
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public boolean isLoanedOut() {
        return loanedOut;
    }

    public void setLoanedOut(boolean loanedOut) {
        this.loanedOut = loanedOut;
        if (!loanedOut) {
            this.borrowerName = "";
        }
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public void setBorrowerName(String borrowerName) {
        this.borrowerName = loanedOut ? borrowerName : "";
    }

    @Override
    public String getItemType() {
        return "Electronics Kit";
    }

    @Override
    public String getSpecification() {
        return "SN: " + serialNumber;
    }

    @Override
    public String getStatusSummary() {
        if (loanedOut) {
            String who = (borrowerName == null || borrowerName.isBlank()) ? "Assigned" : borrowerName;
            return "Loaned Out (" + who + ")";
        }
        return "Available";
    }

    @Override
    public boolean isAlertState() {
        return loanedOut;
    }

    @Override
    public String toCsvRow() {
        return String.join(",",
                "KIT",
                escape(getAssetTag()),
                escape(getName()),
                escape(getLocation()),
                escape(serialNumber),
                String.valueOf(loanedOut),
                escape(borrowerName)
        );
    }

    private String escape(String val) {
        if (val == null) return "";
        return val.replace(",", ";").trim();
    }
}
