package ua.sumdu.zboryk.lab16.gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ua.sumdu.zboryk.lab16.*;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;

/**
 * Графічний інтерфейс магазину одягу.
 */
public class MainApp extends Application {
    private Store store = new Store("Магазин одягу");

    private ComboBox<String> typeBox = new ComboBox<>();
    private ComboBox<ClothingSize> sizeBox = new ComboBox<>();
    private ComboBox<Gender> genderBox = new ComboBox<>();
    private TextField nameField = new TextField();
    private TextField materialField = new TextField();
    private TextField priceField = new TextField();
    private TextField brandField = new TextField();
    private TextField extraField = new TextField();
    private TextField quantityField = new TextField();
    private Label extraLabel = new Label();
    private Label message = new Label();
    private TextArea listArea = new TextArea();
    private TextField uuidField = new TextField();
    private TextArea detailsArea = new TextArea();

    /**
     * Створює вміст вікна і показує його.
     *
     * @param stage головне вікно, яке передає JavaFX
     */
    @Override
    public void start(Stage stage) {
        VBox form = createForm();
        form.setPrefWidth(320);
        HBox root = new HBox(20, form, createViewer());
        root.setPadding(new Insets(15));

        Scene scene = new Scene(root, 900, 600);
        stage.setTitle("Магазин одягу");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Створює форму для додавання товару.
     *
     * @return блок з полями, кнопкою і повідомленням
     */
    private VBox createForm() {
        typeBox.getItems().addAll("Штани", "Футболка", "Куртка", "Сукня", "Аксесуар");
        typeBox.setValue("Штани");
        typeBox.setOnAction(e -> updateExtraLabel());
        updateExtraLabel();
        sizeBox.getItems().addAll(ClothingSize.values());
        sizeBox.setValue(ClothingSize.M);
        genderBox.getItems().addAll(Gender.values());
        genderBox.setValue(Gender.UNISEX);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.addRow(0, new Label("Тип:"), typeBox);
        grid.addRow(1, new Label("Назва:"), nameField);
        grid.addRow(2, new Label("Розмір:"), sizeBox);
        grid.addRow(3, new Label("Матеріал:"), materialField);
        grid.addRow(4, new Label("Стать:"), genderBox);
        grid.addRow(5, new Label("Ціна:"), priceField);
        grid.addRow(6, new Label("Бренд:"), brandField);
        grid.addRow(7, extraLabel, extraField);
        grid.addRow(8, new Label("Кількість:"), quantityField);

        Button addButton = new Button("Додати");
        addButton.setOnAction(e -> addClothes());
        message.setWrapText(true);
        return new VBox(10, new Label("Новий товар"), grid, addButton, message);
    }

    /**
     * Створює блок зі списком усіх товарів і пошуком за UUID.
     *
     * @return блок зі списком, полем пошуку і результатом
     */
    private VBox createViewer() {
        listArea.setEditable(false);
        detailsArea.setEditable(false);
        listArea.setPrefWidth(520);
        uuidField.setPrefWidth(300);

        Button searchButton = new Button("Знайти");
        searchButton.setOnAction(e -> searchClothes());
        HBox searchRow = new HBox(10, new Label("UUID:"), uuidField, searchButton);
        return new VBox(10, new Label("Усі товари"), listArea, searchRow, new Label("Результат пошуку"), detailsArea);
    }

    /**
     * Оновлює короткий список товарів: тип, назва і UUID кожного.
     */
    private void updateList() {
        String text = "";
        for (int i = 0; i < store.size(); i += 1) {
            text += (i + 1) + ". " + store.getClothes(i).getShortInfo() + "\n";
        }
        listArea.setText(text);
    }

    /**
     * Шукає товар за введеним UUID і показує повну інформацію або повідомлення.
     */
    private void searchClothes() {
        try {
            Clothes item = store.searchByUuid(uuidField.getText());
            if (item == null) {
                detailsArea.setText("Об'єкт з таким UUID не знайдено.");
            } else {
                detailsArea.setText(item + "\nКількість у магазині: " + store.getQuantity(item));
            }
        } catch (InvalidClothesDataException e) {
            detailsArea.setText("Помилка! " + e.getMessage());
        }
    }

    /**
     * Змінює підпис власного поля відповідно до вибраного типу одягу.
     */
    private void updateExtraLabel() {
        switch (typeBox.getValue()) {
            case "Штани":
                extraLabel.setText("Довжина штанин (см):");
                break;
            case "Футболка":
                extraLabel.setText("Довжина рукава (см):");
                break;
            case "Куртка":
                extraLabel.setText("Капюшон (так або ні):");
                break;
            case "Сукня":
                extraLabel.setText("Довжина сукні (см):");
                break;
            case "Аксесуар":
                extraLabel.setText("Вид аксесуара:");
                break;
        }
    }

    /**
     * Створює об'єкт вибраного типу зі значень форми.
     *
     * @return новий об'єкт
     * @throws InvalidClothesDataException якщо значення некоректне
     * @throws NumberFormatException       якщо замість числа введено інший текст
     */
    private Clothes createClothes() {
        String name = nameField.getText().trim();
        ClothingSize size = sizeBox.getValue();
        String material = materialField.getText().trim();
        Gender gender = genderBox.getValue();
        double price = Double.parseDouble(priceField.getText().trim());
        String brand = brandField.getText().trim();
        String extra = extraField.getText().trim();
        switch (typeBox.getValue()) {
            case "Штани":
                return new Pants(name, size, material, gender, price, brand, Double.parseDouble(extra));
            case "Футболка":
                return new Shirts(name, size, material, gender, price, brand, Integer.parseInt(extra));
            case "Куртка":
                if (!extra.equalsIgnoreCase("так") && !extra.equalsIgnoreCase("ні")) {
                    throw new InvalidClothesDataException("Для капюшона введіть так або ні");
                }
                return new Jacket(name, size, material, gender, price, brand, extra.equalsIgnoreCase("так"));
            case "Сукня":
                return new Dress(name, size, material, gender, price, brand, Integer.parseInt(extra));
            default:
                return new Accessory(name, size, material, gender, price, brand, extra);
        }
    }

    /**
     * Додає товар з форми в магазин і показує результат або помилку.
     */
    private void addClothes() {
        try {
            Clothes item = createClothes();
            int quantity = Integer.parseInt(quantityField.getText().trim());
            if (quantity > 10000) {
                throw new InvalidClothesDataException("Кількість не може бути більшою за 10000");
            }
            int oldSize = store.size();
            store.addNewClothes(item, quantity);
            updateList();
            if (store.size() == oldSize) {
                message.setText("Такий товар уже є, його кількість збільшено.");
            } else {
                message.setText("Додано: " + item.getName() + ", UUID: " + item.getUuid());
            }
        } catch (NumberFormatException e) {
            message.setText("Помилка! Ціна, довжина і кількість мають бути числами (дробова частина через крапку, довжина рукава, довжина сукні і кількість цілі).");
        } catch (InvalidClothesDataException e) {
            message.setText("Помилка! " + e.getMessage());
        }
    }

    /**
     * Запускає графічний інтерфейс.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        launch(args);
    }
}