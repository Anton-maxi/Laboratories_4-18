package ua.sumdu.zboryk.lab17;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Objects;
import java.util.UUID;

/**
 * Магазин одягу: зберігає товари в колекції {@link ArrayList} і кількість кожного товару
 * в другій колекції з тими самими індексами: кількість товару {@code clothes.get(i)}
 * лежить у {@code quantities.get(i)}. Обидва списки змінюються лише методами цього класу,
 * тому ця відповідність не порушується. Однаковим вважається товар, для якого
 * {@link Clothes#equals(Object)} повертає {@code true}.
 */
public class Store {
    /**
     * Назва магазину.
     */
    private String name;
    /**
     * Товари магазину, кожен лише один раз.
     */
    private ArrayList<Clothes> clothes = new ArrayList<>();
    /**
     * Кількість кожного товару; індекс збігається з індексом у {@code clothes}.
     */
    private ArrayList<Integer> quantities = new ArrayList<>();

    /**
     * Створює порожній магазин із заданою назвою.
     *
     * @param name назва магазину, не {@code null} і не порожня
     * @throws InvalidClothesDataException якщо назва некоректна
     */
    public Store(String name) {
        setName(name);
    }

    /**
     * Створює порожній магазин із назвою {@code "none"}.
     */
    public Store() {
        this.name = "none";
    }

    /**
     * Конструктор копіювання: створює магазин з тією самою назвою і власними копіями обох списків.
     * Копіювання поверхневе: нові списки містять посилання на ті самі об'єкти одягу, тому
     * додавання товару в один магазин не змінює інший, а зміна полів спільного об'єкта
     * через сетер видна в обох.
     *
     * @param other магазин, який копіюється, не {@code null}
     * @throws InvalidClothesDataException якщо {@code other} дорівнює {@code null}
     */
    public Store(Store other) {
        if (other == null) throw new InvalidClothesDataException("Об'єкт для копіювання не може бути null");
        setName(other.getName());
        clothes = new ArrayList<>(other.clothes);
        quantities = new ArrayList<>(other.quantities);
    }

    /**
     * Повертає назву магазину.
     *
     * @return назва
     */
    public String getName() {
        return name;
    }

    /**
     * Задає назву магазину.
     *
     * @param name назва, не {@code null} і не порожня
     * @throws InvalidClothesDataException якщо назва некоректна
     */
    public void setName(String name) {
        if (name == null || name.isEmpty()) throw new InvalidClothesDataException("Ім’я не може бути порожнім!");
        this.name = name;
    }

    /**
     * Повертає товар за номером у магазині.
     *
     * @param index номер товару від 0 до {@code size() - 1}
     * @return товар
     * @throws IndexOutOfBoundsException якщо номер виходить за межі
     */
    public Clothes getClothes(int index) {
        return this.clothes.get(index);
    }

    /**
     * Повертає кількість товару за його номером у магазині.
     *
     * @param index номер товару від 0 до {@code size() - 1}
     * @return кількість цього товару
     * @throws IndexOutOfBoundsException якщо номер виходить за межі
     */
    public int getQuantity(int index) {
        return this.quantities.get(index);
    }

    /**
     * Повертає кількість різних товарів у магазині (а не загальну кількість речей).
     *
     * @return кількість різних товарів
     */
    public int size() {
        return this.clothes.size();
    }

    /**
     * Додає товар у магазин. Якщо такий самий товар (за {@link Clothes#equals(Object)}) уже є,
     * збільшує його кількість на {@code quantity}, інакше додає товар у кінець колекції
     * разом із його кількістю.
     *
     * @param cl       товар, не {@code null}
     * @param quantity кількість, більша за 0
     * @throws InvalidClothesDataException якщо товар дорівнює {@code null} або кількість не додатна
     */
    public void addNewClothes(Clothes cl, int quantity) {
        if (cl == null) throw new InvalidClothesDataException("Об'єкта не існує");
        if (quantity <= 0) throw new InvalidClothesDataException("Кількість повинна бути додатною");
        int index = clothes.indexOf(cl);
        if (index == -1) {
            if (searchByUuid(cl.getUuid().toString()) != null) {
                throw new InvalidClothesDataException("Товар з таким UUID уже є: " + cl.getUuid());
            }
            clothes.add(cl);
            quantities.add(quantity);
        } else {
            quantities.set(index, getQuantity(index) + quantity);
        }
    }

    /**
     * Замінює товар у магазині новим об'єктом. Товар шукається за {@link Clothes#equals(Object)}.
     * Новий об'єкт стає на місце старого, отримує його UUID, а кількість товару не змінюється.
     *
     * @param existingObject товар, який потрібно змінити
     * @param newObject      об'єкт з новими даними, не {@code null}
     * @return {@code true}, якщо оновлення виконано, або {@code false}, якщо товар не знайдено
     * @throws InvalidClothesDataException якщо новий об'єкт {@code null} або такий самий товар уже є в магазині
     */
    public boolean update(Clothes existingObject, Clothes newObject) {
        if (newObject == null) throw new InvalidClothesDataException("Новий об'єкт не може бути null");
        int index = clothes.indexOf(existingObject);
        if (index == -1) {
            return false;
        }
        int sameIndex = clothes.indexOf(newObject);
        if (sameIndex != -1 && sameIndex != index) {
            throw new InvalidClothesDataException("Такий самий товар уже є в магазині");
        }
        newObject.setUuid(clothes.get(index).getUuid());
        clothes.set(index, newObject);
        return true;
    }

