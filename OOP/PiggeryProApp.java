import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// ============================================================================
// 1. DOMAIN & OOP CLASSES
// ============================================================================

class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}

abstract class Person {
    private String name;

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    abstract String summaryText();
}

class HogRaiser extends Person {
    private final String role;
    private final String username;
    private final String password;
    private final boolean adminPrivileges;

    public HogRaiser(String name, String username, String password) {
        this(name, username, password, "Hog Raiser", "admin".equalsIgnoreCase(username != null ? username.trim() : ""));
    }

    public HogRaiser(String name, String username, String password, String role, boolean adminPrivileges) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        setName(name.trim());
        this.username = username.trim();
        this.password = password.trim();
        this.role = (role == null || role.trim().isEmpty()) ? "Hog Raiser" : role.trim();
        this.adminPrivileges = adminPrivileges;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public boolean isAdminPrivileges() {
        return adminPrivileges;
    }

    public boolean authenticate(String inputUsername, String inputPassword) {
        return this.username.equals(inputUsername) && this.password.equals(inputPassword);
    }

    @Override
    String summaryText() {
        return getName() + " • " + role;
    }
}

class Batch {
    private String batchName;
    private int pigCount;
    private double pigPrice;
    private double totalPigCost;
    private String financer;
    private final String ownerUsername;
    private String status;

    public Batch(String batchName, int pigCount, double pigPrice,
                 String financer, String ownerUsername) {
        this(batchName, pigCount, pigPrice, financer, ownerUsername, "Active");
    }

    public Batch(String batchName, int pigCount, double pigPrice,
                 String financer, String ownerUsername, String status) {
        if (batchName == null || batchName.trim().isEmpty()) {
            throw new IllegalArgumentException("Batch name cannot be empty.");
        }
        if (pigCount <= 0) {
            throw new IllegalArgumentException("Pig count must be greater than zero.");
        }
        if (pigPrice < 0) {
            throw new IllegalArgumentException("Pig price cannot be negative.");
        }
        if (ownerUsername == null || ownerUsername.trim().isEmpty()) {
            throw new IllegalArgumentException("Batch owner cannot be empty.");
        }
        this.batchName = batchName.trim();
        this.pigCount = pigCount;
        this.pigPrice = pigPrice;
        recalculateTotalCost();
        this.financer = (financer == null || financer.trim().isEmpty())
                ? "Self-Financed" : financer.trim();
        this.ownerUsername = ownerUsername.trim();
        this.status = (status == null || status.trim().isEmpty()) ? "Active" : status.trim();
    }

    public void recalculateTotalCost() {
        this.totalPigCost = this.pigPrice * this.pigCount;
    }

    public void updateDetails(String newBatchName, int newPigCount, double newPigPrice,
                              String newFinancer, String newStatus) {
        if (newBatchName == null || newBatchName.trim().isEmpty()) {
            throw new IllegalArgumentException("Batch name cannot be empty.");
        }
        if (newPigCount <= 0) {
            throw new IllegalArgumentException("Pig count must be greater than zero.");
        }
        if (newPigPrice < 0) {
            throw new IllegalArgumentException("Pig price cannot be negative.");
        }
        this.batchName = newBatchName.trim();
        this.pigCount = newPigCount;
        this.pigPrice = newPigPrice;
        recalculateTotalCost();
        this.financer = (newFinancer == null || newFinancer.trim().isEmpty())
                ? "Self-Financed" : newFinancer.trim();
        if (newStatus != null && !newStatus.trim().isEmpty()) {
            this.status = newStatus.trim();
        }
    }

    public String getBatchName() {
        return batchName;
    }

    public int getPigCount() {
        return pigCount;
    }

    public double getPigPrice() {
        return pigPrice;
    }

    public double getTotalPigCost() {
        return totalPigCost;
    }

    public String getFinancer() {
        return financer;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return String.format("%s (%d pigs | %s)", batchName, pigCount, status);
    }
}

class FeedsInventory {
    private String batchName;
    private String feeds;
    private String variety;
    private double price;
    private int quantity;
    private LocalDate date;

    public static final List<String> STANDARD_VARIETIES = Arrays.asList(
            "Pre-Starter", "Starter", "Grower", "Finisher", "Breeder"
    );

    public FeedsInventory(String batchName, String feeds, String variety, double price,
                          int quantity, LocalDate date) {
        if (batchName == null || batchName.trim().isEmpty()) {
            throw new IllegalArgumentException("Batch must be selected.");
        }
        if (feeds == null || feeds.trim().isEmpty()) {
            throw new IllegalArgumentException("Feed name cannot be empty.");
        }
        if (variety == null || variety.trim().isEmpty()) {
            throw new IllegalArgumentException("Feed variety cannot be empty.");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Feed price cannot be negative.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Feed quantity must be greater than zero.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null.");
        }
        this.batchName = batchName.trim();
        this.feeds = feeds.trim();
        this.variety = variety.trim();
        this.price = price;
        this.quantity = quantity;
        this.date = date;
    }

    public double getSubtotal() {
        return price * quantity;
    }

    public String getBatchName() {
        return batchName;
    }

    public void setBatchName(String batchName) {
        if (batchName != null && !batchName.trim().isEmpty()) {
            this.batchName = batchName.trim();
        }
    }

    public String getFeeds() {
        return feeds;
    }

    public String getVariety() {
        return variety;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getFormattedDate() {
        return date.format(DateTimeFormatter.ofPattern("MM/dd/yyyy"));
    }
}

// ============================================================================
// 2. BUSINESS LOGIC & ACCOUNT-SCOPED SERVICE LAYER
// ============================================================================

class FarmService {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    public static final int LOW_STOCK_THRESHOLD = 5;

    private final ArrayList<HogRaiser> accounts;
    private final ArrayList<Batch> batches;
    private final ArrayList<FeedsInventory> inventory;
    private final ArrayList<String> history;

    public FarmService(ArrayList<HogRaiser> accounts,
                       ArrayList<Batch> batches,
                       ArrayList<FeedsInventory> inventory,
                       ArrayList<String> history) {
        this.accounts = accounts;
        this.batches = batches;
        this.inventory = inventory;
        this.history = history;
    }

    public int parseIntStrict(String raw, String fieldLabel) throws InvalidInputException {
        String s = raw == null ? "" : raw.trim();
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException ex) {
            throw new InvalidInputException(fieldLabel + " must be a valid whole number.");
        }
    }

    public double parseDoubleStrict(String raw, String fieldLabel) throws InvalidInputException {
        String s = raw == null ? "" : raw.trim();
        try {
            double val = Double.parseDouble(s);
            if (Double.isNaN(val) || Double.isInfinite(val)) {
                throw new InvalidInputException(fieldLabel + " must be a valid number.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new InvalidInputException(fieldLabel + " must be a valid number.");
        }
    }

    public LocalDate parseDateStrict(String raw) throws InvalidInputException {
        String s = raw == null ? "" : raw.trim();
        try {
            return LocalDate.parse(s, DATE_FMT);
        } catch (DateTimeParseException ex) {
            throw new InvalidInputException("Invalid date '" + s + "'. Use format MM/dd/yyyy.");
        }
    }

    public HogRaiser login(String username, String password) throws InvalidInputException {
        String u = username == null ? "" : username.trim();
        String p = password == null ? "" : password.trim();
        if (u.isEmpty()) {
            throw new InvalidInputException("Username cannot be empty.");
        }
        if (p.isEmpty()) {
            throw new InvalidInputException("Password cannot be empty.");
        }
        for (HogRaiser acc : accounts) {
            if (acc.authenticate(u, p)) {
                return acc;
            }
        }
        throw new InvalidInputException("Invalid username or password.");
    }

    public HogRaiser registerAccount(String fullName, String username, String password) throws InvalidInputException {
        String name = fullName == null ? "" : fullName.trim();
        String user = username == null ? "" : username.trim();
        String pass = password == null ? "" : password.trim();

        if (name.isEmpty()) {
            throw new InvalidInputException("Full name cannot be empty.");
        }
        if (user.isEmpty()) {
            throw new InvalidInputException("Username cannot be empty.");
        }
        if (user.contains(" ")) {
            throw new InvalidInputException("Username cannot contain spaces.");
        }
        for (HogRaiser acc : accounts) {
            if (acc.getUsername().equalsIgnoreCase(user)) {
                throw new InvalidInputException("Username '" + user + "' is already taken.");
            }
        }
        if (pass.length() < 4) {
            throw new InvalidInputException("Password must be at least 4 characters long.");
        }

        HogRaiser created = new HogRaiser(name, user, pass, "Hog Raiser", false);
        accounts.add(created);
        recordActivity("Registered new account: " + name + " (@" + user + ")");
        return created;
    }

    public void recordActivity(String message) {
        String timestamped = "[" + LocalDate.now().format(DATE_FMT) + "] " + message;
        history.add(timestamped);
    }

    public ArrayList<String> getAccountHistory(HogRaiser user) {
        ArrayList<String> result = new ArrayList<>();
        if (user == null) {
            return result;
        }
        String tag = "| By: " + user.getName();
        String altTag = "@" + user.getUsername();
        for (String item : history) {
            if (item.endsWith(tag) || item.contains(altTag)) {
                result.add(item);
            }
        }
        return result;
    }

    public ArrayList<Batch> getBatchesForUser(HogRaiser user) {
        ArrayList<Batch> out = new ArrayList<>();
        if (user == null) {
            return out;
        }
        for (Batch b : batches) {
            if (b.getOwnerUsername().equals(user.getUsername())) {
                out.add(b);
            }
        }
        return out;
    }

    public Batch findUserBatchByName(HogRaiser user, String batchName) {
        if (user == null || batchName == null) {
            return null;
        }
        for (Batch b : getBatchesForUser(user)) {
            if (b.getBatchName().equalsIgnoreCase(batchName.trim())) {
                return b;
            }
        }
        return null;
    }

    public Batch addBatch(HogRaiser user, String rawBatchName, String rawPigCount,
                          String rawPigPrice, String rawFinancer, String rawStatus) throws InvalidInputException {
        if (user == null) {
            throw new InvalidInputException("You must be signed in to add a batch.");
        }
        List<Batch> userBatches = getBatchesForUser(user);
        String name = (rawBatchName == null || rawBatchName.trim().isEmpty())
                ? "Batch " + (userBatches.size() + 1)
                : rawBatchName.trim();

        for (Batch existing : userBatches) {
            if (existing.getBatchName().equalsIgnoreCase(name)) {
                throw new InvalidInputException("You already have a batch named '" + name + "'.");
            }
        }

        int pigs = parseIntStrict(rawPigCount, "Pig count");
        double price = parseDoubleStrict(rawPigPrice, "Pig price");

        Batch created = new Batch(name, pigs, price, rawFinancer, user.getUsername(), rawStatus);
        batches.add(created);
        recordActivity(String.format("Added %s (%d pigs x %.2f = %.2f | Financer: %s) | By: %s",
                created.getBatchName(), created.getPigCount(), created.getPigPrice(),
                created.getTotalPigCost(), created.getFinancer(), user.getName()));
        return created;
    }

    public void updateBatch(HogRaiser user, Batch target, String rawName, String rawPigCount,
                            String rawPigPrice, String rawFinancer, String rawStatus) throws InvalidInputException {
        if (user == null || target == null || !target.getOwnerUsername().equals(user.getUsername())) {
            throw new InvalidInputException("Batch not found for your account.");
        }
        String newName = rawName == null ? "" : rawName.trim();
        if (newName.isEmpty()) {
            throw new InvalidInputException("Batch name cannot be empty.");
        }
        for (Batch other : getBatchesForUser(user)) {
            if (other != target && other.getBatchName().equalsIgnoreCase(newName)) {
                throw new InvalidInputException("Another batch already uses the name '" + newName + "'.");
            }
        }
        int newPigs = parseIntStrict(rawPigCount, "Pig count");
        double newPrice = parseDoubleStrict(rawPigPrice, "Pig price");

        String oldName = target.getBatchName();
        target.updateDetails(newName, newPigs, newPrice, rawFinancer, rawStatus);

        if (!oldName.equals(target.getBatchName())) {
            for (FeedsInventory f : inventory) {
                if (f.getBatchName().equalsIgnoreCase(oldName)) {
                    f.setBatchName(target.getBatchName());
                }
            }
        }

        recordActivity(String.format("Updated %s (%d pigs | Cost: %.2f | Status: %s) | By: %s",
                target.getBatchName(), target.getPigCount(), target.getTotalPigCost(),
                target.getStatus(), user.getName()));
    }

    public void deleteBatch(HogRaiser user, Batch target) throws InvalidInputException {
        if (user == null || target == null || !target.getOwnerUsername().equals(user.getUsername())) {
            throw new InvalidInputException("Batch not found for your account.");
        }
        String removedName = target.getBatchName();
        batches.remove(target);
        inventory.removeIf(f -> f.getBatchName().equalsIgnoreCase(removedName));
        recordActivity("Deleted batch [" + removedName + "] and its feed entries | By: " + user.getName());
    }

    public FeedsInventory addFeed(HogRaiser user, Batch selectedBatch, String rawFeedName,
                                  String variety, String rawPrice, String rawQty, String rawDate)
            throws InvalidInputException {
        if (user == null) {
            throw new InvalidInputException("You must be signed in to add feeds.");
        }
        if (selectedBatch == null || !selectedBatch.getOwnerUsername().equals(user.getUsername())) {
            throw new InvalidInputException("Please select a valid batch belonging to your account.");
        }
        String feedName = rawFeedName == null ? "" : rawFeedName.trim();
        if (feedName.isEmpty()) {
            throw new InvalidInputException("Feed name/brand cannot be empty.");
        }
        String cleanVariety = variety == null ? "" : variety.trim();
        if (cleanVariety.isEmpty()) {
            throw new InvalidInputException("Feed variety cannot be empty.");
        }

        double price = parseDoubleStrict(rawPrice, "Feed price");
        int qty = parseIntStrict(rawQty, "Feed quantity");
        LocalDate date = parseDateStrict(rawDate);

        FeedsInventory record = new FeedsInventory(
                selectedBatch.getBatchName(), feedName, cleanVariety, price, qty, date
        );
        inventory.add(record);
        recordActivity(String.format("Added %s (%s) to [%s] | Qty: %d | Date: %s | By: %s",
                record.getFeeds(), record.getVariety(), record.getBatchName(),
                record.getQuantity(), record.getFormattedDate(), user.getName()));
        return record;
    }

    public ArrayList<FeedsInventory> getFeedsForUser(HogRaiser user, String batchFilter) {
        ArrayList<FeedsInventory> result = new ArrayList<>();
        if (user == null) {
            return result;
        }
        List<Batch> userBatches = getBatchesForUser(user);
        boolean allBatches = (batchFilter == null || "All Batches".equalsIgnoreCase(batchFilter));

        for (FeedsInventory f : inventory) {
            boolean ownedByUser = false;
            for (Batch b : userBatches) {
                if (b.getBatchName().equalsIgnoreCase(f.getBatchName())) {
                    ownedByUser = true;
                    break;
                }
            }
            if (!ownedByUser) {
                continue;
            }
            if (allBatches || f.getBatchName().equalsIgnoreCase(batchFilter)) {
                result.add(f);
            }
        }
        return result;
    }

    public int getTotalPigs(HogRaiser user) {
        int sum = 0;
        for (Batch b : getBatchesForUser(user)) {
            sum += b.getPigCount();
        }
        return sum;
    }

    public double getTotalPigCost(HogRaiser user) {
        double sum = 0.0;
        for (Batch b : getBatchesForUser(user)) {
            sum += b.getTotalPigCost();
        }
        return sum;
    }

    public int getTotalFeedUnits(HogRaiser user) {
        int sum = 0;
        for (FeedsInventory f : getFeedsForUser(user, "All Batches")) {
            sum += f.getQuantity();
        }
        return sum;
    }

    public double getTotalFeedCost(HogRaiser user) {
        double sum = 0.0;
        for (FeedsInventory f : getFeedsForUser(user, "All Batches")) {
            sum += f.getSubtotal();
        }
        return sum;
    }

    public double getTotalExpenses(HogRaiser user) {
        return getTotalPigCost(user) + getTotalFeedCost(user);
    }

    public List<String> getLowStockAlerts(HogRaiser user) {
        List<String> alerts = new ArrayList<>();
        Map<String, Integer> stockByFeed = new LinkedHashMap<>();
        for (FeedsInventory f : getFeedsForUser(user, "All Batches")) {
            String key = f.getFeeds() + " (" + f.getVariety() + ") @ " + f.getBatchName();
            stockByFeed.put(key, stockByFeed.getOrDefault(key, 0) + f.getQuantity());
        }
        for (Map.Entry<String, Integer> entry : stockByFeed.entrySet()) {
            if (entry.getValue() <= LOW_STOCK_THRESHOLD) {
                alerts.add("Low stock (" + entry.getValue() + " units): " + entry.getKey());
            }
        }
        return alerts;
    }

    public Map<String, Integer> getVarietyUnitsForBatch(Batch selected) {
        Map<String, Integer> varietyUnits = new LinkedHashMap<>();
        for (String v : FeedsInventory.STANDARD_VARIETIES) {
            varietyUnits.put(v, 0);
        }
        if (selected == null) {
            return varietyUnits;
        }
        for (FeedsInventory f : inventory) {
            if (f.getBatchName().equalsIgnoreCase(selected.getBatchName())) {
                varietyUnits.put(f.getVariety(), varietyUnits.getOrDefault(f.getVariety(), 0) + f.getQuantity());
            }
        }
        return varietyUnits;
    }

    public Map<String, Double> getVarietyCostsForBatch(Batch selected) {
        Map<String, Double> varietyCosts = new LinkedHashMap<>();
        for (String v : FeedsInventory.STANDARD_VARIETIES) {
            varietyCosts.put(v, 0.0);
        }
        if (selected == null) {
            return varietyCosts;
        }
        for (FeedsInventory f : inventory) {
            if (f.getBatchName().equalsIgnoreCase(selected.getBatchName())) {
                varietyCosts.put(f.getVariety(), varietyCosts.getOrDefault(f.getVariety(), 0.0) + f.getSubtotal());
            }
        }
        return varietyCosts;
    }

    public String computeBatchReport(Batch selected) {
        if (selected == null) {
            return "Select a batch to view computation.";
        }
        int pigs = selected.getPigCount();
        double pigPrice = selected.getPigPrice();
        double pigCost = selected.getTotalPigCost();

        Map<String, Integer> varietyUnits = getVarietyUnitsForBatch(selected);
        Map<String, Double> varietyCosts = getVarietyCostsForBatch(selected);

        int totalFeedUnits = 0;
        double totalFeedCost = 0.0;
        for (int u : varietyUnits.values()) {
            totalFeedUnits += u;
        }
        for (double c : varietyCosts.values()) {
            totalFeedCost += c;
        }

        double totalExpenses = pigCost + totalFeedCost;
        double feedCostPerPig = pigs > 0 ? totalFeedCost / pigs : 0.0;
        double totalCostPerPig = pigs > 0 ? totalExpenses / pigs : 0.0;

        double preStarterGoal = pigs / 10.0;
        int starterGoal = pigs * 1;
        int growerGoal = pigs * 3;

        StringBuilder sb = new StringBuilder();
        sb.append("Batch Name       : ").append(selected.getBatchName()).append(" (").append(selected.getStatus()).append(")\n");
        sb.append("Financer         : ").append(selected.getFinancer()).append("\n");
        sb.append(String.format("Pig Count        : %d   |   Price / Pig: %.2f   |   Pig Cost: %.2f%n", pigs, pigPrice, pigCost));
        sb.append("----------------------------------------------------------------------\n");
        sb.append("FEEDS BY VARIETY (USED / GOAL)\n");

        for (Map.Entry<String, Integer> entry : varietyUnits.entrySet()) {
            String type = entry.getKey();
            int used = entry.getValue();
            double cost = varietyCosts.getOrDefault(type, 0.0);

            if ("Pre-Starter".equalsIgnoreCase(type)) {
                sb.append(String.format("  %-14s : %3d / %-7.2f | Cost: %9.2f%n", type, used, preStarterGoal, cost));
            } else if ("Starter".equalsIgnoreCase(type)) {
                sb.append(String.format("  %-14s : %3d / %-7d | Cost: %9.2f%n", type, used, starterGoal, cost));
            } else if ("Grower".equalsIgnoreCase(type)) {
                sb.append(String.format("  %-14s : %3d / %-7d | Cost: %9.2f%n", type, used, growerGoal, cost));
            } else {
                sb.append(String.format("  %-14s : %3d / %-7s | Cost: %9.2f%n", type, used, "-", cost));
            }
        }

        sb.append("----------------------------------------------------------------------\n");
        sb.append(String.format("Total Feed Units : %d units   |   Total Feed Cost  : %.2f%n", totalFeedUnits, totalFeedCost));
        sb.append(String.format("Total Expenses   : %.2f    |   Feed Cost / Pig  : %.2f%n", totalExpenses, feedCostPerPig));
        sb.append(String.format("Total Cost / Pig : %.2f%n", totalCostPerPig));
        return sb.toString();
    }

    public String buildFullFarmReport(HogRaiser user) {
        List<Batch> userBatches = getBatchesForUser(user);
        List<FeedsInventory> userFeeds = getFeedsForUser(user, "All Batches");

        int pigs = getTotalPigs(user);
        int feedUnits = getTotalFeedUnits(user);
        double pigCost = getTotalPigCost(user);
        double feedCost = getTotalFeedCost(user);
        double totalExp = getTotalExpenses(user);

        Map<String, Integer> unitsByVariety = new LinkedHashMap<>();
        Map<String, Double> costByVariety = new LinkedHashMap<>();
        for (String v : FeedsInventory.STANDARD_VARIETIES) {
            unitsByVariety.put(v, 0);
            costByVariety.put(v, 0.0);
        }
        for (FeedsInventory f : userFeeds) {
            unitsByVariety.put(f.getVariety(), unitsByVariety.getOrDefault(f.getVariety(), 0) + f.getQuantity());
            costByVariety.put(f.getVariety(), costByVariety.getOrDefault(f.getVariety(), 0.0) + f.getSubtotal());
        }

        StringBuilder sb = new StringBuilder();
        sb.append("PIGGERY PRO — EXECUTIVE FARM & FINANCIAL REPORT\n");
        sb.append("Operator         : ").append(user != null ? user.getName() + " (@" + user.getUsername() + ")" : "N/A").append("\n");
        sb.append("Generated Date   : ").append(LocalDate.now().format(DATE_FMT)).append("\n");
        sb.append("====================================================================\n");
        sb.append("1. POPULATION & INVENTORY OVERVIEW\n");
        sb.append(String.format("   Active Batches   : %d%n", userBatches.size()));
        sb.append(String.format("   Total Pig Heads  : %d%n", pigs));
        sb.append(String.format("   Total Feed Units : %d%n", feedUnits));
        sb.append("--------------------------------------------------------------------\n");
        sb.append("2. FINANCIAL & EXPENSE REPORT\n");
        sb.append(String.format("   Pig Stock Cost   : %.2f%n", pigCost));
        sb.append(String.format("   Feed Stock Cost  : %.2f%n", feedCost));
        sb.append(String.format("   Total Expenses   : %.2f%n", totalExp));
        sb.append(String.format("   Avg Cost / Pig   : %.2f%n", pigs > 0 ? totalExp / pigs : 0.0));
        sb.append("--------------------------------------------------------------------\n");
        sb.append("3. FEEDS CONSUMPTION BY VARIETY\n");
        for (Map.Entry<String, Integer> e : unitsByVariety.entrySet()) {
            sb.append(String.format("   %-14s : %4d units  |  Cost: %10.2f%n",
                    e.getKey(), e.getValue(), costByVariety.getOrDefault(e.getKey(), 0.0)));
        }
        sb.append("--------------------------------------------------------------------\n");
        sb.append("4. BATCH ROSTER & FINANCERS\n");
        if (userBatches.isEmpty()) {
            sb.append("   No batches recorded for this account.\n");
        } else {
            for (Batch b : userBatches) {
                sb.append(String.format("   - %-15s | Status: %-8s | Pigs: %4d | Pig Cost: %9.2f | Financer: %s%n",
                        b.getBatchName(), b.getStatus(), b.getPigCount(), b.getTotalPigCost(), b.getFinancer()));
            }
        }
        sb.append("====================================================================\n");
        return sb.toString();
    }

    public void exportReportCsv(HogRaiser user, File destination) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(destination))) {
            out.println("Section,Name,Category/Status,Quantity,UnitPrice,TotalAmount,DateOrFinancer");
            for (Batch b : getBatchesForUser(user)) {
                out.printf("Batch,\"%s\",\"%s\",%d,%.2f,%.2f,\"%s\"%n",
                        b.getBatchName(), b.getStatus(), b.getPigCount(),
                        b.getPigPrice(), b.getTotalPigCost(), b.getFinancer());
            }
            for (FeedsInventory f : getFeedsForUser(user, "All Batches")) {
                out.printf("Feed,\"%s\",\"%s\",%d,%.2f,%.2f,\"%s\"%n",
                        f.getFeeds(), f.getVariety(), f.getQuantity(),
                        f.getPrice(), f.getSubtotal(), f.getFormattedDate());
            }
        }
    }
}

