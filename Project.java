import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.List;
import java.text.DecimalFormat;

/* All classes in one file (Project.java) */

/* -------------------- Domain classes -------------------- */

abstract class Vehicle {
    private int id;
    private String model;
    private double pricePerDay;
    private boolean available;

    public Vehicle(int id, String model, double pricePerDay, boolean available) {
        this.id = id;
        this.model = model;
        this.pricePerDay = pricePerDay;
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public String getModel() {
        return model;
    }

    public double getPricePerDay() {
        return pricePerDay;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public abstract double calculateRentalCost(int days);

    public abstract String getType();

    public abstract String getSpecLine();

    @Override
    public String toString() {
        return String.format("ID:%d Model:%s Price/day:%.2f Available:%s",
                id, model, pricePerDay, available);
    }
}

class Car extends Vehicle {
    private int seats;
    private boolean ac;

    public Car(int id, String model, double pricePerDay, boolean available, int seats, boolean ac) {
        super(id, model, pricePerDay, available);
        this.seats = seats;
        this.ac = ac;
    }

    @Override
    public double calculateRentalCost(int days) {
        double cost = days * getPricePerDay();
        if (ac)
            cost += 150 * days;
        return cost;
    }

    @Override
    public String getType() {
        return "Car";
    }

    @Override
    public String getSpecLine() {
        return seats + " seats  \u2022  " + (ac ? "AC" : "Non-AC");
    }
}

class Bus extends Vehicle {
    private int capacity;

    public Bus(int id, String model, double pricePerDay, boolean available, int capacity) {
        super(id, model, pricePerDay, available);
        this.capacity = capacity;
    }

    @Override
    public double calculateRentalCost(int days) {
        double cost = days * getPricePerDay();
        if (capacity > 30)
            cost += 500 * days;
        return cost;
    }

    @Override
    public String getType() {
        return "Bus";
    }

    @Override
    public String getSpecLine() {
        return capacity + " capacity";
    }
}

class Truck extends Vehicle {
    private double loadCapacity;

    public Truck(int id, String model, double pricePerDay, boolean available, double loadCapacity) {
        super(id, model, pricePerDay, available);
        this.loadCapacity = loadCapacity;
    }

    @Override
    public double calculateRentalCost(int days) {
        double cost = days * getPricePerDay();
        if (loadCapacity > 10)
            cost += 400 * days;
        return cost;
    }

    @Override
    public String getType() {
        return "Truck";
    }

    @Override
    public String getSpecLine() {
        return loadCapacity + "T load capacity";
    }
}

abstract class Payment {
    protected double amount;

    public Payment(double amount) {
        this.amount = amount;
    }

    public abstract void processPayment();
}

class CashPayment extends Payment {
    public CashPayment(double amount) {
        super(amount);
    }

    @Override
    public void processPayment() {
        JOptionPane.showMessageDialog(null, String.format("Cash payment processed: Rs. %.2f", amount));
    }
}

class CardPayment extends Payment {
    private String cardNumber;

    public CardPayment(double amount, String cardNumber) {
        super(amount);
        this.cardNumber = cardNumber;
    }

    @Override
    public void processPayment() {
        JOptionPane.showMessageDialog(null,
                String.format("Card payment processed (card %s): Rs. %.2f", maskCard(cardNumber), amount));
    }

    private String maskCard(String c) {
        if (c == null)
            return "N/A";
        if (c.length() <= 4)
            return c;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < c.length() - 4; i++)
            sb.append('*');
        sb.append(c.substring(c.length() - 4));
        return sb.toString();
    }
}

class Customer {
    private int customerId;
    private String name;
    private String contact;

    public Customer(int customerId, String name, String contact) {
        this.customerId = customerId;
        this.name = name;
        this.contact = contact;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getContact() {
        return contact;
    }

    @Override
    public String toString() {
        return String.format("CustID:%d Name:%s Contact:%s", customerId, name, contact);
    }
}

class Rental {
    private int rentalId;
    private Customer customer;
    private Vehicle vehicle;
    private int days;
    private double totalCost;
    private boolean returned;

    public Rental(int rentalId, Customer customer, Vehicle vehicle, int days) {
        this.rentalId = rentalId;
        this.customer = customer;
        this.vehicle = vehicle;
        this.days = days;
        this.returned = false;
    }

