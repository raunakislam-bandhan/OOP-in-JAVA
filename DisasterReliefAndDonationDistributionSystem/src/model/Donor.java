package model;

public class Donor extends ReliefParticipant {
    private String donationType;    // "Cash (BDT)" or "Others"
    private double cashAmount;      // Used when Cash (BDT)
    private String itemName;        // Used when Others (e.g., Rice, Oil, Medicine)
    private double itemQuantity;    // Supports fractional values (e.g., 12.5)
    private String itemUnit;        // e.g., kg, Liter, Pieces, Packs, Boxes

    public Donor(String id, String name, String phone, String district,
                 String donationType, double cashAmount, String itemName,
                 double itemQuantity, String itemUnit) {
        super(id, name, phone, district);
        this.donationType = donationType;
        this.cashAmount = cashAmount;
        this.itemName = itemName;
        this.itemQuantity = itemQuantity;
        this.itemUnit = itemUnit;
    }

    public String getDonationType() { return donationType; }
    public double getCashAmount() { return cashAmount; }
    public String getItemName() { return itemName; }
    public double getItemQuantity() { return itemQuantity; }
    public String getItemUnit() { return itemUnit; }

    public void setDonationType(String donationType) { this.donationType = donationType; }
    public void setCashAmount(double cashAmount) { this.cashAmount = cashAmount; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public void setItemQuantity(double itemQuantity) { this.itemQuantity = itemQuantity; }
    public void setItemUnit(String itemUnit) { this.itemUnit = itemUnit; }

    @Override
    public String getRoleType() {
        return "Donor";
    }

    @Override
    public String getSummary() {
        if ("Cash (BDT)".equalsIgnoreCase(donationType)) {
            return "Cash Donation: " + cashAmount + " BDT";
        } else {
            return "Other Aid: " + itemName + " (" + itemQuantity + " " + itemUnit + ")";
        }
    }

    @Override
    public String toFileString() {
        String safeItem = (itemName == null || itemName.isEmpty())
                ? "N/A"
                : itemName.replace("|", "/").replace("\n", " ");
        String safeUnit = (itemUnit == null || itemUnit.isEmpty()) ? "N/A" : itemUnit;
        return "DONOR|" + getId() + "|" + getName() + "|" + getPhone() + "|" +
               getDistrict() + "|" + donationType + "|" + cashAmount + "|" +
               safeItem + "|" + itemQuantity + "|" + safeUnit;
    }
}