// ============================================================================
// 3. 3D LIGHT GREEN & DARK MODE THEME + ANIMATED COMPONENTS
// ============================================================================

class AppTheme {
    static boolean darkMode = false;

    static final int FIELD_HEIGHT = 32;

    // Light Green Palette
    static final Color LG_BG = new Color(240, 248, 243);
    static final Color LG_CARD = Color.WHITE;
    static final Color LG_SURFACE = new Color(235, 246, 239);
    static final Color LG_BORDER = new Color(192, 228, 205);
    static final Color LG_TEXT = new Color(13, 41, 25);
    static final Color LG_MUTED = new Color(72, 106, 86);
    static final Color LG_ACCENT = new Color(22, 163, 74);
    static final Color LG_ACCENT_SOFT = new Color(220, 252, 231);

    // Dark Green Palette
    static final Color DK_BG = new Color(9, 19, 14);
    static final Color DK_CARD = new Color(16, 32, 24);
    static final Color DK_SURFACE = new Color(22, 43, 33);
    static final Color DK_BORDER = new Color(36, 70, 53);
    static final Color DK_TEXT = new Color(236, 253, 245);
    static final Color DK_MUTED = new Color(134, 175, 154);
    static final Color DK_ACCENT = new Color(74, 222, 128);
    static final Color DK_ACCENT_SOFT = new Color(20, 56, 38);

    static Color getAppBg() { return darkMode ? DK_BG : LG_BG; }
    static Color getCardBg() { return darkMode ? DK_CARD : LG_CARD; }
    static Color getSurfaceBg() { return darkMode ? DK_SURFACE : LG_SURFACE; }
    static Color getBorderColor() { return darkMode ? DK_BORDER : LG_BORDER; }
    static Color getTextPrimary() { return darkMode ? DK_TEXT : LG_TEXT; }
    static Color getTextMuted() { return darkMode ? DK_MUTED : LG_MUTED; }
    static Color getAccent() { return darkMode ? DK_ACCENT : LG_ACCENT; }
    static Color getAccentSoft() { return darkMode ? DK_ACCENT_SOFT : LG_ACCENT_SOFT; }
    static Color getAccentButtonText() { return darkMode ? new Color(7, 26, 15) : Color.WHITE; }

    static Color getPrimaryForest() { return darkMode ? DK_ACCENT : new Color(21, 128, 61); }
    static Color getOliveAccent() { return getAccent(); }
    static Color getTextSlate() { return getTextPrimary(); }
    static Color getBorderSoft() { return getBorderColor(); }
    static Color getFocusRing() { return getAccent(); }
    static Color getConsoleBg() { return getSurfaceBg(); }
    static Color getConsoleFg() { return getTextPrimary(); }

    static final Color WARNING_ORANGE = new Color(217, 119, 6);
    static final Color ERROR_RED = new Color(220, 38, 38);
    static final Color ERROR_BG = new Color(254, 226, 226);
    static final Color SUCCESS_BG = new Color(220, 252, 231);
    static final Color BTN_NEUTRAL = new Color(75, 107, 89);
    static final Color BTN_DANGER = ERROR_RED;

    static final Color KPI_EMERALD_FG = new Color(34, 197, 94);
    static final Color KPI_SKY_FG = new Color(16, 185, 129);
    static final Color KPI_AMBER_FG = new Color(132, 204, 22);
    static final Color KPI_ROSE_FG = new Color(20, 184, 166);

    static final Font FONT_PAGE_TITLE = new Font("SansSerif", Font.BOLD, 20);
    static final Font FONT_SECTION = new Font("SansSerif", Font.BOLD, 13);
    static final Font FONT_LABEL = new Font("SansSerif", Font.BOLD, 11);
    static final Font FONT_INPUT = new Font("SansSerif", Font.PLAIN, 12);
    static final Font FONT_KPI_TITLE = new Font("SansSerif", Font.PLAIN, 12);
    static final Font FONT_KPI_VAL = new Font("SansSerif", Font.BOLD, 22);
    static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 12);

    static Color blend(Color c1, Color c2, float ratio) {
        float r = Math.max(0f, Math.min(1f, ratio));
        int red = (int) (c1.getRed() + (c2.getRed() - c1.getRed()) * r);
        int green = (int) (c1.getGreen() + (c2.getGreen() - c1.getGreen()) * r);
        int blue = (int) (c1.getBlue() + (c2.getBlue() - c1.getBlue()) * r);
        int alpha = (int) (c1.getAlpha() + (c2.getAlpha() - c1.getAlpha()) * r);
        return new Color(red, green, blue, alpha);
    }

    static FancyButton createButton(String text, Color bgColor) {
        return new FancyButton(text, bgColor);
    }

    static <T> void configureCompactCombo(JComboBox<T> combo) {
        combo.setFont(FONT_INPUT);
        combo.setPreferredSize(new Dimension(160, FIELD_HEIGHT));
        combo.setMinimumSize(new Dimension(120, FIELD_HEIGHT));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, FIELD_HEIGHT));
        combo.setBackground(getSurfaceBg());
        combo.setForeground(getTextPrimary());
        combo.setBorder(BorderFactory.createLineBorder(getBorderColor(), 1, true));
    }

    static JPanel createCleanCard(LayoutManager layout) {
        return new Card3DPanel(layout);
    }

    static void styleTable(JTable table, Color headerColor) {
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setRowHeight(29);
        table.setGridColor(getBorderColor());
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setBackground(getCardBg());
        table.setForeground(getTextPrimary());
        table.setSelectionBackground(getAccentSoft());
        table.setSelectionForeground(getAccent());

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(getSurfaceBg());
        header.setForeground(getTextMuted());
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? getCardBg() : getSurfaceBg());
                    c.setForeground(getTextPrimary());
                } else {
                    c.setBackground(getAccentSoft());
                    c.setForeground(getAccent());
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);
    }

    static void styleConsole(JTextArea area) {
        area.setEditable(false);
        area.setBackground(getConsoleBg());
        area.setForeground(getConsoleFg());
        area.setCaretColor(getConsoleFg());
        area.setFont(FONT_MONO);
        area.setBorder(new EmptyBorder(12, 14, 12, 14));
    }
}

class Card3DPanel extends JPanel {
    private float lift = 0f;
    private boolean hovered = false;
    private final Timer liftTimer;

    public Card3DPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        liftTimer = new Timer(16, e -> {
            float target = hovered ? 1f : 0f;
            lift += (target - lift) * 0.22f;
            if (Math.abs(target - lift) < 0.02f) {
                lift = target;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                if (!liftTimer.isRunning()) {
                    liftTimer.start();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                if (!liftTimer.isRunning()) {
                    liftTimer.start();
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int yShift = (int) (-2 * lift);

        int shadowAlpha = AppTheme.darkMode ? 70 : (int) (18 + 14 * lift);
        g2.setColor(new Color(0, 0, 0, shadowAlpha));
        g2.fillRoundRect(1, 3 + yShift, Math.max(1, w - 2), Math.max(1, h - 3), 14, 14);

        g2.setColor(AppTheme.getCardBg());
        g2.fillRoundRect(0, Math.max(0, yShift), Math.max(1, w - 1), Math.max(1, h - 3), 14, 14);

        int topAlpha = AppTheme.darkMode ? 24 : 130;
        g2.setColor(new Color(255, 255, 255, topAlpha));
        g2.drawRoundRect(1, Math.max(1, yShift + 1), Math.max(1, w - 3), Math.max(1, h - 5), 13, 13);

        g2.setStroke(new BasicStroke(1.1f));
        g2.setColor(AppTheme.blend(AppTheme.getBorderColor(), AppTheme.getAccent(), lift * 0.35f));
        g2.drawRoundRect(0, Math.max(0, yShift), Math.max(1, w - 1), Math.max(1, h - 3), 14, 14);

        g2.dispose();
        super.paintComponent(g);
    }
}

class RoundedCardBorder implements Border {
    private final int radius;
    private final Color color;

    public RoundedCardBorder(int radius, Color color) {
        this.radius = radius;
        this.color = color;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(AppTheme.getBorderColor());
        g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(1, 1, 1, 1);
    }

    @Override
    public boolean isBorderOpaque() {
        return false;
    }
}

class PremiumTextField extends JTextField {
    private boolean focused = false;
    private boolean invalid = false;

    public PremiumTextField(String text) {
        super(text);
        setFont(AppTheme.FONT_INPUT);
        refreshTheme();

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                focused = true;
                refreshTheme();
            }

            @Override
            public void focusLost(FocusEvent e) {
                focused = false;
                refreshTheme();
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, AppTheme.FIELD_HEIGHT);
    }

    @Override
    public Dimension getMaximumSize() {
        Dimension d = super.getMaximumSize();
        return new Dimension(d.width, AppTheme.FIELD_HEIGHT);
    }

    public void setInvalid(boolean invalid) {
        this.invalid = invalid;
        refreshTheme();
    }

    public void refreshTheme() {
        setBackground(focused ? AppTheme.getCardBg() : AppTheme.getSurfaceBg());
        setForeground(AppTheme.getTextPrimary());
        setCaretColor(AppTheme.getAccent());
        Color borderColor = invalid
                ? AppTheme.ERROR_RED
                : (focused ? AppTheme.getFocusRing() : AppTheme.getBorderSoft());
        int thickness = (invalid || focused) ? 2 : 1;
        int padV = thickness == 2 ? 4 : 5;
        int padH = thickness == 2 ? 9 : 10;
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, thickness, true),
                new EmptyBorder(padV, padH, padV, padH)
        ));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (!AppTheme.darkMode && !focused) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(0, 0, 0, 12));
            g2.drawLine(2, getHeight() - 2, getWidth() - 3, getHeight() - 2);
            g2.dispose();
        }
    }
}

class PremiumPasswordField extends JPasswordField {
    private boolean focused = false;
    private boolean invalid = false;

    public PremiumPasswordField(String text) {
        super(text);
        setFont(AppTheme.FONT_INPUT);
        refreshTheme();

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                focused = true;
                refreshTheme();
            }

            @Override
            public void focusLost(FocusEvent e) {
                focused = false;
                refreshTheme();
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, AppTheme.FIELD_HEIGHT);
    }

    @Override
    public Dimension getMaximumSize() {
        Dimension d = super.getMaximumSize();
        return new Dimension(d.width, AppTheme.FIELD_HEIGHT);
    }

    public void setInvalid(boolean invalid) {
        this.invalid = invalid;
        refreshTheme();
    }

    public void refreshTheme() {
        setBackground(focused ? AppTheme.getCardBg() : AppTheme.getSurfaceBg());
        setForeground(AppTheme.getTextPrimary());
        setCaretColor(AppTheme.getAccent());
        Color borderColor = invalid
                ? AppTheme.ERROR_RED
                : (focused ? AppTheme.getFocusRing() : AppTheme.getBorderSoft());
        int thickness = (invalid || focused) ? 2 : 1;
        int padV = thickness == 2 ? 4 : 5;
        int padH = thickness == 2 ? 9 : 10;
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, thickness, true),
                new EmptyBorder(padV, padH, padV, padH)
        ));
    }
}

class FancyButton extends JButton {
    private final Color baseColor;
    private float hoverProgress = 0f;
    private boolean hovered = false;
    private final Timer hoverTimer;

    private float confirmPulse = 0f;
    private Timer confirmTimer;

    public FancyButton(String text, Color baseColor) {
        super(text);
        this.baseColor = baseColor;
        setFont(new Font("SansSerif", Font.BOLD, 12));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(7, 14, 8, 14));

        hoverTimer = new Timer(16, e -> {
            float target = hovered ? 1f : 0f;
            hoverProgress += (target - hoverProgress) * 0.25f;
            if (Math.abs(target - hoverProgress) < 0.02f) {
                hoverProgress = target;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                if (!hoverTimer.isRunning()) {
                    hoverTimer.start();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                if (!hoverTimer.isRunning()) {
                    hoverTimer.start();
                }
            }
        });
    }

