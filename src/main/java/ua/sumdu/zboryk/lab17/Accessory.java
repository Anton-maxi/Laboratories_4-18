package ua.sumdu.zboryk.lab17;

import java.util.Objects;

/**
 * Аксесуар: одяг із додатковою характеристикою виду (шарф, шапка, ремінь тощо).
 */
public class Accessory extends Clothes {
    private String category;

    /**
     * Створює аксесуар зі значеннями за замовчуванням: базові поля як у {@link Clothes#Clothes()},
     * вид {@code "none"}.
     */
    public Accessory() {
        super();
        this.category = "none";
    }

    /**
     * Створює аксесуар з перевіркою всіх значень.
     * @param name     назва, не {@code null} і не порожня
     * @param size     розмір, не {@code null}
     * @param material матеріал, не {@code null} і не порожній
     * @param sexType  стать, не {@code null}
     * @param price    ціна, більша за 0
     * @param brand    бренд, не {@code null} і не порожній
     * @param category вид аксесуара, не {@code null} і не порожній
     * @throws InvalidClothesDataException якщо будь-яке значення некоректне
     */
    public Accessory(String name, ClothingSize size, String material, Gender sexType,
                     double price, String brand, String category) {
        super(name, size, material, sexType, price, brand);
        setCategory(category);
    }

    /**
     * Повертає вид аксесуара.
     * @return вид
     */
    public String getCategory() {
        return category;
    }

    /**
     * Задає вид аксесуара.
     * @param category вид, не {@code null}, не порожній і без символу {@code ;}
     * @throws InvalidClothesDataException якщо значення некоректне
     */
    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new InvalidClothesDataException("Вид аксесуара не може бути порожнім");
        }
        if (category.contains(";")) {
            throw new InvalidClothesDataException("Вид аксесуара не може містити символ \";\"");
        }
        this.category = category;
    }

    /**
     * Створює новий аксесуар з тими самими значеннями полів.
     * @return копія з новим UUID
     */
    @Override
    public Clothes copy() {
        return new Accessory(getName(), getSize(), getMaterial(), getSexType(), getPrice(), getBrand(), getCategory());
    }

    /**
     * Повертає текстове подання аксесуара: усі поля одягу та вид.
     * @return рядок із типом, базовими полями й видом аксесуара
     */
    @Override
    public String toString() {
        return super.toString() + "\ncategory = '" + category + "'";
    }

    /**
     * Повертає рядок для збереження у файл: поля одягу з {@link Clothes#toFileString()}
     * і через {@code "; "} вид аксесуара.
     * @return рядок із типом, базовими полями й видом аксесуара
     */
    @Override
    public String toFileString() {
        return super.toFileString() + "; " + category;
    }

    /**
     * Порівнює аксесуари за значеннями всіх полів, включно з видом.
     * @param obj об'єкт для порівняння
     * @return {@code true}, якщо {@code obj} є аксесуаром з однаковими значеннями всіх полів
     */
    @Override
    public boolean equals(Object obj) {
        if (super.equals(obj)) {
            Accessory other = (Accessory) obj;
            return Objects.equals(category, other.category);
        }
        return false;
    }
}
