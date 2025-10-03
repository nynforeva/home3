import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

interface MessageSender {
    void send(String message);
    String getChannelName();
    boolean isChannelActive();
}

class EmailSender implements MessageSender {
    private boolean active = true;

    @Override
    public void send(String message) {
        System.out.println("Email sent: " + message);
    }

    @Override
    public String getChannelName() {
        return "EMAIL";
    }

    @Override
    public boolean isChannelActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}

class SmsSender implements MessageSender {
    private boolean active = true;

    @Override
    public void send(String message) {
        System.out.println("SMS sent: " + message);
    }

    @Override
    public String getChannelName() {
        return "SMS";
    }

    @Override
    public boolean isChannelActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}

class PushSender implements MessageSender {
    private boolean active = true;

    @Override
    public void send(String message) {
        System.out.println("Push notification sent: " + message);
    }

    @Override
    public String getChannelName() {
        return "PUSH";
    }

    @Override
    public boolean isChannelActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}

class NotificationService {
    private List<MessageSender> senders;
    private final ExecutorService executor = Executors.newFixedThreadPool(5);

    public NotificationService(List<MessageSender> senders) {
        this.senders = senders;
    }

    public void sendNotification(String message) {
        for (MessageSender sender : senders) {
            if (sender.isChannelActive()) {
                executor.submit(() -> sender.send(message));
            }
        }
    }

    public void sendNotificationToChannel(String message, String channelName) {
        for (MessageSender sender : senders) {
            if (sender.getChannelName().equalsIgnoreCase(channelName) && sender.isChannelActive()) {
                executor.submit(() -> sender.send(message));
            }
        }
    }

    public void sendPriorityNotification(String message) {
        for (MessageSender sender : senders) {
            if (sender.isChannelActive()) {
                sender.send("[PRIORITY] " + message);
            }
        }
    }

    public List<String> getActiveChannels() {
        return senders.stream()
                     .filter(MessageSender::isChannelActive)
                     .map(MessageSender::getChannelName)
                     .collect(Collectors.toList());
    }

    public void deactivateChannel(String channelName) {
        senders.stream()
              .filter(sender -> sender.getChannelName().equalsIgnoreCase(channelName))
              .forEach(sender -> ((EmailSender) sender).setActive(false));
    }

    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
    }
}

interface Printer {
    void print(String content);
}

interface Scanner {
    void scan(String content);
}

interface Fax {
    void fax(String content);
}

interface Copier {
    void copy(String content);
}

class AllInOnePrinter implements Printer, Scanner, Fax, Copier {
    @Override
    public void print(String content) {
        System.out.println("Printing: " + content);
    }

    @Override
    public void scan(String content) {
        System.out.println("Scanning: " + content);
    }

    @Override
    public void fax(String content) {
        System.out.println("Faxing: " + content);
    }

    @Override
    public void copy(String content) {
        System.out.println("Copying: " + content);
    }
}

class BasicPrinter implements Printer {
    @Override
    public void print(String content) {
        System.out.println("Printing: " + content);
    }
}

class AdvancedPrinter implements Printer, Scanner {
    private int paperLevel;
    private int inkLevel;

    public AdvancedPrinter(int paperLevel, int inkLevel) {
        this.paperLevel = paperLevel;
        this.inkLevel = inkLevel;
    }

    @Override
    public void print(String content) {
        if (paperLevel > 0 && inkLevel > 0) {
            System.out.println("Advanced printing: " + content);
            paperLevel--;
            inkLevel--;
        } else {
            System.out.println("Cannot print: insufficient paper or ink");
        }
    }

    @Override
    public void scan(String content) {
        System.out.println("Advanced scanning: " + content);
    }

    public int getPaperLevel() { return paperLevel; }
    public int getInkLevel() { return inkLevel; }
}

abstract class Employee {
    private String name;
    private double baseSalary;
    private LocalDateTime hireDate;
    private String department;

    public Employee(String name, double baseSalary, String department) {
        this.name = name;
        this.baseSalary = baseSalary;
        this.hireDate = LocalDateTime.now();
        this.department = department;
    }

    public String getName() {
        return name;
    }

    public double getBaseSalary() {
        return baseSalary;
    }

    public LocalDateTime getHireDate() {
        return hireDate;
    }

    public String getDepartment() {
        return department;
    }

    public abstract double calculateSalary();

    public double calculateBonus() {
        long years = java.time.temporal.ChronoUnit.YEARS.between(hireDate, LocalDateTime.now());
        return baseSalary * 0.1 * years;
    }

    public double getTotalCompensation() {
        return calculateSalary() + calculateBonus();
    }
}

class PermanentEmployee extends Employee {
    private double healthInsurance;
    private double pensionContribution;

