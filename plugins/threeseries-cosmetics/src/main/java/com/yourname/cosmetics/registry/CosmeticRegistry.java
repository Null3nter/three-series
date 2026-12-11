package com.yourname.cosmetics.registry;

import com.yourname.cosmetics.api.Cosmetic;
import com.yourname.cosmetics.api.CosmeticType;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CosmeticRegistry {
    private final Map<String, Cosmetic> cosmetics = new ConcurrentHashMap<>();
    private final Map<CosmeticType, List<Cosmetic>> byType = new ConcurrentHashMap<>();

    public void register(Cosmetic cosmetic) {
        cosmetics.put(cosmetic.getId(), cosmetic);
        byType.computeIfAbsent(cosmetic.getType(), k -> new ArrayList<>()).add(cosmetic);
    }

    public void unregister(String id) {
        Cosmetic cosmetic = cosmetics.remove(id);
        if (cosmetic != null) {
            List<Cosmetic> typeList = byType.get(cosmetic.getType());
            if (typeList != null) {
                typeList.remove(cosmetic);
            }
        }
    }

    public Cosmetic get(String id) {
        return cosmetics.get(id);
    }

    public boolean exists(String id) {
        return cosmetics.containsKey(id);
    }

    public List<Cosmetic> getByType(CosmeticType type) {
        return byType.getOrDefault(type, Collections.emptyList());
    }

    public Collection<Cosmetic> getAll() {
        return Collections.unmodifiableCollection(cosmetics.values());
    }

    public int size() {
        return cosmetics.size();
    }
}
