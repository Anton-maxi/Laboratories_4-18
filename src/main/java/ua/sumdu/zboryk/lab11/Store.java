package ua.sumdu.zboryk.lab11;

import java.util.ArrayList;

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


}
