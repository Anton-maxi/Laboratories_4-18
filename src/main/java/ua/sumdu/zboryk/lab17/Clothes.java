package ua.sumdu.zboryk.lab17;

import java.text.Collator;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * Одяг із назвою, розміром, матеріалом, статтю, ціною та брендом.
 * Усі значення перевіряються в сетерах, а конструктор із параметрами використовує
 * ті самі сетери, тому правила валідації задані в одному місці.
 */
public abstract class Clothes implements Comparable<Clothes>, Identifiable {
    /**
     * Правила порівняння рядків за українським алфавітом (враховують місце літер ґ, є, і, ї).
     */
    private static final Collator UKRAINIAN = Collator.getInstance(Locale.of("uk"));

    private String name, material, brand;
    private Gender sexType;
    private ClothingSize size;
    private double price;
    /**
     * Унікальний ідентифікатор, створюється автоматично разом з об'єктом.
     */
    private UUID uuid = UUID.randomUUID();

    /**
     * Створює одяг із перевіркою всіх значень.
     *
     * @param name     назва, не {@code null} і не порожня
     * @param size     розмір, не {@code null}
     * @param material матеріал, не {@code null} і не порожній
     * @param sexType  стать, не {@code null}
     * @param price    ціна, більша за 0
     * @param brand    бренд, не {@code null} і не порожній
     * @throws InvalidClothesDataException якщо будь-яке значення некоректне
     */
    public Clothes(String name, ClothingSize size, String material, Gender sexType, double price, String brand) {
        setMaterial(material);
        setBrand(brand);
        setName(name);
        setPrice(price);
        setSexType(sexType);
        setSize(size);
    }

    /**
     * Створює одяг зі значеннями за замовчуванням: назва, матеріал і бренд мають значення
     * {@code "none"}, стать {@code UNISEX}, розмір {@code M}, а ціна дорівнює 0.
     */
    public Clothes() {
        this.material = "none";
        this.name = "none";
        this.price = 0;
        this.sexType = Gender.UNISEX;
        this.size = ClothingSize.M;
        this.brand = "none";
    }

    /**
     * Конструктор копіювання: створює новий одяг із тими самими значеннями полів.
     * Ціна копіюється напряму, а не через сетер, бо об'єкт за замовчуванням має ціну 0,
     * яку сетер відхилив би.
     *
     * @param other одяг, який копіюється, не {@code null}
     * @throws InvalidClothesDataException якщо {@code other} дорівнює {@code null}
     */
    public Clothes(Clothes other) {
        if (other == null) throw new InvalidClothesDataException("Об'єкт для копіювання не може бути null");
        setMaterial(other.getMaterial());
        setBrand(other.getBrand());
        setName(other.getName());
        this.price = other.getPrice();
        setSexType(other.getSexType());
        setSize(other.getSize());
    }

    /**
     * Повертає унікальний ідентифікатор одягу.
     *
     * @return UUID
     */
    @Override
    public UUID getUuid() {
        return uuid;
    }

    /**
     * Задає унікальний ідентифікатор. Потрібен під час читання з файлу, щоб відновити збережений UUID.
     *
     * @param uuid UUID, не {@code null}
     * @throws InvalidClothesDataException якщо UUID {@code null}
     */
    public void setUuid(UUID uuid) {
        if (uuid == null) {
            throw new InvalidClothesDataException("UUID не може бути null");
        }
        this.uuid = uuid;
    }

    /**
     * Повертає ціну.
     *
     * @return ціна
     */
    public double getPrice() {
        return price;
    }

    /**
     * Повертає матеріал.
     *
     * @return матеріал
     */
    public String getMaterial() {
        return material;
    }

    /**
     * Повертає назву.
     *
     * @return назва
     */
    public String getName() {
        return name;
    }

    /**
     * Повертає стать, для якої призначений одяг.
     *
     * @return стать
     */
    public Gender getSexType() {
        return sexType;
    }

    /**
     * Повертає розмір.
     *
     * @return розмір
     */
    public ClothingSize getSize() {
        return size;
    }


    /**
     * Повертає бренд.
     *
     * @return бренд
     */
    public String getBrand() {
        return brand;
    }

    /**
     * Задає матеріал.
     *
     * @param material матеріал, не {@code null}, не порожній і без символу {@code ;}
     * @throws InvalidClothesDataException якщо матеріал {@code null}, порожній або містить символ {@code ;}
     */
    public void setMaterial(String material) {
        if (material == null || material.trim().isEmpty()) {
            throw new InvalidClothesDataException("Матеріал не може бути порожнім");
        }
        if (material.contains(";")) {
            throw new InvalidClothesDataException("Назва матеріалу не може містити символ \";\"");
        }
        this.material = material;
    }