    public int getRentalId() {
        return rentalId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public int getDays() {
        return days;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public boolean isReturned() {
        return returned;
    }

    public void calculateTotalCost() {
        if (days <= 0)
            throw new IllegalArgumentException("Days must be > 0");
        totalCost = vehicle.calculateRentalCost(days);
    }

    public void markReturned() {
        vehicle.setAvailable(true);
        returned = true;
    }

    @Override
    public String toString() {
        return String.format("RentalID:%d | Cust:%s | Veh:%s | Days:%d | Cost:Rs %.2f | Returned:%s",
                rentalId, customer.getName(), vehicle.getModel(), days, totalCost, returned);
    }
}

/* -------------------- Manager & Admin -------------------- */

class RentalManager {
    private ArrayList<Vehicle> vehicles = new ArrayList<>();
    private ArrayList<Rental> rentals = new ArrayList<>();
    private ArrayList<Customer> customers = new ArrayList<>();
    private int vehicleSeq = 1;
    private int rentalSeq = 1;
    private int customerSeq = 1;

    public int nextVehicleId() {
        return vehicleSeq++;
    }

    public int nextRentalId() {
        return rentalSeq++;
    }

    public int nextCustomerId() {
        return customerSeq++;
    }

    public void addVehicle(Vehicle v) {
        vehicles.add(v);
    }

    public boolean removeVehicle(int id) {
        Iterator<Vehicle> it = vehicles.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public List<Vehicle> getAllVehicles() {
        return Collections.unmodifiableList(vehicles);
    }

    public List<Vehicle> getAvailableVehicles() {
        ArrayList<Vehicle> out = new ArrayList<>();
        for (Vehicle v : vehicles)
            if (v.isAvailable())
                out.add(v);
        return out;
    }

    public Vehicle findVehicleById(int id) {
        for (Vehicle v : vehicles)
            if (v.getId() == id)
                return v;
        return null;
    }

    public Customer createCustomer(String name, String contact) {
        Customer c = new Customer(nextCustomerId(), name, contact);
        customers.add(c);
        return c;
    }

    public Rental createRental(Customer customer, int vehicleId, int days) {
        Vehicle v = findVehicleById(vehicleId);
        if (v == null)
            return null;
        if (!v.isAvailable())
            return null;
        Rental r = new Rental(nextRentalId(), customer, v, days);
        try {
            r.calculateTotalCost();
        } catch (Exception e) {
            return null;
        }
        v.setAvailable(false);
        rentals.add(r);
        return r;
    }

    public Rental findRentalById(int id) {
        for (Rental r : rentals)
            if (r.getRentalId() == id)
                return r;
        return null;
    }

    public List<Rental> getAllRentals() {
        return Collections.unmodifiableList(rentals);
    }

    public void returnRental(int id) {
        Rental r = findRentalById(id);
        if (r == null)
            return;
        if (!r.isReturned())
            r.markReturned();
    }

    public void processPayment(Rental r, Payment p) {
        if (r == null)
            return;
        p.processPayment();
    }
}

class Admin {
    private String username;
    private String password;

    public Admin(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public boolean authenticate(String u, String p) {
        return username.equals(u) && password.equals(p);
    }

    public void addVehicle(RentalManager rm, Vehicle v) {
        rm.addVehicle(v);
    }

    public void removeVehicle(RentalManager rm, int id) {
        rm.removeVehicle(id);
    }
}

/* -------------------- Theme -------------------- */

final class Theme {
    // Palette consistent with Ink / Paper / Signal / Flag identity
    static final Color INK = new Color(0x14, 0x21, 0x3D); // dark navy - sidebar
    static final Color INK_LIGHT = new Color(0x22, 0x33, 0x55); // hover navy
    static final Color PAPER = new Color(0xF7, 0xF8, 0xFA); // off-white background
    static final Color CARD = Color.WHITE;
    static final Color SIGNAL = new Color(0x00, 0xB4, 0xA6); // teal accent (primary)
    static final Color SIGNAL_DARK = new Color(0x00, 0x93, 0x88);
    static final Color FLAG = new Color(0xEF, 0x47, 0x6F); // coral accent (danger/unavailable)
    static final Color FLAG_DARK = new Color(0xD1, 0x2E, 0x55);
    static final Color TEXT_MAIN = new Color(0x1A, 0x1A, 0x2E);
    static final Color TEXT_MUTED = new Color(0x8A, 0x8F, 0x9C);
    static final Color BORDER = new Color(0xE6, 0xE8, 0xEC);
    static final Color AVAILABLE_BG = new Color(0xE3, 0xF9, 0xF6);
    static final Color UNAVAILABLE_BG = new Color(0xFD, 0xE9, 0xEE);

    static final Font FONT_TITLE = new Font("Segoe UI Semibold", Font.BOLD, 20);
    static final Font FONT_HEADING = new Font("Segoe UI Semibold", Font.BOLD, 15);
    static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font FONT_BODY_BOLD = new Font("Segoe UI Semibold", Font.BOLD, 13);
    static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    static final Font FONT_NAV = new Font("Segoe UI Semibold", Font.BOLD, 13);

    private Theme() {
    }
}

/* -------------------- Reusable styled components -------------------- */

class RoundedPanel extends JPanel {
    private int radius;
    private Color bg;

    RoundedPanel(int radius, Color bg) {
        this.radius = radius;
        this.bg = bg;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
        g2.setColor(Theme.BORDER);
        g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
        g2.dispose();
        super.paintComponent(g);
    }
}

class PillButton extends JButton {
    private Color base;
    private Color hover;
    private Color textColor;

    PillButton(String text, Color base, Color hover, Color textColor) {
        super(text);
        this.base = base;
        this.hover = hover;
        this.textColor = textColor;
        setFont(Theme.FONT_BODY_BOLD);
        setForeground(textColor);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(10, 22, 10, 22));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color c = getModel().isRollover() ? hover : base;
        if (getModel().isPressed())
            c = c.darker();
        g2.setColor(c);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 24, 24));
        g2.dispose();
        super.paintComponent(g);
    }
}

class NavButton extends JButton {
    private boolean selected = false;
    private String icon;

