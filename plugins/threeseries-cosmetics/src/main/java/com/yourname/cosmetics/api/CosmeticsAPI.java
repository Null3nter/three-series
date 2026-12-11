package com.yourname.cosmetics.api;

import com.yourname.cosmetics.registry.CosmeticRegistry;
import com.yourname.cosmetics.equip.EquipManager;
import java.util.UUID;

public interface CosmeticsAPI {
    CosmeticRegistry getRegistry();
    EquipManager getEquipManager();
    boolean unlock(UUID playerId, String cosmeticId);
    boolean isUnlocked(UUID playerId, String cosmeticId);
}