    /**
     * Задає назву.
     *
     * @param name назва, не {@code null}, не порожня і без символу {@code ;}
     * @throws InvalidClothesDataException якщо назва {@code null}, порожня або містить символ {@code ;}
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidClothesDataException("Назва не може бути порожньою");
        }
        if (name.contains(";")) {
            throw new InvalidClothesDataException("Назва не може містити символ \";\"");
        }
        this.name = name;
    }

    /**
     * Задає ціну.
     *
     * @param price ціна, більша за 0
     * @throws InvalidClothesDataException якщо ціна не більша за 0 або не є числом
     */
    public void setPrice(double price) {
        if (price <= 0 || Double.isNaN(price)) {
            throw new InvalidClothesDataException("Ціна має бути більшою за 0");
        }
        this.price = price;
    }

    /**
     * Задає стать.
     *
     * @param sexType стать, не {@code null}
     * @throws InvalidClothesDataException якщо стать {@code null}
     */
    public void setSexType(Gender sexType) {
        if (sexType == null) {
            throw new InvalidClothesDataException("Стать має бути вибрана");
        }
        this.sexType = sexType;
    }

    /**
     * Задає розмір.
     *
     * @param size розмір, не {@code null}
     * @throws InvalidClothesDataException якщо розмір {@code null}
     */
    public void setSize(ClothingSize size) {
        if (size == null) {
            throw new InvalidClothesDataException("Розмір має бути вибраний");
        }
        this.size = size;
    }

    /**
     * Задає бренд.
     *
     * @param brand бренд, не {@code null}, не порожній і без символу {@code ;}
     * @throws InvalidClothesDataException якщо бренд {@code null}, порожній або містить символ {@code ;}
     */
    public void setBrand(String brand) {
        if (brand == null || brand.trim().isEmpty()) {
            throw new InvalidClothesDataException("Бренд не може бути порожнім");
        }
        if (brand.contains(";")) {
            throw new InvalidClothesDataException("Назва бренду не може містити символ \";\"");
        }
        this.brand = brand;
    }

    /**
     * Повертає текстове подання об'єкта з усіма полями.
     *
     * @return рядок із назвою, матеріалом, статтю, розміром, ціною і брендом
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + ": " + "\nuuid='" + uuid + "'\nname='" + name + "'\nmaterial='" + material + "'\nsexType='" + sexType.getDisplayName() + "'\nsize='" + size.getDisplayName() + "'\nprice='" + price + "'\nbrand='" + brand + "'";
    }

    /**
     * Повертає короткий опис: тип, назву і UUID.
     *
     * @return рядок у форматі {@code Pants: Джинси | UUID: ...}
     */
    public String getShortInfo() {
        return getClass().getSimpleName() + ": " + name + " | UUID: " + uuid;
    }

    /**
     * Створює новий об'єкт того самого типу з тими самими значеннями полів.
     *
     * @return копія з новим UUID
     */
    public abstract Clothes copy();

    /**
     * Повертає рядок для збереження у файл: тип і всі поля через {@code "; "}.
     * Розмір і стать записуються назвами для виведення, тому рядок можна прочитати назад
     * методом {@link Main#loadFromFile(String)}.
     * Кількості в рядку немає: це дані магазину, а не одягу, тому її дописує в кінець рядка
     * {@link Main#saveToFile(Store, String)}.
     *
     * @return рядок у форматі {@code Тип; Назва; Розмір; Матеріал; Стать; Ціна; Бренд}
     */
    public String toFileString() {
        return getClass().getSimpleName() + "; " + name + "; " + size.getDisplayName() + "; " + material + "; " + sexType.getDisplayName() + "; " + price + "; " + brand;
    }

    /**
     * Порівнює одяг за значеннями всіх полів. За цим методом {@link Store} визначає,
     * чи товар уже є в магазині.
     *
     * @param obj об'єкт для порівняння
     * @return {@code true}, якщо {@code obj} є одягом з однаковими значеннями всіх полів
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Clothes clothes = (Clothes) obj;
        if (Objects.equals(name, clothes.name) && Objects.equals(material, clothes.material) && Objects.equals(sexType, clothes.sexType) && Objects.equals(size, clothes.size) && Double.compare(price, clothes.price) == 0 && Objects.equals(brand, clothes.brand))
            return true;
        return false;
    }

    /**
     * Порівнює одяг за назвою в порядку українського алфавіту. Задає природний порядок
     * сортування для всіх нащадків. Якщо назви однакові, повертає 0, і стабільне сортування
     * лишає такі товари в тому порядку, в якому вони були в списку. На відміну від
     * {@link #equals(Object)}, решта полів не порівнюється.
     *
     * @param other одяг для порівняння, не {@code null}
     * @return від'ємне число, 0 або додатне число, якщо назва цього об'єкта стоїть
     * відповідно раніше, на тому самому місці або пізніше за назву {@code other}
     */
    @Override
    public int compareTo(Clothes other) {
        return UKRAINIAN.compare(name, other.name);
    }
}
