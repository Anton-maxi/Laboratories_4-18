package ua.sumdu.zboryk.lab17;

import com.google.gson.*;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.Scanner;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.Comparator;

/**
 * Консольний драйвер програми: меню для створення об'єктів ієрархії одягу
 * ({@link Pants}, {@link Shirts}, {@link Jacket}, {@link Dress}, {@link Accessory})
 * та виведення всіх створених об'єктів у порядку додавання або відсортованими за вибраним
 * критерієм (назва, ціна, розмір або бренд) з обробкою некоректного введення,
 * пошуку об'єктів за типом, брендом, діапазоном ціни, розміром або UUID,
 * а також модифікації та видалення вибраного об'єкта через методи {@link Store}.
 * Під час запуску користувач обирає формат даних (TXT або JSON), список заповнюється з файлу
 * {@value #FILE_NAME} або {@value #JSON_FILE_NAME}, а під час завершення роботи його вміст
 * записується в той самий файл.
 */
public class Main {
    /**
     * Назва текстового файлу, з якого читаються об'єкти під час запуску й у який вони записуються під час завершення.
     */
    static final String FILE_NAME = "input.txt";

    /**
     * Назва JSON-файлу, з якого читаються об'єкти під час запуску й у який вони записуються під час завершення.
     */
    static final String JSON_FILE_NAME = "input.json";

    /**
     * Назви полів, обов'язкових для кожного об'єкта в JSON-файлі: тип і всі поля {@link Clothes}.
     */
    static final String[] BASE_FIELDS = {"type", "name", "material", "brand", "sexType", "size", "price", "quantity"};

    /**
     * Назви класів одягу в тому порядку, в якому типи показуються в меню пошуку за типом:
     * номер пункту {@code n} відповідає елементу {@code TYPE_NAMES[n - 1]}.
     */
    static final String[] TYPE_NAMES = {"Pants", "Shirts", "Jacket", "Dress", "Accessory"};

