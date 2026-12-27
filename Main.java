import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("1. Абстрактная фабрика");
        showSet(new OfficeFactory());
        showSet(new KitchenFactory());

        System.out.println("\n2. Фабричный метод");
        DeliveryService city = new CityService();
        DeliveryService pickup = new PickupService();
        city.send();
        pickup.send();

        System.out.println("\n3. Прототип");
        FurnitureSet original = new FurnitureSet("Офисный комплект");
        original.add("стол");
        original.add("кресло");
        FurnitureSet copy = original.copy();
        copy.add("шкаф");
        System.out.println("Исходный комплект: " + original);
        System.out.println("Копия: " + copy);

        System.out.println("\n4. Строитель");
        Order order = new Order.Builder(copy)
                .quantity(2)
                .withAssembly()
                .build();
        System.out.println(order);

        System.out.println("\n5. Одиночка");
        Shop shop = Shop.getInstance();
        Shop sameShop = Shop.getInstance();
        shop.addOrder(order);
        System.out.println("Один и тот же магазин: " + (shop == sameShop));
        System.out.println("Заказов в магазине: " + sameShop.getOrderCount());
    }

    static void showSet(FurnitureFactory factory) {
        Table table = factory.createTable();
        Chair chair = factory.createChair();
        System.out.println(table.name() + " и " + chair.name());
    }
}

// фабрика
interface Table {
    String name();
}

interface Chair {
    String name();
}

class OfficeTable implements Table {
    public String name() {
        return "письменный стол";
    }
}

class OfficeChair implements Chair {
    public String name() {
        return "офисное кресло";
    }
}

class KitchenTable implements Table {
    public String name() {
        return "обеденный стол";
    }
}

class KitchenChair implements Chair {
    public String name() {
        return "кухонный стул";
    }
}

interface FurnitureFactory {
    Table createTable();
    Chair createChair();
}

class OfficeFactory implements FurnitureFactory {
    public Table createTable() {
        return new OfficeTable();
    }

    public Chair createChair() {
        return new OfficeChair();
    }
}

class KitchenFactory implements FurnitureFactory {
    public Table createTable() {
        return new KitchenTable();
    }

    public Chair createChair() {
        return new KitchenChair();
    }
}

// метод
interface Delivery {
    void deliver();
}

class Courier implements Delivery {
    public void deliver() {
        System.out.println("Курьер доставит заказ домой");
    }
}

class Pickup implements Delivery {
    public void deliver() {
        System.out.println("Заказ можно забрать со склада");
    }
}

abstract class DeliveryService {
    abstract Delivery createDelivery();

    void send() {
        Delivery delivery = createDelivery();
        delivery.deliver();
    }
}

class CityService extends DeliveryService {
    @Override
    Delivery createDelivery() {
        return new Courier();
    }
}

class PickupService extends DeliveryService {
    @Override
    Delivery createDelivery() {
        return new Pickup();
    }
}

// прототип
class FurnitureSet {
    private final String name;
    private final List<String> items = new ArrayList<>();

    FurnitureSet(String name) {
        this.name = name;
    }

    void add(String item) {
        items.add(item);
    }

    FurnitureSet copy() {
        FurnitureSet result = new FurnitureSet(name);
        result.items.addAll(items);
        return result;
    }

    @Override
    public String toString() {
        return name + " (" + String.join(", ", items) + ")";
    }
}

// строитель
class Order {
    private final FurnitureSet set;
    private final int quantity;
    private final boolean assembly;

    private Order(Builder builder) {
        set = builder.set.copy();
        quantity = builder.quantity;
        assembly = builder.assembly;
    }

    static class Builder {
        private final FurnitureSet set;
        private int quantity = 1;
        private boolean assembly;

        Builder(FurnitureSet set) {
            this.set = set;
        }

        Builder quantity(int quantity) {
            if (quantity < 1) {
                throw new IllegalArgumentException("Количество должно быть больше нуля");
            }
            this.quantity = quantity;
            return this;
        }

        Builder withAssembly() {
            assembly = true;
            return this;
        }

        Order build() {
            return new Order(this);
        }
    }

    @Override
    public String toString() {
        return set + ", количество: " + quantity + (assembly ? ", со сборкой" : ", без сборки");
    }
}

// одиночка
class Shop {
    private static final Shop INSTANCE = new Shop();
    private final List<Order> orders = new ArrayList<>();

    private Shop() {
    }

    static Shop getInstance() {
        return INSTANCE;
    }

    void addOrder(Order order) {
        orders.add(order);
    }

    int getOrderCount() {
        return orders.size();
    }
}
