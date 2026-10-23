
import java.util.*;
import java.io.*;

class Product implements Serializable {
    int id;
    String name;
    double price;
    int quantity;

    Product(int id, String name, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }
}

public class ElectronicStoreSystem {

    static Scanner sc = new Scanner(System.in);
    static ArrayList<Product> products = new ArrayList<>();
    static int nextId = 100;
    static double totalSales = 0.0;
    static final String FILE_NAME = "storedata.dat";

    public static void main(String[] args) {
        loadData();

        System.out.println("Login Required");
        System.out.print("Username: ");
        String username = sc.nextLine();

        System.out.print("Password: ");
        String password = sc.nextLine();

        if (!username.equals("admin") || !password.equals("1234")) {
            System.out.println("Login Failed!");
            return;
        }

        System.out.println("Login Successful!");

        int choice;

        do {
            System.out.println();
            System.out.println("===== ELECTRONIC STORE SYSTEM =====");
            System.out.println("1. Add Product");
            System.out.println("2. View Products");
            System.out.println("3. Search Product");
            System.out.println("4. Buy Product");
            System.out.println("5. Update Product");
            System.out.println("6. Delete Product");
            System.out.println("7. Sales Report");
            System.out.println("8. Exit");
            System.out.print("Enter choice: ");

            choice = readInt();

            switch (choice) {
                case 1: addProduct(); break;
                case 2: viewProducts(); break;
                case 3: searchProduct(); break;
                case 4: buyProduct(); break;
                case 5: updateProduct(); break;
                case 6: deleteProduct(); break;
                case 7: salesReport(); break;
                case 8:
                    saveData();
                    System.out.println("Data Saved!");
                    break;
                default:
                    System.out.println("Invalid Choice!");
            }
        } while (choice != 8);
    }

    static int readInt() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid number: ");
            }
        }
    }

    static double readDouble() {
        while (true) {
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid price: ");
            }
        }
    }

    static Product findById(int id) {
        for (Product p : products) {
            if (p.id == id) {
                return p;
            }
        }
        return null;
    }

    static void addProduct() {
        System.out.print("Enter Product Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Price: ");
        double price = readDouble();

        System.out.print("Enter Quantity: ");
        int quantity = readInt();

        if (name.trim().isEmpty() || price < 0 || quantity < 0) {
            System.out.println("Invalid Product Details!");
            return;
        }

        Product p = new Product(nextId++, name, price, quantity);
        products.add(p);

        System.out.println("Product Added! ID: " + p.id);
        saveData();
    }

    static void viewProducts() {
        if (products.isEmpty()) {
            System.out.println("No Products Available!");
            return;
        }

        System.out.println();
        System.out.println("ID   Name   Price   Quantity");

        for (Product p : products) {
            System.out.println(p.id + "   " + p.name + "   "
                    + p.price + "   " + p.quantity);
        }
    }

    static void searchProduct() {
        System.out.print("Enter Product Name: ");
        String name = sc.nextLine().trim();
        boolean found = false;

        for (Product p : products) {
            if (p.name.equalsIgnoreCase(name)) {
                System.out.println("ID: " + p.id);
                System.out.println("Name: " + p.name);
                System.out.println("Price: " + p.price);
                System.out.println("Quantity: " + p.quantity);
                found = true;
            }
        }

        if (!found) {
            System.out.println("Product Not Found!");
        }
    }

    static void buyProduct() {
        System.out.print("Enter Product ID: ");
        int id = readInt();

        Product p = findById(id);

        if (p == null) {
            System.out.println("Product Not Found!");
            return;
        }

        System.out.print("Enter Quantity to Buy: ");
        int quantity = readInt();

        if (quantity <= 0 || quantity > p.quantity) {
            System.out.println("Invalid Quantity or Insufficient Stock!");
            return;
        }

        p.quantity -= quantity;
        double amount = p.price * quantity;
        totalSales += amount;

        System.out.println("Purchase Successful!");
        System.out.println("Total Amount: " + amount);

        saveData();
    }

    static void updateProduct() {
        System.out.print("Enter Product ID: ");
        int id = readInt();

        Product p = findById(id);

        if (p == null) {
            System.out.println("Not Found!");
            return;
        }

        System.out.print("Enter New Product Name: ");
        String name = sc.nextLine();

        System.out.print("Enter New Price: ");
        double price = readDouble();

        System.out.print("Enter New Quantity: ");
        int quantity = readInt();

        if (name.trim().isEmpty() || price < 0 || quantity < 0) {
            System.out.println("Invalid Product Details!");
            return;
        }

        p.name = name;
        p.price = price;
        p.quantity = quantity;

        System.out.println("Product Updated Successfully!");
        saveData();
    }

    static void deleteProduct() {
        System.out.print("Enter Product ID: ");
        int id = readInt();

        Product p = findById(id);

        if (p == null) {
            System.out.println("Not Found!");
            return;
        }

        products.remove(p);
        System.out.println("Product Deleted Successfully!");
        saveData();
    }

    static void salesReport() {
        System.out.println("Total Sales: " + totalSales);
    }

    static void saveData() {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(FILE_NAME))) {
            out.writeObject(products);
            out.writeInt(nextId);
            out.writeDouble(totalSales);
        } catch (IOException e) {
            System.out.println("Error Saving Data!");
        }
    }

    @SuppressWarnings("unchecked")
    static void loadData() {
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(FILE_NAME))) {
            products = (ArrayList<Product>) in.readObject();
            nextId = in.readInt();
            totalSales = in.readDouble();
        } catch (IOException | ClassNotFoundException e) {
            products = new ArrayList<>();
            nextId = 100;
            totalSales = 0.0;
        }
 }
}
