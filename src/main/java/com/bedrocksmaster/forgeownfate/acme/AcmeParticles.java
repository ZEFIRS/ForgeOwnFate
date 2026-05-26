package com.bedrocksmaster.forgeownfate.acme;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class AcmeParticles {

    public static void spawn(ServerPlayer player) {
        // Получаем мир и координаты игрока
        ServerLevel level = (ServerLevel) player.level();
        double x = player.getX();
        double y = player.getY() + 1.0; // чуть выше головы
        double z = player.getZ();

        // Количество частиц
        int count = 1;

        // Рассеивание частиц по XYZ
        double dx = 0.5;
        double dy = 1.0;
        double dz = 0.5;

        // Скорость частиц
        double speed = 0.05;

        // Генерируем частицы для игрока
        level.sendParticles(// показываем только этому игроку
                ParticleTypes.END_ROD,   // тип частиц// force = игнорирует настройки графики
                x, y, z,                 // координаты
                count,                    // количество
                dx, dy, dz,               // spread по XYZ
                speed                     // скорость
        );
    }
}
