import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

// Item Model Class
class Item implements Postable, Pricable, Serializable {
    private String id;
    private String title;
    private String category;
    private String description;
    private double price;
    private String contact;
    private String date;
    private int durationDays;
    private boolean isSold;
    
    // Poster Details
    private String posterName;
    private String posterIntake;
    private String posterSec;

    public Item(String id, String title, String category, String description, double price, String contact, String date, int durationDays, String posterName, String posterIntake, String posterSec) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.description = description;
        this.price = price;
        this.contact = contact;
        this.date = date;
        this.durationDays = durationDays;
        this.posterName = posterName;
        this.posterIntake = posterIntake;
        this.posterSec = posterSec;
        this.isSold = false;
    }

    @Override public String getId() { return id; }
    @Override public String getCategory() { return category; }
    @Override public String getContact() { return contact; }
    @Override public String getDisplayTitle() { return isSold ? "[SOLD] " + title : title; }
    @Override public String getDetails() { return description; }
    @Override public double getPrice() { return price; }
    @Override public boolean hasPrice() { return price > 0; }
    @Override public String getDate() { return date; }
    public int getDurationDays() { return durationDays; }

    @Override public boolean isSold() { return isSold; }
    @Override public void setSold(boolean sold) { this.isSold = sold; }

    @Override 
    public String getPosterDetails() { 
        if (posterName == null || posterName.isEmpty()) return "Admin";
        return posterName + " (Int: " + posterIntake + ", Sec: " + posterSec + ")"; 
    }
}

// Backend Data Manager Class
class DataManager implements ItemManager<Item> {
    private final List<Item> itemList;
    private final ReentrantLock lock;

    public DataManager() {
        this.itemList = Collections.synchronizedList(new ArrayList<>());
        this.lock = new ReentrantLock();
        seedData();
    }

    private void seedData() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        itemList.add(new Item("1", "Data Structures Book", "Book Marketplace", "Edition 3 - Good condition", 250, "01700000001", today, 0, "Rahim", "48", "2"));
        itemList.add(new Item("2", "Algorithms Lecture Notes", "Notes Marketplace", "Handwritten CS Notes", 50, "01700000002", today, 0, "Karim", "49", "1"));
        itemList.add(new Item("3", "Scientific Calculator", "Exchange System", "Will swap Casio fx-991EX for Java book", 0, "01700000003", today, 0, "Sadiya", "50", "3"));
        itemList.add(new Item("4", "Lab Coat Size L", "Rent System", "৳20 per day", 20, "01700000004", today, 7, "Tanvir", "47", "1"));
        itemList.add(new Item("5", "Python Tutoring", "Student Services", "৳1500/month", 1500, "01700000005", today, 0, "Nayeem", "46", "2"));
        itemList.add(new Item("6", "Midterm Exam Schedule", "Notice Board", "Check student portal for dates", 0, "Admin", today, 0, "System Admin", "N/A", "N/A"));
        itemList.add(new Item("7", "Lost Black Wallet", "Lost & Found", "Contains Student ID Card", 0, "01700000007", today, 0, "Fahim", "48", "4"));
    }

    @Override
    public void addItem(Item item) throws StudoraException {
        lock.lock();
        try {
            if (item.getDisplayTitle() == null || item.getDisplayTitle().trim().isEmpty()) {
                throw new StudoraException("Title/Name cannot be empty!");
            }
            if (item.getContact() == null || item.getContact().trim().isEmpty()) {
                throw new StudoraException("Contact information is required!");
            }
            itemList.add(item);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void markAsSold(String id) {
        lock.lock();
        try {
            for (Item item : itemList) {
                if (item.getId().equals(id)) {
                    item.setSold(true);
                    break;
                }
            }
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<Item> getItemsByCategory(String category) {
        lock.lock();
        try {
            List<Item> filtered = new ArrayList<>();
            for (Item item : itemList) {
                if (item.getCategory().equalsIgnoreCase(category)) {
                    filtered.add(item);
                }
            }
            return filtered;
        } finally {
            lock.unlock();
        }
    }

    @Override public List<Item> getAllItems() { return new ArrayList<>(itemList); }

    @Override
    public List<Item> searchByKeyword(String keyword) {
        lock.lock();
        try {
            List<Item> results = new ArrayList<>();
            for (Item item : itemList) {
                if (item.getDisplayTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                    item.getDetails().toLowerCase().contains(keyword.toLowerCase())) {
                    results.add(item);
                }
            }
            return results;
        } finally {
            lock.unlock();
        }
    }
}