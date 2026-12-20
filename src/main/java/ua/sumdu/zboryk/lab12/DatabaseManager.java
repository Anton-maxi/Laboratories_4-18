package ua.sumdu.zboryk.lab12;

import java.io.FileReader;
import java.io.IOException;
import java.sql.*;
import java.util.Objects;
import java.util.Properties;

public class DatabaseManager {
    private final String url;
    private final String user;
    private final String password;
    private static final String INSERT_SQL = "INSERT INTO clothes (type, name, material, brand, size, gender, price, has_hood, sleeve_length, length, quantity) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
    private static final String WHERE_SAME = " WHERE type = ? AND name = ? AND material = ? AND brand = ? AND size = ? AND gender = ? AND price = ? AND has_hood IS NOT DISTINCT FROM ? AND sleeve_length IS NOT DISTINCT FROM ? AND length IS NOT DISTINCT FROM ?";
    private static final String SELECT_QUANTITY_SQL = "SELECT quantity FROM clothes" + WHERE_SAME;
    private static final String UPDATE_QUANTITY_SQL = "UPDATE clothes SET quantity = ?" + WHERE_SAME;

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

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public void checkConnection() throws SQLException {
        try (Connection c = openConnection()) {
            System.out.println("Підключено до " + c.getCatalog());
        }
    }

    public void insertClothes(Clothes item, int quantity) throws SQLException{
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(INSERT_SQL)) {
            fillParameters(item, ps, 1);
            ps.setInt(11, quantity);
            ps.executeUpdate();
        }
    }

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

    public void updateQuantity(Clothes item, int quantity) throws SQLException{
        try (Connection c = openConnection(); PreparedStatement ps = c.prepareStatement(UPDATE_QUANTITY_SQL)) {
            ps.setInt(1, quantity);
            fillParameters(item, ps, 2);
            ps.executeUpdate();
        }
    }
}