    /**
     * Видаляє товар з магазину разом з його кількістю. Товар шукається за {@link Clothes#equals(Object)}.
     *
     * @param existingObject товар, який потрібно видалити
     * @return {@code true}, якщо видалення виконано, або {@code false}, якщо товар не знайдено
     */
    public boolean delete(Clothes existingObject) {
        int index = clothes.indexOf(existingObject);
        if (index == -1) {
            return false;
        }
        clothes.remove(index);
        quantities.remove(index);
        return true;
    }

    /**
     * Шукає одяг заданого бренду без урахування регістру та пробілів на початку й у кінці.
     * Список {@code clothes} не змінюється: знайдені об'єкти додаються в новий список.
     *
     * @param brand бренд для пошуку
     * @return новий список з усіма знайденими об'єктами (порожній, якщо збігів немає)
     */
    public ArrayList<Clothes> searchByBrand(String brand) {
        ArrayList<Clothes> found = new ArrayList<>();
        for (int i = 0; i < clothes.size(); i += 1) {
            Clothes item = clothes.get(i);
            if (item.getBrand().equalsIgnoreCase(brand.trim())) {
                found.add(item);
            }
        }
        return found;
    }

    /**
     * Шукає одяг заданого типу. Тип порівнюється з точною назвою класу об'єкта.
     * Список {@code clothes} не змінюється: знайдені об'єкти додаються в новий список.
     *
     * @param typeName назва класу ({@code Pants}, {@code Shirts}, {@code Jacket}, {@code Dress} або {@code Accessory})
     * @return новий список з усіма знайденими об'єктами (порожній, якщо збігів немає)
     */
    public ArrayList<Clothes> searchByType(String typeName) {
        ArrayList<Clothes> found = new ArrayList<>();
        for (int i = 0; i < clothes.size(); i += 1) {
            Clothes item = clothes.get(i);
            if (Objects.equals(typeName, item.getClass().getSimpleName())) {
                found.add(item);
            }
        }
        return found;
    }

    /**
     * Шукає одяг, ціна якого лежить у діапазоні від {@code min} до {@code max} включно.
     * Список {@code clothes} не змінюється: знайдені об'єкти додаються в новий список.
     *
     * @param min мінімальна ціна
     * @param max максимальна ціна
     * @return новий список з усіма знайденими об'єктами (порожній, якщо збігів немає)
     */
    public ArrayList<Clothes> searchByPrice(double min, double max) {
        ArrayList<Clothes> found = new ArrayList<>();
        for (int i = 0; i < clothes.size(); i += 1) {
            Clothes item = clothes.get(i);
            if (item.getPrice() >= min && item.getPrice() <= max) {
                found.add(item);
            }
        }
        return found;
    }

    /**
     * Шукає одяг заданого розміру. Значення перерахування порівнюються через {@code ==},
     * бо кожна константа {@link ClothingSize} існує в одному екземплярі.
     * Список {@code clothes} не змінюється: знайдені об'єкти додаються в новий список.
     *
     * @param size розмір для пошуку
     * @return новий список з усіма знайденими об'єктами (порожній, якщо збігів немає)
     */
    public ArrayList<Clothes> searchBySize(ClothingSize size) {
        ArrayList<Clothes> found = new ArrayList<>();
        for (int i = 0; i < clothes.size(); i += 1) {
            Clothes item = clothes.get(i);
            if (item.getSize() == size) {
                found.add(item);
            }
        }
        return found;
    }

    /**
     * Перетворює текст на UUID. Пробіли на початку й у кінці ігноруються.
     *
     * @param text текст з UUID, не {@code null}
     * @return UUID
     * @throws InvalidClothesDataException якщо текст не є UUID у повному форматі
     */
    public static UUID parseUuid(String text) {
        String value = text.trim();
        UUID uuid;
        try {
            uuid = UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            throw new InvalidClothesDataException("Некоректний формат UUID: " + value);
        }
        if (!uuid.toString().equalsIgnoreCase(value)) {
            throw new InvalidClothesDataException("Некоректний формат UUID: " + value);
        }
        return uuid;
    }

    /**
     * Шукає одяг за унікальним ідентифікатором.
     *
     * @param text UUID у вигляді тексту
     * @return знайдений об'єкт або {@code null}, якщо такого UUID у магазині немає
     * @throws InvalidClothesDataException якщо текст не є коректним UUID
     */
    public Clothes searchByUuid(String text) {
        UUID uuid = parseUuid(text);
        for (int i = 0; i < clothes.size(); i += 1) {
            Clothes item = clothes.get(i);
            if (item.getUuid().equals(uuid)) {
                return item;
            }
        }
        return null;
    }

    /**
     * Повертає кількість заданого товару в магазині. Товар шукається за {@link Clothes#equals(Object)}.
     *
     * @param cl товар
     * @return кількість товару або 0, якщо такого товару в магазині немає
     */
    public int getQuantity(Clothes cl) {
        int index = clothes.indexOf(cl);
        if (index == -1) {
            return 0;
        } else {
            return quantities.get(index);
        }
    }

    /**
     * Повертає товари, відсортовані за правилом, яке задає {@code comparator}.
     * Сортується копія списку: якби сортувався сам {@code clothes}, його індекси
     * перестали б збігатися з індексами в {@code quantities}.
     *
     * @param comparator правило порівняння двох товарів, не {@code null}
     * @return новий відсортований список (порожній, якщо товарів немає)
     */
    public ArrayList<Clothes> getSortedClothes(Comparator<Clothes> comparator) {
        ArrayList<Clothes> sorted = new ArrayList<>(clothes);
        Collections.sort(sorted, comparator);
        return sorted;
    }
}