    public void triggerConfirmPulse() {
        confirmPulse = 1.0f;
        if (confirmTimer != null && confirmTimer.isRunning()) {
            confirmTimer.stop();
        }
        confirmTimer = new Timer(20, e -> {
            confirmPulse -= 0.045f;
            if (confirmPulse <= 0f) {
                confirmPulse = 0f;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        confirmTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Color activeBase = (baseColor == AppTheme.LG_ACCENT || baseColor == AppTheme.DK_ACCENT)
                ? AppTheme.getAccent()
                : baseColor;
        setForeground(activeBase == AppTheme.getAccent() && AppTheme.darkMode
                ? AppTheme.getAccentButtonText()
                : Color.WHITE);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        boolean pressed = getModel().isPressed();
        Color fill = AppTheme.blend(activeBase, activeBase.brighter(), hoverProgress * 0.22f);
        if (confirmPulse > 0.01f) {
            fill = AppTheme.blend(fill, new Color(134, 239, 172), confirmPulse * 0.55f);
        }
        if (pressed) {
            fill = activeBase.darker();
        }

        int lift = pressed ? 1 : (int) (-2 * hoverProgress - 2 * confirmPulse);
        int y = Math.max(1, 1 + lift);
        int h = Math.max(10, getHeight() - 4);

        if (confirmPulse > 0.01f) {
            int haloAlpha = (int) (130 * confirmPulse);
            int expand = (int) ((1f - confirmPulse) * 6);
            g2.setStroke(new BasicStroke(2.2f));
            g2.setColor(new Color(74, 222, 128, haloAlpha));
            g2.drawRoundRect(-expand, Math.max(0, y - expand),
                    getWidth() + expand * 2 - 1, h + expand * 2 - 1, 12, 12);
        }

        if (!pressed) {
            g2.setColor(activeBase.darker().darker());
            g2.fillRoundRect(0, y + 3, getWidth(), h, 10, 10);
        }

        g2.setColor(fill);
        g2.fillRoundRect(0, y, getWidth(), h, 10, 10);

        g2.setColor(new Color(255, 255, 255, 65));
        g2.drawRoundRect(1, y + 1, Math.max(1, getWidth() - 3), Math.max(1, h - 2), 9, 9);

        g2.dispose();
        super.paintComponent(g);
    }
}

class ConfirmPulseOverlay extends JComponent {
    private String message = "";
    private float progress = 0f;
    private Timer animTimer;

    public ConfirmPulseOverlay() {
        setOpaque(false);
    }

    public void showConfirmation(String msg) {
        this.message = msg;
        this.progress = 1.0f;
        setVisible(true);
        if (animTimer != null && animTimer.isRunning()) {
            animTimer.stop();
        }
        animTimer = new Timer(24, e -> {
            progress -= 0.032f;
            if (progress <= 0f) {
                progress = 0f;
                ((Timer) e.getSource()).stop();
                setVisible(false);
            }
            repaint();
        });
        animTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (progress <= 0.01f || message.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float alphaFactor = Math.min(1f, progress * 1.4f);
        int alpha = (int) (235 * alphaFactor);
        int floatY = (int) ((1f - progress) * 18);

        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(message);
        int pillW = textW + 44;
        int pillH = 34;
        int px = Math.max(16, (getWidth() - pillW) / 2);
        int py = Math.max(16, getHeight() - pillH - 28 - floatY);

        g2.setColor(new Color(0, 0, 0, (int) (55 * alphaFactor)));
        g2.fillRoundRect(px + 2, py + 4, pillW, pillH, pillH, pillH);

        g2.setColor(new Color(22, 163, 74, alpha));
        g2.fillRoundRect(px, py, pillW, pillH, pillH, pillH);

        g2.setColor(new Color(187, 247, 208, alpha));
        g2.drawRoundRect(px, py, pillW, pillH, pillH, pillH);

        int cx = px + 18;
        int cy = py + pillH / 2;
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(255, 255, 255, alpha));
        g2.drawLine(cx - 5, cy, cx - 1, cy + 4);
        g2.drawLine(cx - 1, cy + 4, cx + 6, cy - 4);

        g2.drawString(message, px + 32, py + (pillH + fm.getAscent()) / 2 - 2);

        g2.dispose();
    }
}

class DancingPigOverlay extends JComponent {
    private String titleText = "New Record Added!";
    private String subtitleText = "";
    private float progress = 0f;
    private double dancePhase = 0.0;
    private Timer animTimer;

    public DancingPigOverlay() {
        setOpaque(false);
    }

    public void dance(String title, String subtitle) {
        this.titleText = (title == null || title.isEmpty()) ? "New Record Added!" : title;
        this.subtitleText = (subtitle == null) ? "" : subtitle;
        this.progress = 1.0f;
        this.dancePhase = 0.0;
        setVisible(true);

        if (animTimer != null && animTimer.isRunning()) {
            animTimer.stop();
        }

        animTimer = new Timer(16, e -> {
            dancePhase += 0.24;
            progress -= 0.0068f;
            if (progress <= 0f) {
                progress = 0f;
                ((Timer) e.getSource()).stop();
                setVisible(false);
            }
            repaint();
        });
        animTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (progress <= 0.01f) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        float envelope;
        if (progress > 0.85f) {
            envelope = (1.0f - progress) / 0.15f;
        } else if (progress < 0.25f) {
            envelope = progress / 0.25f;
        } else {
            envelope = 1.0f;
        }
        envelope = Math.max(0f, Math.min(1f, envelope));

        int cardW = 280;
        int cardH = 230;
        int cx = (w - cardW) / 2;
        int cy = (h - cardH) / 2;

        g2.setColor(new Color(0, 0, 0, (int) (75 * envelope)));
        g2.fillRoundRect(cx + 3, cy + 6, cardW, cardH, 20, 20);

        g2.setColor(AppTheme.blend(AppTheme.getCardBg(), AppTheme.getAccentSoft(), 0.35f));
        g2.fillRoundRect(cx, cy, cardW, cardH, 20, 20);

        g2.setStroke(new BasicStroke(2.0f));
        g2.setColor(new Color(AppTheme.getAccent().getRed(), AppTheme.getAccent().getGreen(),
                AppTheme.getAccent().getBlue(), (int) (230 * envelope)));
        g2.drawRoundRect(cx, cy, cardW, cardH, 20, 20);

        double bounce = Math.abs(Math.sin(dancePhase)) * 18.0;
        double swayX = Math.sin(dancePhase * 0.5) * 20.0;
        double tilt = Math.sin(dancePhase) * 0.16;

        int pigCenterX = cx + cardW / 2 + (int) Math.round(swayX);
        int pigCenterY = cy + 108 - (int) Math.round(bounce);

        int shadowW = (int) (68 - bounce * 0.7);
        g2.setColor(new Color(0, 0, 0, (int) (35 * envelope)));
        g2.fillOval(cx + cardW / 2 - shadowW / 2, cy + 148, shadowW, 12);

        Graphics2D pigG = (Graphics2D) g2.create();
        pigG.translate(pigCenterX, pigCenterY);
        pigG.rotate(tilt);

        Color pigPink = new Color(249, 168, 212, (int) (255 * envelope));
        Color pigDarkPink = new Color(219, 39, 119, (int) (255 * envelope));
        Color snoutPink = new Color(244, 114, 182, (int) (255 * envelope));
        Color outline = new Color(131, 24, 67, (int) (240 * envelope));

        double leftArmAngle = Math.sin(dancePhase * 2.0) * 0.65 - 0.4;
        double rightArmAngle = -Math.sin(dancePhase * 2.0) * 0.65 + 0.4;

        Graphics2D armL = (Graphics2D) pigG.create();
        armL.translate(-26, -4);
        armL.rotate(leftArmAngle);
        armL.setColor(pigPink);
        armL.fillRoundRect(-14, -5, 16, 10, 8, 8);
        armL.setColor(outline);
        armL.setStroke(new BasicStroke(1.6f));
        armL.drawRoundRect(-14, -5, 16, 10, 8, 8);
        armL.dispose();

        Graphics2D armR = (Graphics2D) pigG.create();
        armR.translate(26, -4);
        armR.rotate(rightArmAngle);
        armR.setColor(pigPink);
        armR.fillRoundRect(-2, -5, 16, 10, 8, 8);
        armR.setColor(outline);
        armR.setStroke(new BasicStroke(1.6f));
        armR.drawRoundRect(-2, -5, 16, 10, 8, 8);
        armR.dispose();

        int leftLegLift = (int) Math.max(0, Math.sin(dancePhase * 2.0) * 10);
        int rightLegLift = (int) Math.max(0, -Math.sin(dancePhase * 2.0) * 10);

        pigG.setColor(pigPink);
        pigG.fillRoundRect(-18, 18 - leftLegLift, 11, 16, 6, 6);
        pigG.fillRoundRect(7, 18 - rightLegLift, 11, 16, 6, 6);

        pigG.setColor(outline);
        pigG.setStroke(new BasicStroke(1.6f));
        pigG.drawRoundRect(-18, 18 - leftLegLift, 11, 16, 6, 6);
        pigG.drawRoundRect(7, 18 - rightLegLift, 11, 16, 6, 6);

        pigG.setColor(pigPink);
        pigG.fillOval(-28, -22, 56, 46);
        pigG.setColor(outline);
        pigG.setStroke(new BasicStroke(2.0f));
        pigG.drawOval(-28, -22, 56, 46);

        pigG.setColor(pigDarkPink);
        pigG.fillOval(-25, -34, 15, 18);
        pigG.fillOval(10, -34, 15, 18);
        pigG.setColor(outline);
        pigG.drawOval(-25, -34, 15, 18);
        pigG.drawOval(10, -34, 15, 18);

        pigG.setColor(outline);
        pigG.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        pigG.drawArc(-14, -10, 8, 8, 0, 180);
        pigG.drawArc(6, -10, 8, 8, 0, 180);

        pigG.setColor(snoutPink);
        pigG.fillRoundRect(-10, -2, 20, 14, 8, 8);
        pigG.setColor(outline);
        pigG.setStroke(new BasicStroke(1.6f));
        pigG.drawRoundRect(-10, -2, 20, 14, 8, 8);
        pigG.fillOval(-5, 3, 3, 4);
        pigG.fillOval(2, 3, 3, 4);

        pigG.drawArc(-7, 8, 14, 8, 180, 180);

        pigG.dispose();

        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.setColor(new Color(AppTheme.getAccent().getRed(), AppTheme.getAccent().getGreen(),
                AppTheme.getAccent().getBlue(), (int) (220 * envelope)));
        int note1Y = cy + 68 - (int) ((dancePhase * 8) % 24);
        int note2Y = cy + 62 - (int) (((dancePhase + 2.0) * 8) % 24);
        g2.drawString("♪", cx + 38, note1Y);
        g2.drawString("♫", cx + cardW - 54, note2Y);

        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.setColor(new Color(AppTheme.getTextPrimary().getRed(), AppTheme.getTextPrimary().getGreen(),
                AppTheme.getTextPrimary().getBlue(), (int) (255 * envelope)));
        FontMetrics fmTitle = g2.getFontMetrics();
        g2.drawString(titleText, cx + (cardW - fmTitle.stringWidth(titleText)) / 2, cy + 184);

        if (!subtitleText.isEmpty()) {
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.setColor(new Color(AppTheme.getTextMuted().getRed(), AppTheme.getTextMuted().getGreen(),
                    AppTheme.getTextMuted().getBlue(), (int) (245 * envelope)));
            FontMetrics fmSub = g2.getFontMetrics();
            String clipped = subtitleText.length() > 36 ? subtitleText.substring(0, 33) + "..." : subtitleText;
            g2.drawString(clipped, cx + (cardW - fmSub.stringWidth(clipped)) / 2, cy + 206);
        }

        g2.dispose();
    }
}

// ============================================================================
// RUNNING PIG LOGIN / SIGNUP TRANSITION OVERLAY
// ============================================================================

class RunningPigLoginOverlay extends JComponent {
    private String modeBadge = "SIGNING IN";
    private String headline = "";
    private String subline = "";
    private float progress = 0f;     // 1.0 -> 0.0 over animation
    private double runPhase = 0.0;
    private Timer animTimer;
    private Runnable onComplete;

    public RunningPigLoginOverlay() {
        setOpaque(false);
    }

    public void playLoginAnimation(String userName, String role, Runnable afterFinish) {
        startRun("RUNNING INTO PIGGERY PRO",
                "Welcome back, " + (userName != null ? userName : "Operator"),
                role != null ? role : "Farm Workspace",
                afterFinish);
    }

    public void playSignupAnimation(String userName, String username, Runnable afterFinish) {
        String handle = (username != null && !username.isEmpty()) ? " (@" + username + ")" : "";
        startRun("NEW HOG RAISER REGISTERED",
                "Welcome, " + (userName != null ? userName : "Hog Raiser") + handle,
                "Preparing your farm workspace...",
                afterFinish);
    }

    private void startRun(String badge, String head, String sub, Runnable afterFinish) {
        this.modeBadge = badge;
        this.headline = head;
        this.subline = sub;
        this.progress = 1.0f;
        this.runPhase = 0.0;
        this.onComplete = afterFinish;
        setVisible(true);

        if (animTimer != null && animTimer.isRunning()) {
            animTimer.stop();
        }
        animTimer = new Timer(16, e -> {
            runPhase += 0.36;
            progress -= 0.017f;
            if (progress <= 0f) {
                progress = 0f;
                ((Timer) e.getSource()).stop();
                setVisible(false);
                if (onComplete != null) {
                    Runnable cb = onComplete;
                    onComplete = null;
                    cb.run();
                }
            }
            repaint();
        });
        animTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (progress <= 0.01f) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Smooth fade out near the very end
        float fade = progress < 0.22f ? (progress / 0.22f) : 1.0f;
        fade = Math.max(0f, Math.min(1f, fade));

        g2.setColor(new Color(8, 22, 14, (int) (220 * fade)));
        g2.fillRect(0, 0, w, h);

        int trackW = Math.min(480, Math.max(320, w - 80));
        int trackH = 195;
        int tx = (w - trackW) / 2;
        int ty = (h - trackH) / 2;

        g2.setColor(new Color(18, 42, 28, (int) (245 * fade)));
        g2.fillRoundRect(tx, ty, trackW, trackH, 20, 20);

        g2.setStroke(new BasicStroke(1.6f));
        g2.setColor(new Color(74, 222, 128, (int) (220 * fade)));
        g2.drawRoundRect(tx, ty, trackW, trackH, 20, 20);

        // Ground & scrolling grass/dash markers
        int groundY = ty + 132;
        g2.setColor(new Color(34, 197, 94, (int) (150 * fade)));
        g2.setStroke(new BasicStroke(2.2f));
        g2.drawLine(tx + 18, groundY, tx + trackW - 18, groundY);

        int dashSpacing = 44;
        int dashShift = (int) ((runPhase * 14) % dashSpacing);
        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(134, 239, 172, (int) (130 * fade)));
        for (int dx = tx + trackW - 24 - dashShift; dx > tx + 24; dx -= dashSpacing) {
            g2.drawLine(dx, groundY + 7, dx - 14, groundY + 7);
        }

        // Pig travels left-to-right across the track as progress goes 1.0 -> 0.0
        float travelT = 1.0f - progress;
        int startX = tx + 56;
        int endX = tx + trackW - 56;
        int pigX = startX + Math.round((endX - startX) * travelT);
        int gallopLift = (int) Math.abs(Math.sin(runPhase)) * 9;
        int pigY = groundY - 24 - gallopLift;

        // Dust puffs trailing behind the running pig
        for (int p = 0; p < 3; p++) {
            float puffAge = ((float) (runPhase * 0.12) + p * 0.33f) % 1.0f;
            int puffX = pigX - 28 - (int) (puffAge * 34);
            int puffY = groundY - 4 - (int) (puffAge * 14);
            int puffR = Math.max(3, (int) ((1.0f - puffAge) * 10));
            int puffAlpha = (int) ((1.0f - puffAge) * 140 * fade);
            g2.setColor(new Color(220, 252, 231, puffAlpha));
            g2.fillOval(puffX - puffR / 2, puffY - puffR / 2, puffR, puffR);
        }

        // Draw running pig facing right
        Graphics2D pg = (Graphics2D) g2.create();
        pg.translate(pigX, pigY);
        pg.rotate(Math.sin(runPhase) * 0.08);

        Color bodyPink = new Color(249, 168, 212, (int) (255 * fade));
        Color earPink = new Color(219, 39, 119, (int) (255 * fade));
        Color snoutPink = new Color(244, 114, 182, (int) (255 * fade));
        Color strokeCol = new Color(131, 24, 67, (int) (245 * fade));

        // 4 pumping legs
        double legSwing1 = Math.sin(runPhase) * 11;
        double legSwing2 = Math.sin(runPhase + Math.PI) * 11;
        pg.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Back legs
        pg.setColor(bodyPink);
        pg.fillRoundRect(-18 + (int) legSwing2, 10, 8, 14, 5, 5);
        pg.setColor(strokeCol);
        pg.drawRoundRect(-18 + (int) legSwing2, 10, 8, 14, 5, 5);

        // Front legs
        pg.setColor(bodyPink);
        pg.fillRoundRect(10 + (int) legSwing1, 10, 8, 14, 5, 5);
        pg.setColor(strokeCol);
        pg.drawRoundRect(10 + (int) legSwing1, 10, 8, 14, 5, 5);

        // Curly tail on left
        pg.setColor(strokeCol);
        pg.drawArc(-33, -8, 10, 10, -40, 240);

        // Torso
        pg.setColor(bodyPink);
        pg.fillOval(-24, -14, 48, 30);
        pg.setColor(strokeCol);
        pg.drawOval(-24, -14, 48, 30);

        // Head on right
        pg.setColor(bodyPink);
        pg.fillOval(10, -20, 26, 24);
        pg.setColor(strokeCol);
        pg.drawOval(10, -20, 26, 24);

        // Floppy ear
        pg.setColor(earPink);
        pg.fillOval(14, -27, 10, 12);
        pg.setColor(strokeCol);
        pg.drawOval(14, -27, 10, 12);

        // Snout & nostrils
        pg.setColor(snoutPink);
        pg.fillRoundRect(31, -12, 10, 11, 5, 5);
        pg.setColor(strokeCol);
        pg.drawRoundRect(31, -12, 10, 11, 5, 5);
        pg.fillOval(34, -8, 2, 3);
        pg.fillOval(38, -8, 2, 3);

        // Eye
        pg.fillOval(24, -13, 4, 4);

        pg.dispose();

        // Text captions inside card
        g2.setColor(new Color(74, 222, 128, (int) (255 * fade)));
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString(modeBadge, tx + 20, ty + 24);

        g2.setColor(new Color(240, 253, 244, (int) (255 * fade)));
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        String clippedHead = headline.length() > 42 ? headline.substring(0, 39) + "..." : headline;
        g2.drawString(clippedHead, tx + 20, ty + 46);

        g2.setColor(new Color(167, 243, 208, (int) (235 * fade)));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.drawString(subline, tx + 20, ty + 66);

        // Bottom progress bar
        int barX = tx + 20;
        int barY = ty + trackH - 22;
        int barW = trackW - 40;
        g2.setColor(new Color(255, 255, 255, (int) (45 * fade)));
        g2.fillRoundRect(barX, barY, barW, 6, 6, 6);
        g2.setColor(new Color(74, 222, 128, (int) (245 * fade)));
        g2.fillRoundRect(barX, barY, (int) (barW * travelT), 6, 6, 6);

        g2.dispose();
    }
}

// ============================================================================
// BUILDING BLOCK THEME TRANSITION OVERLAY (LIGHT GREEN <-> DARK MODE)
// ============================================================================

class BuildingBlockThemeOverlay extends JComponent {
    private static final int COLS = 10;
    private static final int ROWS = 6;

    private float progress = 0f; // 1.0 (blocks snapping in) -> 0.0 (blocks clearing out)
    private boolean toDark = false;
    private Timer animTimer;

    public BuildingBlockThemeOverlay() {
        setOpaque(false);
    }

    public void playThemeSwitch(boolean switchingToDark) {
        this.toDark = switchingToDark;
        this.progress = 1.0f;
        setVisible(true);

        if (animTimer != null && animTimer.isRunning()) {
            animTimer.stop();
        }
        animTimer = new Timer(18, e -> {
            progress -= 0.042f;
            if (progress <= 0f) {
                progress = 0f;
                ((Timer) e.getSource()).stop();
                setVisible(false);
            }
            repaint();
        });
        animTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (progress <= 0.01f) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        double cellW = (double) w / COLS;
        double cellH = (double) h / ROWS;

        Color blockFill = toDark ? new Color(16, 36, 26) : new Color(220, 252, 231);
        Color blockBevel = toDark ? new Color(74, 222, 128) : new Color(22, 163, 74);

        // Progress runs from 1.0 down to 0.0; waveFactor peaks around 0.65 so blocks build & unbuild smoothly
        double envelope = Math.sin(progress * Math.PI);

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                double stagger = ((c + r) / (double) (COLS + ROWS)) * 0.45;
                double local = Math.max(0.0, Math.min(1.0, (envelope * 1.35) - stagger));
                if (local <= 0.02) {
                    continue;
                }

                // Blocks drop from above and scale into grid cells
                double dropOffset = (1.0 - local) * -cellH * 1.4;
                double scale = 0.35 + 0.65 * local;

                int bw = Math.max(4, (int) Math.round((cellW - 6) * scale));
                int bh = Math.max(4, (int) Math.round((cellH - 6) * scale));
                int bx = (int) Math.round(c * cellW + (cellW - bw) / 2.0);
                int by = (int) Math.round(r * cellH + (cellH - bh) / 2.0 + dropOffset);

                int alpha = (int) (Math.min(1.0, local * 1.2) * 195);

                // 3D bottom lip
                g2.setColor(new Color(0, 0, 0, (int) (alpha * 0.45)));
                g2.fillRoundRect(bx, by + 3, bw, bh, 8, 8);

                // Main building block face
                g2.setColor(new Color(blockFill.getRed(), blockFill.getGreen(), blockFill.getBlue(), alpha));
                g2.fillRoundRect(bx, by, bw, bh, 8, 8);

                // Stud / border highlight
                g2.setStroke(new BasicStroke(1.3f));
                g2.setColor(new Color(blockBevel.getRed(), blockBevel.getGreen(), blockBevel.getBlue(), (int) (alpha * 0.75)));
                g2.drawRoundRect(bx, by, bw, bh, 8, 8);
            }
        }

        String label = toDark ? "🧱  Building Dark Mode..." : "🧱  Building Light Green...";
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        int pillW = fm.stringWidth(label) + 36;
        int pillH = 34;
        int px = (w - pillW) / 2;
        int py = 24;
        int pillAlpha = (int) (Math.min(1.0, envelope * 1.4) * 240);

        g2.setColor(new Color(AppTheme.getCardBg().getRed(), AppTheme.getCardBg().getGreen(),
                AppTheme.getCardBg().getBlue(), pillAlpha));
        g2.fillRoundRect(px, py, pillW, pillH, pillH, pillH);

        g2.setStroke(new BasicStroke(1.5f));
        g2.setColor(new Color(AppTheme.getAccent().getRed(), AppTheme.getAccent().getGreen(),
                AppTheme.getAccent().getBlue(), pillAlpha));
        g2.drawRoundRect(px, py, pillW, pillH, pillH, pillH);

        g2.setColor(new Color(AppTheme.getTextPrimary().getRed(), AppTheme.getTextPrimary().getGreen(),
                AppTheme.getTextPrimary().getBlue(), (int) (Math.min(1.0, envelope * 1.4) * 255)));
        g2.drawString(label, px + (pillW - fm.stringWidth(label)) / 2, py + (pillH + fm.getAscent()) / 2 - 2);

        g2.dispose();
    }
}

class PulsingBadge extends JLabel {
    private float pulse = 0f;
    private boolean alertActive = false;
    private final Timer pulseTimer;

    public PulsingBadge(String text) {
        super(text);
        setOpaque(false);
        setFont(new Font("SansSerif", Font.BOLD, 11));
        setBorder(new EmptyBorder(5, 12, 5, 12));
        pulseTimer = new Timer(40, e -> {
            if (alertActive && isShowing()) {
                pulse += 0.1f;
                repaint();
            }
        });
        pulseTimer.start();
    }

    public void setStatus(String text, boolean isAlert) {
        setText(text);
        this.alertActive = isAlert;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color bg = alertActive
                ? new Color(254, 226, 226)
                : AppTheme.getAccentSoft();
        Color fg = alertActive
                ? AppTheme.ERROR_RED
                : AppTheme.getPrimaryForest();

        if (alertActive) {
            float glow = 0.5f + 0.5f * (float) Math.sin(pulse);
            bg = AppTheme.blend(new Color(254, 226, 226), new Color(254, 202, 202), glow);
        }

        setForeground(fg);
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}

class AnimatedProgressBar extends JProgressBar {
    private double displayVal = 0;
    private int targetVal = 0;
    private final Timer animTimer;

    public AnimatedProgressBar(int min, int max) {
        super(min, max);
        setStringPainted(true);
        animTimer = new Timer(16, e -> {
            displayVal += (targetVal - displayVal) * 0.16;
            if (Math.abs(targetVal - displayVal) < 0.5) {
                displayVal = targetVal;
                ((Timer) e.getSource()).stop();
            }
            super.setValue((int) Math.round(displayVal));
        });
    }

    public void animateValue(int val) {
        this.targetVal = Math.max(getMinimum(), Math.min(getMaximum(), val));
        if (!animTimer.isRunning()) {
            animTimer.start();
        }
    }
}

class SegmentedVarietyBar extends JPanel {
    private final List<Integer> counts = new ArrayList<>();
    private final List<Color> colors = Arrays.asList(
            new Color(34, 197, 94),
            new Color(16, 185, 129),
            new Color(132, 204, 22),
            new Color(20, 184, 166),
            new Color(74, 222, 128)
    );

    public SegmentedVarietyBar() {
        setOpaque(false);
        setPreferredSize(new Dimension(240, 12));
    }

    public void setCounts(List<Integer> values) {
        counts.clear();
        if (values != null) {
            counts.addAll(values);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        g2.setColor(AppTheme.getSurfaceBg());
        g2.fillRoundRect(0, 0, w, h, h, h);

        int total = 0;
        for (int v : counts) {
            if (v > 0) {
                total += v;
            }
        }

        if (total > 0) {
            int x = 0;
            for (int i = 0; i < counts.size(); i++) {
                int v = counts.get(i);
                if (v <= 0) {
                    continue;
                }
                int segW = (i == counts.size() - 1) ? (w - x) : Math.max(6, (int) Math.round((v / (double) total) * w));
                g2.setColor(colors.get(i % colors.size()));
                g2.fillRoundRect(x, 0, Math.min(segW, w - x), h, h, h);
                x += segW + 3;
                if (x >= w) {
                    break;
                }
            }
        }
        g2.dispose();
    }
}

class AnimatedShowcasePanel extends JPanel {
    private double phase = 0.0;
    private final Timer ambientTimer;

