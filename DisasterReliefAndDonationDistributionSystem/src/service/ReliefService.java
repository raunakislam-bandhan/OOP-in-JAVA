package service;

import java.io.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import model.Donor;
import model.ReliefParticipant;
import model.VictimFamily;

public class ReliefService implements Distributable {
    private ArrayList<ReliefParticipant> participants = new ArrayList<>();
    private static final String FILE_NAME = "relief_records.txt";

    public ReliefService() {
        loadFromFile();
    }

    @Override
    public boolean addParticipant(ReliefParticipant participant) {
        if (searchById(participant.getId()) != null) {
            return false;
        }
        if (participant instanceof VictimFamily) {
            VictimFamily vf = (VictimFamily) participant;
            if (isDuplicateNID(vf.getNidNumber())) {
                return false;
            }
        }
        participants.add(participant);
        saveToFile();
        return true;
    }

    @Override
    public boolean updateParticipant(ReliefParticipant updated) {
        for (int i = 0; i < participants.size(); i++) {
            ReliefParticipant existing = participants.get(i);
            if (existing.getId().equalsIgnoreCase(updated.getId())) {
                if (!existing.getClass().equals(updated.getClass())) {
                    return false;
                }
                if (updated instanceof VictimFamily) {
                    VictimFamily updatedVf = (VictimFamily) updated;
                    VictimFamily existingVf = (VictimFamily) existing;

                    for (ReliefParticipant p : participants) {
                        if (p instanceof VictimFamily && !p.getId().equalsIgnoreCase(existing.getId())) {
                            if (((VictimFamily) p).getNidNumber().equalsIgnoreCase(updatedVf.getNidNumber())) {
                                return false;
                            }
                        }
                    }
                    updatedVf.setReliefAllocated(existingVf.isReliefAllocated());
                    updatedVf.setReceivedAidType(existingVf.getReceivedAidType());
                    updatedVf.setReceivedCashAmount(existingVf.getReceivedCashAmount());
                    updatedVf.setReceivedItemName(existingVf.getReceivedItemName());
                    updatedVf.setReceivedItemQty(existingVf.getReceivedItemQty());
                    updatedVf.setReceivedItemUnit(existingVf.getReceivedItemUnit());
                }
                participants.set(i, updated);
                saveToFile();
                return true;
            }
        }
        return false;
    }

    @Override
    public ReliefParticipant searchById(String id) {
        for (ReliefParticipant p : participants) {
            if (p.getId().equalsIgnoreCase(id)) {
                return p;
            }
        }
        return null;
    }