    NavButton(String icon, String text) {
        super("  " + icon + "   " + text);
        this.icon = icon;
        setFont(Theme.FONT_NAV);
        setForeground(Color.WHITE);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setHorizontalAlignment(SwingConstants.LEFT);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(14, 20, 14, 12));
        setMaximumSize(new Dimension(220, 48));
        setPreferredSize(new Dimension(220, 48));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                repaint();
            }
        });
    }

    @Override
    public void setSelected(boolean s) {
        selected = s;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (selected) {
            g2.setColor(Theme.SIGNAL);
            g2.fill(new RoundRectangle2D.Float(8, 2, getWidth() - 16, getHeight() - 4, 14, 14));
        } else if (getModel().isRollover()) {
            g2.setColor(Theme.INK_LIGHT);
            g2.fill(new RoundRectangle2D.Float(8, 2, getWidth() - 16, getHeight() - 4, 14, 14));
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

class StyledTextField extends JTextField {
    StyledTextField() {
        setFont(Theme.FONT_BODY);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)));
        setBackground(Color.WHITE);
    }
}

class ThinScrollBarUI extends BasicScrollBarUI {
    @Override
    protected void configureScrollBarColors() {
        this.thumbColor = new Color(0xCC, 0xCF, 0xD6);
        this.trackColor = Theme.PAPER;
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return zeroButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return zeroButton();
    }

    private JButton zeroButton() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        return b;
    }
}

/* Vehicle card renderer for the JList */
class VehicleCard extends JPanel {
    VehicleCard(Vehicle v) {
        setLayout(new BorderLayout(12, 0));
        setOpaque(true);
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(12, 14, 12, 14));

        String typeIcon;
        switch (v.getType()) {
            case "Car":
                typeIcon = "\uD83D\uDE97";
                break;
            case "Bus":
                typeIcon = "\uD83D\uDE8C";
                break;
            default:
                typeIcon = "\uD83D\uDE9A";
                break;
        }

        JLabel iconLabel = new JLabel(typeIcon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        iconLabel.setBorder(new EmptyBorder(0, 4, 0, 10));
        add(iconLabel, BorderLayout.WEST);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(v.getModel() + "   \u00B7   #" + v.getId());
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.TEXT_MAIN);

        JLabel spec = new JLabel(v.getType() + "  \u2022  " + v.getSpecLine());
        spec.setFont(Theme.FONT_SMALL);
        spec.setForeground(Theme.TEXT_MUTED);

        center.add(title);
        center.add(Box.createVerticalStrut(3));
        center.add(spec);
        add(center, BorderLayout.CENTER);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        JLabel price = new JLabel("Rs " + new DecimalFormat("#,##0").format(v.getPricePerDay()) + "/day");
        price.setFont(Theme.FONT_BODY_BOLD);
        price.setForeground(Theme.TEXT_MAIN);
        price.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel badge = new JLabel(v.isAvailable() ? "  Available  " : "  Rented  ", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(v.isAvailable() ? Theme.AVAILABLE_BG : Theme.UNAVAILABLE_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(Theme.FONT_SMALL);
        badge.setForeground(v.isAvailable() ? Theme.SIGNAL_DARK : Theme.FLAG_DARK);
        badge.setAlignmentX(Component.RIGHT_ALIGNMENT);
        badge.setBorder(new EmptyBorder(4, 8, 4, 8));

        right.add(price);
        right.add(Box.createVerticalStrut(6));
        right.add(badge);
        add(right, BorderLayout.EAST);
    }
}

class VehicleCellRenderer implements ListCellRenderer<Vehicle> {
    @Override
    public Component getListCellRendererComponent(JList<? extends Vehicle> list, Vehicle value, int index,
            boolean isSelected, boolean cellHasFocus) {
        RoundedPanel wrap = new RoundedPanel(14, isSelected ? Theme.AVAILABLE_BG : Color.WHITE);
        wrap.setLayout(new BorderLayout());
        wrap.setBorder(new EmptyBorder(4, 4, 4, 4));
        wrap.add(new VehicleCard(value), BorderLayout.CENTER);
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(new EmptyBorder(5, 2, 5, 2));
        outer.add(wrap, BorderLayout.CENTER);
        return outer;
    }
}

/* Rental card renderer */
class RentalCard extends JPanel {
    RentalCard(Rental r) {
        setLayout(new BorderLayout(12, 0));
        setOpaque(true);
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel iconLabel = new JLabel(r.isReturned() ? "\u2705" : "\uD83D\uDCCB");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        iconLabel.setBorder(new EmptyBorder(0, 4, 0, 10));
        add(iconLabel, BorderLayout.WEST);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Rental #" + r.getRentalId() + "   \u00B7   " + r.getVehicle().getModel());
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.TEXT_MAIN);

