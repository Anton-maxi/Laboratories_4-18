package ua.sumdu.zboryk.lab11;

import java.util.ArrayList;
import java.util.Objects;

public class Store {
    private String name;
    private ArrayList<Clothes> clothes = new ArrayList<>();
    private ArrayList<Integer> quantities = new ArrayList<>();


    public Store(String name) {
        setName(name);
    }

    public Store(){
        this.name="none";
    }

    public Store(Store other){
        if(other == null) throw new InvalidClothesDataException("Об'єкт для копіювання не може бути null");
        setName(other.getName());
        clothes=new ArrayList<>(other.clothes);
        quantities=new ArrayList<>(other.quantities);
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        if (name==null || name.isEmpty()) throw new InvalidClothesDataException("Ім’я не може бути порожнім!");
        this.name = name;
    }

    public Clothes getClothes(int index){
        return this.clothes.get(index);
    }

    public int getQuantity(int index){
        return this.quantities.get(index);
    }

    public int size(){
        return this.clothes.size();
    }

    public void addNewClothes(Clothes cl, int quantity) {
        if (cl == null) throw new InvalidClothesDataException("Об'єкта не існує");
        if (quantity <= 0) throw new InvalidClothesDataException("Кількість повинна бути додатною");
        int index = clothes.indexOf(cl);
        if (index == -1){
            clothes.add(cl);
            quantities.add(quantity);
        }
        else{
            quantities.set(index, getQuantity(index)+quantity);
        }
    }

    /**
     * Шукає одяг заданого бренду без урахування регістру та пробілів на початку й у кінці.
     * Список {@code clothes} не змінюється: знайдені об'єкти додаються в новий список.
     *
     * @param brand   бренд для пошуку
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
     * Шукає одяг заданого типу. Тип порівнюється з точною назвою класу об'єкта, тому
     * під час пошуку {@code Clothes} нащадки (штани, куртки тощо) не потрапляють у результат.
     * Список {@code clothes} не змінюється: знайдені об'єкти додаються в новий список.
     *
     * @param typeName назва класу ({@code Clothes}, {@code Pants}, {@code Shirts}, {@code Jacket} або {@code Dress})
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
     * @param min     мінімальна ціна
     * @param max     максимальна ціна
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
     * @param size    розмір для пошуку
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

    public int getQuantity(Clothes cl){
        int index = clothes.indexOf(cl);
        if (index == -1){
            return 0;
        }
        else{
            return quantities.get(index);
        }
    }

}