    @Override
    public boolean isDuplicateNID(String nid) {
        for (ReliefParticipant p : participants) {
            if (p instanceof VictimFamily) {
                if (((VictimFamily) p).getNidNumber().equalsIgnoreCase(nid)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public String allocateCashRelief(String victimId, double amount) {
        ReliefParticipant p = searchById(victimId);
        if (!(p instanceof VictimFamily)) {
            return "Please select a valid Victim Family record!";
        }
        VictimFamily vf = (VictimFamily) p;
        if (amount <= 0) {
            return "Amount must be greater than 0!";
        }

        // If editing an existing cash delivery, refund previous cash first to check accurate balance
        double refundableCash = (vf.isReliefAllocated() && "Cash (BDT)".equalsIgnoreCase(vf.getReceivedAidType()))
                ? vf.getReceivedCashAmount() : 0.0;
        double available = round2(getAvailableCashFunds() + refundableCash);

        if (amount > available) {
            return "Insufficient Cash Fund! Available balance: " + available + " BDT";
        }

        vf.setReliefAllocated(true);
        vf.setReceivedAidType("Cash (BDT)");
        vf.setReceivedCashAmount(round2(amount));
        vf.setReceivedItemName("N/A");
        vf.setReceivedItemQty(0.0);
        vf.setReceivedItemUnit("N/A");
        saveToFile();
        return "SUCCESS";
    }

    @Override
    public String allocateItemRelief(String victimId, String itemWithUnitKey, double quantity) {
        ReliefParticipant p = searchById(victimId);
        if (!(p instanceof VictimFamily)) {
            return "Please select a valid Victim Family record!";
        }
        VictimFamily vf = (VictimFamily) p;
        if (quantity <= 0) {
            return "Quantity must be greater than 0!";
        }

        Map<String, Double> stock = getAvailableOtherItems();
        double availableQty = stock.getOrDefault(itemWithUnitKey, 0.0);

        // If editing an existing delivery of the same item, add back previous qty before checking stock
        if (vf.isReliefAllocated() && "Others".equalsIgnoreCase(vf.getReceivedAidType())) {
            String prevKey = vf.getReceivedItemName().trim() + " (" + vf.getReceivedItemUnit().trim() + ")";
            if (prevKey.equalsIgnoreCase(itemWithUnitKey)) {
                availableQty = round2(availableQty + vf.getReceivedItemQty());
            }
        }

        if (quantity > availableQty) {
            return "Insufficient Stock for '" + itemWithUnitKey + "'! Available: " + availableQty;
        }

        String itemName = itemWithUnitKey;
        String itemUnit = "";
        int openParen = itemWithUnitKey.lastIndexOf(" (");
        if (openParen > 0 && itemWithUnitKey.endsWith(")")) {
            itemName = itemWithUnitKey.substring(0, openParen);
            itemUnit = itemWithUnitKey.substring(openParen + 2, itemWithUnitKey.length() - 1);
        }

        vf.setReliefAllocated(true);
        vf.setReceivedAidType("Others");
        vf.setReceivedCashAmount(0.0);
        vf.setReceivedItemName(itemName);
        vf.setReceivedItemQty(round2(quantity));
        vf.setReceivedItemUnit(itemUnit);
        saveToFile();
        return "SUCCESS";
    }

    @Override
    public boolean resetVictimDelivery(String victimId) {
        ReliefParticipant p = searchById(victimId);
        if (p instanceof VictimFamily) {
            VictimFamily vf = (VictimFamily) p;
            if (vf.isReliefAllocated()) {
                vf.setReliefAllocated(false);
                vf.setReceivedAidType("None");
                vf.setReceivedCashAmount(0.0);
                vf.setReceivedItemName("N/A");
                vf.setReceivedItemQty(0.0);
                vf.setReceivedItemUnit("N/A");
                saveToFile();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean deleteParticipant(String id) {
        ReliefParticipant p = searchById(id);
        if (p != null) {
            participants.remove(p);
            saveToFile();
            return true;
        }
        return false;
    }

    @Override
    public ArrayList<ReliefParticipant> getAllParticipants() {
        return participants;
    }

    @Override
    public double getAvailableCashFunds() {
        double donated = 0;
        double distributed = 0;
        for (ReliefParticipant p : participants) {
            if (p instanceof Donor) {
                Donor d = (Donor) p;
                if ("Cash (BDT)".equalsIgnoreCase(d.getDonationType())) {
                    donated += d.getCashAmount();
                }
            } else if (p instanceof VictimFamily) {
                VictimFamily vf = (VictimFamily) p;
                if (vf.isReliefAllocated() && "Cash (BDT)".equalsIgnoreCase(vf.getReceivedAidType())) {
                    distributed += vf.getReceivedCashAmount();
                }
            }
        }
        return round2(donated - distributed);
    }

    @Override
    public Map<String, Double> getAvailableOtherItems() {
        Map<String, Double> stock = new LinkedHashMap<>();
        for (ReliefParticipant p : participants) {
            if (p instanceof Donor) {
                Donor d = (Donor) p;
                if ("Others".equalsIgnoreCase(d.getDonationType())) {
                    String key = d.getItemName().trim() + " (" + d.getItemUnit().trim() + ")";
                    stock.put(key, round2(stock.getOrDefault(key, 0.0) + d.getItemQuantity()));
                }
            }
        }
        for (ReliefParticipant p : participants) {
            if (p instanceof VictimFamily) {
                VictimFamily vf = (VictimFamily) p;
                if (vf.isReliefAllocated() && "Others".equalsIgnoreCase(vf.getReceivedAidType())) {
                    String key = vf.getReceivedItemName().trim() + " (" + vf.getReceivedItemUnit().trim() + ")";
                    double remaining = round2(stock.getOrDefault(key, 0.0) - vf.getReceivedItemQty());
                    stock.put(key, Math.max(0.0, remaining));
                }
            }
        }
        return stock;
    }

    @Override
    public int getAvailableOtherItemTypeCount() {
        int activeTypes = 0;
        for (double qty : getAvailableOtherItems().values()) {
            if (qty > 0) activeTypes++;
        }
        return activeTypes;
    }

    private double round2(double val) {
        return Math.round(val * 100.0) / 100.0;
    }

    @Override
    public void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (ReliefParticipant p : participants) {
                writer.write(p.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving records: " + e.getMessage());
        }
    }

    @Override
    public void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        participants.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts[0].equals("DONOR") && parts.length == 10) {
                    participants.add(new Donor(
                        parts[1], parts[2], parts[3], parts[4],
                        parts[5], Double.parseDouble(parts[6]),
                        parts[7], Double.parseDouble(parts[8]), parts[9]
                    ));
                } else if (parts[0].equals("VICTIM") && parts.length == 13) {
                    participants.add(new VictimFamily(
                        parts[1], parts[2], parts[3], parts[4],
                        parts[5], Integer.parseInt(parts[6]), Boolean.parseBoolean(parts[7]),
                        parts[8], Double.parseDouble(parts[9]),
                        parts[10], Double.parseDouble(parts[11]), parts[12]
                    ));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading records: " + e.getMessage());
        }
    }
}