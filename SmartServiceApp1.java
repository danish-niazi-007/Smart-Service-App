import java.io.*;
import java.util.*;



class InvalidInputException extends Exception {
    public InvalidInputException(String msg) {
        super(msg);
    }
}


class Customer1 {
    private String name;
    private static int count;

    public Customer1(String name) {
        this.name = name;
        count++;
    }

    public String get_name() {
        return name;
    }

    // static method to get total customers created
    public static int getCount() {
        return count;
    }
}


abstract class Service1 {
    protected String id;
    protected Customer1 customer1; // stores the customer object for the service

    public Service1(Customer1 customer1) {
        this.customer1 = customer1;
        this.id = UUID.randomUUID().toString(); // unique id for each service
    }

    // make it public so subclasses anywhere can override with same visibility
    public abstract double calculated_fare1();

    public String getId() {
        return id;
    }

    // common helper to format money (2 decimals)
    protected String money(double v) {
        return String.format("%.2f", v);
    }
}


class Ride1 extends Service1 implements Comparable<Ride1> {
    private String pickup;
    private String destination;

    public Ride1(Customer1 c, String p, String d) {
        super(c);
        this.pickup = p;
        this.destination = d;
    }

    @Override
    public double calculated_fare1() {
        // simple base + variable charge (30..80)
        return 30 + (Math.random() * 50);
    }

    @Override
    public String toString() {
        return "Ride ID: [" + getId() + "]\n  Customer: " + customer1.get_name() +
                "\n  From: " + pickup + "  To: " + destination +
                "\n  Fare: $" + money(calculated_fare1());
    }

    // Example of Comparable: sort by fare (ascending)
    @Override
    public int compareTo(Ride1 o) {
        return Double.compare(this.calculated_fare1(), o.calculated_fare1());
    }
}


class Delivery1 extends Service1 {
    private String foodItem;

    public Delivery1(Customer1 c, String fi) {
        super(c);
        this.foodItem = fi;
    }

    @Override
    public double calculated_fare1() {
        return 20 + (Math.random() * 40); // 20..60
    }

    @Override
    public String toString() {
        return "Delivery ID: [" + getId() + "]\n  Customer: " + customer1.get_name() +
                "\n  Food: " + foodItem +
                "\n  Charge: $" + money(calculated_fare1());
    }


    class Tracking {
        void showStatus() {
            System.out.println("  [Tracking] Your order is on the way!");
        }
    }
}

interface Payment {
    boolean pay(double amount) throws InvalidInputException;
}

/* Example Payment implementation: WalletPayment */
class WalletPayment implements Payment {
    private double balance;

    public WalletPayment(double balance) {
        this.balance = balance;
    }

    @Override
    public boolean pay(double amount) throws InvalidInputException {
        if (amount < 0) throw new InvalidInputException("Invalid payment amount.");
        if (amount > balance) {
            System.out.println("Insufficient balance in wallet.");
            return false;
        }
        balance -= amount;
        System.out.println("Paid $" + String.format("%.2f", amount) + " from wallet. Remaining: $" + String.format("%.2f", balance));
        return true;
    }
}

/* ---------------------------
   Main application
   --------------------------- */
public class SmartServiceApp1 {
    private static Scanner scanner = new Scanner(System.in);

    // Collections
    private static List<Ride1> ride1List = new ArrayList<>();
    private static List<Delivery1> deliveryHistory = new ArrayList<>();
    private static Queue<Delivery1> pendingDeliveries = new ArrayDeque<>();
    private static Set<String> uniqueUsers = new HashSet<>();

    // Simple driver ratings map (for future use)
    private static Map<String, Integer> driverRatings = new HashMap<>();

    // History file
    private static final String HISTORY_FILE = "history.txt";

