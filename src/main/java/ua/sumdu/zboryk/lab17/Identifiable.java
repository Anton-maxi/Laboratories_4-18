package ua.sumdu.zboryk.lab17;

import java.util.UUID;

/**
 * Об'єкт, який має унікальний ідентифікатор.
 */
public interface Identifiable {
    /**
     * Повертає унікальний ідентифікатор об'єкта.
     * @return UUID
     */
    UUID getUuid();
}