    /**
     * Зчитує з клавіатури ціле число із заданого діапазону (пункт меню).
     * Запит повторюється, доки введення не стане коректним.
     *
     * @param scanner сканер, з якого читається введення
     * @param min     найменше допустиме значення
     * @param max     найбільше допустиме значення
     * @return введене число від {@code min} до {@code max} включно
     */
    public static int readNumber(Scanner scanner, int min, int max) {
        String strNum;
        int num;
        while (true) {
            try {
                strNum = scanner.nextLine();
                num = Integer.parseInt(strNum.trim());
                if (num < min || num > max) {
                    System.out.print("Помилка! Введіть ціле число в діапазоні " + min + "-" + max + " (включно): ");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.print("Помилка! Введено не число! Повторіть спробу: ");
            }
        }
        return num;
    }

    /**
     * Зчитує з клавіатури ціну для пошуку за діапазоном. Нечислове введення, від'ємне значення
     * та {@code NaN} повідомляються користувачу, а запит повторюється.
     *
     * @param scanner сканер, з якого читається введення
     * @param prompt  підказка, що виводиться перед введенням
     * @return введена ціна, не менша за 0
     */
    static double readPrice(Scanner scanner, String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                double num = Double.parseDouble(scanner.nextLine().trim());
                if (num < 0 || Double.isNaN(num)) {
                    System.out.println("Помилка! Ціна не може бути від'ємною!");
                    continue;
                }
                return num;
            } catch (NumberFormatException e) {
                System.out.println("Помилка! Введіть числове значення (через крапку)!");
            }
        }
    }

    /**
     * Зчитує рядок і передає його сетеру. Якщо сетер кидає
     * {@link InvalidClothesDataException}, виводить повідомлення й повторює запит.
     *
     * @param scanner сканер, з якого читається введення
     * @param prompt  підказка, що виводиться перед введенням
     * @param setter  сетер поля, який приймає введений рядок
     */
    static void readStringField(Scanner scanner, String prompt, Consumer<String> setter) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                setter.accept(line);
                break;
            } catch (InvalidClothesDataException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * Показує вибір «Так» або «Ні», зчитує номер вибраного варіанта й передає
     * відповідне значення сетеру. Некоректне введення повідомляється користувачу,
     * а запит повторюється.
     *
     * @param scanner сканер, з якого читається введення
     * @param prompt  підказка, що виводиться перед варіантами
     * @param setter  сетер булевого поля, який приймає вибране значення
     */
    static void readBooleanField(Scanner scanner, String prompt, Consumer<Boolean> setter) {
        while (true) {
            System.out.println(prompt);
            System.out.println("1. Так");
            System.out.println("2. Ні");
            System.out.print("Ваш вибір: ");
            int choice = readNumber(scanner, 1, 2);
            boolean hasHood;
            if (choice == 1) hasHood = true;
            else hasHood = false;
            try {
                setter.accept(hasHood);
                break;
            } catch (InvalidClothesDataException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * Показує нумерований список значень перерахування, зчитує номер вибраного значення
     * й передає його сетеру. Нечислове введення та номер поза списком повідомляються
     * користувачу, а запит повторюється.
     *
     * @param scanner сканер, з якого читається введення
     * @param prompt  підказка, що виводиться перед списком
     * @param values  масив значень перерахування для вибору (результат {@code values()})
     * @param setter  сетер поля, який приймає вибране значення
     * @param <E>     тип перерахування
     */
    static <E extends Enum<E>> void readEnumField(Scanner scanner, String prompt, E[] values, Consumer<E> setter) {
        while (true) {
            System.out.println(prompt);
            for (int i = 0; i < values.length; i += 1) {
                System.out.println((i + 1) + ". " + values[i]);
            }
            String line = scanner.nextLine();
            try {
                int num = Integer.parseInt(line.trim());
                if (num < 1 || num > values.length) {
                    System.out.println("Помилка! Введіть числове значення від 1 до " + values.length + "!");
                    continue;
                }
                setter.accept(values[num - 1]);
                break;
            } catch (InvalidClothesDataException e) {
                System.out.println(e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Помилка! Введіть числове значення!");
            }
        }
    }

    /**
     * Зчитує число, перетворює його за допомогою парсера й передає сетеру. Нечислове
     * введення та значення, відхилені сетером, повідомляються користувачу, а запит повторюється.
     *
     * @param scanner сканер, з якого читається введення
     * @param prompt  підказка, що виводиться перед введенням
     * @param parser  функція перетворення рядка на число
     * @param setter  сетер поля, який приймає число
     * @param <T>     числовий тип значення
     */
    static <T extends Number> void readNumberField(Scanner scanner, String prompt, Function<String, T> parser, Consumer<T> setter) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                setter.accept(parser.apply(line.trim()));
                break;
            } catch (InvalidClothesDataException e) {
                System.out.println(e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Помилка! Введіть числове значення!");
            }
        }
    }


    /**
     * Зчитує з клавіатури властивості, спільні для всього одягу, і задає їх об'єкту.
     * Працює з будь-яким нащадком {@link Clothes}.
     *
     * @param scanner сканер, з якого читається введення
     * @param item    об'єкт, якому задаються властивості
     * @param name    назва типу одягу для підказки
     * @param count   порядковий номер об'єкта для підказки
     */
    static void basicField(Scanner scanner, Clothes item, String name, int count) {
        System.out.print("Введіть властивості для " + name + " " + count + ":\n");
        readStringField(scanner, "Назва: ", item::setName);
        readStringField(scanner, "Матеріал: ", item::setMaterial);
        readEnumField(scanner, "Розмір:", ClothingSize.values(), item::setSize);
        readEnumField(scanner, "Стать:", Gender.values(), item::setSexType);
        readStringField(scanner, "Бренд: ", item::setBrand);
        readNumberField(scanner, "Ціна (через крапку): ", Double::parseDouble, item::setPrice);
    }

    /**
     * Питає користувача, чи зберегти щойно введений об'єкт у список.
     *
     * @param scanner сканер, з якого читається введення
     * @return {@code true}, якщо користувач вибрав «Так»
     */
    static boolean isSave(Scanner scanner) {
        System.out.println("Зберегти цей об'єкт?");
        System.out.println("1. Так");
        System.out.println("2. Ні");
        System.out.print("Ваш вибір: ");
        if (readNumber(scanner, 1, 2) == 1) return true;
        return false;
    }

    /**
     * Записує у файл два рядки пояснення формату (починаються з {@code #}), порожній рядок
     * і по одному рядку на кожен товар магазину: {@link Clothes#toFileString()}, а далі через {@code "; "}
     * кількість цього товару та його UUID.
     * Попередній вміст файлу замінюється. Після успішного запису виводить кількість
     * збережених об'єктів, а в разі помилки введення-виведення виводить повідомлення про неї.
     *
     * @param store    магазин, товари якого зберігаються
     * @param fileName назва файлу
     */
    static void saveToFile(Store store, String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("# Один об'єкт на рядок, поля через \"; \": Тип; Назва; Розмір; Матеріал; Стать; Ціна; Бренд; Власне поле; Кількість; UUID.");
            writer.newLine();
            writer.write("# Типи і власне поле: Pants (довжина штанин у см, дробове), Shirts (довжина рукава у см, ціле), Jacket (капюшон: true або false), Dress (довжина у см, ціле), Accessory (вид, текст); розмір XS, S, M, L, XL, XXL; стать Чоловіча, Жіноча або Унісекс; ціна через крапку.");
            writer.newLine();
            writer.newLine();
            for (int i = 0; i < store.size(); i += 1) {
                writer.write(store.getClothes(i).toFileString() + "; " + store.getQuantity(i) + "; " + store.getClothes(i).getUuid());
                writer.newLine();
            }
            System.out.println("Збережено: " + store.size() + " об'єктів!");
        } catch (IOException e) {
            System.out.println("Помилка запису: " + e.getMessage());
        }
    }

    /**
     * Записує товари магазину в JSON-файл як масив об'єктів. Кожен об'єкт містить усі свої поля
     * (включно з полями нащадка), поле {@code type} з назвою класу, за яким під час читання
     * визначається, який об'єкт створити, і поле {@code quantity} з кількістю товару. Попередній вміст файлу замінюється.
     * Після успішного запису виводить кількість збережених об'єктів, а в разі помилки
     * введення-виведення виводить повідомлення про неї.
     *
     * @param store    магазин, товари якого зберігаються
     * @param fileName назва файлу
     */
    static void saveToJson(Store store, String fileName) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        JsonArray array = new JsonArray();
        JsonObject obj;
        for (int i = 0; i < store.size(); i += 1) {
            obj = gson.toJsonTree(store.getClothes(i)).getAsJsonObject();
            obj.addProperty("type", store.getClothes(i).getClass().getSimpleName());
            obj.addProperty("quantity", store.getQuantity(i));
            array.add(obj);
        }
        try (FileWriter writer = new FileWriter(fileName)) {
            gson.toJson(array, writer);
            System.out.println("Збережено: " + store.size() + " об'єктів!");
        } catch (IOException e) {
            System.out.println("Помилка запису: " + e.getMessage());
        }
    }

    /**
     * Шукає значення перерахування, назва для виведення якого ({@code toString()}) збігається з текстом.
     *
     * @param text   текст із файлу, наприклад {@code L} або {@code Чоловіча}
     * @param values масив значень перерахування для пошуку (результат {@code values()})
     * @param <E>    тип перерахування
     * @return знайдене значення
     * @throws InvalidClothesDataException якщо жодне значення не збігається з текстом
     */
    static <E extends Enum<E>> E convertEnum(String text, E[] values) {
        for (int i = 0; i < values.length; i += 1) {
            if (Objects.equals(values[i].toString(), text)) {
                return values[i];
            }
        }
        throw new InvalidClothesDataException("Невідоме значення: " + text);
    }

    /**
     * Зчитує об'єкти з файлу і створює їх за типом у першому полі рядка.
     * Порожні рядки й рядки, що починаються з {@code #}, пропускаються.
     * Рядок із невідомим типом, неправильною кількістю полів, нечисловим чи недопустимим
     * значенням пропускається з повідомленням, у якому вказано номер рядка й причину,
     * а решта файлу читається далі. Кількість (дев'яте поле рядка) має бути цілим числом,
     * більшим за 0. Десяте поле, UUID, необов'язкове: якщо його немає, об'єкт отримує новий UUID. Кожен об'єкт додається через {@link Store#addNewClothes(Clothes, int)},
     * тому однакові товари з різних рядків об'єднуються, а їхні кількості додаються.
     * Якщо файлу немає, повертається порожній магазин.
     *
     * @param fileName назва файлу
     * @return магазин зі створеними об'єктами (порожній, якщо файлу немає або в ньому немає коректних рядків)
     */
    static Store loadFromFile(String fileName) {
        Store res = new Store("Магазин одягу");
        int numberReadLine = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line = "";
            while (true) {
                line = reader.readLine();
                numberReadLine += 1;
                if (line == null) break;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                try {
                    String[] itemFiled = line.split(";");
                    for (int i = 0; i < itemFiled.length; i += 1) {
                        itemFiled[i] = itemFiled[i].trim();
                    }
                    UUID uuid = null;
                    if (itemFiled.length == 10) {
                        uuid = Store.parseUuid(itemFiled[9]);
                        itemFiled = Arrays.copyOf(itemFiled, 9);
                    }
                    int expected = 0;
                    int quantity;
                    switch (itemFiled[0]) {
                        case "Jacket":
                            expected = 9;
                            if (itemFiled.length != 9) {
                                throw new InvalidClothesDataException("Неправильна кількість полів для " + itemFiled[0] + ": потрібно " + expected + ", а знайдено " + itemFiled.length);
                            }
                            if (!Objects.equals(itemFiled[7], "true") && !Objects.equals(itemFiled[7], "false")) {
                                throw new InvalidClothesDataException("Капюшон має бути true або false, а вказано: " + itemFiled[7]);
                            }
                            Jacket item_ja = new Jacket(
                                    itemFiled[1],
                                    convertEnum(itemFiled[2], ClothingSize.values()),
                                    itemFiled[3],
                                    convertEnum(itemFiled[4], Gender.values()),
                                    Double.parseDouble(itemFiled[5]),
                                    itemFiled[6],
                                    Boolean.parseBoolean(itemFiled[7])
                            );
                            quantity = Integer.parseInt(itemFiled[8]);
                            if (uuid != null) item_ja.setUuid(uuid);
                            res.addNewClothes(item_ja, quantity);
                            break;
                        case "Pants":
                            expected = 9;
                            if (itemFiled.length != 9) {
                                throw new InvalidClothesDataException("Неправильна кількість полів для " + itemFiled[0] + ": потрібно " + expected + ", а знайдено " + itemFiled.length);
                            }
                            Pants item_pan = new Pants(
                                    itemFiled[1],
                                    convertEnum(itemFiled[2], ClothingSize.values()),
                                    itemFiled[3],
                                    convertEnum(itemFiled[4], Gender.values()),
                                    Double.parseDouble(itemFiled[5]),
                                    itemFiled[6],
                                    Double.parseDouble(itemFiled[7])
                            );
                            quantity = Integer.parseInt(itemFiled[8]);
                            if (uuid != null) item_pan.setUuid(uuid);
                            res.addNewClothes(item_pan, quantity);
                            break;
                        case "Shirts":
                            expected = 9;
                            if (itemFiled.length != 9) {
                                throw new InvalidClothesDataException("Неправильна кількість полів для " + itemFiled[0] + ": потрібно " + expected + ", а знайдено " + itemFiled.length);
                            }
                            Shirts item_sh = new Shirts(
                                    itemFiled[1],
                                    convertEnum(itemFiled[2], ClothingSize.values()),
                                    itemFiled[3],
                                    convertEnum(itemFiled[4], Gender.values()),
                                    Double.parseDouble(itemFiled[5]),
                                    itemFiled[6],
                                    Integer.parseInt(itemFiled[7])
                            );
                            quantity = Integer.parseInt(itemFiled[8]);
                            if (uuid != null) item_sh.setUuid(uuid);
                            res.addNewClothes(item_sh, quantity);
                            break;
                        case "Dress":
                            expected = 9;
                            if (itemFiled.length != 9) {
                                throw new InvalidClothesDataException("Неправильна кількість полів для " + itemFiled[0] + ": потрібно " + expected + ", а знайдено " + itemFiled.length);
                            }
                            Dress item_dr = new Dress(
                                    itemFiled[1],
                                    convertEnum(itemFiled[2], ClothingSize.values()),
                                    itemFiled[3],
                                    convertEnum(itemFiled[4], Gender.values()),
                                    Double.parseDouble(itemFiled[5]),
                                    itemFiled[6],
                                    Integer.parseInt(itemFiled[7])
                            );
                            quantity = Integer.parseInt(itemFiled[8]);
                            if (uuid != null) item_dr.setUuid(uuid);
                            res.addNewClothes(item_dr, quantity);
                            break;
                        case "Accessory":
                            expected = 9;
                            if (itemFiled.length != 9) {
                                throw new InvalidClothesDataException("Неправильна кількість полів для " + itemFiled[0] + ": потрібно " + expected + ", а знайдено " + itemFiled.length);
                            }
                            Accessory item_ac = new Accessory(
                                    itemFiled[1],
                                    convertEnum(itemFiled[2], ClothingSize.values()),
                                    itemFiled[3],
                                    convertEnum(itemFiled[4], Gender.values()),
                                    Double.parseDouble(itemFiled[5]),
                                    itemFiled[6],
                                    itemFiled[7]
                            );
                            quantity = Integer.parseInt(itemFiled[8]);
                            if (uuid != null) item_ac.setUuid(uuid);
                            res.addNewClothes(item_ac, quantity);
                            break;
                        default:
                            throw new InvalidClothesDataException("Невідомий тип: " + itemFiled[0] + " (допустимі: Pants, Shirts, Jacket, Dress, Accessory)");
                    }
                } catch (InvalidClothesDataException e) {
                    System.out.println("Рядок " + numberReadLine + " пропущено: " + e.getMessage());
                } catch (NumberFormatException e) {
                    System.out.println("Рядок " + numberReadLine + " пропущено: очікувалось число (" + e.getMessage() + ")");
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Файл " + fileName + " не знайдено, список порожній.");
        } catch (IOException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
        return res;
    }

    /**
     * Перевіряє, що JSON-об'єкт містить усі вказані поля.
     *
     * @param obj    об'єкт з файлу
     * @param fields назви обов'язкових полів
     * @throws InvalidClothesDataException якщо хоча б одного поля немає
     */
    static void checkFields(JsonObject obj, String[] fields) {
        for (int i = 0; i < fields.length; i += 1) {
            if (!obj.has(fields[i])) {
                throw new InvalidClothesDataException("Немає поля: " + fields[i]);
            }
        }
    }

    /**
     * Повертає значення поля як ціле число. Дробове значення не обрізається, а вважається помилкою.
     *
     * @param obj   об'єкт з файлу
     * @param field назва поля
     * @return ціле значення поля
     * @throws InvalidClothesDataException якщо значення має дробову частину
     * @throws NumberFormatException       якщо значення не є числом
     */
    static int readInt(JsonObject obj, String field) {
        double number = obj.get(field).getAsDouble();
        int number_int = (int) number;
        if (number != (double) number_int) {
            throw new InvalidClothesDataException("Поле " + field + " має бути цілим числом, а вказано: " + obj.get(field));
        }
        return number_int;
    }

    /**
     * Зчитує об'єкти з JSON-файлу і створює їх за полем {@code type}. Значення передаються
     * в повні конструктори, тому діють ті самі перевірки, що й під час введення з клавіатури.
     * Елемент масиву, який не є об'єктом, не має обов'язкового поля, має невідомий тип,
     * значення неправильного типу або недопустиме значення, пропускається з повідомленням,
     * у якому вказано номер елемента й причину. Якщо файлу немає або він не є коректним
     * JSON-масивом, повертається порожній магазин. Поле {@code uuid} необов'язкове: якщо його немає,
     * об'єкт отримує новий UUID. Кожен об'єкт додається через
     * {@link Store#addNewClothes(Clothes, int)} з кількістю з поля {@code quantity},
     * тому однакові товари об'єднуються.
     *
     * @param fileName назва файлу
     * @return магазин зі створеними об'єктами
     */
    static Store loadFromJson(String fileName) {
        Store res = new Store("Магазин одягу");
        try (FileReader reader = new FileReader(fileName)) {
            JsonArray array = JsonParser.parseReader(reader).getAsJsonArray();
            for (int i = 0; i < array.size(); i += 1) {
                try {
                    JsonObject obj = array.get(i).getAsJsonObject();
                    checkFields(obj, BASE_FIELDS);
                    int quantity = readInt(obj, "quantity");
                    UUID uuid = null;
                    if (obj.has("uuid")) {
                        uuid = Store.parseUuid(obj.get("uuid").getAsString());
                    }
                    switch (obj.get("type").getAsString()) {
                        case "Jacket":
                            checkFields(obj, new String[]{"hasHood"});
                            if (!obj.get("hasHood").getAsJsonPrimitive().isBoolean()) {
                                throw new InvalidClothesDataException("Капюшон має бути true або false, а вказано: " + obj.get("hasHood"));
                            }
                            Jacket item_ja = new Jacket(
                                    obj.get("name").getAsString(),
                                    ClothingSize.valueOf(obj.get("size").getAsString()),
                                    obj.get("material").getAsString(),
                                    Gender.valueOf(obj.get("sexType").getAsString()),
                                    obj.get("price").getAsDouble(),
                                    obj.get("brand").getAsString(),
                                    obj.get("hasHood").getAsBoolean()
                            );
                            if (uuid != null) item_ja.setUuid(uuid);
                            res.addNewClothes(item_ja, quantity);
                            break;
                        case "Pants":
                            checkFields(obj, new String[]{"length"});
                            Pants item_pan = new Pants(
                                    obj.get("name").getAsString(),
                                    ClothingSize.valueOf(obj.get("size").getAsString()),
                                    obj.get("material").getAsString(),
                                    Gender.valueOf(obj.get("sexType").getAsString()),
                                    obj.get("price").getAsDouble(),
                                    obj.get("brand").getAsString(),
                                    obj.get("length").getAsDouble()
                            );
                            if (uuid != null) item_pan.setUuid(uuid);
                            res.addNewClothes(item_pan, quantity);
                            break;
                        case "Shirts":
                            checkFields(obj, new String[]{"sleeveLength"});
                            Shirts item_sh = new Shirts(
                                    obj.get("name").getAsString(),
                                    ClothingSize.valueOf(obj.get("size").getAsString()),
                                    obj.get("material").getAsString(),
                                    Gender.valueOf(obj.get("sexType").getAsString()),
                                    obj.get("price").getAsDouble(),
                                    obj.get("brand").getAsString(),
                                    readInt(obj, "sleeveLength")
                            );
                            if (uuid != null) item_sh.setUuid(uuid);
                            res.addNewClothes(item_sh, quantity);
                            break;
                        case "Dress":
                            checkFields(obj, new String[]{"length"});
                            Dress item_dr = new Dress(
                                    obj.get("name").getAsString(),
                                    ClothingSize.valueOf(obj.get("size").getAsString()),
                                    obj.get("material").getAsString(),
                                    Gender.valueOf(obj.get("sexType").getAsString()),
                                    obj.get("price").getAsDouble(),
                                    obj.get("brand").getAsString(),
                                    readInt(obj, "length")
                            );
                            if (uuid != null) item_dr.setUuid(uuid);
                            res.addNewClothes(item_dr, quantity);
                            break;
                        case "Accessory":
                            checkFields(obj, new String[]{"category"});
                            Accessory item_ac = new Accessory(
                                    obj.get("name").getAsString(),
                                    ClothingSize.valueOf(obj.get("size").getAsString()),
                                    obj.get("material").getAsString(),
                                    Gender.valueOf(obj.get("sexType").getAsString()),
                                    obj.get("price").getAsDouble(),
                                    obj.get("brand").getAsString(),
                                    obj.get("category").getAsString()
                            );
                            if (uuid != null) item_ac.setUuid(uuid);
                            res.addNewClothes(item_ac, quantity);
                            break;
                        default:
                            throw new InvalidClothesDataException("Невідомий тип: " + obj.get("type").getAsString() + " (допустимі: Pants, Shirts, Jacket, Dress, Accessory)");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Елемент " + (i + 1) + " пропущено: " + e.getMessage());
                } catch (JsonParseException | IllegalStateException | UnsupportedOperationException e) {
                    System.out.println("Елемент " + (i + 1) + " пропущено: значення має неправильний тип (" + e.getMessage() + ")");
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Файл " + fileName + " не знайдено, список порожній.");
        } catch (IOException e) {
            System.out.println("Помилка: " + e.getMessage());
        } catch (IllegalStateException | JsonParseException e) {
            System.out.println("Файл " + fileName + " не є коректним JSON-масивом, список порожній: " + e.getMessage());
        }
        return res;
    }

    /**
     * Виводить результат пошуку: кількість знайдених об'єктів і кожен об'єкт з номером
     * та його кількістю в магазині або повідомлення, що жоден об'єкт не відповідає умовам пошуку.
     *
     * @param store магазин, з якого береться кількість кожного знайденого товару
     * @param found список знайдених об'єктів
     */
    static void printResults(Store store, ArrayList<Clothes> found) {
        if (found.isEmpty()) {
            System.out.println("Жоден об'єкт не відповідає умовам пошуку.");
            return;
        }
        System.out.println("Знайдено об'єктів: " + found.size());
        for (int i = 0; i < found.size(); i += 1) {
            System.out.println((i + 1) + ". " + found.get(i));
            System.out.println("   Кількість у магазині: " + store.getQuantity(found.get(i)));
        }
    }


    /**
     * Підменю пошуку: показує критерії (тип, бренд, діапазон ціни, розмір), зчитує значення
     * вибраного критерію, викликає відповідний метод пошуку й виводить результат.
     * Повторюється, доки користувач не вибере повернення до головного меню.
     * Якщо магазин порожній, підменю не відкривається.
     *
     * @param scanner сканер, з якого читається введення
     * @param store   магазин, у якому виконується пошук
     */
    static void searchMenu(Scanner scanner, Store store) {
        if (store.size() <= 0) {
            System.out.println("Список порожній! Шукати немає серед чого. Спершу створіть об'єкт (пункт 2).");
            return;
        }
        while (true) {
            System.out.println("╔══════════════════════════════════════════╗");
            System.out.println("║              ПОШУК ОБ'ЄКТА               ║");
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.println("║ 1. За типом одягу                        ║");
            System.out.println("║ 2. За брендом                            ║");
            System.out.println("║ 3. За діапазоном ціни                    ║");
            System.out.println("║ 4. За розміром                           ║");
            System.out.println("║ 5. За UUID                               ║");
            System.out.println("║ 6. Повернутися до головного меню         ║");
            System.out.println("╚══════════════════════════════════════════╝");
            System.out.print("Ваш вибір: ");
            int choice = readNumber(scanner, 1, 6);
            if (choice == 6) {
                return;
            }
            switch (choice) {
                case 1:
                    System.out.println("Оберіть тип одягу:");
                    System.out.println("1. Штани");
                    System.out.println("2. Футболка");
                    System.out.println("3. Куртка");
                    System.out.println("4. Сукня");
                    System.out.println("5. Аксесуар");
                    System.out.print("Ваш вибір: ");
                    int choice2 = readNumber(scanner, 1, 5);
                    printResults(store, store.searchByType(TYPE_NAMES[choice2 - 1]));
                    break;
                case 2:
                    System.out.print("Введіть бренд: ");
                    String brand = scanner.nextLine();
                    printResults(store, store.searchByBrand(brand));
                    break;
                case 3:
                    double min = readPrice(scanner, "Мінімальна ціна: ");
                    double max = readPrice(scanner, "Максимальна ціна: ");
                    if (min > max) {
                        System.out.println("Помилка! Мінімальна ціна більша за максимальну (" + min + " > " + max + ").");
                        break;
                    }
                    printResults(store, store.searchByPrice(min, max));
                    break;
                case 4:
                    System.out.println("Оберіть розмір:");
                    for (int i = 0; i < ClothingSize.values().length; i += 1) {
                        System.out.println((i + 1) + ". " + ClothingSize.values()[i]);
                    }
                    System.out.print("Ваш вибір: ");
                    int choice3 = readNumber(scanner, 1, ClothingSize.values().length);
                    printResults(store, store.searchBySize(ClothingSize.values()[choice3 - 1]));
                    break;
                case 5:
                    System.out.print("Введіть UUID: ");
                    String uuidText = scanner.nextLine();
                    try {
                        Clothes item = store.searchByUuid(uuidText);
                        if (item == null) {
                            System.out.println("Об'єкт з таким UUID не знайдено.");
                        } else {
                            System.out.println("Знайдено: " + item);
                            System.out.println("   Кількість у магазині: " + store.getQuantity(item));
                        }
                    } catch (InvalidClothesDataException e) {
                        System.out.println("Помилка! " + e.getMessage());
                    }
                    break;
            }
        }
    }

    /**
     * Підменю сортування: показує критерії (назва, ціна, розмір, бренд), для вибраного критерію
     * задає {@link Comparator} лямбда-виразом, сортує товари й виводить їх.
     * Повторюється, доки користувач не вибере повернення до головного меню.
     * Якщо магазин порожній, підменю не відкривається.
     *
     * @param scanner сканер, з якого читається введення
     * @param store   магазин, товари якого сортуються
     */
    static void sortMenu(Scanner scanner, Store store) {
        if (store.size() <= 0) {
            System.out.println("Помилка! Список порожній!");
            return;
        }
        while (true) {
            System.out.println("╔══════════════════════════════════════════╗");
            System.out.println("║       ОБЕРІТЬ КРИТЕРІЙ СОРТУВАННЯ        ║");
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.println("║ 1. За назвою (за алфавітом)              ║");
            System.out.println("║ 2. За ціною (від дешевших)               ║");
            System.out.println("║ 3. За розміром (від XS до XXL)           ║");
            System.out.println("║ 4. За брендом (за алфавітом)             ║");
            System.out.println("║ 0. Повернутися в головне меню            ║");
            System.out.println("╚══════════════════════════════════════════╝");
            System.out.print("Ваш вибір: ");
            int choice = readNumber(scanner, 0, 4);
            if (choice == 0) {
                return;
            }
            Comparator<Clothes> comparator = null;
            switch (choice) {
                case 1:
                    comparator = (o1, o2) -> o1.compareTo(o2);
                    break;
                case 2:
                    comparator = (o1, o2) -> Double.compare(o1.getPrice(), o2.getPrice());
                    break;
                case 3:
                    comparator = (o1, o2) -> o1.getSize().compareTo(o2.getSize());
                    break;
                case 4:
                    comparator = (o1, o2) -> o1.getBrand().compareToIgnoreCase(o2.getBrand());
                    break;
            }
            ArrayList<Clothes> sorted = store.getSortedClothes(comparator);
            for (int i = 0; i < sorted.size(); i += 1) {
                System.out.println((i + 1) + ". " + sorted.get(i));
                System.out.println("   Кількість у магазині: " + store.getQuantity(sorted.get(i)));
            }
        }
    }

    /**
     * Дає користувачу обрати товар: за номером зі списку або за UUID.
     * Некоректний або відсутній UUID повідомляється користувачу.
     *
     * @param scanner сканер, з якого читається введення
     * @param store   магазин, з якого обирається товар
     * @return обраний товар або {@code null}, якщо товар не знайдено чи вибір скасовано
     */
    static Clothes chooseClothes(Scanner scanner, Store store) {
        System.out.println("Як обрати об'єкт?");
        System.out.println("1. За номером зі списку");
        System.out.println("2. За UUID");
        System.out.println("0. Скасувати");
        System.out.print("Ваш вибір: ");
        int way = readNumber(scanner, 0, 2);
        if (way == 0) {
            System.out.println("Операцію скасовано.");
            return null;
        }
        if (way == 2) {
            System.out.print("Введіть UUID: ");
            String uuidText = scanner.nextLine();
            try {
                Clothes item = store.searchByUuid(uuidText);
                if (item == null) {
                    System.out.println("Об'єкт з таким UUID не знайдено.");
                }
                return item;
            } catch (InvalidClothesDataException e) {
                System.out.println("Помилка! " + e.getMessage());
                return null;
            }
        }
        for (int i = 0; i < store.size(); i += 1) {
            System.out.println((i + 1) + ". " + store.getClothes(i).getShortInfo());
        }
        System.out.print("Номер об'єкта (0 - скасувати): ");
        int number = readNumber(scanner, 0, store.size());
        if (number == 0) {
            System.out.println("Операцію скасовано.");
            return null;
        }
        return store.getClothes(number - 1);
    }

    /**
     * Видалення товару: користувач обирає товар, підтверджує дію й отримує повідомлення про результат.
     * Сам товар видаляє метод {@link Store#delete(Clothes)}. Якщо магазин порожній, вибір не пропонується.
     *
     * @param scanner сканер, з якого читається введення
     * @param store   магазин, з якого видаляється товар
     */
    static void deleteMenu(Scanner scanner, Store store) {
        if (store.size() <= 0) {
            System.out.println("Список порожній! Видаляти немає чого.");
            return;
        }
        Clothes item = chooseClothes(scanner, store);
        if (item == null) {
            return;
        }
        System.out.println("Обрано: " + item);
        System.out.println("Видалити цей об'єкт?");
        System.out.println("1. Так");
        System.out.println("2. Ні");
        System.out.print("Ваш вибір: ");
        if (readNumber(scanner, 1, 2) == 2) {
            System.out.println("Операцію скасовано.");
            return;
        }
        if (store.delete(item)) {
            System.out.println("Об'єкт видалено. Залишилось різних товарів: " + store.size());
        } else {
            System.out.println("Об'єкт не знайдено, видалення не виконано.");
        }
    }

    /**
     * Зчитує нове значення власного поля нащадка: довжину штанин, довжину рукава, капюшон,
     * довжину сукні або вид аксесуара.
     *
     * @param scanner сканер, з якого читається введення
     * @param item    об'єкт, якому задається нове значення
     */
    static void readOwnField(Scanner scanner, Clothes item) {
        switch (item.getClass().getSimpleName()) {
            case "Pants":
                Pants pants = (Pants) item;
                readNumberField(scanner, "Довжина штанин (см): ", Double::parseDouble, pants::setLength);
                break;
            case "Shirts":
                Shirts shirts = (Shirts) item;
                readNumberField(scanner, "Довжина рукава (см): ", Integer::parseInt, shirts::setSleeveLength);
                break;
            case "Jacket":
                Jacket jacket = (Jacket) item;
                readBooleanField(scanner, "З капюшоном?: ", jacket::setHasHood);
                break;
            case "Dress":
                Dress dress = (Dress) item;
                readNumberField(scanner, "Довжина сукні (см): ", Integer::parseInt, dress::setLength);
                break;
            case "Accessory":
                Accessory accessory = (Accessory) item;
                readStringField(scanner, "Вид (шарф, шапка, ремінь тощо): ", accessory::setCategory);
                break;
        }
    }

    /**
     * Модифікація товару: користувач обирає товар і атрибут, вводить нове значення й отримує
     * повідомлення про результат. Змінюється копія товару, а в магазині її ставить на місце старого
     * метод {@link Store#update(Clothes, Clothes)}. Якщо магазин порожній, вибір не пропонується.
     *
     * @param scanner сканер, з якого читається введення
     * @param store   магазин, у якому змінюється товар
     */
    static void updateMenu(Scanner scanner, Store store) {
        if (store.size() <= 0) {
            System.out.println("Список порожній! Змінювати немає чого.");
            return;
        }
        Clothes item = chooseClothes(scanner, store);
        if (item == null) {
            return;
        }
        System.out.println("Обрано: " + item);
        System.out.println("Що змінити?");
        System.out.println("1. Назва");
        System.out.println("2. Матеріал");
        System.out.println("3. Розмір");
        System.out.println("4. Стать");
        System.out.println("5. Бренд");
        System.out.println("6. Ціна");
        System.out.println("7. Власне поле (довжина, капюшон або вид)");
        System.out.println("0. Скасувати");
        System.out.print("Ваш вибір: ");
        int field = readNumber(scanner, 0, 7);
        Clothes edited = item.copy();
        switch (field) {
            case 0:
                System.out.println("Операцію скасовано.");
                return;
            case 1:
                readStringField(scanner, "Нова назва: ", edited::setName);
                break;
            case 2:
                readStringField(scanner, "Новий матеріал: ", edited::setMaterial);
                break;
            case 3:
                readEnumField(scanner, "Новий розмір:", ClothingSize.values(), edited::setSize);
                break;
            case 4:
                readEnumField(scanner, "Нова стать:", Gender.values(), edited::setSexType);
                break;
            case 5:
                readStringField(scanner, "Новий бренд: ", edited::setBrand);
                break;
            case 6:
                readNumberField(scanner, "Нова ціна (через крапку): ", Double::parseDouble, edited::setPrice);
                break;
            case 7:
                readOwnField(scanner, edited);
                break;
        }
        try {
            if (store.update(item, edited)) {
                System.out.println("Об'єкт оновлено: " + edited);
            } else {
                System.out.println("Об'єкт не знайдено, оновлення не виконано.");
            }
        } catch (InvalidClothesDataException e) {
            System.out.println("Помилка! " + e.getMessage());
        }
    }

    /**
     * Точка входу: показує меню та виконує вибрані дії, доки користувач не завершить роботу.
     *
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║          ФОРМАТ ФАЙЛУ З ДАНИМИ           ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║ 1. TXT  (input.txt)                      ║");
        System.out.println("║ 2. JSON (input.json)                     ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.print("Ваш вибір: ");
        int typeFile = readNumber(scanner, 1, 2);
        Store store;
        if (typeFile == 1) {
            store = loadFromFile(FILE_NAME);
        } else {
            store = loadFromJson(JSON_FILE_NAME);
        }
        System.out.println("Завантажено з файлу " + store.size() + " різних товарів");
        boolean run = true;
        while (true) {
            System.out.println("╔══════════════════════════════════════════════════════╗");
            System.out.println("║                    МАГАЗИН ОДЯГУ                     ║");
            System.out.println("╠══════════════════════════════════════════════════════╣");
            System.out.println("║ 1. Пошук об'єкта                                     ║");
            System.out.println("║ 2. Створити новий об'єкт                             ║");
            System.out.println("║ 3. Модифікувати об'єкт                               ║");
            System.out.println("║ 4. Видалити об'єкт                                   ║");
            System.out.println("║ 5. Вивести всі об'єкти                               ║");
            System.out.println("║ 6. Вивести відсортовану інформацію про всі об'єкти   ║");
            System.out.println("║ 7. Завершити роботу                                  ║");
            System.out.println("╚══════════════════════════════════════════════════════╝");
            System.out.print("Ваш вибір: ");
            int choice = readNumber(scanner, 1, 7);
            switch (choice) {
                case 1:
                    searchMenu(scanner, store);
                    break;
                case 2:
                    System.out.println("1. Штани");
                    System.out.println("2. Футболка");
                    System.out.println("3. Куртка");
                    System.out.println("4. Сукня");
                    System.out.println("5. Аксесуар");
                    System.out.println("6. Вийти із створення об'єкта");
                    int type = readNumber(scanner, 1, 6);
                    if (type == 6) break;
                    int quantity;
                    switch (type) {
                        case 1:
                            Pants item_pan = new Pants();
                            basicField(scanner, item_pan, "Штани", store.size() + 1);
                            readNumberField(scanner, "Довжина штанин (см): ", Double::parseDouble, item_pan::setLength);
                            System.out.print("Кількість: ");
                            quantity = readNumber(scanner, 1, 10000);
                            if (!isSave(scanner)) break;
                            store.addNewClothes(item_pan, quantity);
                            break;
                        case 2:
                            Shirts item_sh = new Shirts();
                            basicField(scanner, item_sh, "Футболка", store.size() + 1);
                            readNumberField(scanner, "Довжина рукава (см): ", Integer::parseInt, item_sh::setSleeveLength);
                            System.out.print("Кількість: ");
                            quantity = readNumber(scanner, 1, 10000);
                            if (!isSave(scanner)) break;
                            store.addNewClothes(item_sh, quantity);
                            break;
                        case 3:
                            Jacket item_ja = new Jacket();
                            basicField(scanner, item_ja, "Куртка", store.size() + 1);
                            readBooleanField(scanner, "З капюшоном?: ", item_ja::setHasHood);
                            System.out.print("Кількість: ");
                            quantity = readNumber(scanner, 1, 10000);
                            if (!isSave(scanner)) break;
                            store.addNewClothes(item_ja, quantity);
                            break;
                        case 4:
                            Dress item_dr = new Dress();
                            basicField(scanner, item_dr, "Сукня", store.size() + 1);
                            readNumberField(scanner, "Довжина сукні (см): ", Integer::parseInt, item_dr::setLength);
                            System.out.print("Кількість: ");
                            quantity = readNumber(scanner, 1, 10000);
                            if (!isSave(scanner)) break;
                            store.addNewClothes(item_dr, quantity);
                            break;
                        case 5:
                            Accessory item_ac = new Accessory();
                            basicField(scanner, item_ac, "Аксесуар", store.size() + 1);
                            readStringField(scanner, "Вид (шарф, шапка, ремінь тощо): ", item_ac::setCategory);
                            System.out.print("Кількість: ");
                            quantity = readNumber(scanner, 1, 10000);
                            if (!isSave(scanner)) break;
                            store.addNewClothes(item_ac, quantity);
                            break;
                    }
                    break;
                case 3:
                    updateMenu(scanner, store);
                    break;
                case 4:
                    deleteMenu(scanner, store);
                    break;
                case 5:
                    if (store.size() <= 0) {
                        System.out.println("Помилка! Список порожній!");
                        break;
                    }
                    // getClothes(i) повертає Clothes, але toString() викликається у реального типу кожного об'єкта
                    for (int i = 0; i < store.size(); i += 1) {
                        System.out.println((i + 1) + ". " + store.getClothes(i));
                        System.out.println("   Кількість у магазині: " + store.getQuantity(i));
                    }
                    break;
                case 6:
                    sortMenu(scanner, store);
                    break;
                case 7:
                    if (typeFile == 1) saveToFile(store, FILE_NAME);
                    else saveToJson(store, JSON_FILE_NAME);
                    run = false;
                    break;
            }
            if (!run) {
                break;
            }
        }
    }
}
