package model;

public class VictimFamily extends ReliefParticipant {
    private String nidNumber;
    private int familyMembers;
    private boolean reliefAllocated;
    private String receivedAidType;      // "None", "Cash (BDT)", or "Others"
    private double receivedCashAmount;
    private String receivedItemName;
    private double receivedItemQty;      // Supports fractional values
    private String receivedItemUnit;

    public VictimFamily(String id, String name, String phone, String district,
                        String nidNumber, int familyMembers, boolean reliefAllocated,
                        String receivedAidType, double receivedCashAmount,
                        String receivedItemName, double receivedItemQty, String receivedItemUnit) {
        super(id, name, phone, district);
        this.nidNumber = nidNumber;
        this.familyMembers = familyMembers;
        this.reliefAllocated = reliefAllocated;
        this.receivedAidType = receivedAidType;
        this.receivedCashAmount = receivedCashAmount;
        this.receivedItemName = receivedItemName;
        this.receivedItemQty = receivedItemQty;
        this.receivedItemUnit = receivedItemUnit;
    }

    public String getNidNumber() { return nidNumber; }
    public int getFamilyMembers() { return familyMembers; }
    public boolean isReliefAllocated() { return reliefAllocated; }
    public String getReceivedAidType() { return receivedAidType; }
    public double getReceivedCashAmount() { return receivedCashAmount; }
    public String getReceivedItemName() { return receivedItemName; }
    public double getReceivedItemQty() { return receivedItemQty; }
    public String getReceivedItemUnit() { return receivedItemUnit; }

    public void setFamilyMembers(int familyMembers) { this.familyMembers = familyMembers; }
    public void setReliefAllocated(boolean reliefAllocated) { this.reliefAllocated = reliefAllocated; }
    public void setReceivedAidType(String receivedAidType) { this.receivedAidType = receivedAidType; }
    public void setReceivedCashAmount(double receivedCashAmount) { this.receivedCashAmount = receivedCashAmount; }
    public void setReceivedItemName(String receivedItemName) { this.receivedItemName = receivedItemName; }
    public void setReceivedItemQty(double receivedItemQty) { this.receivedItemQty = receivedItemQty; }
    public void setReceivedItemUnit(String receivedItemUnit) { this.receivedItemUnit = receivedItemUnit; }

    @Override
    public String getRoleType() {
        return "Victim Family";
    }

    @Override
    public String getSummary() {
        if (!reliefAllocated) {
            return "NID: " + nidNumber + " | Members: " + familyMembers + " [Pending Aid]";
        }
        if ("Cash (BDT)".equalsIgnoreCase(receivedAidType)) {
            return "NID: " + nidNumber + " | Delivered: " + receivedCashAmount + " BDT";
        } else {
            return "NID: " + nidNumber + " | Delivered: " + receivedItemName +
                   " (" + receivedItemQty + " " + receivedItemUnit + ")";
        }
    }

    @Override
    public String toFileString() {
        String safeItem = (receivedItemName == null || receivedItemName.isEmpty())
                ? "N/A"
                : receivedItemName.replace("|", "/");
        String safeUnit = (receivedItemUnit == null || receivedItemUnit.isEmpty())
                ? "N/A"
                : receivedItemUnit;
        return "VICTIM|" + getId() + "|" + getName() + "|" + getPhone() + "|" +
               getDistrict() + "|" + nidNumber + "|" + familyMembers + "|" + reliefAllocated + "|" +
               receivedAidType + "|" + receivedCashAmount + "|" + safeItem + "|" +
               receivedItemQty + "|" + safeUnit;
    }
}