        JLabel sub = new JLabel(r.getCustomer().getName() + "  \u2022  " + r.getDays() + " day(s)");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(Theme.TEXT_MUTED);

        center.add(title);
        center.add(Box.createVerticalStrut(3));
        center.add(sub);
        add(center, BorderLayout.CENTER);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        JLabel cost = new JLabel("Rs " + new DecimalFormat("#,##0.00").format(r.getTotalCost()));
        cost.setFont(Theme.FONT_BODY_BOLD);
        cost.setForeground(Theme.TEXT_MAIN);
        cost.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel status = new JLabel(r.isReturned() ? "  Returned  " : "  Active  ", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(r.isReturned() ? Theme.AVAILABLE_BG : Theme.UNAVAILABLE_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        status.setFont(Theme.FONT_SMALL);
        status.setForeground(r.isReturned() ? Theme.SIGNAL_DARK : Theme.FLAG_DARK);
        status.setAlignmentX(Component.RIGHT_ALIGNMENT);
        status.setBorder(new EmptyBorder(4, 8, 4, 8));

        right.add(cost);
        right.add(Box.createVerticalStrut(6));
        right.add(status);
        add(right, BorderLayout.EAST);
    }
}

class RentalCellRenderer implements ListCellRenderer<Rental> {
    @Override
    public Component getListCellRendererComponent(JList<? extends Rental> list, Rental value, int index,
            boolean isSelected, boolean cellHasFocus) {
        RoundedPanel wrap = new RoundedPanel(14, isSelected ? Theme.AVAILABLE_BG : Color.WHITE);
        wrap.setLayout(new BorderLayout());
        wrap.setBorder(new EmptyBorder(4, 4, 4, 4));
        wrap.add(new RentalCard(value), BorderLayout.CENTER);
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(new EmptyBorder(5, 2, 5, 2));
        outer.add(wrap, BorderLayout.CENTER);
        return outer;
    }
}

/* Simple vehicle-type picker card used in Admin add-vehicle form */
class TypeToggle extends JPanel {
    private String type;
    private boolean selected = false;
    private Runnable onClick;

    TypeToggle(String type, String icon, Runnable onClick) {
        this.type = type;
        this.onClick = onClick;
        setLayout(new BorderLayout());
        setOpaque(false);
        setPreferredSize(new Dimension(90, 70));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        JLabel l = new JLabel("<html><center>" + icon + "<br>" + type + "</center></html>", SwingConstants.CENTER);
        l.setFont(Theme.FONT_BODY_BOLD);
        add(l, BorderLayout.CENTER);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                onClick.run();
            }
        });
    }

    void setSelected(boolean s) {
        selected = s;
        repaint();
    }

    String getType() {
        return type;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(selected ? Theme.AVAILABLE_BG : Theme.PAPER);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
        g2.setColor(selected ? Theme.SIGNAL : Theme.BORDER);
        g2.setStroke(new BasicStroke(selected ? 2f : 1f));
        g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 2, getHeight() - 2, 14, 14));
        g2.dispose();
        super.paintComponent(g);
    }
}

/* -------------------- GUI (Main) -------------------- */

public class Project {
    private JFrame frame;
    private RentalManager rm;
    private Admin admin;
    private boolean adminLoggedIn = false;

    private DefaultListModel<Vehicle> availableListModel = new DefaultListModel<>();
    private DefaultListModel<Rental> rentalsListModel = new DefaultListModel<>();
    private DefaultListModel<Vehicle> allVehiclesModel = new DefaultListModel<>();
    private JList<Vehicle> availableJList;
    private JList<Rental> rentalsJList;
    private JList<Vehicle> allVehiclesJList;

    private CardLayout cardLayout = new CardLayout();
    private JPanel contentPanel;
    private NavButton navBrowse, navPayments, navAdmin;
    private JPanel adminActions;
    private JLabel headerTitle;
    private JLabel headerSubtitle;

