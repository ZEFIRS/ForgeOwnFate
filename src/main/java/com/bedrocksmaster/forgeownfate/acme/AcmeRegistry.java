package com.bedrocksmaster.forgeownfate.acme;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class AcmeRegistry {
    private static final Map<String, Acme> ACMES = new HashMap<>();

    public static void register(Acme acme) {
        ACMES.put(acme.id(), acme);
    }

    public static Acme get(String id) {
        return ACMES.get(id);
    }

    public static Collection<String> ids() {
        return ACMES.keySet();
    }
}