    public static void main(String[] args) {
        // seed driver ratings
        driverRatings.put("DriverA", 5);
        driverRatings.put("DriverB", 4);
        driverRatings.put("DriverC", 3);

        System.out.println("=== Smart Ride & Delivery System ===");

        boolean exit = false;
        while (!exit) {
            try {
                printMenu();
                int choice = Integer.parseInt(scanner.nextLine().trim());
                switch (choice) {
                    case 1: bookRide(); break;
                    case 2: orderFood(); break;
                    case 3: viewHistory(); break;
                    case 4: sortDriversByRating(); break;
                    case 5: saveHistoryToFile(); break;
                    case 6: exit = true; saveHistoryToFile(); System.out.println("Exiting..."); break;
                    default: System.out.println("Invalid choice. Enter 1-6.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--- MENU ---");
        System.out.println("1. Book a Ride");
        System.out.println("2. Order Food");
        System.out.println("3. View History");
        System.out.println("4. Sort Drivers by Rating");
        System.out.println("5. Save History to File");
        System.out.println("6. Exit (saves data)");
        System.out.print("Choose option: ");
    }

    private static void bookRide() {
        System.out.print("Enter your name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        System.out.print("Pickup: ");
        String p = scanner.nextLine().trim();
        System.out.print("Destination: ");
        String d = scanner.nextLine().trim();

        Customer1 c = new Customer1(name);
        Ride1 r = new Ride1(c, p, d);
        double fare = r.calculated_fare1();
        System.out.println("Estimated fare: $" + String.format("%.2f", fare));

        // payment example: use wallet with sample balance
        WalletPayment wallet = new WalletPayment(100.0); // demo: every customer has $100
        try {
            System.out.print("Pay from wallet? (yes/no): ");
            String ans = scanner.nextLine().trim().toLowerCase();
            if (ans.startsWith("y")) {
                if (wallet.pay(fare)) {
                    System.out.println("Payment successful. Ride booked.");
                } else {
                    System.out.println("Payment failed. Ride still booked (cash on delivery).");
                }
            } else {
                System.out.println("Payment skipped (choose to pay in driver). Ride booked.");
            }
        } catch (InvalidInputException ex) {
            System.out.println("Payment error: " + ex.getMessage());
        }

        ride1List.add(r);
        uniqueUsers.add(name);
        System.out.println("Ride booked:\n" + r);
    }

    private static void orderFood() {
        System.out.print("Enter your name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        System.out.print("Food item: ");
        String food = scanner.nextLine().trim();
        Customer1 c = new Customer1(name);
        Delivery1 d = new Delivery1(c, food);
        double charge = d.calculated_fare1();
        System.out.println("Estimated delivery charge: $" + String.format("%.2f", charge));

        // add to history and pending queue
        deliveryHistory.add(d);
        pendingDeliveries.add(d);
        uniqueUsers.add(name);

        // show tracking via inner class
        Delivery1.Tracking tracking = d.new Tracking();
        tracking.showStatus();

        System.out.println("Order placed:\n" + d);
    }

    private static void viewHistory() {
        System.out.println("\n--- Ride History ---");
        if (ride1List.isEmpty()) System.out.println("No rides yet.");
        for (Ride1 r : ride1List) {
            System.out.println(r);
            System.out.println("-----------------------------");
        }

        System.out.println("\n--- Delivery History ---");
        if (deliveryHistory.isEmpty()) System.out.println("No deliveries yet.");
        for (Delivery1 d : deliveryHistory) {
            System.out.println(d);
            System.out.println("-----------------------------");
        }

        System.out.println("\nTotal unique users: " + uniqueUsers.size());
    }

    private static void sortDriversByRating() {
        System.out.println("\n--- Drivers by Rating (high->low) ---");
        driverRatings.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .forEach(e -> System.out.println(e.getKey() + " - " + e.getValue()));
    }

    private static void saveHistoryToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HISTORY_FILE, true))) {
            writer.write("=== Save at " + new Date() + " ===\n");
            writer.write("--- Rides ---\n");
            for (Ride1 r : ride1List) {
                writer.write(r.toString() + "\n");
            }
            writer.write("\n--- Deliveries ---\n");
            for (Delivery1 d : deliveryHistory) {
                writer.write(d.toString() + "\n");
            }
            writer.write("\n");
            System.out.println("History saved to " + HISTORY_FILE);
        } catch (IOException e) {
            System.out.println("Error saving history: " + e.getMessage());
        }
    }
}