    public Project() {
        rm = new RentalManager();
        admin = new Admin("admin", "pass");
        seedData();
        createAndShowGUI();
        refreshLists();
    }

    private void seedData() {
        rm.addVehicle(new Car(rm.nextVehicleId(), "Honda Civic", 3000, true, 5, true));
        rm.addVehicle(new Car(rm.nextVehicleId(), "Toyota Corolla", 2800, true, 5, false));
        rm.addVehicle(new Bus(rm.nextVehicleId(), "Volvo Coach", 8000, true, 40));
        rm.addVehicle(new Truck(rm.nextVehicleId(), "Hino Truck", 9000, true, 12.5));
    }

    private void createAndShowGUI() {
        frame = new JFrame("Smart Vehicle Rental System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1080, 700);
        frame.setMinimumSize(new Dimension(920, 600));
        frame.getContentPane().setBackground(Theme.PAPER);
        frame.setLayout(new BorderLayout());

        frame.add(buildSidebar(), BorderLayout.WEST);
        frame.add(buildMainArea(), BorderLayout.CENTER);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.INK);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(new EmptyBorder(24, 0, 24, 0));

        JLabel brand = new JLabel("  \uD83D\uDE97  RentPro");
        brand.setFont(new Font("Segoe UI Semibold", Font.BOLD, 20));
        brand.setForeground(Color.WHITE);
        brand.setBorder(new EmptyBorder(0, 6, 30, 0));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        navBrowse = new NavButton("\uD83D\uDD0D", "Browse & Rent");
        navPayments = new NavButton("\uD83D\uDCB3", "Payments & Returns");
        navAdmin = new NavButton("\uD83D\uDD10", "Admin");

        navBrowse.setAlignmentX(Component.LEFT_ALIGNMENT);
        navPayments.setAlignmentX(Component.LEFT_ALIGNMENT);
        navAdmin.setAlignmentX(Component.LEFT_ALIGNMENT);

        navBrowse.addActionListener(e -> switchTab("browse"));
        navPayments.addActionListener(e -> switchTab("payments"));
        navAdmin.addActionListener(e -> switchTab("admin"));

        JPanel brandWrap = new JPanel();
        brandWrap.setOpaque(false);
        brandWrap.setLayout(new BoxLayout(brandWrap, BoxLayout.Y_AXIS));
        brandWrap.setBorder(new EmptyBorder(0, 14, 0, 14));
        brandWrap.add(brand);
        brandWrap.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(brandWrap);
        sidebar.add(navBrowse);
        sidebar.add(navPayments);
        sidebar.add(navAdmin);
        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("  \u00A9 2026 RentPro");
        footer.setFont(Theme.FONT_SMALL);
        footer.setForeground(new Color(255, 255, 255, 110));
        footer.setBorder(new EmptyBorder(0, 14, 4, 0));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(footer);

        return sidebar;
    }

    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.PAPER);
        main.setBorder(new EmptyBorder(26, 30, 26, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));
        headerTitle = new JLabel("Browse & Rent");
        headerTitle.setFont(Theme.FONT_TITLE);
        headerTitle.setForeground(Theme.TEXT_MAIN);
        headerSubtitle = new JLabel("Explore available vehicles and create a rental");
        headerSubtitle.setFont(Theme.FONT_BODY);
        headerSubtitle.setForeground(Theme.TEXT_MUTED);
        JPanel titleWrap = new JPanel();
        titleWrap.setOpaque(false);
        titleWrap.setLayout(new BoxLayout(titleWrap, BoxLayout.Y_AXIS));
        titleWrap.add(headerTitle);
        titleWrap.add(Box.createVerticalStrut(4));
        titleWrap.add(headerSubtitle);
        header.add(titleWrap, BorderLayout.WEST);
        main.add(header, BorderLayout.NORTH);

        contentPanel = new JPanel(cardLayout);
        contentPanel.setOpaque(false);
        contentPanel.add(browsePanel(), "browse");
        contentPanel.add(paymentsPanel(), "payments");
        contentPanel.add(adminPanel(), "admin");
        main.add(contentPanel, BorderLayout.CENTER);

        switchTab("browse");
        return main;
    }

    private void switchTab(String name) {
        cardLayout.show(contentPanel, name);
        navBrowse.setSelected("browse".equals(name));
        navPayments.setSelected("payments".equals(name));
        navAdmin.setSelected("admin".equals(name));
        switch (name) {
            case "browse":
                headerTitle.setText("Browse & Rent");
                headerSubtitle.setText("Explore available vehicles and create a rental");
                break;
            case "payments":
                headerTitle.setText("Payments & Returns");
                headerSubtitle.setText("Settle payments and process vehicle returns");
                break;
            case "admin":
                headerTitle.setText("Admin Panel");
                headerSubtitle.setText("Manage the vehicle fleet");
                break;
        }
    }

    private JScrollPane styledScroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setBackground(Theme.PAPER);
        sp.getViewport().setBackground(Theme.PAPER);
        sp.getVerticalScrollBar().setUI(new ThinScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    private JPanel browsePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);

        availableListModel = new DefaultListModel<>();
        availableJList = new JList<>(availableListModel);
        availableJList.setCellRenderer(new VehicleCellRenderer());
        availableJList.setFixedCellHeight(80);
        availableJList.setBackground(Theme.PAPER);
        availableJList.setSelectionBackground(Theme.PAPER);
        p.add(styledScroll(availableJList), BorderLayout.CENTER);

        RoundedPanel formCard = new RoundedPanel(16, Theme.CARD);
        formCard.setLayout(new BorderLayout(0, 12));
        formCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel formTitle = new JLabel("Create a Rental");
        formTitle.setFont(Theme.FONT_HEADING);
        formTitle.setForeground(Theme.TEXT_MAIN);

        JPanel form = new JPanel(new GridLayout(1, 3, 14, 0));
        form.setOpaque(false);

        JTextField nameField = new StyledTextField();
        JTextField contactField = new StyledTextField();
        JTextField daysField = new StyledTextField();

        form.add(labeledField("Customer Name", nameField));
        form.add(labeledField("Contact", contactField));
        form.add(labeledField("Days to Rent", daysField));

        PillButton rentBtn = new PillButton("Rent Selected Vehicle  \u2192", Theme.SIGNAL, Theme.SIGNAL_DARK,
                Color.WHITE);
        rentBtn.addActionListener(e -> {
            int idx = availableJList.getSelectedIndex();
            if (idx == -1) {
                toast("Select a vehicle to rent.");
                return;
            }
            Vehicle selected = availableListModel.getElementAt(idx);
            String name = nameField.getText().trim();
            String contact = contactField.getText().trim();
            int days;
            try {
                days = Integer.parseInt(daysField.getText().trim());
            } catch (Exception ex) {
                toast("Enter valid days.");
                return;
            }
            if (name.isEmpty() || contact.isEmpty()) {
                toast("Enter customer details.");
                return;
            }
            Customer c = rm.createCustomer(name, contact);
            Rental r = rm.createRental(c, selected.getId(), days);
            if (r == null) {
                toast("Could not create rental (vehicle may be unavailable or invalid days).");
                return;
            }
            JOptionPane.showMessageDialog(frame,
                    String.format("Rental created \u2713   ID: %d\nTotal cost: Rs %.2f", r.getRentalId(),
                            r.getTotalCost()),
                    "Success", JOptionPane.PLAIN_MESSAGE);
            nameField.setText("");
            contactField.setText("");
            daysField.setText("");
            refreshLists();
        });

        JPanel southWrap = new JPanel(new BorderLayout(0, 14));
        southWrap.setOpaque(false);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnRow.setOpaque(false);
        btnRow.add(rentBtn);

        formCard.add(formTitle, BorderLayout.NORTH);
        JPanel formCenter = new JPanel(new BorderLayout(0, 14));
        formCenter.setOpaque(false);
        formCenter.add(form, BorderLayout.CENTER);
        formCenter.add(btnRow, BorderLayout.SOUTH);
        formCard.add(formCenter, BorderLayout.CENTER);

        p.add(formCard, BorderLayout.SOUTH);
        return p;
    }

    private JPanel labeledField(String label, JTextField field) {
        JPanel wrap = new JPanel(new BorderLayout(0, 6));
        wrap.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT_SMALL);
        l.setForeground(Theme.TEXT_MUTED);
        wrap.add(l, BorderLayout.NORTH);
        wrap.add(field, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel paymentsPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);

        rentalsListModel = new DefaultListModel<>();
        rentalsJList = new JList<>(rentalsListModel);
        rentalsJList.setCellRenderer(new RentalCellRenderer());
        rentalsJList.setFixedCellHeight(76);
        rentalsJList.setBackground(Theme.PAPER);
        rentalsJList.setSelectionBackground(Theme.PAPER);
        p.add(styledScroll(rentalsJList), BorderLayout.CENTER);

        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        ctrl.setOpaque(false);
        PillButton payBtn = new PillButton("\uD83D\uDCB3  Pay Selected", Theme.SIGNAL, Theme.SIGNAL_DARK, Color.WHITE);
        PillButton returnBtn = new PillButton("\u21A9  Return Selected", Theme.INK, Theme.INK_LIGHT, Color.WHITE);

        payBtn.addActionListener(e -> {
            int idx = rentalsJList.getSelectedIndex();
            if (idx == -1) {
                toast("Select a rental.");
                return;
            }
            Rental r = rentalsListModel.getElementAt(idx);
            if (r.isReturned()) {
                toast("Rental already returned.");
                return;
            }
            String[] options = { "Cash", "Card", "Cancel" };
            int choice = JOptionPane.showOptionDialog(frame, String.format("Amount to pay: Rs %.2f", r.getTotalCost()),
                    "Choose payment", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (choice == 0) {
                rm.processPayment(r, new CashPayment(r.getTotalCost()));
            } else if (choice == 1) {
                String card = JOptionPane.showInputDialog(frame, "Enter card number (mock):");
                if (card == null || card.trim().isEmpty()) {
                    toast("Card required.");
                    return;
                }
                rm.processPayment(r, new CardPayment(r.getTotalCost(), card.trim()));
            }
            refreshLists();
        });

        returnBtn.addActionListener(e -> {
            int idx = rentalsJList.getSelectedIndex();
            if (idx == -1) {
                toast("Select a rental.");
                return;
            }
            Rental r = rentalsListModel.getElementAt(idx);
            if (r.isReturned()) {
                toast("Already returned.");
                return;
            }
            rm.returnRental(r.getRentalId());
            toast("Vehicle returned.");
            refreshLists();
        });

        ctrl.add(returnBtn);
        ctrl.add(payBtn);
        p.add(ctrl, BorderLayout.SOUTH);
        return p;
    }

    private JPanel adminPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);

        RoundedPanel loginCard = new RoundedPanel(16, Theme.CARD);
        loginCard.setLayout(new BorderLayout(16, 0));
        loginCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel loginTitle = new JLabel("\uD83D\uDD10  Admin Login");
        loginTitle.setFont(Theme.FONT_HEADING);
        loginTitle.setForeground(Theme.TEXT_MAIN);

        JTextField userField = new StyledTextField();
        JPasswordField passField = new JPasswordField();
        passField.setFont(Theme.FONT_BODY);
        passField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)));

        JPanel loginFields = new JPanel(new GridLayout(1, 2, 14, 0));
        loginFields.setOpaque(false);
        loginFields.add(labeledField("Username", userField));
        loginFields.add(labeledField("Password", passField));

        PillButton loginBtn = new PillButton("Login  \u2192", Theme.SIGNAL, Theme.SIGNAL_DARK, Color.WHITE);

        JPanel loginTop = new JPanel(new BorderLayout());
        loginTop.setOpaque(false);
        loginTop.add(loginTitle, BorderLayout.NORTH);

        JPanel loginBody = new JPanel(new BorderLayout(14, 0));
        loginBody.setOpaque(false);
        loginBody.add(loginFields, BorderLayout.CENTER);
        JPanel loginBtnWrap = new JPanel();
        loginBtnWrap.setOpaque(false);
        loginBtnWrap.setLayout(new BoxLayout(loginBtnWrap, BoxLayout.Y_AXIS));
        loginBtnWrap.add(Box.createVerticalStrut(18));
        loginBtnWrap.add(loginBtn);
        loginBody.add(loginBtnWrap, BorderLayout.EAST);

        JPanel loginWrap = new JPanel(new BorderLayout(0, 12));
        loginWrap.setOpaque(false);
        loginWrap.add(loginTitle, BorderLayout.NORTH);
        loginWrap.add(loginBody, BorderLayout.CENTER);
        loginCard.add(loginWrap, BorderLayout.CENTER);

        adminActions = new JPanel(new BorderLayout(0, 16));
        adminActions.setOpaque(false);
        adminActions.setVisible(false);

        allVehiclesModel = new DefaultListModel<>();
        allVehiclesJList = new JList<>(allVehiclesModel);
        allVehiclesJList.setCellRenderer(new VehicleCellRenderer());
        allVehiclesJList.setFixedCellHeight(80);
        allVehiclesJList.setBackground(Theme.PAPER);
        allVehiclesJList.setSelectionBackground(Theme.PAPER);
        adminActions.add(styledScroll(allVehiclesJList), BorderLayout.CENTER);

        RoundedPanel addCard = new RoundedPanel(16, Theme.CARD);
        addCard.setLayout(new BorderLayout(0, 12));
        addCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel addTitle = new JLabel("Fleet Management");
        addTitle.setFont(Theme.FONT_HEADING);
        addTitle.setForeground(Theme.TEXT_MAIN);

        String[] selectedType = { "Car" };
        JPanel typeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        typeRow.setOpaque(false);
        TypeToggle[] toggles = new TypeToggle[3];
        String[] types = { "Car", "Bus", "Truck" };
        String[] icons = { "\uD83D\uDE97", "\uD83D\uDE8C", "\uD83D\uDE9A" };
        for (int i = 0; i < 3; i++) {
            final int fi = i;
            toggles[i] = new TypeToggle(types[i], icons[i], () -> {
                selectedType[0] = types[fi];
                for (TypeToggle t : toggles)
                    t.setSelected(t.getType().equals(selectedType[0]));
            });
            typeRow.add(toggles[i]);
        }
        toggles[0].setSelected(true);

        JTextField modelField = new StyledTextField();
        JTextField priceField = new StyledTextField();
        JTextField extraField = new StyledTextField();

        JPanel addFields = new JPanel(new GridLayout(1, 3, 14, 0));
        addFields.setOpaque(false);
        addFields.add(labeledField("Model", modelField));
        addFields.add(labeledField("Price / day (Rs)", priceField));
        addFields.add(labeledField("Seats / Capacity / Load", extraField));

        PillButton addBtn = new PillButton("+  Add Vehicle", Theme.SIGNAL, Theme.SIGNAL_DARK, Color.WHITE);
        PillButton removeBtn = new PillButton("Remove Selected", Theme.FLAG, Theme.FLAG_DARK, Color.WHITE);

        addBtn.addActionListener(e -> {
            String type = selectedType[0];
            String model = modelField.getText().trim();
            double price;
            try {
                price = Double.parseDouble(priceField.getText().trim());
            } catch (Exception ex) {
                toast("Enter valid price.");
                return;
            }
            if (model.isEmpty()) {
                toast("Enter model.");
                return;
            }

            if ("Car".equals(type)) {
                int seats;
                try {
                    seats = Integer.parseInt(extraField.getText().trim());
                } catch (Exception ex) {
                    toast("Enter seats as integer.");
                    return;
                }
                boolean ac = JOptionPane.showConfirmDialog(frame, "Has AC?", "AC",
                        JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
                admin.addVehicle(rm, new Car(rm.nextVehicleId(), model, price, true, seats, ac));
            } else if ("Bus".equals(type)) {
                int cap;
                try {
                    cap = Integer.parseInt(extraField.getText().trim());
                } catch (Exception ex) {
                    toast("Enter capacity as integer.");
                    return;
                }
                admin.addVehicle(rm, new Bus(rm.nextVehicleId(), model, price, true, cap));
            } else {
                double load;
                try {
                    load = Double.parseDouble(extraField.getText().trim());
                } catch (Exception ex) {
                    toast("Enter load as number.");
                    return;
                }
                admin.addVehicle(rm, new Truck(rm.nextVehicleId(), model, price, true, load));
            }
            modelField.setText("");
            priceField.setText("");
            extraField.setText("");
            refreshLists();
            toast("Vehicle added \u2713");
        });

        removeBtn.addActionListener(e -> {
            int idx = allVehiclesJList.getSelectedIndex();
            if (idx == -1) {
                toast("Select vehicle to remove.");
                return;
            }
            Vehicle v = allVehiclesModel.getElementAt(idx);
            admin.removeVehicle(rm, v.getId());
            refreshLists();
            toast("Vehicle removed.");
        });

        JPanel addBtnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        addBtnRow.setOpaque(false);
        addBtnRow.add(removeBtn);
        addBtnRow.add(addBtn);

        JPanel addBody = new JPanel(new BorderLayout(0, 14));
        addBody.setOpaque(false);
        addBody.add(typeRow, BorderLayout.NORTH);
        JPanel addMid = new JPanel(new BorderLayout(0, 14));
        addMid.setOpaque(false);
        addMid.add(addFields, BorderLayout.CENTER);
        addMid.add(addBtnRow, BorderLayout.SOUTH);
        addBody.add(addMid, BorderLayout.CENTER);

        addCard.add(addTitle, BorderLayout.NORTH);
        addCard.add(addBody, BorderLayout.CENTER);

        adminActions.add(addCard, BorderLayout.SOUTH);

        loginBtn.addActionListener(e -> {
            String u = userField.getText().trim();
            String passStr = new String(passField.getPassword()).trim();
            if (admin.authenticate(u, passStr)) {
                adminLoggedIn = true;
                toast("Admin logged in \u2713");
                adminActions.setVisible(true);
                userField.setText("");
                passField.setText("");
                refreshLists();
                p.revalidate();
                p.repaint();
            } else {
                toast("Invalid admin credentials.");
            }
        });

        p.add(loginCard, BorderLayout.NORTH);
        p.add(adminActions, BorderLayout.CENTER);
        return p;
    }

    private void toast(String msg) {
        JOptionPane.showMessageDialog(frame, msg);
    }

    private void refreshLists() {
        availableListModel.clear();
        for (Vehicle v : rm.getAvailableVehicles())
            availableListModel.addElement(v);

        rentalsListModel.clear();
        for (Rental r : rm.getAllRentals())
            rentalsListModel.addElement(r);

        allVehiclesModel.clear();
        for (Vehicle v : rm.getAllVehicles())
            allVehiclesModel.addElement(v);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(Project::new);
    }
}