    public AnimatedShowcasePanel() {
        setOpaque(false);
        ambientTimer = new Timer(33, e -> {
            if (isShowing()) {
                phase += 0.035;
                repaint();
            }
        });
        ambientTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        Color start = AppTheme.darkMode ? new Color(12, 42, 26) : new Color(21, 128, 61);
        Color end = AppTheme.darkMode ? new Color(22, 101, 52) : new Color(74, 222, 128);
        GradientPaint bg = new GradientPaint(0, 0, start, w, h, end);
        g2.setPaint(bg);
        g2.fillRect(0, 0, w, h);

        double ox1 = w * 0.22 + Math.cos(phase) * 28;
        double oy1 = h * 0.24 + Math.sin(phase * 0.8) * 22;
        g2.setColor(new Color(220, 252, 231, 40));
        g2.fill(new Ellipse2D.Double(ox1 - 110, oy1 - 110, 220, 220));

        double ox2 = w * 0.78 + Math.sin(phase * 0.7) * 32;
        double oy2 = h * 0.68 + Math.cos(phase * 0.9) * 26;
        g2.setColor(new Color(187, 247, 208, 34));
        g2.fill(new Ellipse2D.Double(ox2 - 140, oy2 - 140, 280, 280));

        Path2D.Double wave = new Path2D.Double();
        wave.moveTo(0, h);
        for (int x = 0; x <= w; x += 12) {
            double y = h - 75 + Math.sin((x * 0.012) + phase) * 14;
            wave.lineTo(x, y);
        }
        wave.lineTo(w, h);
        wave.closePath();
        g2.setColor(new Color(255, 255, 255, 24));
        g2.fill(wave);

        g2.dispose();
        super.paintComponent(g);
    }
}

class ShakeableCardPanel extends JPanel {
    private int shakeOffsetX = 0;
    private Timer shakeTimer;

    public ShakeableCardPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    public void triggerShake() {
        if (shakeTimer != null && shakeTimer.isRunning()) {
            shakeTimer.stop();
        }
        final int[] step = {0};
        final int[] offsets = {-10, 10, -8, 8, -5, 5, -2, 2, 0};
        shakeTimer = new Timer(24, e -> {
            if (step[0] < offsets.length) {
                shakeOffsetX = offsets[step[0]++];
                repaint();
            } else {
                shakeOffsetX = 0;
                ((Timer) e.getSource()).stop();
                repaint();
            }
        });
        shakeTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int x = Math.max(0, shakeOffsetX);
        int w = getWidth() - Math.abs(shakeOffsetX) - 1;
        int h = getHeight() - 1;

        g2.setColor(new Color(0, 0, 0, AppTheme.darkMode ? 80 : 22));
        g2.fillRoundRect(x + 1, 4, Math.max(1, w - 2), Math.max(1, h - 4), 16, 16);

        g2.setColor(AppTheme.getCardBg());
        g2.fillRoundRect(x, 0, Math.max(1, w - 1), Math.max(1, h - 4), 16, 16);

        g2.setColor(AppTheme.getBorderColor());
        g2.drawRoundRect(x, 0, Math.max(1, w - 1), Math.max(1, h - 4), 16, 16);

        g2.dispose();
        super.paintComponent(g);
    }
}

class AvatarBadge extends JPanel {
    private String initials = "SA";

    public AvatarBadge() {
        setOpaque(false);
        setPreferredSize(new Dimension(34, 34));
    }

    public void setNameText(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            initials = "GP";
        } else {
            String[] parts = fullName.trim().split("\\s+");
            if (parts.length == 1) {
                initials = parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
            } else {
                initials = ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
            }
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(AppTheme.getAccent().darker());
        g2.fillRoundRect(1, 3, getWidth() - 2, getHeight() - 4, 10, 10);
        g2.setColor(AppTheme.getAccent());
        g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 4, 10, 10);
        g2.setColor(AppTheme.getAccentButtonText());
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(initials, (getWidth() - fm.stringWidth(initials)) / 2, (getHeight() + fm.getAscent()) / 2 - 2);
        g2.dispose();
    }
}

class VectorBadge extends JPanel {
    private final Color accent;
    private final int kind;

    public VectorBadge(Color accent, int kind) {
        this.accent = accent;
        this.kind = kind;
        setOpaque(false);
        setPreferredSize(new Dimension(32, 32));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 28));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);

        g2.setColor(accent);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (kind == 0) {
            g2.drawOval(9, 11, 14, 11);
            g2.fillOval(13, 15, 2, 2);
            g2.fillOval(17, 15, 2, 2);
        } else if (kind == 1) {
            g2.drawRect(9, 10, 14, 4);
            g2.drawRect(9, 17, 14, 4);
        } else if (kind == 2) {
            g2.drawLine(16, 9, 16, 23);
            g2.drawLine(16, 13, 12, 10);
            g2.drawLine(16, 16, 20, 13);
            g2.drawLine(16, 19, 12, 16);
        } else {
            g2.drawLine(16, 9, 16, 23);
            g2.drawArc(12, 11, 8, 6, -90, 180);
            g2.drawLine(11, 14, 21, 14);
        }
        g2.dispose();
    }
}

class KpiCard extends JPanel {
    private final JLabel lblTitle;
    private final JLabel lblValue;
    private final Color fgColor;

    private double currentNum = 0.0;
    private double targetNum = 0.0;
    private String suffix = "";
    private boolean isDecimal = false;
    private Timer countTimer;

    private float hoverGlow = 0f;
    private boolean isHovered = false;
    private final Timer glowTimer;

    public KpiCard(String title, Color fgColor, int iconKind) {
        this.fgColor = fgColor;

        setLayout(new BorderLayout(4, 6));
        setOpaque(false);
        setBorder(new EmptyBorder(13, 15, 15, 15));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        lblTitle = new JLabel(title, SwingConstants.LEFT);
        lblTitle.setFont(AppTheme.FONT_KPI_TITLE);
        lblTitle.setForeground(AppTheme.getTextMuted());

        lblValue = new JLabel("0", SwingConstants.LEFT);
        lblValue.setFont(AppTheme.FONT_KPI_VAL);
        lblValue.setForeground(AppTheme.getTextPrimary());

        topRow.add(lblTitle, BorderLayout.WEST);
        topRow.add(new VectorBadge(fgColor, iconKind), BorderLayout.EAST);

        add(topRow, BorderLayout.NORTH);
        add(lblValue, BorderLayout.SOUTH);

        glowTimer = new Timer(16, e -> {
            float target = isHovered ? 1f : 0f;
            hoverGlow += (target - hoverGlow) * 0.22f;
            if (Math.abs(target - hoverGlow) < 0.02f) {
                hoverGlow = target;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                if (!glowTimer.isRunning()) {
                    glowTimer.start();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                if (!glowTimer.isRunning()) {
                    glowTimer.start();
                }
            }
        });
    }

    public void refreshColors() {
        lblTitle.setForeground(AppTheme.getTextMuted());
        lblValue.setForeground(AppTheme.getTextPrimary());
        repaint();
    }

    public void animateTo(double newValue, boolean decimal, String unitSuffix) {
        this.targetNum = newValue;
        this.isDecimal = decimal;
        this.suffix = unitSuffix == null ? "" : unitSuffix;

        if (countTimer != null && countTimer.isRunning()) {
            countTimer.stop();
        }

        final double startVal = currentNum;
        final int totalSteps = 22;
        final int[] step = {0};

        countTimer = new Timer(16, e -> {
            step[0]++;
            double t = Math.min(1.0, (double) step[0] / totalSteps);
            double eased = 1.0 - Math.pow(1.0 - t, 3);
            currentNum = startVal + (targetNum - startVal) * eased;

            if (step[0] >= totalSteps) {
                currentNum = targetNum;
                ((Timer) e.getSource()).stop();
            }

            if (isDecimal) {
                lblValue.setText(String.format("%.2f%s", currentNum, suffix));
            } else {
                lblValue.setText(String.format("%d%s", Math.round(currentNum), suffix));
            }
        });
        countTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int yOffset = (int) (-3 * hoverGlow);
        int h = Math.max(10, getHeight() - 5);

        g2.setColor(new Color(0, 0, 0, AppTheme.darkMode ? 75 : (int) (18 + 14 * hoverGlow)));
        g2.fillRoundRect(1, 3 + yOffset, Math.max(1, getWidth() - 2), h, 14, 14);

        g2.setColor(AppTheme.getCardBg());
        g2.fillRoundRect(0, Math.max(0, 1 + yOffset), Math.max(1, getWidth() - 1), h, 14, 14);

        g2.setStroke(new BasicStroke(1.3f));
        g2.setColor(AppTheme.blend(AppTheme.getBorderColor(), fgColor, hoverGlow * 0.7f));
        g2.drawRoundRect(0, Math.max(0, 1 + yOffset), Math.max(1, getWidth() - 1), h, 14, 14);

        g2.dispose();
        super.paintComponent(g);
    }
}

class RingGaugePanel extends JPanel {
    private double displayPercent = 0;
    private int targetPercent = 0;
    private String caption = "Feed Goal Progress";
    private Timer animTimer;

