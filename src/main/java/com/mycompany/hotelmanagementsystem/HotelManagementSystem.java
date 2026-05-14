package com.mycompany.hotelmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.util.*;

class Booking {
    String id, name, cnic, contact, address;
    String roomType, status;
    int days;
    double bill;
    boolean roomOccupied = true;  // NEW: Track if room is still occupied

    Booking(String name, String cnic, String contact, String address,
            String roomType, int days, double bill) {
        this.id = "HMS-" + (1000 + new Random().nextInt(9000));
        this.name = name;
        this.cnic = cnic;
        this.contact = contact;
        this.address = address;
        this.roomType = roomType;
        this.days = days;
        this.bill = bill;
        this.status = "BOOKED";
        this.roomOccupied = true;  // NEW FEATURE 3
    }
}

public class HotelManagementSystem extends JFrame {
    ArrayList<Booking> list = new ArrayList<>();
    
    // NEW: For 5 features
    private Map<String, Integer> roomCapacity = new HashMap<>();
    private Map<String, Booking> cnicMap = new HashMap<>();  // FEATURE 1: One CNIC=One Name
    
    JTextField nameF, cnicF, contactF, daysF, addressF;
    JComboBox<String> roomBox;

    public HotelManagementSystem() {
        setTitle("HOTEL MANAGEMENT SYSTEM");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ================= BACKGROUND IMAGE =================
        ImageIcon bgIcon = new ImageIcon(
                "C:\\Users\\MSS\\Downloads\\ChatGPT Image May 14, 2026, 12_20_02 PM.png"
        );
        JLabel background = new JLabel(bgIcon);
        setContentPane(background);
        background.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ================= TITLE =================
        JLabel title = new JLabel("HOTEL MANAGEMENT SYSTEM");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 30));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        background.add(title, gbc);
        gbc.gridwidth = 1;

        // ================= NAME =================
        addLabel(background, gbc, "Customer Name:", 0, 1);
        nameF = addField(background, gbc, 1, 1);

        // ================= CNIC =================
        addLabel(background, gbc, "CNIC (13 digits):", 0, 2);
        cnicF = addField(background, gbc, 1, 2);

        // ================= CONTACT =================
        addLabel(background, gbc, "Contact (11 digits):", 0, 3);
        contactF = addField(background, gbc, 1, 3);

        // ================= ADDRESS =================
        addLabel(background, gbc, "Customer Address:", 0, 4);
        addressF = addField(background, gbc, 1, 4);

        // ================= ROOM =================
        addLabel(background, gbc, "Room Type:", 0, 5);
        String[] rooms = {
                "Luxury Double - 4000",
                "Deluxe Double - 3000", 
                "Luxury Single - 2200",
                "Deluxe Single - 1200"
        };
        roomBox = new JComboBox<>(rooms);
        gbc.gridx = 1;
        gbc.gridy = 5;
        background.add(roomBox, gbc);

        // ================= DAYS =================
        addLabel(background, gbc, "Days:", 0, 6);
        daysF = addField(background, gbc, 1, 6);

        // NEW: Initialize room capacities - FEATURE 2
        roomCapacity.put("Luxury Double", 4);
        roomCapacity.put("Deluxe Double", 3);
        roomCapacity.put("Luxury Single", 2);
        roomCapacity.put("Deluxe Single", 2);

        // ================= BUTTON PANEL =================
        JPanel btnPanel = new JPanel(new GridLayout(3, 2, 15, 15));
        btnPanel.setBackground(new Color(0, 0, 0, 120));

        JButton book = createButton("BOOK", new Color(0, 150, 70));
        JButton bill = createButton("BILL", new Color(0, 100, 220));
        JButton view = createButton("VIEW CUSTOMERS", new Color(255, 140, 0));
        JButton checkout = createButton("CHECKOUT", new Color(200, 40, 40));
        JButton delete = createButton("DELETE BOOKING", new Color(120, 0, 0));
        JButton status = createButton("ROOM STATUS", new Color(140, 0, 180));

        btnPanel.add(book);
        btnPanel.add(bill);
        btnPanel.add(view);
        btnPanel.add(checkout);
        btnPanel.add(delete);
        btnPanel.add(status);

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        background.add(btnPanel, gbc);

        // ================= BUTTON ACTIONS =================
        book.addActionListener(e -> bookRoom());
        bill.addActionListener(e -> showBill());
        view.addActionListener(e -> showCustomers());
        checkout.addActionListener(e -> checkout());
        delete.addActionListener(e -> deleteBooking());
        status.addActionListener(e -> showStatus());

        setVisible(true);
    }

    // ================= BOOK ROOM - ALL 5 FEATURES =================
    void bookRoom() {
        if (!validateInput()) {
            return;
        }

        String cnic = cnicF.getText();
        String name = nameF.getText();
        
        // FEATURE 1: One CNIC = One Name Only
        if (cnicMap.containsKey(cnic)) {
            Booking existing = cnicMap.get(cnic);
            name = existing.name;  // SAME NAME - DON'T CHANGE!
            JOptionPane.showMessageDialog(this, 
                "✅ Existing Customer: " + name + "\nName NOT changed!");
        }

        String contact = contactF.getText();
        String address = addressF.getText();
        String room = (String) roomBox.getSelectedItem();
        int days = Integer.parseInt(daysF.getText());
        double price = getPrice(room);
        double totalBill = price * days;

        // FEATURE 2: Room Capacity Check
        String roomTypeKey = room.split(" -")[0].trim();
        long bookedCount = list.stream()
            .filter(b -> b.roomType.equals(room) && b.roomOccupied && b.status.equals("BOOKED"))
            .count();
        
        int maxCapacity = roomCapacity.getOrDefault(roomTypeKey, 999);
        if (bookedCount >= maxCapacity) {
            JOptionPane.showMessageDialog(this, 
                "❌ " + roomTypeKey + " Rooms FULL!\n(" + maxCapacity + " capacity)");
            return;
        }

        Booking b = new Booking(name, cnic, contact, address, room, days, totalBill);
        list.add(b);
        cnicMap.put(cnic, b);  // FEATURE 1

        JOptionPane.showMessageDialog(this,
            "✅ ROOM BOOKED SUCCESSFULLY!\n\n"
            + "Customer ID: " + b.id + "\n"
            + "Name: " + b.name + "\n"
            + "Total Bill: Rs. " + totalBill + "\n"
            + "📦 Room now OCCUPIED - Removed from available list!");

        clearFields();
    }

    // ================= BILL =================
    void showBill() {
        String id = JOptionPane.showInputDialog("Enter Customer ID:");
        for (Booking b : list) {
            if (b.id.equalsIgnoreCase(id)) {
                JOptionPane.showMessageDialog(this,
                    "========== BILL ==========\n"
                    + "Customer ID : " + b.id + "\n"
                    + "Name        : " + b.name + "\n"
                    + "Room Type   : " + b.roomType + "\n"
                    + "Days        : " + b.days + "\n"
                    + "Total Bill  : Rs. " + b.bill + "\n"
                    + "Status      : " + b.status
                );
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Customer Not Found!");
    }

    // ================= CHECKOUT - FEATURE 4 & 5 =================
    void checkout() {
        String id = JOptionPane.showInputDialog("Enter Customer ID:");
        for (Booking b : list) {
            if (b.id.equalsIgnoreCase(id)) {
                if (b.status.equals("CHECKED_OUT")) {
                    JOptionPane.showMessageDialog(this, "Customer Already Checked Out!");
                    return;
                }

                // FEATURE 4: Bill FIRST
                JOptionPane.showMessageDialog(this,
                    "💰 FINAL BILL 💰\n\n"
                    + "Name     : " + b.name + "\n"
                    + "CNIC     : " + b.cnic + "\n"
                    + "Room     : " + b.roomType + "\n"
                    + "Days     : " + b.days + "\n"
                    + "🤑 TOTAL : Rs. " + b.bill + "\n"
                    + "========================");

                // Confirm payment THEN checkout
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Pay Rs. " + b.bill + " ?\nCheckout " + b.name + "?",
                    "Confirm Payment & Checkout",
                    JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    b.status = "CHECKED_OUT";
                    b.roomOccupied = false;  // FEATURE 3: Room FREE
                    cnicMap.remove(b.cnic);  // FEATURE 5: Remove from customer list
                    
                    JOptionPane.showMessageDialog(this,
                        "✅ CHECKOUT SUCCESSFUL!\n\n"
                        + "💸 Bill Paid: Rs. " + b.bill + "\n"
                        + "👤 " + b.name + " REMOVED from customer list\n"
                        + "🏠 Room " + b.roomType + " now AVAILABLE!");
                }
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Invalid Customer ID!");
    }

    // ================= DELETE BOOKING =================
    void deleteBooking() {
        String id = JOptionPane.showInputDialog("Enter Customer ID to Delete:");
        for (Booking b : list) {
            if (b.id.equalsIgnoreCase(id)) {
                int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Delete Booking of " + b.name + "?",
                    "Confirm",
                    JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    // Remove from both maps
                    list.remove(b);
                    cnicMap.remove(b.cnic);
                    JOptionPane.showMessageDialog(this, "Booking Deleted Successfully!");
                    return;
                }
            }
        }
        JOptionPane.showMessageDialog(this, "Customer ID Not Found!");
    }

    // ================= VIEW CUSTOMERS - FEATURE 5 =================
    void showCustomers() {
        JFrame frame = new JFrame("ACTIVE CUSTOMERS ONLY");
        frame.setSize(700, 550);
        frame.setLocationRelativeTo(null);
        
        JTextArea area = new JTextArea();
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));
        area.setEditable(false);
        
        int activeCount = 0;
        for (Booking b : list) {
            // FEATURE 5: Only show active customers (BOOKED + roomOccupied)
            if (b.status.equals("BOOKED") && b.roomOccupied) {
                area.append(
                    "\n🟢 ACTIVE CUSTOMER #" + (++activeCount) + "\n"
                    + "====================================\n"
                    + "ID      : " + b.id + "\n"
                    + "Name    : " + b.name + "\n"
                    + "CNIC    : " + b.cnic + "\n"
                    + "Contact : " + b.contact + "\n"
                    + "Address : " + b.address + "\n"
                    + "Room    : " + b.roomType + "\n"
                    + "Days    : " + b.days + "\n"
                    + "Bill    : Rs. " + b.bill + "\n"
                    + "Status  : " + b.status + "\n"
                    + "====================================\n\n"
                );
            }
        }
        
        if (activeCount == 0) {
            area.append("👋 No active customers!\nAll checked out or rooms available.");
        }
        
        JScrollPane pane = new JScrollPane(area);
        frame.add(pane);
        frame.setVisible(true);
    }

    // ================= ROOM STATUS - FEATURE 2 & 3 =================
    void showStatus() {
        long luxuryDoubleBooked = list.stream()
            .filter(b -> b.roomType.equals("Luxury Double - 4000") && b.roomOccupied)
            .count();
        long deluxeDoubleBooked = list.stream()
            .filter(b -> b.roomType.equals("Deluxe Double - 3000") && b.roomOccupied)
            .count();
        long luxurySingleBooked = list.stream()
            .filter(b -> b.roomType.equals("Luxury Single - 2200") && b.roomOccupied)
            .count();
        long deluxeSingleBooked = list.stream()
            .filter(b -> b.roomType.equals("Deluxe Single - 1200") && b.roomOccupied)
            .count();

        JOptionPane.showMessageDialog(this,
            "🏨 ROOM AVAILABILITY STATUS 🏨\n\n"
            + "🔴 Luxury Double   : " + luxuryDoubleBooked + "/4 BOOKED\n"
            + "🔴 Deluxe Double   : " + deluxeDoubleBooked + "/3 BOOKED\n"
            + "🔴 Luxury Single   : " + luxurySingleBooked + "/2 BOOKED\n"
            + "🔴 Deluxe Single   : " + deluxeSingleBooked + "/2 BOOKED\n\n"
            + "✅ Green = Available | 🔴 Red = Booked\n"
            + "========================");
    }

    // ================= VALIDATION =================
    boolean validateInput() {
        // NAME
        if (!nameF.getText().matches("[a-zA-Z ]+")) {
            showMessage("Invalid Name!");
            return false;
        }
        // CNIC
        if (!cnicF.getText().matches("\\d{13}")) {
            showMessage("CNIC must contain 13 digits!");
            return false;
        }
        // CONTACT
        if (!contactF.getText().matches("\\d{11}")) {
            showMessage("Contact must contain 11 digits!");
            return false;
        }
        // ADDRESS
        if (addressF.getText().trim().isEmpty()) {
            showMessage("Address Required!");
            return false;
        }
        // DAYS
        try {
            int d = Integer.parseInt(daysF.getText());
            if (d <= 0) {
                showMessage("Days must be greater than 0!");
                return false;
            }
        } catch (Exception e) {
            showMessage("Invalid Days!");
            return false;
        }
        return true;
    }

    // ================= PRICE =================
    double getPrice(String room) {
        if (room.contains("Luxury Double")) return 4000;
        if (room.contains("Deluxe Double")) return 3000;
        if (room.contains("Luxury Single")) return 2200;
        return 1200;
    }

    // ================= CLEAR =================
    void clearFields() {
        nameF.setText("");
        cnicF.setText("");
        contactF.setText("");
        addressF.setText("");
        daysF.setText("");
    }

    // ================= MESSAGE =================
    void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }

    // ================= LABEL =================
    JLabel addLabel(JLabel bg, GridBagConstraints gbc, String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = x;
        gbc.gridy = y;
        bg.add(label, gbc);
        return label;
    }

    // ================= TEXT FIELD =================
    JTextField addField(JLabel bg, GridBagConstraints gbc, int x, int y) {
        JTextField field = new JTextField(18);
        field.setFont(new Font("Arial", Font.PLAIN, 15));
        gbc.gridx = x;
        gbc.gridy = y;
        bg.add(field, gbc);
        return field;
    }

    // ================= BUTTON =================
    JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        return button;
    }

    // ================= MAIN =================
    public static void main(String[] args) {
        new HotelManagementSystem();
    }
}