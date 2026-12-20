package model;

public abstract class ReliefParticipant {
    private String id;
    private String name;
    private String phone;
    private String district;

    public ReliefParticipant(String id, String name, String phone, String district) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.district = district;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getDistrict() { return district; }

    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setDistrict(String district) { this.district = district; }

    public abstract String getRoleType();
    public abstract String getSummary();
    public abstract String toFileString();
}