    public RingGaugePanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(180, 165));
    }

    public void setProgress(int pct, String label) {
        this.targetPercent = Math.max(0, Math.min(100, pct));
        this.caption = label != null ? label : "Target";
        if (animTimer != null && animTimer.isRunning()) {
            animTimer.stop();
        }
        animTimer = new Timer(16, e -> {
            displayPercent += (targetPercent - displayPercent) * 0.18;
            if (Math.abs(targetPercent - displayPercent) < 0.4) {
                displayPercent = targetPercent;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        animTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = Math.min(getWidth() - 36, getHeight() - 42);
        size = Math.max(76, size);
        int x = (getWidth() - size) / 2;
        int y = 10;
        int stroke = 11;

        g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(AppTheme.getSurfaceBg());
        g2.draw(new Arc2D.Double(x, y, size, size, 0, 360, Arc2D.OPEN));

        g2.setColor(AppTheme.getAccent());
        double extent = -(displayPercent / 100.0) * 360.0;
        g2.draw(new Arc2D.Double(x, y, size, size, 90, extent, Arc2D.OPEN));

        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.setColor(AppTheme.getTextPrimary());
        String pctText = Math.round(displayPercent) + "%";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(pctText, x + (size - fm.stringWidth(pctText)) / 2, y + size / 2 + 5);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(AppTheme.getTextMuted());
        FontMetrics fm2 = g2.getFontMetrics();
        g2.drawString(caption, (getWidth() - fm2.stringWidth(caption)) / 2, y + size + 18);

        g2.dispose();
    }
}

class ExpenseTrendPanel extends JPanel {
    private double[] values = {0, 0};
    private float reveal = 1f;
    private Timer animTimer;

    public ExpenseTrendPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(190, 165));
    }

    public void setSeries(double[] series) {
        if (series != null && series.length >= 2) {
            this.values = series;
        }
        reveal = 0f;
        if (animTimer != null && animTimer.isRunning()) {
            animTimer.stop();
        }
        animTimer = new Timer(16, e -> {
            reveal += 0.08f;
            if (reveal >= 1f) {
                reveal = 1f;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        animTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int padX = 18;
        int padTop = 18;
        int padBot = 28;
        int w = Math.max(60, getWidth() - padX * 2);
        int h = Math.max(50, getHeight() - padTop - padBot);

        double max = 1.0;
        for (double v : values) {
            if (v > max) {
                max = v;
            }
        }

        Path2D.Double path = new Path2D.Double();
        for (int i = 0; i < values.length; i++) {
            double px = padX + (values.length == 1 ? w / 2.0 : (i * (double) w) / (values.length - 1));
            double py = padTop + h - (((values[i] * reveal) / max) * h);
            if (i == 0) {
                path.moveTo(px, py);
            } else {
                path.lineTo(px, py);
            }
        }

        g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(AppTheme.getAccent());
        g2.draw(path);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(AppTheme.getTextMuted());
        g2.drawString("Batch Cost Trajectory", padX, getHeight() - 8);

        g2.dispose();
    }
}

class BatchColumnChartPanel extends JPanel {
    private final List<String> labels = new ArrayList<>();
    private final List<Double> amounts = new ArrayList<>();
    private float growRatio = 1f;
    private Timer animTimer;

    public BatchColumnChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(340, 165));
    }

    public void setBars(List<String> names, List<Double> costs) {
        labels.clear();
        amounts.clear();
        int limit = Math.min(12, Math.min(names.size(), costs.size()));
        for (int i = 0; i < limit; i++) {
            labels.add(names.get(i));
            amounts.add(costs.get(i));
        }
        growRatio = 0.05f;
        if (animTimer != null && animTimer.isRunning()) {
            animTimer.stop();
        }
        animTimer = new Timer(16, e -> {
            growRatio += (1f - growRatio) * 0.22f;
            if (1f - growRatio < 0.02f) {
                growRatio = 1f;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        animTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int padX = 16;
        int padTop = 14;
        int padBot = 26;
        int w = Math.max(80, getWidth() - padX * 2);
        int h = Math.max(50, getHeight() - padTop - padBot);

        if (amounts.isEmpty()) {
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.setColor(AppTheme.getTextMuted());
            g2.drawString("Add batches to view cost comparison bars.", padX, padTop + h / 2);
            g2.dispose();
            return;
        }

        double max = 1.0;
        for (double a : amounts) {
            if (a > max) {
                max = a;
            }
        }

        int n = amounts.size();
        int slotW = Math.max(12, w / n);
        int barW = Math.max(8, Math.min(24, slotW - 10));

        for (int i = 0; i < n; i++) {
            int cx = padX + i * slotW + (slotW - barW) / 2;
            g2.setColor(AppTheme.getSurfaceBg());
            g2.fillRoundRect(cx, padTop, barW, h, 7, 7);

            int barH = (int) Math.max(4, Math.round(((amounts.get(i) * growRatio) / max) * h));
            int by = padTop + h - barH;
            g2.setColor(i % 2 == 0 ? AppTheme.getAccent() : AppTheme.KPI_EMERALD_FG);
            g2.fillRoundRect(cx, by, barW, barH, 7, 7);

            String tag = labels.get(i);
            if (tag.length() > 6) {
                tag = tag.substring(0, 6);
            }
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.setColor(AppTheme.getTextMuted());
            g2.drawString(tag, cx, padTop + h + 14);
        }

        g2.dispose();
    }
}

class AnimatedPageHost extends JPanel {
    private float alpha = 1.0f;
    private int slideOffsetX = 0;
    private Timer transitionTimer;

    public AnimatedPageHost(LayoutManager layout) {
        super(layout);
    }

    public void triggerTransition() {
        alpha = 0.15f;
        slideOffsetX = 26;
        if (transitionTimer != null && transitionTimer.isRunning()) {
            transitionTimer.stop();
        }
        transitionTimer = new Timer(16, e -> {
            alpha += 0.14f;
            slideOffsetX = (int) (slideOffsetX * 0.72f);
            if (alpha >= 1.0f && Math.abs(slideOffsetX) <= 1) {
                alpha = 1.0f;
                slideOffsetX = 0;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        transitionTimer.start();
    }

    @Override
    protected void paintChildren(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(slideOffsetX, 0);
        super.paintChildren(g2);
        g2.dispose();
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        if (alpha < 1.0f) {
            Graphics2D g2 = (Graphics2D) g.create();
            Color bg = AppTheme.getAppBg();
            int overlayAlpha = (int) ((1.0f - alpha) * 190);
            g2.setColor(new Color(bg.getRed(), bg.getGreen(), bg.getBlue(), overlayAlpha));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }
}

class SidebarNavButton extends JButton {
    private boolean active = false;
    private float hoverRatio = 0f;
    private float activeRatio = 0f;
    private boolean hovered = false;
    private final Timer animTimer;

    public SidebarNavButton(String text) {
        super(text);
        setHorizontalAlignment(SwingConstants.LEFT);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        setPreferredSize(new Dimension(214, 36));
        setFont(new Font("SansSerif", Font.PLAIN, 13));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setForeground(AppTheme.getTextMuted());
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(6, 12, 6, 10));
        setAlignmentX(Component.LEFT_ALIGNMENT);

        animTimer = new Timer(16, e -> {
            float targetH = hovered ? 1f : 0f;
            float targetA = active ? 1f : 0f;
            hoverRatio += (targetH - hoverRatio) * 0.25f;
            activeRatio += (targetA - activeRatio) * 0.25f;

            if (Math.abs(targetH - hoverRatio) < 0.02f && Math.abs(targetA - activeRatio) < 0.02f) {
                hoverRatio = targetH;
                activeRatio = targetA;
                ((Timer) e.getSource()).stop();
            }
            refreshTextStyle();
            repaint();
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                if (!animTimer.isRunning()) {
                    animTimer.start();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                if (!animTimer.isRunning()) {
                    animTimer.start();
                }
            }
        });
    }

    public void setActive(boolean active) {
        this.active = active;
        if (!animTimer.isRunning()) {
            animTimer.start();
        }
    }

    public void refreshTextStyle() {
        setFont(new Font("SansSerif", active ? Font.BOLD : Font.PLAIN, 13));
        if (active) {
            setForeground(AppTheme.getAccentButtonText());
        } else {
            setForeground(AppTheme.blend(AppTheme.getTextMuted(), AppTheme.getTextPrimary(), hoverRatio));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        refreshTextStyle();
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (hoverRatio > 0.01f && !active) {
            g2.setColor(AppTheme.getSurfaceBg());
            g2.fillRoundRect(0, 1, getWidth(), getHeight() - 2, 10, 10);
        }

        if (activeRatio > 0.01f) {
            g2.setColor(AppTheme.blend(AppTheme.getAccentSoft(), AppTheme.getAccent(), activeRatio));
            g2.fillRoundRect(0, 1, getWidth(), getHeight() - 2, 10, 10);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}

// ============================================================================
// 4. MAIN DESKTOP APPLICATION FRAME
// ============================================================================

class PiggeryGuiFrame extends JFrame {
    private static final String SHELL_AUTH = "AUTH";
    private static final String SHELL_APP = "APP";

    private static final String AUTH_LOGIN = "LOGIN";
    private static final String AUTH_SIGNUP = "SIGNUP";

    private static final String PAGE_DASHBOARD = "DASHBOARD";
    private static final String PAGE_BATCHES = "BATCHES";
    private static final String PAGE_FEEDS = "FEEDS";
    private static final String PAGE_COMPUTE = "COMPUTE";
    private static final String PAGE_EXPENSES = "EXPENSES";
    private static final String PAGE_REPORTS = "REPORTS";
    private static final String PAGE_USERS = "USERS";
    private static final String PAGE_HISTORY = "HISTORY";

    private static final int MAX_LOGIN_ATTEMPTS = 3;

    private final FarmService service;
    private final ArrayList<HogRaiser> accounts;
    private HogRaiser activeRaiser;
    private int failedLoginAttempts = 0;

    // Root & Navigation
    private JLayeredPane layeredRoot;
    private RunningPigLoginOverlay runningPigLoginOverlay;
    private BuildingBlockThemeOverlay buildingBlockThemeOverlay;
    private ConfirmPulseOverlay confirmPulseOverlay;
    private DancingPigOverlay dancingPigOverlay;

    private CardLayout rootShellLayout;
    private JPanel rootShell;
    private JPanel authPortalPanel;
    private JPanel authRightPane;
    private ShakeableCardPanel authCard;
    private CardLayout authCardLayout;
    private JPanel authFormCards;
    private JButton btnTabLogin;
    private JButton btnTabSignup;
    private JButton btnAuthThemeToggle;

    private PremiumTextField txtLoginUser;
    private PremiumPasswordField txtLoginPass;
    private JLabel lblLoginStatusBanner;
    private PremiumTextField txtSignupName;
    private PremiumTextField txtSignupUser;
    private PremiumPasswordField txtSignupPass;

    private JPanel mainShellPanel;
    private JPanel sidebarPanel;
    private JLabel lblSidebarBrand;
    private JPanel sidebarProfileCard;
    private JPanel topHeaderPanel;
    private JLabel lblSidebarUser;
    private JLabel lblSidebarRole;
    private JLabel lblPageTitle;
    private JLabel lblTopProfileName;
    private JLabel lblTopProfileRole;
    private AvatarBadge topAvatarBadge;
    private PremiumTextField txtGlobalSearch;
    private PulsingBadge lblToastBanner;
    private JButton btnThemeToggle;
    private CardLayout pageCardLayout;
    private AnimatedPageHost pageCards;
    private final Map<String, SidebarNavButton> navButtons = new LinkedHashMap<>();
    private final List<JLabel> themedLabels = new ArrayList<>();
    private final List<JPanel> themedPanels = new ArrayList<>();
    private final List<JTable> themedTables = new ArrayList<>();
    private final List<JTextArea> themedConsoles = new ArrayList<>();
    private final List<JComboBox<?>> themedCombos = new ArrayList<>();

    // Dashboard components
    private KpiCard cardPigs;
    private KpiCard cardBatches;
    private KpiCard cardFeedUnits;
    private KpiCard cardTotalExpense;
    private JLabel lblHighlightMetric;
    private JTextArea txtDashboardNotifications;
    private DefaultTableModel recentBatchesModel;
    private DefaultTableModel recentFeedsModel;
    private RingGaugePanel ringGaugePanel;
    private ExpenseTrendPanel expenseTrendPanel;
    private BatchColumnChartPanel batchColumnChartPanel;

    // Batches / Pig Management form components
    private Batch editingBatch = null;
    private FancyButton btnSaveBatch;
    private FancyButton btnClearBatchForm;
    private JLabel lblBatchFormFeedback;
    private JLabel lblBatchLivePreview;
    private PremiumTextField txtBatchName;
    private PremiumTextField txtPigCount;
    private PremiumTextField txtPigPrice;
    private PremiumTextField txtFinancer;
    private JComboBox<String> cmbBatchStatus;
    private PremiumTextField txtBatchSearch;
    private JComboBox<String> cmbBatchStatusFilter;
    private DefaultTableModel batchTableModel;
    private JTable batchTable;
    private TableRowSorter<DefaultTableModel> batchSorter;

    // Feeds form components
    private FancyButton btnAddFeed;
    private JLabel lblFeedFormFeedback;
    private JLabel lblFeedLiveSubtotal;
    private JPanel subtotalPillPanel;
    private JComboBox<Batch> cmbAddFeedBatch;
    private PremiumTextField txtFeedName;
    private JComboBox<String> cmbVariety;
    private PremiumTextField txtCustomVariety;
    private PremiumTextField txtFeedPrice;
    private PremiumTextField txtFeedQty;
    private PremiumTextField txtFeedDate;
    private JComboBox<String> cmbFilterBatch;
    private PremiumTextField txtFeedSearch;
    private DefaultTableModel feedsTableModel;
    private JTable feedsTable;
    private TableRowSorter<DefaultTableModel> feedsSorter;
    private JTextArea txtFeedsSummary;

    // Compute components
    private JComboBox<Batch> cmbComputeBatch;
    private JButton btnGoToBatchesFromCompute;
    private JLabel lblComputePigs;
    private JLabel lblComputePigCost;
    private JLabel lblComputeFeedCost;
    private JLabel lblComputePerPig;
    private SegmentedVarietyBar computeVarietyBar;
    private JLabel lblComputeVarietyLegend;
    private JLabel lblComputeAlertBanner;
    private JTextArea txtComputeResult;

    // Expenses components
    private PremiumTextField txtExpenseSearch;
    private DefaultTableModel expenseTableModel;
    private TableRowSorter<DefaultTableModel> expenseSorter;
    private JTextArea txtExpenseSummary;

    // Reports components
    private JTextArea txtReportArea;
    private JPanel reportBarChartPanel;
    private AnimatedProgressBar barPigShare;
    private AnimatedProgressBar barFeedShare;
    private AnimatedProgressBar barUnitsVsPigs;
    private JLabel rightShareLabel1;
    private JLabel rightShareLabel2;
    private JLabel rightShareLabel3;

    // Users & History components
    private DefaultTableModel usersTableModel;
    private JLabel lblCurrentUserDetails;
    private JTextArea txtHistoryArea;

    public PiggeryGuiFrame(ArrayList<HogRaiser> accounts,
                           ArrayList<Batch> batches,
                           ArrayList<FeedsInventory> inventory,
                           ArrayList<String> history,
                           HogRaiser initialRaiser) {
        this.accounts = accounts;
        this.service = new FarmService(accounts, batches, inventory, history);
        this.activeRaiser = initialRaiser;

        setTitle("Piggery Pro — 3D Light Green & Dark Mode Farm Suite");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1060, 700));
        setLocationRelativeTo(null);

        initComponents();
        applyThemeToAllComponents();

        if (activeRaiser != null) {
            enterMainApplication(PAGE_DASHBOARD, false, false);
        } else {
            showAuthScreen(AUTH_LOGIN);
        }
    }

    private void initComponents() {
        layeredRoot = new JLayeredPane() {
            @Override
            public void doLayout() {
                int w = getWidth();
                int h = getHeight();
                if (rootShell != null) rootShell.setBounds(0, 0, w, h);
                if (confirmPulseOverlay != null) confirmPulseOverlay.setBounds(0, 0, w, h);
                if (dancingPigOverlay != null) dancingPigOverlay.setBounds(0, 0, w, h);
                if (buildingBlockThemeOverlay != null) buildingBlockThemeOverlay.setBounds(0, 0, w, h);
                if (runningPigLoginOverlay != null) runningPigLoginOverlay.setBounds(0, 0, w, h);
            }
        };

        rootShellLayout = new CardLayout();
        rootShell = new JPanel(rootShellLayout);
        themedPanels.add(rootShell);

        buildAuthPortal();
        buildMainApplicationShell();

        rootShell.add(authPortalPanel, SHELL_AUTH);
        rootShell.add(mainShellPanel, SHELL_APP);

        confirmPulseOverlay = new ConfirmPulseOverlay();
        confirmPulseOverlay.setVisible(false);

        dancingPigOverlay = new DancingPigOverlay();
        dancingPigOverlay.setVisible(false);

        buildingBlockThemeOverlay = new BuildingBlockThemeOverlay();
        buildingBlockThemeOverlay.setVisible(false);

        runningPigLoginOverlay = new RunningPigLoginOverlay();
        runningPigLoginOverlay.setVisible(false);

        layeredRoot.add(rootShell, JLayeredPane.DEFAULT_LAYER);
        layeredRoot.add(confirmPulseOverlay, JLayeredPane.PALETTE_LAYER);
        layeredRoot.add(dancingPigOverlay, JLayeredPane.MODAL_LAYER);
        layeredRoot.add(buildingBlockThemeOverlay, JLayeredPane.MODAL_LAYER);
        layeredRoot.add(runningPigLoginOverlay, JLayeredPane.POPUP_LAYER);

        setContentPane(layeredRoot);
    }

    private void triggerConfirmAnimation(String message, FancyButton sourceBtn) {
        if (sourceBtn != null) {
            sourceBtn.triggerConfirmPulse();
        }
        if (confirmPulseOverlay != null) {
            confirmPulseOverlay.showConfirmation(message);
        }
    }

    private void triggerDancingPig(String title, String subtitle) {
        if (dancingPigOverlay != null) {
            dancingPigOverlay.dance(title, subtitle);
        }
    }

    private void toggleTheme() {
        AppTheme.darkMode = !AppTheme.darkMode;
        applyThemeToAllComponents();
        refreshAllViews();
        if (pageCards != null && SHELL_APP.equals(currentShell())) {
            pageCards.triggerTransition();
        }
        if (buildingBlockThemeOverlay != null) {
            buildingBlockThemeOverlay.playThemeSwitch(AppTheme.darkMode);
        }
        repaint();
    }

    private String currentShell() {
        return mainShellPanel != null && mainShellPanel.isVisible() ? SHELL_APP : SHELL_AUTH;
    }

    private void applyThemeToAllComponents() {
        for (JPanel p : themedPanels) {
            if (!(p instanceof Card3DPanel)
                    && !(p instanceof KpiCard)
                    && !(p instanceof ShakeableCardPanel)
                    && !(p instanceof AnimatedShowcasePanel)
                    && !(p instanceof RingGaugePanel)
                    && !(p instanceof ExpenseTrendPanel)
                    && !(p instanceof BatchColumnChartPanel)
                    && !(p instanceof SegmentedVarietyBar)) {
                p.setBackground(AppTheme.getAppBg());
            }
        }

        if (authRightPane != null) {
            authRightPane.setBackground(AppTheme.getAppBg());
        }
        if (sidebarPanel != null) {
            sidebarPanel.setBackground(AppTheme.getCardBg());
            sidebarPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, AppTheme.getBorderColor()));
        }
        if (lblSidebarBrand != null) {
            lblSidebarBrand.setForeground(AppTheme.getAccent());
        }
        if (sidebarProfileCard != null) {
            sidebarProfileCard.setBackground(AppTheme.getSurfaceBg());
            sidebarProfileCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppTheme.getBorderColor(), 1, true),
                    new EmptyBorder(8, 10, 8, 10)
            ));
        }
        if (topHeaderPanel != null) {
            topHeaderPanel.setBackground(AppTheme.getCardBg());
            topHeaderPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.getBorderColor()));
        }

        for (JLabel lbl : themedLabels) {
            if (lbl == lblSidebarBrand) {
                lbl.setForeground(AppTheme.getAccent());
            } else if (lbl == lblBatchLivePreview || lbl == lblFeedLiveSubtotal) {
                lbl.setForeground(AppTheme.getAccent());
            } else if (lbl == lblPageTitle || lbl == lblTopProfileName || lbl == lblSidebarUser || lbl == lblHighlightMetric) {
                lbl.setForeground(AppTheme.getTextPrimary());
            } else {
                lbl.setForeground(AppTheme.getTextMuted());
            }
        }

        Component[] allFields = {
                txtLoginUser, txtLoginPass, txtSignupName, txtSignupUser, txtSignupPass,
                txtGlobalSearch, txtBatchName, txtPigCount, txtPigPrice, txtFinancer,
                txtBatchSearch, txtFeedName, txtCustomVariety, txtFeedPrice, txtFeedQty,
                txtFeedDate, txtFeedSearch, txtExpenseSearch
        };
        for (Component c : allFields) {
            if (c instanceof PremiumTextField) {
                ((PremiumTextField) c).refreshTheme();
            } else if (c instanceof PremiumPasswordField) {
                ((PremiumPasswordField) c).refreshTheme();
            }
        }

        for (JComboBox<?> combo : themedCombos) {
            AppTheme.configureCompactCombo(combo);
        }

        for (JTable tbl : themedTables) {
            AppTheme.styleTable(tbl, AppTheme.getPrimaryForest());
        }

        for (JTextArea area : themedConsoles) {
            AppTheme.styleConsole(area);
        }

        if (cardPigs != null) cardPigs.refreshColors();
        if (cardBatches != null) cardBatches.refreshColors();
        if (cardFeedUnits != null) cardFeedUnits.refreshColors();
        if (cardTotalExpense != null) cardTotalExpense.refreshColors();

        if (subtotalPillPanel != null) {
            subtotalPillPanel.setBackground(AppTheme.getAccentSoft());
            subtotalPillPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppTheme.getAccent(), 1, true),
                    new EmptyBorder(4, 10, 4, 10)
            ));
        }

        String modeLabel = AppTheme.darkMode ? "Light Green" : "Dark Mode";
        if (btnThemeToggle != null) {
            btnThemeToggle.setText(modeLabel);
        }
        if (btnAuthThemeToggle != null) {
            btnAuthThemeToggle.setText(modeLabel);
        }

        updateAuthTabVisuals();
    }

    private JLabel makeMutedLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AppTheme.FONT_LABEL);
        l.setForeground(AppTheme.getTextMuted());
        themedLabels.add(l);
        return l;
    }

    private JLabel makeSectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AppTheme.FONT_SECTION);
        l.setForeground(AppTheme.getTextPrimary());
        themedLabels.add(l);
        return l;
    }

    private JPanel makeFieldRow(String labelText, JComponent input) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setOpaque(false);

        JLabel lbl = makeMutedLabel(labelText);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 0, 3, 0));

        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(lbl);
        row.add(input);
        return row;
    }

    // ========================================================================
    // AUTHENTICATION PORTAL
    // ========================================================================

    private void buildAuthPortal() {
        authPortalPanel = new JPanel(new GridLayout(1, 2, 0, 0));
        themedPanels.add(authPortalPanel);

        AnimatedShowcasePanel leftShowcase = new AnimatedShowcasePanel();
        leftShowcase.setLayout(new GridBagLayout());

        JPanel showcaseBox = new JPanel();
        showcaseBox.setOpaque(false);
        showcaseBox.setLayout(new BoxLayout(showcaseBox, BoxLayout.Y_AXIS));
        showcaseBox.setBorder(new EmptyBorder(36, 44, 36, 44));

        JLabel brandTitle = new JLabel("Piggery Pro");
        brandTitle.setFont(new Font("SansSerif", Font.BOLD, 34));
        brandTitle.setForeground(Color.WHITE);
        brandTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel brandTagline = new JLabel("<html>3D Tactile Light Green & Dark Mode Suite<br>Batches, Feeds Inventory, Costing & Reports</html>");
        brandTagline.setFont(new Font("SansSerif", Font.PLAIN, 15));
        brandTagline.setForeground(new Color(220, 252, 231));
        brandTagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel featureList = new JPanel(new GridLayout(4, 1, 0, 8));
        featureList.setOpaque(false);
        featureList.setAlignmentX(Component.LEFT_ALIGNMENT);
        String[] features = {
                "• Running pig login & signup transition into workspace",
                "• Building block animation on Light Green / Dark Mode switch",
                "• Live subtotal preview & automated cost-per-pig reports",
                "• Per-batch pig stock, financer & feed stage tracking"
        };
        for (String f : features) {
            JLabel fl = new JLabel(f);
            fl.setFont(new Font("SansSerif", Font.PLAIN, 13));
            fl.setForeground(new Color(240, 253, 244));
            featureList.add(fl);
        }

        showcaseBox.add(brandTitle);
        showcaseBox.add(Box.createVerticalStrut(10));
        showcaseBox.add(brandTagline);
        showcaseBox.add(Box.createVerticalStrut(24));
        showcaseBox.add(featureList);

        leftShowcase.add(showcaseBox);

        authRightPane = new JPanel(new GridBagLayout());
        authRightPane.setBackground(AppTheme.getAppBg());

        authCard = new ShakeableCardPanel(new BorderLayout(0, 12));
        authCard.setPreferredSize(new Dimension(420, 440));
        authCard.setBorder(new EmptyBorder(22, 26, 26, 26));

        JPanel topAuthBar = new JPanel(new BorderLayout());
        topAuthBar.setOpaque(false);

        JPanel tabStrip = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tabStrip.setOpaque(false);

        btnTabLogin = new JButton("Sign In");
        btnTabSignup = new JButton("Create Account");
        styleAuthTab(btnTabLogin);
        styleAuthTab(btnTabSignup);
        btnTabLogin.addActionListener(e -> showAuthScreen(AUTH_LOGIN));
        btnTabSignup.addActionListener(e -> showAuthScreen(AUTH_SIGNUP));

        tabStrip.add(btnTabLogin);
        tabStrip.add(btnTabSignup);

        btnAuthThemeToggle = AppTheme.createButton("Dark Mode", AppTheme.BTN_NEUTRAL);
        btnAuthThemeToggle.addActionListener(e -> toggleTheme());

        topAuthBar.add(tabStrip, BorderLayout.WEST);
        topAuthBar.add(btnAuthThemeToggle, BorderLayout.EAST);

        authCardLayout = new CardLayout();
        authFormCards = new JPanel(authCardLayout);
        authFormCards.setOpaque(false);
        authFormCards.add(buildLoginCard(), AUTH_LOGIN);
        authFormCards.add(buildSignupCard(), AUTH_SIGNUP);

        authCard.add(topAuthBar, BorderLayout.NORTH);
        authCard.add(authFormCards, BorderLayout.CENTER);

        authRightPane.add(authCard);
        authPortalPanel.add(leftShowcase);
        authPortalPanel.add(authRightPane);
    }

    private void styleAuthTab(JButton btn) {
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(6, 12, 6, 12));
    }

    private void updateAuthTabVisuals() {
        if (btnTabLogin == null || btnTabSignup == null) {
            return;
        }
        boolean onLogin = AUTH_LOGIN.equals(currentAuthCard());
        btnTabLogin.setBackground(onLogin ? AppTheme.getAccent() : AppTheme.getSurfaceBg());
        btnTabLogin.setForeground(onLogin ? AppTheme.getAccentButtonText() : AppTheme.getTextMuted());
        btnTabSignup.setBackground(!onLogin ? AppTheme.getAccent() : AppTheme.getSurfaceBg());
        btnTabSignup.setForeground(!onLogin ? AppTheme.getAccentButtonText() : AppTheme.getTextMuted());
    }

    private String currentAuthCard() {
        for (Component c : authFormCards.getComponents()) {
            if (c.isVisible()) {
                return AUTH_SIGNUP.equals(c.getName()) ? AUTH_SIGNUP : AUTH_LOGIN;
            }
        }
        return AUTH_LOGIN;
    }

    private JPanel buildLoginCard() {
        JPanel panel = new JPanel();
        panel.setName(AUTH_LOGIN);
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(8, 0, 0, 0));

        JLabel heading = makeSectionLabel("Welcome Back");
        heading.setFont(new Font("SansSerif", Font.BOLD, 20));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = makeMutedLabel("Sign in to manage your batches, feeds & expenses.");
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblLoginStatusBanner = new JLabel(" ");
        lblLoginStatusBanner.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblLoginStatusBanner.setForeground(AppTheme.ERROR_RED);
        lblLoginStatusBanner.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtLoginUser = new PremiumTextField("admin");
        txtLoginPass = new PremiumPasswordField("1234");

        JPanel userRow = makeFieldRow("USERNAME", txtLoginUser);
        userRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        userRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JPanel passRow = makeFieldRow("PASSWORD", txtLoginPass);
        passRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        passRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JButton btnLogin = AppTheme.createButton("Sign In to Piggery Pro", AppTheme.getAccent());
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnLogin.addActionListener(e -> performLogin());
        txtLoginPass.addActionListener(e -> performLogin());

        JLabel hint = makeMutedLabel("Demo accounts: admin / 1234  •  raiser / 1234");
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(heading);
        panel.add(Box.createVerticalStrut(3));
        panel.add(sub);
        panel.add(Box.createVerticalStrut(10));
        panel.add(lblLoginStatusBanner);
        panel.add(Box.createVerticalStrut(6));
        panel.add(userRow);
        panel.add(Box.createVerticalStrut(10));
        panel.add(passRow);
        panel.add(Box.createVerticalStrut(16));
        panel.add(btnLogin);
        panel.add(Box.createVerticalStrut(12));
        panel.add(hint);

        return panel;
    }

    private JPanel buildSignupCard() {
        JPanel panel = new JPanel();
        panel.setName(AUTH_SIGNUP);
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(8, 0, 0, 0));

        JLabel heading = makeSectionLabel("Create Hog Raiser Account");
        heading.setFont(new Font("SansSerif", Font.BOLD, 19));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = makeMutedLabel("Start tracking batches and feed records under your profile.");
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtSignupName = new PremiumTextField("");
        txtSignupUser = new PremiumTextField("");
        txtSignupPass = new PremiumPasswordField("");

        JPanel nameRow = makeFieldRow("FULL NAME", txtSignupName);
        nameRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        nameRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JPanel userRow = makeFieldRow("USERNAME (NO SPACES)", txtSignupUser);
        userRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        userRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JPanel passRow = makeFieldRow("PASSWORD (MIN 4 CHARS)", txtSignupPass);
        passRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        passRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JButton btnCreate = AppTheme.createButton("Create Account & Sign In", AppTheme.getAccent());
        btnCreate.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCreate.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnCreate.addActionListener(e -> performSignup());

        panel.add(heading);
        panel.add(Box.createVerticalStrut(3));
        panel.add(sub);
        panel.add(Box.createVerticalStrut(12));
        panel.add(nameRow);
        panel.add(Box.createVerticalStrut(10));
        panel.add(userRow);
        panel.add(Box.createVerticalStrut(10));
        panel.add(passRow);
        panel.add(Box.createVerticalStrut(16));
        panel.add(btnCreate);

        return panel;
    }

    private void showAuthScreen(String cardName) {
        rootShellLayout.show(rootShell, SHELL_AUTH);
        authCardLayout.show(authFormCards, cardName);
        if (AUTH_LOGIN.equals(cardName)) {
            txtLoginUser.requestFocusInWindow();
        } else {
            txtSignupName.requestFocusInWindow();
        }
        updateAuthTabVisuals();
    }

    private void performLogin() {
        txtLoginUser.setInvalid(false);
        txtLoginPass.setInvalid(false);
        try {
            HogRaiser logged = service.login(txtLoginUser.getText(), new String(txtLoginPass.getPassword()));
            failedLoginAttempts = 0;
            lblLoginStatusBanner.setText(" ");
            activeRaiser = logged;
            txtLoginPass.setText("");
            enterMainApplication(PAGE_DASHBOARD, true, false);
        } catch (InvalidInputException ex) {
            failedLoginAttempts++;
            txtLoginUser.setInvalid(true);
            txtLoginPass.setInvalid(true);
            authCard.triggerShake();
            int remaining = Math.max(0, MAX_LOGIN_ATTEMPTS - failedLoginAttempts);
            lblLoginStatusBanner.setText(ex.getMessage() + (remaining > 0 ? " (" + remaining + " attempt(s) left)" : ""));
        }
    }

    private void performSignup() {
        txtSignupName.setInvalid(false);
        txtSignupUser.setInvalid(false);
        txtSignupPass.setInvalid(false);
        try {
            HogRaiser created = service.registerAccount(
                    txtSignupName.getText(),
                    txtSignupUser.getText(),
                    new String(txtSignupPass.getPassword())
            );
            activeRaiser = created;
            txtSignupName.setText("");
            txtSignupUser.setText("");
            txtSignupPass.setText("");
            enterMainApplication(PAGE_DASHBOARD, true, true);
        } catch (InvalidInputException ex) {
            txtSignupName.setInvalid(true);
            txtSignupUser.setInvalid(true);
            txtSignupPass.setInvalid(true);
            authCard.triggerShake();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void enterMainApplication(String startPage, boolean playRunTransition, boolean isSignup) {
        rootShellLayout.show(rootShell, SHELL_APP);
        refreshUserHeader();
        refreshAllViews();
        navigateTo(startPage);

        if (playRunTransition && activeRaiser != null && runningPigLoginOverlay != null) {
            if (isSignup) {
                runningPigLoginOverlay.playSignupAnimation(
                        activeRaiser.getName(),
                        activeRaiser.getUsername(),
                        () -> showToast("Account created: " + activeRaiser.getName(), false)
                );
            } else {
                runningPigLoginOverlay.playLoginAnimation(
                        activeRaiser.getName(),
                        activeRaiser.getRole(),
                        () -> showToast("Signed in as " + activeRaiser.getName(), false)
                );
            }
        }
    }

    private void logoutToAuth() {
        activeRaiser = null;
        editingBatch = null;
        showAuthScreen(AUTH_LOGIN);
    }

    // ========================================================================
    // MAIN WORKSPACE SHELL
    // ========================================================================

    private void buildMainApplicationShell() {
        mainShellPanel = new JPanel(new BorderLayout(0, 0));
        themedPanels.add(mainShellPanel);

        topHeaderPanel = buildTopHeader();
        sidebarPanel = buildSidebar();

        JPanel contentArea = new JPanel(new BorderLayout(0, 0));
        themedPanels.add(contentArea);

        pageCardLayout = new CardLayout();
        pageCards = new AnimatedPageHost(pageCardLayout);
        themedPanels.add(pageCards);

        pageCards.add(buildDashboardPage(), PAGE_DASHBOARD);
        pageCards.add(buildBatchesPage(), PAGE_BATCHES);
        pageCards.add(buildFeedsPage(), PAGE_FEEDS);
        pageCards.add(buildComputePage(), PAGE_COMPUTE);
        pageCards.add(buildExpensesPage(), PAGE_EXPENSES);
        pageCards.add(buildReportsPage(), PAGE_REPORTS);
        pageCards.add(buildUsersPage(), PAGE_USERS);
        pageCards.add(buildHistoryPage(), PAGE_HISTORY);

        contentArea.add(topHeaderPanel, BorderLayout.NORTH);
        contentArea.add(pageCards, BorderLayout.CENTER);

        mainShellPanel.add(sidebarPanel, BorderLayout.WEST);
        mainShellPanel.add(contentArea, BorderLayout.CENTER);
    }

    private JLabel makeSidebarGroupLabel(String text) {
        JLabel grp = new JLabel(text);
        grp.setFont(new Font("SansSerif", Font.BOLD, 10));
        grp.setAlignmentX(Component.LEFT_ALIGNMENT);
        grp.setBorder(new EmptyBorder(10, 8, 6, 4));
        themedLabels.add(grp);
        return grp;
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(242, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(16, 14, 16, 14));

        lblSidebarBrand = new JLabel("Piggery Pro");
        lblSidebarBrand.setFont(new Font("SansSerif", Font.BOLD, 21));
        lblSidebarBrand.setForeground(AppTheme.getAccent());
        lblSidebarBrand.setAlignmentX(Component.LEFT_ALIGNMENT);
        themedLabels.add(lblSidebarBrand);

        sidebarProfileCard = new JPanel(new BorderLayout(10, 2));
        sidebarProfileCard.setBackground(AppTheme.getSurfaceBg());
        sidebarProfileCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.getBorderColor(), 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        sidebarProfileCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarProfileCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        lblSidebarUser = new JLabel("System Admin");
        lblSidebarUser.setFont(new Font("SansSerif", Font.BOLD, 13));
        themedLabels.add(lblSidebarUser);

        lblSidebarRole = new JLabel("Farm Administrator");
        lblSidebarRole.setFont(new Font("SansSerif", Font.PLAIN, 11));
        themedLabels.add(lblSidebarRole);

        JPanel uText = new JPanel(new GridLayout(2, 1));
        uText.setOpaque(false);
        uText.add(lblSidebarUser);
        uText.add(lblSidebarRole);

        AvatarBadge sidebarBadge = new AvatarBadge();
        sidebarBadge.setNameText("System Admin");

        sidebarProfileCard.add(sidebarBadge, BorderLayout.WEST);
        sidebarProfileCard.add(uText, BorderLayout.CENTER);

        side.add(lblSidebarBrand);
        side.add(Box.createVerticalStrut(12));
        side.add(sidebarProfileCard);
        side.add(Box.createVerticalStrut(10));

        side.add(makeSidebarGroupLabel("MAIN MENU"));
        addNavItem(side, PAGE_DASHBOARD, "Dashboard");
        addNavItem(side, PAGE_BATCHES, "Pig Batches");
        addNavItem(side, PAGE_FEEDS, "Feeds Inventory");
        addNavItem(side, PAGE_COMPUTE, "Feed Computation");
        addNavItem(side, PAGE_EXPENSES, "Expenses");

        side.add(makeSidebarGroupLabel("ANALYTICS & ACCOUNT"));
        addNavItem(side, PAGE_REPORTS, "Reports & Charts");
        addNavItem(side, PAGE_USERS, "User Accounts");
        addNavItem(side, PAGE_HISTORY, "Activity History");

        side.add(Box.createVerticalStrut(12));

        JButton btnNewBatchSide = AppTheme.createButton("+ New Batch", AppTheme.DK_ACCENT);
        btnNewBatchSide.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnNewBatchSide.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnNewBatchSide.addActionListener(e -> navigateTo(PAGE_BATCHES));
        side.add(btnNewBatchSide);

        side.add(Box.createVerticalGlue());

        JButton btnSignOut = AppTheme.createButton("Sign Out", AppTheme.BTN_DANGER);
        btnSignOut.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSignOut.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnSignOut.addActionListener(e -> logoutToAuth());
        side.add(btnSignOut);

        return side;
    }

    private void addNavItem(JPanel sidebar, String pageKey, String label) {
        SidebarNavButton btn = new SidebarNavButton(label);
        btn.addActionListener(e -> navigateTo(pageKey));
        navButtons.put(pageKey, btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(4));
    }

    private JPanel buildTopHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBorder(new EmptyBorder(10, 20, 10, 20));

        lblPageTitle = new JLabel("Dashboard");
        lblPageTitle.setFont(AppTheme.FONT_PAGE_TITLE);
        themedLabels.add(lblPageTitle);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightControls.setOpaque(false);

        txtGlobalSearch = new PremiumTextField("");
        txtGlobalSearch.setPreferredSize(new Dimension(170, AppTheme.FIELD_HEIGHT));
        txtGlobalSearch.setToolTipText("Quick search & jump to records");
        txtGlobalSearch.addActionListener(e -> runGlobalSearch());

        JButton btnSearch = AppTheme.createButton("Find", AppTheme.BTN_NEUTRAL);
        btnSearch.addActionListener(e -> runGlobalSearch());

        lblToastBanner = new PulsingBadge("Ready");
        lblToastBanner.setStatus("Ready", false);

        btnThemeToggle = AppTheme.createButton("Dark Mode", AppTheme.BTN_NEUTRAL);
        btnThemeToggle.addActionListener(e -> toggleTheme());

        topAvatarBadge = new AvatarBadge();
        lblTopProfileName = new JLabel("Operator");
        lblTopProfileName.setFont(new Font("SansSerif", Font.BOLD, 12));
        themedLabels.add(lblTopProfileName);

        lblTopProfileRole = new JLabel("Hog Raiser");
        lblTopProfileRole.setFont(new Font("SansSerif", Font.PLAIN, 10));
        themedLabels.add(lblTopProfileRole);

        JPanel pInfo = new JPanel(new GridLayout(2, 1));
        pInfo.setOpaque(false);
        pInfo.add(lblTopProfileName);
        pInfo.add(lblTopProfileRole);

        rightControls.add(txtGlobalSearch);
        rightControls.add(btnSearch);
        rightControls.add(lblToastBanner);
        rightControls.add(btnThemeToggle);
        rightControls.add(topAvatarBadge);
        rightControls.add(pInfo);

        header.add(lblPageTitle, BorderLayout.WEST);
        header.add(rightControls, BorderLayout.EAST);
        return header;
    }

    private void navigateTo(String pageKey) {
        if (PAGE_USERS.equals(pageKey) && activeRaiser != null && !activeRaiser.isAdminPrivileges()) {
            showToast("Admin role required for User Accounts", true);
            pageKey = PAGE_DASHBOARD;
        }

        pageCardLayout.show(pageCards, pageKey);
        pageCards.triggerTransition();

        for (Map.Entry<String, SidebarNavButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(pageKey));
        }

        Map<String, String> titles = new LinkedHashMap<>();
        titles.put(PAGE_DASHBOARD, "Dashboard");
        titles.put(PAGE_BATCHES, "Pig Batches");
        titles.put(PAGE_FEEDS, "Feeds Inventory");
        titles.put(PAGE_COMPUTE, "Feed Computation");
        titles.put(PAGE_EXPENSES, "Expenses");
        titles.put(PAGE_REPORTS, "Reports & Charts");
        titles.put(PAGE_USERS, "User Accounts");
        titles.put(PAGE_HISTORY, "Activity History");

        lblPageTitle.setText(titles.getOrDefault(pageKey, "Piggery Pro"));
        refreshAllViews();
    }

    private void showToast(String message, boolean isError) {
        if (lblToastBanner != null) {
            lblToastBanner.setStatus(message, isError);
        }
    }

    private void runGlobalSearch() {
        String q = txtGlobalSearch.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            showToast("Type a batch or feed name to search", false);
            return;
        }
        for (Batch b : service.getBatchesForUser(activeRaiser)) {
            if (b.getBatchName().toLowerCase().contains(q) || b.getFinancer().toLowerCase().contains(q)) {
                txtBatchSearch.setText(txtGlobalSearch.getText().trim());
                navigateTo(PAGE_BATCHES);
                showToast("Matched batch: " + b.getBatchName(), false);
                return;
            }
        }
        for (FeedsInventory f : service.getFeedsForUser(activeRaiser, "All Batches")) {
            if (f.getFeeds().toLowerCase().contains(q) || f.getVariety().toLowerCase().contains(q)) {
                txtFeedSearch.setText(txtGlobalSearch.getText().trim());
                navigateTo(PAGE_FEEDS);
                showToast("Matched feed: " + f.getFeeds(), false);
                return;
            }
        }
        showToast("No matching batch or feed found", true);
    }

    // ========================================================================
    // PAGE 1: DASHBOARD
    // ========================================================================

    private JPanel buildDashboardPage() {
        JPanel page = new JPanel(new BorderLayout(14, 14));
        page.setBorder(new EmptyBorder(16, 20, 18, 20));
        themedPanels.add(page);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);

        cardPigs = new KpiCard("Total Pigs", AppTheme.KPI_EMERALD_FG, 0);
        cardBatches = new KpiCard("Active Batches", AppTheme.KPI_SKY_FG, 1);
        cardFeedUnits = new KpiCard("Feed Units", AppTheme.KPI_AMBER_FG, 2);
        cardTotalExpense = new KpiCard("Total Expenses", AppTheme.KPI_ROSE_FG, 3);

        kpiGrid.add(cardPigs);
        kpiGrid.add(cardBatches);
        kpiGrid.add(cardFeedUnits);
        kpiGrid.add(cardTotalExpense);

        JPanel chartsRow = new JPanel(new GridLayout(1, 3, 14, 0));
        chartsRow.setOpaque(false);

        JPanel gaugeCard = AppTheme.createCleanCard(new BorderLayout());
        gaugeCard.setBorder(new EmptyBorder(10, 12, 12, 12));
        ringGaugePanel = new RingGaugePanel();
        gaugeCard.add(ringGaugePanel, BorderLayout.CENTER);

        JPanel trendCard = AppTheme.createCleanCard(new BorderLayout());
        trendCard.setBorder(new EmptyBorder(10, 12, 12, 12));
        expenseTrendPanel = new ExpenseTrendPanel();
        trendCard.add(expenseTrendPanel, BorderLayout.CENTER);

        JPanel colCard = AppTheme.createCleanCard(new BorderLayout());
        colCard.setBorder(new EmptyBorder(10, 12, 12, 12));
        batchColumnChartPanel = new BatchColumnChartPanel();
        colCard.add(batchColumnChartPanel, BorderLayout.CENTER);

        chartsRow.add(gaugeCard);
        chartsRow.add(trendCard);
        chartsRow.add(colCard);

        JPanel lowerSplit = new JPanel(new GridLayout(1, 2, 14, 0));
        lowerSplit.setOpaque(false);

        JPanel tablesCol = new JPanel(new GridLayout(2, 1, 0, 12));
        tablesCol.setOpaque(false);

        JPanel batchSnapCard = AppTheme.createCleanCard(new BorderLayout(0, 6));
        batchSnapCard.setBorder(new EmptyBorder(12, 14, 14, 14));
        batchSnapCard.add(makeSectionLabel("Recent Pig Batches"), BorderLayout.NORTH);
        recentBatchesModel = new DefaultTableModel(new String[]{"Batch", "Pigs", "Pig Cost", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblRecentBatches = new JTable(recentBatchesModel);
        themedTables.add(tblRecentBatches);
        batchSnapCard.add(new JScrollPane(tblRecentBatches), BorderLayout.CENTER);

        JPanel feedSnapCard = AppTheme.createCleanCard(new BorderLayout(0, 6));
        feedSnapCard.setBorder(new EmptyBorder(12, 14, 14, 14));
        feedSnapCard.add(makeSectionLabel("Recent Feeds Records"), BorderLayout.NORTH);
        recentFeedsModel = new DefaultTableModel(new String[]{"Batch", "Feed", "Variety", "Qty", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblRecentFeeds = new JTable(recentFeedsModel);
        themedTables.add(tblRecentFeeds);
        feedSnapCard.add(new JScrollPane(tblRecentFeeds), BorderLayout.CENTER);

        tablesCol.add(batchSnapCard);
        tablesCol.add(feedSnapCard);

        JPanel alertsCard = AppTheme.createCleanCard(new BorderLayout(0, 8));
        alertsCard.setBorder(new EmptyBorder(12, 14, 14, 14));

        JPanel alertTop = new JPanel(new BorderLayout());
        alertTop.setOpaque(false);
        alertTop.add(makeSectionLabel("Farm Alerts & Quick Actions"), BorderLayout.WEST);

        lblHighlightMetric = new JLabel("Avg/Pig: 0.00");
        lblHighlightMetric.setFont(new Font("SansSerif", Font.BOLD, 12));
        themedLabels.add(lblHighlightMetric);
        alertTop.add(lblHighlightMetric, BorderLayout.EAST);

        txtDashboardNotifications = new JTextArea();
        txtDashboardNotifications.setLineWrap(true);
        txtDashboardNotifications.setWrapStyleWord(true);
        themedConsoles.add(txtDashboardNotifications);

        JPanel quickBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        quickBtns.setOpaque(false);
        JButton btnQuickBatch = AppTheme.createButton("+ New Batch", AppTheme.getAccent());
        btnQuickBatch.addActionListener(e -> navigateTo(PAGE_BATCHES));
        JButton btnQuickFeed = AppTheme.createButton("+ Add Feed", AppTheme.BTN_NEUTRAL);
        btnQuickFeed.addActionListener(e -> navigateTo(PAGE_FEEDS));
        quickBtns.add(btnQuickBatch);
        quickBtns.add(btnQuickFeed);

        alertsCard.add(alertTop, BorderLayout.NORTH);
        alertsCard.add(new JScrollPane(txtDashboardNotifications), BorderLayout.CENTER);
        alertsCard.add(quickBtns, BorderLayout.SOUTH);

        lowerSplit.add(tablesCol);
        lowerSplit.add(alertsCard);

        JPanel topStack = new JPanel(new BorderLayout(0, 12));
        topStack.setOpaque(false);
        topStack.add(kpiGrid, BorderLayout.NORTH);
        topStack.add(chartsRow, BorderLayout.CENTER);

        page.add(topStack, BorderLayout.NORTH);
        page.add(lowerSplit, BorderLayout.CENTER);
        return page;
    }

    // ========================================================================
    // PAGE 2: PIG BATCHES (COMPACT 3D FORM + TABLE)
    // ========================================================================

    private JPanel buildBatchesPage() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBorder(new EmptyBorder(16, 20, 18, 20));
        themedPanels.add(page);

        JPanel formCard = AppTheme.createCleanCard(new BorderLayout(0, 10));
        formCard.setBorder(new EmptyBorder(14, 16, 16, 16));

        JPanel formHeader = new JPanel(new BorderLayout());
        formHeader.setOpaque(false);
        formHeader.add(makeSectionLabel("Pig Batch Details"), BorderLayout.WEST);

        lblBatchLivePreview = new JLabel("Estimated Pig Cost: 0.00");
        lblBatchLivePreview.setFont(new Font("SansSerif", Font.BOLD, 12));
        themedLabels.add(lblBatchLivePreview);
        formHeader.add(lblBatchLivePreview, BorderLayout.EAST);

        JPanel fieldsGrid = new JPanel(new GridLayout(2, 3, 12, 8));
        fieldsGrid.setOpaque(false);

        txtBatchName = new PremiumTextField("");
        txtPigCount = new PremiumTextField("");
        txtPigPrice = new PremiumTextField("");
        txtFinancer = new PremiumTextField("Self-Financed");
        cmbBatchStatus = new JComboBox<>(new String[]{"Active", "Growing", "Completed"});
        themedCombos.add(cmbBatchStatus);

        DocumentListener costPreviewListener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateBatchLivePreview(); }
            @Override public void removeUpdate(DocumentEvent e) { updateBatchLivePreview(); }
            @Override public void changedUpdate(DocumentEvent e) { updateBatchLivePreview(); }
        };
        txtPigCount.getDocument().addDocumentListener(costPreviewListener);
        txtPigPrice.getDocument().addDocumentListener(costPreviewListener);

        JPanel spacerCell = new JPanel();
        spacerCell.setOpaque(false);

        fieldsGrid.add(makeFieldRow("BATCH NAME", txtBatchName));
        fieldsGrid.add(makeFieldRow("PIG COUNT *", txtPigCount));
        fieldsGrid.add(makeFieldRow("PRICE PER PIG *", txtPigPrice));
        fieldsGrid.add(makeFieldRow("FINANCER", txtFinancer));
        fieldsGrid.add(makeFieldRow("BATCH STATUS", cmbBatchStatus));
        fieldsGrid.add(spacerCell);

        JPanel actionRow = new JPanel(new BorderLayout(10, 0));
        actionRow.setOpaque(false);

        lblBatchFormFeedback = new JLabel("Enter pig count and price per pig to add a batch.");
        lblBatchFormFeedback.setFont(new Font("SansSerif", Font.PLAIN, 11));
        themedLabels.add(lblBatchFormFeedback);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnGroup.setOpaque(false);

        btnClearBatchForm = AppTheme.createButton("Clear", AppTheme.BTN_NEUTRAL);
        btnClearBatchForm.addActionListener(e -> clearBatchForm());

        btnSaveBatch = AppTheme.createButton("+ Add Batch", AppTheme.getAccent());
        btnSaveBatch.addActionListener(e -> saveBatch());

        btnGroup.add(btnClearBatchForm);
        btnGroup.add(btnSaveBatch);

        actionRow.add(lblBatchFormFeedback, BorderLayout.WEST);
        actionRow.add(btnGroup, BorderLayout.EAST);

        formCard.add(formHeader, BorderLayout.NORTH);
        formCard.add(fieldsGrid, BorderLayout.CENTER);
        formCard.add(actionRow, BorderLayout.SOUTH);

        JPanel tableCard = AppTheme.createCleanCard(new BorderLayout(0, 8));
        tableCard.setBorder(new EmptyBorder(14, 16, 16, 16));

        JPanel filterBar = new JPanel(new BorderLayout(10, 0));
        filterBar.setOpaque(false);
        filterBar.add(makeSectionLabel("Batch Roster"), BorderLayout.WEST);

        JPanel rightFilters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightFilters.setOpaque(false);

        txtBatchSearch = new PremiumTextField("");
        txtBatchSearch.setPreferredSize(new Dimension(160, AppTheme.FIELD_HEIGHT));
        txtBatchSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyBatchFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyBatchFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyBatchFilter(); }
        });

        cmbBatchStatusFilter = new JComboBox<>(new String[]{"All Statuses", "Active", "Growing", "Completed"});
        cmbBatchStatusFilter.addActionListener(e -> applyBatchFilter());
        themedCombos.add(cmbBatchStatusFilter);

        JButton btnEdit = AppTheme.createButton("Edit Selected", AppTheme.BTN_NEUTRAL);
        btnEdit.addActionListener(e -> loadSelectedBatchForEdit());

        JButton btnDelete = AppTheme.createButton("Delete Selected", AppTheme.BTN_DANGER);
        btnDelete.addActionListener(e -> deleteSelectedBatch());

        rightFilters.add(makeMutedLabel("FILTER:"));
        rightFilters.add(txtBatchSearch);
        rightFilters.add(cmbBatchStatusFilter);
        rightFilters.add(btnEdit);
        rightFilters.add(btnDelete);
        filterBar.add(rightFilters, BorderLayout.EAST);

        batchTableModel = new DefaultTableModel(
                new String[]{"Batch Name", "Pigs", "Price / Pig", "Total Pig Cost", "Financer", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        batchTable = new JTable(batchTableModel);
        batchSorter = new TableRowSorter<>(batchTableModel);
        batchTable.setRowSorter(batchSorter);
        themedTables.add(batchTable);

        tableCard.add(filterBar, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(batchTable), BorderLayout.CENTER);

        page.add(formCard, BorderLayout.NORTH);
        page.add(tableCard, BorderLayout.CENTER);
        return page;
    }

    private void updateBatchLivePreview() {
        try {
            int pigs = Integer.parseInt(txtPigCount.getText().trim());
            double price = Double.parseDouble(txtPigPrice.getText().trim());
            if (pigs >= 0 && price >= 0) {
                lblBatchLivePreview.setText(String.format("Estimated Pig Cost: %.2f", pigs * price));
                return;
            }
        } catch (NumberFormatException ignored) {
        }
        lblBatchLivePreview.setText("Estimated Pig Cost: 0.00");
    }

    private void applyBatchFilter() {
        if (batchSorter == null) {
            return;
        }
        String q = txtBatchSearch.getText().trim().toLowerCase();
        String status = cmbBatchStatusFilter != null ? String.valueOf(cmbBatchStatusFilter.getSelectedItem()) : "All Statuses";
        batchSorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                String name = String.valueOf(entry.getValue(0)).toLowerCase();
                String financer = String.valueOf(entry.getValue(4)).toLowerCase();
                String rowStatus = String.valueOf(entry.getValue(5));

                boolean statusOk = "All Statuses".equalsIgnoreCase(status) || rowStatus.equalsIgnoreCase(status);
                boolean queryOk = q.isEmpty() || name.contains(q) || financer.contains(q);
                return statusOk && queryOk;
            }
        });
    }

    private void saveBatch() {
        txtBatchName.setInvalid(false);
        txtPigCount.setInvalid(false);
        txtPigPrice.setInvalid(false);
        try {
            String name = txtBatchName.getText().trim();
            String count = txtPigCount.getText().trim();
            String price = txtPigPrice.getText().trim();
            String financer = txtFinancer.getText().trim();
            String status = String.valueOf(cmbBatchStatus.getSelectedItem());

            if (editingBatch != null) {
                service.updateBatch(activeRaiser, editingBatch, name, count, price, financer, status);
                showToast("Updated batch: " + editingBatch.getBatchName(), false);
            } else {
                Batch created = service.addBatch(activeRaiser, name, count, price, financer, status);
                showToast("Added batch: " + created.getBatchName(), false);
                triggerConfirmAnimation("Added Batch: " + created.getBatchName(), btnSaveBatch);
                triggerDancingPig("New Batch Added!", created.getBatchName() + " (" + created.getPigCount() + " pigs)");
            }
            clearBatchForm();
            refreshAllViews();
        } catch (InvalidInputException ex) {
            txtPigCount.setInvalid(true);
            txtPigPrice.setInvalid(true);
            lblBatchFormFeedback.setText(ex.getMessage());
            lblBatchFormFeedback.setForeground(AppTheme.ERROR_RED);
            showToast(ex.getMessage(), true);
        }
    }

    private void loadSelectedBatchForEdit() {
        int viewRow = batchTable.getSelectedRow();
        if (viewRow < 0) {
            showToast("Select a batch row to edit", true);
            return;
        }
        int modelRow = batchTable.convertRowIndexToModel(viewRow);
        String batchName = String.valueOf(batchTableModel.getValueAt(modelRow, 0));
        Batch target = service.findUserBatchByName(activeRaiser, batchName);
        if (target == null) {
            showToast("Batch not found", true);
            return;
        }
        editingBatch = target;
        txtBatchName.setText(target.getBatchName());
        txtPigCount.setText(String.valueOf(target.getPigCount()));
        txtPigPrice.setText(String.valueOf(target.getPigPrice()));
        txtFinancer.setText(target.getFinancer());
        cmbBatchStatus.setSelectedItem(target.getStatus());
        btnSaveBatch.setText("Save Changes");
        lblBatchFormFeedback.setText("Editing [" + target.getBatchName() + "] — click Save Changes when done.");
        lblBatchFormFeedback.setForeground(AppTheme.getAccent());
    }

    private void deleteSelectedBatch() {
        int viewRow = batchTable.getSelectedRow();
        if (viewRow < 0) {
            showToast("Select a batch row to delete", true);
            return;
        }
        int modelRow = batchTable.convertRowIndexToModel(viewRow);
        String batchName = String.valueOf(batchTableModel.getValueAt(modelRow, 0));
        Batch target = service.findUserBatchByName(activeRaiser, batchName);
        if (target == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete batch '" + target.getBatchName() + "' and its feed records?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.deleteBatch(activeRaiser, target);
                if (editingBatch == target) {
                    clearBatchForm();
                }
                refreshAllViews();
                showToast("Deleted batch: " + batchName, false);
            } catch (InvalidInputException ex) {
                showToast(ex.getMessage(), true);
            }
        }
    }

    private void clearBatchForm() {
        editingBatch = null;
        txtBatchName.setText("");
        txtPigCount.setText("");
        txtPigPrice.setText("");
        txtFinancer.setText("Self-Financed");
        cmbBatchStatus.setSelectedIndex(0);
        btnSaveBatch.setText("+ Add Batch");
        lblBatchFormFeedback.setText("Enter pig count and price per pig to add a batch.");
        lblBatchFormFeedback.setForeground(AppTheme.getTextMuted());
        updateBatchLivePreview();
    }

    // ========================================================================
    // PAGE 3: FEEDS INVENTORY (COMPACT 3D FORM + TABLE + SUMMARY)
    // ========================================================================

    private JPanel buildFeedsPage() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBorder(new EmptyBorder(16, 20, 18, 20));
        themedPanels.add(page);

        JPanel formCard = AppTheme.createCleanCard(new BorderLayout(0, 10));
        formCard.setBorder(new EmptyBorder(14, 16, 16, 16));

        JPanel formTop = new JPanel(new BorderLayout());
        formTop.setOpaque(false);
        formTop.add(makeSectionLabel("Add Feeds Record"), BorderLayout.WEST);

        subtotalPillPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        subtotalPillPanel.setBackground(AppTheme.getAccentSoft());
        subtotalPillPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.getAccent(), 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));
        JLabel subCaption = makeMutedLabel("SUBTOTAL:");
        lblFeedLiveSubtotal = new JLabel("0.00");
        lblFeedLiveSubtotal.setFont(new Font("SansSerif", Font.BOLD, 13));
        themedLabels.add(lblFeedLiveSubtotal);
        subtotalPillPanel.add(subCaption);
        subtotalPillPanel.add(lblFeedLiveSubtotal);

        formTop.add(subtotalPillPanel, BorderLayout.EAST);

        JPanel feedGrid = new JPanel(new GridLayout(2, 4, 12, 8));
        feedGrid.setOpaque(false);

        cmbAddFeedBatch = new JComboBox<>();
        themedCombos.add(cmbAddFeedBatch);

        txtFeedName = new PremiumTextField("");
        cmbVariety = new JComboBox<>(new String[]{"Pre-Starter", "Starter", "Grower", "Finisher", "Breeder", "Custom"});
        themedCombos.add(cmbVariety);

        txtCustomVariety = new PremiumTextField("");
        txtCustomVariety.setEnabled(false);
        cmbVariety.addActionListener(e -> {
            boolean isCustom = "Custom".equals(String.valueOf(cmbVariety.getSelectedItem()));
            txtCustomVariety.setEnabled(isCustom);
            if (!isCustom) {
                txtCustomVariety.setText("");
            }
        });

        txtFeedPrice = new PremiumTextField("");
        txtFeedQty = new PremiumTextField("");
        txtFeedDate = new PremiumTextField(LocalDate.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));

        DocumentListener feedSubtotalListener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateFeedLiveSubtotal(); }
            @Override public void removeUpdate(DocumentEvent e) { updateFeedLiveSubtotal(); }
            @Override public void changedUpdate(DocumentEvent e) { updateFeedLiveSubtotal(); }
        };
        txtFeedPrice.getDocument().addDocumentListener(feedSubtotalListener);
        txtFeedQty.getDocument().addDocumentListener(feedSubtotalListener);

        JPanel previewSlot = new JPanel(new BorderLayout());
        previewSlot.setOpaque(false);
        previewSlot.add(makeMutedLabel("STATUS"), BorderLayout.NORTH);
        lblFeedFormFeedback = new JLabel("Select a batch and enter feed details.");
        lblFeedFormFeedback.setFont(new Font("SansSerif", Font.PLAIN, 11));
        themedLabels.add(lblFeedFormFeedback);
        previewSlot.add(lblFeedFormFeedback, BorderLayout.CENTER);

        feedGrid.add(makeFieldRow("SELECT BATCH *", cmbAddFeedBatch));
        feedGrid.add(makeFieldRow("FEED NAME / BRAND *", txtFeedName));
        feedGrid.add(makeFieldRow("VARIETY *", cmbVariety));
        feedGrid.add(makeFieldRow("CUSTOM VARIETY", txtCustomVariety));
        feedGrid.add(makeFieldRow("PRICE PER UNIT *", txtFeedPrice));
        feedGrid.add(makeFieldRow("QUANTITY *", txtFeedQty));
        feedGrid.add(makeFieldRow("DATE (MM/DD/YYYY) *", txtFeedDate));
        feedGrid.add(previewSlot);

        JPanel feedActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        feedActions.setOpaque(false);

        JButton btnClearFeed = AppTheme.createButton("Clear Form", AppTheme.BTN_NEUTRAL);
        btnClearFeed.addActionListener(e -> clearFeedForm());

        btnAddFeed = AppTheme.createButton("+ Add Feed Record", AppTheme.getAccent());
        btnAddFeed.addActionListener(e -> saveFeedRecord());

        feedActions.add(btnClearFeed);
        feedActions.add(btnAddFeed);

        formCard.add(formTop, BorderLayout.NORTH);
        formCard.add(feedGrid, BorderLayout.CENTER);
        formCard.add(feedActions, BorderLayout.SOUTH);

        JPanel bottomSplit = new JPanel(new BorderLayout(12, 0));
        bottomSplit.setOpaque(false);

        JPanel tableCard = AppTheme.createCleanCard(new BorderLayout(0, 8));
        tableCard.setBorder(new EmptyBorder(14, 16, 16, 16));

        JPanel filterRow = new JPanel(new BorderLayout(8, 0));
        filterRow.setOpaque(false);
        filterRow.add(makeSectionLabel("Feed Records"), BorderLayout.WEST);

        JPanel filterRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterRight.setOpaque(false);

        cmbFilterBatch = new JComboBox<>(new String[]{"All Batches"});
        cmbFilterBatch.addActionListener(e -> refreshFeedsTable());
        themedCombos.add(cmbFilterBatch);

        txtFeedSearch = new PremiumTextField("");
        txtFeedSearch.setPreferredSize(new Dimension(150, AppTheme.FIELD_HEIGHT));
        txtFeedSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFeedFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFeedFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFeedFilter(); }
        });

        filterRight.add(makeMutedLabel("BATCH:"));
        filterRight.add(cmbFilterBatch);
        filterRight.add(makeMutedLabel("SEARCH:"));
        filterRight.add(txtFeedSearch);
        filterRow.add(filterRight, BorderLayout.EAST);

        feedsTableModel = new DefaultTableModel(
                new String[]{"Batch", "Feed Name", "Variety", "Price / Unit", "Qty", "Subtotal", "Date"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        feedsTable = new JTable(feedsTableModel);
        feedsSorter = new TableRowSorter<>(feedsTableModel);
        feedsTable.setRowSorter(feedsSorter);
        themedTables.add(feedsTable);

        tableCard.add(filterRow, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(feedsTable), BorderLayout.CENTER);

        JPanel summaryCard = AppTheme.createCleanCard(new BorderLayout(0, 8));
        summaryCard.setPreferredSize(new Dimension(310, 0));
        summaryCard.setBorder(new EmptyBorder(14, 16, 16, 16));
        summaryCard.add(makeSectionLabel("Variety & Stock Summary"), BorderLayout.NORTH);

        txtFeedsSummary = new JTextArea();
        txtFeedsSummary.setLineWrap(true);
        txtFeedsSummary.setWrapStyleWord(true);
        themedConsoles.add(txtFeedsSummary);
        summaryCard.add(new JScrollPane(txtFeedsSummary), BorderLayout.CENTER);

        bottomSplit.add(tableCard, BorderLayout.CENTER);
        bottomSplit.add(summaryCard, BorderLayout.EAST);

        page.add(formCard, BorderLayout.NORTH);
        page.add(bottomSplit, BorderLayout.CENTER);
        return page;
    }

    private void updateFeedLiveSubtotal() {
        try {
            double price = Double.parseDouble(txtFeedPrice.getText().trim());
            int qty = Integer.parseInt(txtFeedQty.getText().trim());
            if (price >= 0 && qty >= 0) {
                lblFeedLiveSubtotal.setText(String.format("%.2f", price * qty));
                return;
            }
        } catch (NumberFormatException ignored) {
        }
        lblFeedLiveSubtotal.setText("0.00");
    }

    private void applyFeedFilter() {
        if (feedsSorter == null) {
            return;
        }
        String q = txtFeedSearch.getText().trim().toLowerCase();
        feedsSorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                if (q.isEmpty()) {
                    return true;
                }
                String feed = String.valueOf(entry.getValue(1)).toLowerCase();
                String variety = String.valueOf(entry.getValue(2)).toLowerCase();
                String batch = String.valueOf(entry.getValue(0)).toLowerCase();
                return feed.contains(q) || variety.contains(q) || batch.contains(q);
            }
        });
    }

    private void saveFeedRecord() {
        txtFeedName.setInvalid(false);
        txtFeedPrice.setInvalid(false);
        txtFeedQty.setInvalid(false);
        txtFeedDate.setInvalid(false);
        try {
            Batch selected = (Batch) cmbAddFeedBatch.getSelectedItem();
            String chosenVariety = String.valueOf(cmbVariety.getSelectedItem());
            String finalVariety = "Custom".equals(chosenVariety)
                    ? txtCustomVariety.getText().trim()
                    : chosenVariety;

            FeedsInventory added = service.addFeed(
                    activeRaiser,
                    selected,
                    txtFeedName.getText().trim(),
                    finalVariety,
                    txtFeedPrice.getText().trim(),
                    txtFeedQty.getText().trim(),
                    txtFeedDate.getText().trim()
            );
            clearFeedForm();
            refreshAllViews();
            showToast("Added " + added.getFeeds() + " to " + added.getBatchName(), false);
            triggerConfirmAnimation("Added Feed: " + added.getFeeds() + " (" + added.getQuantity() + "u)", btnAddFeed);
            triggerDancingPig("New Feeds Added!", added.getFeeds() + " • " + added.getQuantity() + " units");
        } catch (InvalidInputException ex) {
            txtFeedName.setInvalid(true);
            txtFeedPrice.setInvalid(true);
            txtFeedQty.setInvalid(true);
            txtFeedDate.setInvalid(true);
            lblFeedFormFeedback.setText(ex.getMessage());
            lblFeedFormFeedback.setForeground(AppTheme.ERROR_RED);
            showToast(ex.getMessage(), true);
        }
    }

    private void clearFeedForm() {
        txtFeedName.setText("");
        cmbVariety.setSelectedIndex(0);
        txtCustomVariety.setText("");
        txtCustomVariety.setEnabled(false);
        txtFeedPrice.setText("");
        txtFeedQty.setText("");
        txtFeedDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
        lblFeedFormFeedback.setText("Select a batch and enter feed details.");
        lblFeedFormFeedback.setForeground(AppTheme.getTextMuted());
        updateFeedLiveSubtotal();
    }

    // ========================================================================
    // PAGE 4: FEED COMPUTATION
    // ========================================================================

    private JPanel buildComputePage() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBorder(new EmptyBorder(16, 20, 18, 20));
        themedPanels.add(page);

        JPanel topCard = AppTheme.createCleanCard(new BorderLayout(0, 10));
        topCard.setBorder(new EmptyBorder(14, 16, 16, 16));

        JPanel selectorRow = new JPanel(new BorderLayout(10, 0));
        selectorRow.setOpaque(false);

        JPanel leftSel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftSel.setOpaque(false);
        cmbComputeBatch = new JComboBox<>();
        cmbComputeBatch.addActionListener(e -> refreshComputeView());
        themedCombos.add(cmbComputeBatch);

        btnGoToBatchesFromCompute = AppTheme.createButton("+ Create Batch", AppTheme.getAccent());
        btnGoToBatchesFromCompute.addActionListener(e -> navigateTo(PAGE_BATCHES));

        leftSel.add(makeMutedLabel("BATCH:"));
        leftSel.add(cmbComputeBatch);
        leftSel.add(btnGoToBatchesFromCompute);

        lblComputeAlertBanner = new JLabel("Batch feed goal tracker");
        lblComputeAlertBanner.setFont(new Font("SansSerif", Font.BOLD, 12));
        themedLabels.add(lblComputeAlertBanner);

        selectorRow.add(leftSel, BorderLayout.WEST);
        selectorRow.add(lblComputeAlertBanner, BorderLayout.EAST);

        JPanel miniKpis = new JPanel(new GridLayout(1, 4, 12, 0));
        miniKpis.setOpaque(false);

        lblComputePigs = makeMiniStatCard(miniKpis, "Pig Heads", "0");
        lblComputePigCost = makeMiniStatCard(miniKpis, "Pig Stock Cost", "0.00");
        lblComputeFeedCost = makeMiniStatCard(miniKpis, "Feed Cost", "0.00");
        lblComputePerPig = makeMiniStatCard(miniKpis, "Total Cost / Pig", "0.00");

        JPanel barSection = new JPanel(new BorderLayout(0, 4));
        barSection.setOpaque(false);
        computeVarietyBar = new SegmentedVarietyBar();
        lblComputeVarietyLegend = makeMutedLabel("Variety mix: Pre-Starter • Starter • Grower • Finisher • Breeder");
        barSection.add(computeVarietyBar, BorderLayout.CENTER);
        barSection.add(lblComputeVarietyLegend, BorderLayout.SOUTH);

        topCard.add(selectorRow, BorderLayout.NORTH);
        topCard.add(miniKpis, BorderLayout.CENTER);
        topCard.add(barSection, BorderLayout.SOUTH);

        JPanel reportCard = AppTheme.createCleanCard(new BorderLayout(0, 8));
        reportCard.setBorder(new EmptyBorder(14, 16, 16, 16));
        reportCard.add(makeSectionLabel("Detailed Batch Cost & Feed Goal Computation"), BorderLayout.NORTH);

        txtComputeResult = new JTextArea();
        themedConsoles.add(txtComputeResult);
        reportCard.add(new JScrollPane(txtComputeResult), BorderLayout.CENTER);

        page.add(topCard, BorderLayout.NORTH);
        page.add(reportCard, BorderLayout.CENTER);
        return page;
    }

    private JLabel makeMiniStatCard(JPanel parent, String title, String initialVal) {
        JPanel box = new JPanel(new GridLayout(2, 1, 0, 2));
        box.setBackground(AppTheme.getSurfaceBg());
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.getBorderColor(), 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        JLabel t = makeMutedLabel(title);
        JLabel v = new JLabel(initialVal);
        v.setFont(new Font("SansSerif", Font.BOLD, 16));
        themedLabels.add(v);
        box.add(t);
        box.add(v);
        parent.add(box);
        return v;
    }

    // ========================================================================
    // PAGE 5: EXPENSES
    // ========================================================================

    private JPanel buildExpensesPage() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBorder(new EmptyBorder(16, 20, 18, 20));
        themedPanels.add(page);

        JPanel topCard = AppTheme.createCleanCard(new BorderLayout(0, 8));
        topCard.setBorder(new EmptyBorder(14, 16, 16, 16));

        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);
        topHeader.add(makeSectionLabel("Expense Breakdown"), BorderLayout.WEST);

        txtExpenseSearch = new PremiumTextField("");
        txtExpenseSearch.setPreferredSize(new Dimension(200, AppTheme.FIELD_HEIGHT));
        txtExpenseSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyExpenseFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyExpenseFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyExpenseFilter(); }
        });
        topHeader.add(txtExpenseSearch, BorderLayout.EAST);

        txtExpenseSummary = new JTextArea(5, 40);
        txtExpenseSummary.setLineWrap(true);
        txtExpenseSummary.setWrapStyleWord(true);
        themedConsoles.add(txtExpenseSummary);

        topCard.add(topHeader, BorderLayout.NORTH);
        topCard.add(new JScrollPane(txtExpenseSummary), BorderLayout.CENTER);

        JPanel tableCard = AppTheme.createCleanCard(new BorderLayout(0, 8));
        tableCard.setBorder(new EmptyBorder(14, 16, 16, 16));
        tableCard.add(makeSectionLabel("All Expense Items (Pig Stock & Feeds)"), BorderLayout.NORTH);

        expenseTableModel = new DefaultTableModel(
                new String[]{"Type", "Batch / Item", "Detail", "Qty", "Unit Price", "Amount"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable expenseTable = new JTable(expenseTableModel);
        expenseSorter = new TableRowSorter<>(expenseTableModel);
        expenseTable.setRowSorter(expenseSorter);
        themedTables.add(expenseTable);

        tableCard.add(new JScrollPane(expenseTable), BorderLayout.CENTER);

        page.add(topCard, BorderLayout.NORTH);
        page.add(tableCard, BorderLayout.CENTER);
        return page;
    }

    private void applyExpenseFilter() {
        if (expenseSorter == null) {
            return;
        }
        String q = txtExpenseSearch.getText().trim().toLowerCase();
        expenseSorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                if (q.isEmpty()) {
                    return true;
                }
                return String.valueOf(entry.getValue(0)).toLowerCase().contains(q)
                        || String.valueOf(entry.getValue(1)).toLowerCase().contains(q)
                        || String.valueOf(entry.getValue(2)).toLowerCase().contains(q);
            }
        });
    }

    // ========================================================================
    // PAGE 6: REPORTS & EXPORT
    // ========================================================================

    private JPanel buildReportsPage() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBorder(new EmptyBorder(16, 20, 18, 20));
        themedPanels.add(page);

        JPanel actionCard = AppTheme.createCleanCard(new BorderLayout(10, 0));
        actionCard.setBorder(new EmptyBorder(12, 16, 12, 16));
        actionCard.add(makeSectionLabel("Executive Report & CSV Export"), BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);

        JButton btnRefresh = AppTheme.createButton("Regenerate Report", AppTheme.BTN_NEUTRAL);
        btnRefresh.addActionListener(e -> refreshReportsView());

        JButton btnExportCsv = AppTheme.createButton("Export CSV", AppTheme.getAccent());
        btnExportCsv.addActionListener(e -> exportReportCsv());

        btns.add(btnRefresh);
        btns.add(btnExportCsv);
        actionCard.add(btns, BorderLayout.EAST);

        JPanel visualsRow = new JPanel(new GridLayout(1, 2, 14, 0));
        visualsRow.setOpaque(false);

        JPanel leftChartCard = AppTheme.createCleanCard(new BorderLayout(0, 6));
        leftChartCard.setBorder(new EmptyBorder(12, 14, 14, 14));
        leftChartCard.add(makeSectionLabel("Batch Cost Comparison"), BorderLayout.NORTH);
        reportBarChartPanel = new JPanel(new BorderLayout());
        reportBarChartPanel.setOpaque(false);
        leftChartCard.add(reportBarChartPanel, BorderLayout.CENTER);

        JPanel rightShareCard = AppTheme.createCleanCard(new GridLayout(6, 1, 0, 4));
        rightShareCard.setBorder(new EmptyBorder(12, 14, 14, 14));

        rightShareLabel1 = makeMutedLabel("Pig Stock Share of Expenses");
        barPigShare = new AnimatedProgressBar(0, 100);

        rightShareLabel2 = makeMutedLabel("Feed Stock Share of Expenses");
        barFeedShare = new AnimatedProgressBar(0, 100);

        rightShareLabel3 = makeMutedLabel("Feed Units per Pig Ratio");
        barUnitsVsPigs = new AnimatedProgressBar(0, 100);

        rightShareCard.add(rightShareLabel1);
        rightShareCard.add(barPigShare);
        rightShareCard.add(rightShareLabel2);
        rightShareCard.add(barFeedShare);
        rightShareCard.add(rightShareLabel3);
        rightShareCard.add(barUnitsVsPigs);

        visualsRow.add(leftChartCard);
        visualsRow.add(rightShareCard);

        JPanel textCard = AppTheme.createCleanCard(new BorderLayout(0, 6));
        textCard.setBorder(new EmptyBorder(12, 14, 14, 14));
        textCard.add(makeSectionLabel("Formatted Farm Summary"), BorderLayout.NORTH);

        txtReportArea = new JTextArea();
        themedConsoles.add(txtReportArea);
        textCard.add(new JScrollPane(txtReportArea), BorderLayout.CENTER);

        JPanel upperSection = new JPanel(new BorderLayout(0, 12));
        upperSection.setOpaque(false);
        upperSection.add(actionCard, BorderLayout.NORTH);
        upperSection.add(visualsRow, BorderLayout.CENTER);

        page.add(upperSection, BorderLayout.NORTH);
        page.add(textCard, BorderLayout.CENTER);
        return page;
    }

    private void exportReportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("piggery-pro-report.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                service.exportReportCsv(activeRaiser, chooser.getSelectedFile());
                showToast("Exported CSV report successfully", false);
            } catch (IOException ex) {
                showToast("Export failed: " + ex.getMessage(), true);
            }
        }
    }

    // ========================================================================
    // PAGE 7: USER ACCOUNTS
    // ========================================================================

    private JPanel buildUsersPage() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBorder(new EmptyBorder(16, 20, 18, 20));
        themedPanels.add(page);

        JPanel infoCard = AppTheme.createCleanCard(new BorderLayout());
        infoCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        infoCard.add(makeSectionLabel("Active Session Profile"), BorderLayout.NORTH);

        lblCurrentUserDetails = makeMutedLabel("Signed in operator details");
        infoCard.add(lblCurrentUserDetails, BorderLayout.CENTER);

        JPanel listCard = AppTheme.createCleanCard(new BorderLayout(0, 8));
        listCard.setBorder(new EmptyBorder(14, 16, 16, 16));
        listCard.add(makeSectionLabel("Registered Hog Raisers"), BorderLayout.NORTH);

        usersTableModel = new DefaultTableModel(new String[]{"Full Name", "Username", "Role", "Admin"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable usersTable = new JTable(usersTableModel);
        themedTables.add(usersTable);
        listCard.add(new JScrollPane(usersTable), BorderLayout.CENTER);

        page.add(infoCard, BorderLayout.NORTH);
        page.add(listCard, BorderLayout.CENTER);
        return page;
    }

    // ========================================================================
    // PAGE 8: ACTIVITY HISTORY
    // ========================================================================

    private JPanel buildHistoryPage() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBorder(new EmptyBorder(16, 20, 18, 20));
        themedPanels.add(page);

        JPanel card = AppTheme.createCleanCard(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(14, 16, 16, 16));
        card.add(makeSectionLabel("Account Activity Log"), BorderLayout.NORTH);

        txtHistoryArea = new JTextArea();
        themedConsoles.add(txtHistoryArea);
        card.add(new JScrollPane(txtHistoryArea), BorderLayout.CENTER);

        page.add(card, BorderLayout.CENTER);
        return page;
    }

    // ========================================================================
    // REFRESH & DATA SYNCHRONIZATION
    // ========================================================================

    private void refreshUserHeader() {
        if (activeRaiser == null) {
            return;
        }
        lblSidebarUser.setText(activeRaiser.getName());
        lblSidebarRole.setText(activeRaiser.getRole());
        lblTopProfileName.setText(activeRaiser.getName());
        lblTopProfileRole.setText(activeRaiser.getRole());
        topAvatarBadge.setNameText(activeRaiser.getName());

        SidebarNavButton usersBtn = navButtons.get(PAGE_USERS);
        if (usersBtn != null) {
            usersBtn.setVisible(activeRaiser.isAdminPrivileges());
        }
    }

    private void refreshAllViews() {
        if (activeRaiser == null) {
            return;
        }
        refreshUserHeader();
        refreshDashboardView();
        refreshBatchesView();
        refreshFeedsComboBoxes();
        refreshFeedsTable();
        refreshComputeComboBox();
        refreshComputeView();
        refreshExpensesView();
        refreshReportsView();
        refreshUsersView();
        refreshHistoryView();
    }

    private void refreshDashboardView() {
        List<Batch> userBatches = service.getBatchesForUser(activeRaiser);
        List<FeedsInventory> userFeeds = service.getFeedsForUser(activeRaiser, "All Batches");

        int pigs = service.getTotalPigs(activeRaiser);
        int batchesCount = userBatches.size();
        int feedUnits = service.getTotalFeedUnits(activeRaiser);
        double totalExp = service.getTotalExpenses(activeRaiser);

        cardPigs.animateTo(pigs, false, "");
        cardBatches.animateTo(batchesCount, false, "");
        cardFeedUnits.animateTo(feedUnits, false, "");
        cardTotalExpense.animateTo(totalExp, true, "");

        double avgPerPig = pigs > 0 ? totalExp / pigs : 0.0;
        lblHighlightMetric.setText(String.format("Avg Cost / Pig: %.2f", avgPerPig));

        int goalTarget = Math.max(1, pigs * 4);
        int pct = (int) Math.min(100, Math.round((feedUnits / (double) goalTarget) * 100.0));
        ringGaugePanel.setProgress(pct, "Feed Stock Goal");

        double[] trend = new double[Math.max(2, userBatches.size())];
        double running = 0.0;
        if (userBatches.isEmpty()) {
            trend[0] = 0.0;
            trend[1] = 0.0;
        } else {
            for (int i = 0; i < userBatches.size(); i++) {
                running += userBatches.get(i).getTotalPigCost();
                trend[i] = running;
            }
        }
        expenseTrendPanel.setSeries(trend);

        List<String> names = new ArrayList<>();
        List<Double> costs = new ArrayList<>();
        for (Batch b : userBatches) {
            names.add(b.getBatchName());
            costs.add(b.getTotalPigCost());
        }
        batchColumnChartPanel.setBars(names, costs);

        recentBatchesModel.setRowCount(0);
        int bStart = Math.max(0, userBatches.size() - 5);
        for (int i = userBatches.size() - 1; i >= bStart; i--) {
            Batch b = userBatches.get(i);
            recentBatchesModel.addRow(new Object[]{
                    b.getBatchName(), b.getPigCount(), String.format("%.2f", b.getTotalPigCost()), b.getStatus()
            });
        }

        recentFeedsModel.setRowCount(0);
        int fStart = Math.max(0, userFeeds.size() - 5);
        for (int i = userFeeds.size() - 1; i >= fStart; i--) {
            FeedsInventory f = userFeeds.get(i);
            recentFeedsModel.addRow(new Object[]{
                    f.getBatchName(), f.getFeeds(), f.getVariety(), f.getQuantity(), String.format("%.2f", f.getSubtotal())
            });
        }

        List<String> alerts = service.getLowStockAlerts(activeRaiser);
        StringBuilder notif = new StringBuilder();
        if (alerts.isEmpty()) {
            notif.append("All recorded feed stocks are above the low-stock threshold (")
                 .append(FarmService.LOW_STOCK_THRESHOLD).append(" units).\n\n");
        } else {
            notif.append("STOCK ALERTS:\n");
            for (String a : alerts) {
                notif.append("  • ").append(a).append("\n");
            }
            notif.append("\n");
        }
        notif.append("RECENT ACTIVITY:\n");
        List<String> act = service.getAccountHistory(activeRaiser);
        int aStart = Math.max(0, act.size() - 5);
        for (int i = act.size() - 1; i >= aStart; i--) {
            notif.append("  • ").append(act.get(i)).append("\n");
        }
        txtDashboardNotifications.setText(notif.toString());
    }

    private void refreshBatchesView() {
        batchTableModel.setRowCount(0);
        for (Batch b : service.getBatchesForUser(activeRaiser)) {
            batchTableModel.addRow(new Object[]{
                    b.getBatchName(),
                    b.getPigCount(),
                    String.format("%.2f", b.getPigPrice()),
                    String.format("%.2f", b.getTotalPigCost()),
                    b.getFinancer(),
                    b.getStatus()
            });
        }
        applyBatchFilter();
    }

    private void refreshFeedsComboBoxes() {
        Batch previouslySelected = (Batch) cmbAddFeedBatch.getSelectedItem();
        String prevFilter = cmbFilterBatch.getSelectedItem() != null
                ? String.valueOf(cmbFilterBatch.getSelectedItem())
                : "All Batches";

        cmbAddFeedBatch.removeAllItems();
        cmbFilterBatch.removeAllItems();
        cmbFilterBatch.addItem("All Batches");

        List<Batch> userBatches = service.getBatchesForUser(activeRaiser);
        for (Batch b : userBatches) {
            cmbAddFeedBatch.addItem(b);
            cmbFilterBatch.addItem(b.getBatchName());
        }

        if (previouslySelected != null) {
            for (int i = 0; i < cmbAddFeedBatch.getItemCount(); i++) {
                if (cmbAddFeedBatch.getItemAt(i).getBatchName().equalsIgnoreCase(previouslySelected.getBatchName())) {
                    cmbAddFeedBatch.setSelectedIndex(i);
                    break;
                }
            }
        }
        cmbFilterBatch.setSelectedItem(prevFilter);
    }

    private void refreshFeedsTable() {
        String filter = cmbFilterBatch.getSelectedItem() != null
                ? String.valueOf(cmbFilterBatch.getSelectedItem())
                : "All Batches";
        List<FeedsInventory> rows = service.getFeedsForUser(activeRaiser, filter);

        feedsTableModel.setRowCount(0);
        Map<String, Integer> varietyCounts = new LinkedHashMap<>();
        Map<String, Double> varietyTotals = new LinkedHashMap<>();
        for (String v : FeedsInventory.STANDARD_VARIETIES) {
            varietyCounts.put(v, 0);
            varietyTotals.put(v, 0.0);
        }

        int totalUnits = 0;
        double totalCost = 0.0;
        for (FeedsInventory f : rows) {
            feedsTableModel.addRow(new Object[]{
                    f.getBatchName(),
                    f.getFeeds(),
                    f.getVariety(),
                    String.format("%.2f", f.getPrice()),
                    f.getQuantity(),
                    String.format("%.2f", f.getSubtotal()),
                    f.getFormattedDate()
            });
            totalUnits += f.getQuantity();
            totalCost += f.getSubtotal();
            varietyCounts.put(f.getVariety(), varietyCounts.getOrDefault(f.getVariety(), 0) + f.getQuantity());
            varietyTotals.put(f.getVariety(), varietyTotals.getOrDefault(f.getVariety(), 0.0) + f.getSubtotal());
        }

        applyFeedFilter();

        StringBuilder sb = new StringBuilder();
        sb.append("Filter Scope : ").append(filter).append("\n");
        sb.append("Total Units  : ").append(totalUnits).append("\n");
        sb.append(String.format("Total Cost   : %.2f%n", totalCost));
        sb.append("------------------------------\n");
        for (Map.Entry<String, Integer> e : varietyCounts.entrySet()) {
            sb.append(String.format("%-12s : %3d u | %8.2f%n",
                    e.getKey(), e.getValue(), varietyTotals.getOrDefault(e.getKey(), 0.0)));
        }
        txtFeedsSummary.setText(sb.toString());
    }

    private void refreshComputeComboBox() {
        Batch prev = (Batch) cmbComputeBatch.getSelectedItem();
        cmbComputeBatch.removeAllItems();
        List<Batch> list = service.getBatchesForUser(activeRaiser);
        for (Batch b : list) {
            cmbComputeBatch.addItem(b);
        }
        if (prev != null) {
            for (int i = 0; i < cmbComputeBatch.getItemCount(); i++) {
                if (cmbComputeBatch.getItemAt(i).getBatchName().equalsIgnoreCase(prev.getBatchName())) {
                    cmbComputeBatch.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void refreshComputeView() {
        Batch selected = (Batch) cmbComputeBatch.getSelectedItem();
        if (selected == null) {
            lblComputePigs.setText("0");
            lblComputePigCost.setText("0.00");
            lblComputeFeedCost.setText("0.00");
            lblComputePerPig.setText("0.00");
            lblComputeAlertBanner.setText("No batches available — create a batch first.");
            computeVarietyBar.setCounts(new ArrayList<>());
            txtComputeResult.setText("No batch available for your account.");
            return;
        }

        Map<String, Integer> vUnits = service.getVarietyUnitsForBatch(selected);
        Map<String, Double> vCosts = service.getVarietyCostsForBatch(selected);

        double feedCost = 0.0;
        for (double c : vCosts.values()) {
            feedCost += c;
        }
        double totalExp = selected.getTotalPigCost() + feedCost;
        double perPig = selected.getPigCount() > 0 ? totalExp / selected.getPigCount() : 0.0;

        lblComputePigs.setText(String.valueOf(selected.getPigCount()));
        lblComputePigCost.setText(String.format("%.2f", selected.getTotalPigCost()));
        lblComputeFeedCost.setText(String.format("%.2f", feedCost));
        lblComputePerPig.setText(String.format("%.2f", perPig));

        int starterGoal = selected.getPigCount();
        int starterUsed = vUnits.getOrDefault("Starter", 0);
        lblComputeAlertBanner.setText(String.format("Starter goal: %d / %d units", starterUsed, starterGoal));

        computeVarietyBar.setCounts(new ArrayList<>(vUnits.values()));
        txtComputeResult.setText(service.computeBatchReport(selected));
    }

    private void refreshExpensesView() {
        double pigCost = service.getTotalPigCost(activeRaiser);
        double feedCost = service.getTotalFeedCost(activeRaiser);
        double totalExp = service.getTotalExpenses(activeRaiser);
        int pigs = service.getTotalPigs(activeRaiser);

        txtExpenseSummary.setText(String.format(
                "Pig Stock Cost : %.2f   |   Feed Stock Cost : %.2f   |   Total Expenses : %.2f%nAvg Cost / Pig : %.2f   |   Total Pig Heads : %d",
                pigCost, feedCost, totalExp, pigs > 0 ? totalExp / pigs : 0.0, pigs
        ));

        expenseTableModel.setRowCount(0);
        for (Batch b : service.getBatchesForUser(activeRaiser)) {
            expenseTableModel.addRow(new Object[]{
                    "Pig Stock", b.getBatchName(), "Financer: " + b.getFinancer(),
                    b.getPigCount(), String.format("%.2f", b.getPigPrice()), String.format("%.2f", b.getTotalPigCost())
            });
        }
        for (FeedsInventory f : service.getFeedsForUser(activeRaiser, "All Batches")) {
            expenseTableModel.addRow(new Object[]{
                    "Feeds", f.getBatchName(), f.getFeeds() + " (" + f.getVariety() + ")",
                    f.getQuantity(), String.format("%.2f", f.getPrice()), String.format("%.2f", f.getSubtotal())
            });
        }
        applyExpenseFilter();
    }

    private void refreshReportsView() {
        txtReportArea.setText(service.buildFullFarmReport(activeRaiser));

        List<Batch> userBatches = service.getBatchesForUser(activeRaiser);
        List<String> names = new ArrayList<>();
        List<Double> costs = new ArrayList<>();
        for (Batch b : userBatches) {
            names.add(b.getBatchName());
            costs.add(b.getTotalPigCost());
        }
        BatchColumnChartPanel chart = new BatchColumnChartPanel();
        chart.setBars(names, costs);
        reportBarChartPanel.removeAll();
        reportBarChartPanel.add(chart, BorderLayout.CENTER);
        reportBarChartPanel.revalidate();
        reportBarChartPanel.repaint();

        double pigCost = service.getTotalPigCost(activeRaiser);
        double feedCost = service.getTotalFeedCost(activeRaiser);
        double total = Math.max(0.01, pigCost + feedCost);

        int pigPct = (int) Math.round((pigCost / total) * 100);
        int feedPct = (int) Math.round((feedCost / total) * 100);
        int pigs = Math.max(1, service.getTotalPigs(activeRaiser));
        int units = service.getTotalFeedUnits(activeRaiser);
        int ratioPct = Math.min(100, (int) Math.round((units / (double) (pigs * 5)) * 100));

        rightShareLabel1.setText(String.format("Pig Stock Share: %d%% (%.2f)", pigPct, pigCost));
        barPigShare.animateValue(pigPct);

        rightShareLabel2.setText(String.format("Feed Stock Share: %d%% (%.2f)", feedPct, feedCost));
        barFeedShare.animateValue(feedPct);

        rightShareLabel3.setText(String.format("Feed Supply vs 5u/Pig Benchmark: %d%% (%d u)", ratioPct, units));
        barUnitsVsPigs.animateValue(ratioPct);
    }

    private void refreshUsersView() {
        if (activeRaiser != null) {
            lblCurrentUserDetails.setText(activeRaiser.summaryText() + "  (@" + activeRaiser.getUsername() + ")");
        }
        usersTableModel.setRowCount(0);
        for (HogRaiser acc : accounts) {
            usersTableModel.addRow(new Object[]{
                    acc.getName(), acc.getUsername(), acc.getRole(), acc.isAdminPrivileges() ? "Yes" : "No"
            });
        }
    }

    private void refreshHistoryView() {
        List<String> items = service.getAccountHistory(activeRaiser);
        StringBuilder sb = new StringBuilder();
        if (items.isEmpty()) {
            sb.append("No activity recorded for this account yet.");
        } else {
            for (int i = items.size() - 1; i >= 0; i--) {
                sb.append(items.get(i)).append("\n");
            }
        }
        txtHistoryArea.setText(sb.toString());
    }
}

// ============================================================================
// 5. APPLICATION ENTRY POINT
// ============================================================================

public class PiggeryProApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ArrayList<HogRaiser> accounts = new ArrayList<>();
            ArrayList<Batch> batches = new ArrayList<>();
            ArrayList<FeedsInventory> inventory = new ArrayList<>();
            ArrayList<String> history = new ArrayList<>();

            HogRaiser admin = new HogRaiser("System Admin", "admin", "1234", "Farm Administrator", true);
            HogRaiser raiser = new HogRaiser("Sample Hog Raiser", "raiser", "1234", "Hog Raiser", false);
            accounts.add(admin);
            accounts.add(raiser);

            LocalDate today = LocalDate.now();
            Batch b1 = new Batch("Batch A", 12, 2800.0, "Self-Financed", "admin", "Growing");
            Batch b2 = new Batch("Batch B", 8, 2950.0, "Co-op Partner", "admin", "Active");
            batches.add(b1);
            batches.add(b2);

            inventory.add(new FeedsInventory("Batch A", "Super Starter", "Starter", 1350.0, 12, today.minusDays(5)));
            inventory.add(new FeedsInventory("Batch A", "Prime Grower", "Grower", 1280.0, 18, today.minusDays(2)));
            inventory.add(new FeedsInventory("Batch B", "Pre-Start Plus", "Pre-Starter", 1420.0, 4, today));

            history.add("[" + today.format(DateTimeFormatter.ofPattern("MM/dd/yyyy")) + "] Seeded sample batches and feeds | By: System Admin");

            PiggeryGuiFrame frame = new PiggeryGuiFrame(accounts, batches, inventory, history, null);
            frame.setVisible(true);
        });
    }
}