    public PermanentEmployee(String name, double baseSalary, String department, double healthInsurance, double pensionContribution) {
        super(name, baseSalary, department);
        this.healthInsurance = healthInsurance;
        this.pensionContribution = pensionContribution;
    }

    @Override
    public double calculateSalary() {
        return getBaseSalary() * 1.2 + healthInsurance + pensionContribution;
    }

    @Override
    public double calculateBonus() {
        return super.calculateBonus() + 500;
    }
}

class ContractEmployee extends Employee {
    private int contractMonths;

    public ContractEmployee(String name, double baseSalary, String department, int contractMonths) {
        super(name, baseSalary, department);
        this.contractMonths = contractMonths;
    }

    @Override
    public double calculateSalary() {
        return getBaseSalary() * 1.1;
    }

    public int getContractMonths() {
        return contractMonths;
    }
}

class InternEmployee extends Employee {
    private String university;
    private String supervisor;

    public InternEmployee(String name, double baseSalary, String department, String university, String supervisor) {
        super(name, baseSalary, department);
        this.university = university;
        this.supervisor = supervisor;
    }

    @Override
    public double calculateSalary() {
        return getBaseSalary() * 0.8;
    }

    public String getUniversity() { return university; }
    public String getSupervisor() { return supervisor; }
}

class FreelancerEmployee extends Employee {
    private double hourlyRate;
    private int hoursWorked;

    public FreelancerEmployee(String name, double hourlyRate, String department, int hoursWorked) {
        super(name, hourlyRate * hoursWorked, department);
        this.hourlyRate = hourlyRate;
        this.hoursWorked = hoursWorked;
    }

    @Override
    public double calculateSalary() {
        return hourlyRate * hoursWorked;
    }

    public void setHoursWorked(int hours) {
        this.hoursWorked = hours;
    }
}

class Order {
    private String productName;
    private int quantity;
    private double price;
    private LocalDateTime orderDate;
    private String customerEmail;

    public Order(String productName, int quantity, double price, String customerEmail) {
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.orderDate = LocalDateTime.now();
        this.customerEmail = customerEmail;
    }

    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public String getCustomerEmail() { return customerEmail; }
}

class OrderCalculator {
    public double calculateTotalPrice(Order order) {
        double total = order.getQuantity() * order.getPrice();
        if (order.getQuantity() > 10) {
            total *= 0.9; // 10% discount for bulk orders
        }
        return total;
    }

    public double calculateTotalPriceWithTax(Order order, double taxRate) {
        double subtotal = calculateTotalPrice(order);
        return subtotal + (subtotal * taxRate);
    }

    public double calculateShippingCost(Order order) {
        if (order.getQuantity() > 20) {
            return 0; // Free shipping for large orders
        }
        return 5.0; // Standard shipping
    }

    public double calculateTotalOrderCost(Order order, double taxRate) {
        return calculateTotalPriceWithTax(order, taxRate) + calculateShippingCost(order);
    }
}

class PaymentProcessor {
    private final Map<String, Double> paymentMethods = new HashMap<>();

    public PaymentProcessor() {
        paymentMethods.put("CREDIT_CARD", 0.03); // 3% fee
        paymentMethods.put("DEBIT_CARD", 0.02);  // 2% fee
        paymentMethods.put("BANK_TRANSFER", 0.01); // 1% fee
        paymentMethods.put("CASH", 0.0); // No fee
    }

    public void processPayment(String paymentDetails, String paymentMethod) {
        double fee = paymentMethods.getOrDefault(paymentMethod.toUpperCase(), 0.0);
        System.out.println("Processing payment with " + paymentMethod + ", fee: " + fee * 100 + "%");
        System.out.println("Payment processed using: " + paymentDetails);
    }

    public List<String> getSupportedPaymentMethods() {
        return new ArrayList<>(paymentMethods.keySet());
    }

    public boolean validatePaymentMethod(String method) {
        return paymentMethods.containsKey(method.toUpperCase());
    }
}

class EmailService {
    private final Map<String, Integer> emailHistory = new HashMap<>();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void sendConfirmationEmail(String email) {
        System.out.println("Confirmation email sent to: " + email);
        emailHistory.put(email, emailHistory.getOrDefault(email, 0) + 1);
    }

    public void sendBulkEmails(List<String> emails, String message) {
        for (String email : emails) {
            sendConfirmationEmail(email + " - " + message);
        }
    }

    public int getEmailCount(String email) {
        return emailHistory.getOrDefault(email, 0);
    }

    public List<String> getTopEmailSenders(int limit) {
        return emailHistory.entrySet().stream()
                          .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                          .limit(limit)
                          .map(Map.Entry::getKey)
                          .collect(Collectors.toList());
    }

    public void scheduleEmail(String email, LocalDateTime scheduledTime) {
        System.out.println("Email scheduled to " + email + " at " + scheduledTime.format(formatter));
    }
}
