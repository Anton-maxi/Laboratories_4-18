package ua.sumdu.zboryk.lab12;

import java.io.FileReader;
import java.io.IOException;
import java.sql.*;
import java.util.Objects;
import java.util.Properties;

/**
 * Клас для роботи з базою даних PostgreSQL через JDBC: читає параметри підключення
 * з конфігураційного файлу і зберігає об'єкти ієрархії {@link Clothes} в одну таблицю
 * {@code clothes}. Тип об'єкта записується в поле-дискримінатор {@code type}
 * ({@link Class#getSimpleName()}), а поля, що є лише в окремих підкласах, у решти
 * записів мають значення NULL. Усі запити виконуються через {@link PreparedStatement},
 * значення передаються параметрами, а не склеюються з текстом SQL.
 */
public class DatabaseManager {
    /** Адреса бази даних у форматі JDBC (параметр {@code db.url}). */
    private final String url;
    /** Ім'я користувача бази даних (параметр {@code db.user}). */
    private final String user;
    /** Пароль користувача бази даних (параметр {@code db.password}). */
    private final String password;
    /** Запит на додавання товару: 10 полів одягу і кількість, {@code id} база генерує сама. */
    private static final String INSERT_SQL = "INSERT INTO clothes (type, name, material, brand, size, gender, price, has_hood, sleeve_length, length, quantity) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
    /**
     * Умова «той самий товар»: збігаються тип і всі поля одягу. Для полів підкласів
     * використано {@code IS NOT DISTINCT FROM}, щоб два значення NULL вважалися рівними.
     * Порядок параметрів такий самий, як у {@link #INSERT_SQL}.
     */
    private static final String WHERE_SAME = " WHERE type = ? AND name = ? AND material = ? AND brand = ? AND size = ? AND gender = ? AND price = ? AND has_hood IS NOT DISTINCT FROM ? AND sleeve_length IS NOT DISTINCT FROM ? AND length IS NOT DISTINCT FROM ?";
    /** Запит кількості товару, що вже є в таблиці. */
    private static final String SELECT_QUANTITY_SQL = "SELECT quantity FROM clothes" + WHERE_SAME;
    /** Запит на зміну кількості товару, що вже є в таблиці; перший параметр нова кількість. */
    private static final String UPDATE_QUANTITY_SQL = "UPDATE clothes SET quantity = ?" + WHERE_SAME;

    /**
     * Створює об'єкт для роботи з базою, читаючи параметри {@code db.url}, {@code db.user}
     * і {@code db.password} з файлу у форматі {@link Properties}.
     *
     * @param configPath шлях до конфігураційного файлу (передається через аргументи командного рядка)
     * @throws IOException якщо файл не вдалося прочитати або в ньому немає одного з параметрів
     */
    public DatabaseManager(String configPath) throws IOException {
        Properties settings = new Properties();
        try (FileReader reader = new FileReader(configPath)) {
            settings.load(reader);
        }
        this.url = settings.getProperty("db.url");
        this.user = settings.getProperty("db.user");
        this.password = settings.getProperty("db.password");
        if (Objects.isNull(url)) {
            throw new IOException("У файлі " + configPath + " немає параметра db.url");
        }
        if (Objects.isNull(user)) {
            throw new IOException("У файлі " + configPath + " немає параметра db.user");
        }
        if (Objects.isNull(password)) {
            throw new IOException("У файлі " + configPath + " немає параметра db.password");
        }
    }

    /**
     * Відкриває нове з'єднання з базою за параметрами з конфігураційного файлу.
     *
     * @return відкрите з'єднання, яке потрібно закрити після використання
     * @throws SQLException якщо база недоступна або дані входу неправильні
     */
    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Перевіряє, що до бази можна підключитися: відкриває і одразу закриває з'єднання
     * та виводить назву бази даних.
     *
     * @throws SQLException якщо підключитися не вдалося
     */
    public void checkConnection() throws SQLException {
        try (Connection c = openConnection()) {
            System.out.println("Підключено до " + c.getCatalog());
        }
    }

    /**
     * Додає товар у таблицю {@code clothes} запитом INSERT.
     *
     * @param item     об'єкт одягу будь-якого класу ієрархії
     * @param quantity кількість товару, більша за 0
     * @throws SQLException якщо запит не вдалося виконати
     */
    public void insertClothes(Clothes item, int quantity) throws SQLException{
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(INSERT_SQL)) {
            fillParameters(item, ps, 1);
            ps.setInt(11, quantity);
            ps.executeUpdate();
        }
    }

    /**
     * Підставляє в запит 10 значень товару, починаючи з параметра {@code first}: тип, поля
     * {@link Clothes} і поля підкласів. Полям, яких у цього класу немає, ставиться NULL.
     *
     * @param item  об'єкт одягу
     * @param ps    підготовлений запит
     * @param first номер першого параметра {@code ?}, з якого починаються значення товару
     * @throws SQLException якщо параметр не вдалося встановити
     */
    private static void fillParameters(Clothes item, PreparedStatement ps, int first) throws SQLException {
        ps.setString(first, item.getClass().getSimpleName());
        ps.setString(first+1, item.getName());
        ps.setString(first+2, item.getMaterial());
        ps.setString(first+3, item.getBrand());
        ps.setString(first+4, item.getSize().name());
        ps.setString(first+5, item.getSexType().name());
        ps.setDouble(first+6, item.getPrice());
        ps.setNull(first+7, Types.BOOLEAN);
        ps.setNull(first+8, Types.INTEGER);
        ps.setNull(first+9, Types.NUMERIC);
        if(item instanceof Jacket){
            ps.setBoolean(first+7, ((Jacket) item).isHasHood());
        }
        if(item instanceof Shirts){
            ps.setInt(first+8, ((Shirts) item).getSleeveLength());
        }
        if(item instanceof Pants){
            ps.setDouble(first+9, ((Pants) item).getLength());
        }
        if(item instanceof Dress){
            ps.setInt(first+9, ((Dress) item).getLength());
        }
    }

    /**
     * Шукає в таблиці той самий товар (див. {@link #WHERE_SAME}) і повертає його кількість.
     *
     * @param item об'єкт одягу
     * @return кількість товару в базі або {@code -1}, якщо такого товару немає
     * @throws SQLException якщо запит не вдалося виконати
     */
    public int findQuantity(Clothes item) throws SQLException {
        try (Connection c = openConnection(); PreparedStatement ps = c.prepareStatement(SELECT_QUANTITY_SQL)) {
            fillParameters(item, ps, 1);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                } else {
                    return -1;
                }
            }
        }
    }

    /**
     * Змінює кількість товару, що вже є в таблиці, запитом UPDATE.
     *
     * @param item     об'єкт одягу
     * @param quantity нова кількість, більша за 0
     * @throws SQLException якщо запит не вдалося виконати
     */
    public void updateQuantity(Clothes item, int quantity) throws SQLException{
        try (Connection c = openConnection(); PreparedStatement ps = c.prepareStatement(UPDATE_QUANTITY_SQL)) {
            ps.setInt(1, quantity);
            fillParameters(item, ps, 2);
            ps.executeUpdate();
        }
    }
}
