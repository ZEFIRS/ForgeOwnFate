package com.bedrocksmaster.forgeownfate.fx;

import net.minecraft.resources.ResourceLocation;

/**
 * Каталог Photon-FX, используемых модом.
 *
 * <p>Хранит только {@link ResourceLocation}-идентификаторы — это
 * server-safe данные. Сами {@link com.lowdragmc.photon.client.fx.FX}
 * объекты собираются на клиенте по требованию через
 * {@link com.lowdragmc.photon.client.fx.FXHelper#getFX(ResourceLocation)}
 * (там же внутренний кеш), поэтому держать их как поля уровня класса нельзя:
 * статическая инициализация дёрнула бы {@code Minecraft.getInstance()} и
 * упала на dedicated server.</p>
 */
public final class PhotonFXRegistrator {

    public static final ResourceLocation ACMEFX_HUMAN =
            ResourceLocation.fromNamespaceAndPath("photon", "acme_human");

    private PhotonFXRegistrator() {}
}
