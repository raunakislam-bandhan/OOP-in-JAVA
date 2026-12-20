package service;

import java.util.ArrayList;
import java.util.Map;
import model.ReliefParticipant;

public interface Distributable {
    boolean addParticipant(ReliefParticipant participant);
    boolean updateParticipant(ReliefParticipant updatedParticipant);
    ReliefParticipant searchById(String id);
    boolean isDuplicateNID(String nid);
    String allocateCashRelief(String victimId, double amount);
    String allocateItemRelief(String victimId, String itemWithUnitKey, double quantity);
    boolean resetVictimDelivery(String victimId);
    boolean deleteParticipant(String id);
    ArrayList<ReliefParticipant> getAllParticipants();
    double getAvailableCashFunds();
    Map<String, Double> getAvailableOtherItems();
    int getAvailableOtherItemTypeCount();
    void saveToFile();
    void loadFromFile();
}