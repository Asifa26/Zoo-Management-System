 import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.regex.Pattern;

// ==================== MODEL CLASSES ====================
abstract class Animal {
    private String id;
    private String name;
    private String species;
    private int age;
    private String diet;
    private int dailyFoodKg;
    private String enclosureId;
    private String customSound;

    public Animal(String id, String name, String species, int age, String diet, int dailyFoodKg, String enclosureId, String customSound) {
        this.id = id;
        this.name = name;
        this.species = species;
        this.age = age;
        this.diet = diet;
        this.dailyFoodKg = dailyFoodKg;
        this.enclosureId = enclosureId;
        this.customSound = customSound;
    }

    public abstract String defaultSound();

    public String makeSound() {
        return (customSound != null && !customSound.isEmpty()) ? customSound : defaultSound();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSpecies() { return species; }
    public int getAge() { return age; }
    public String getDiet() { return diet; }
    public int getDailyFoodKg() { return dailyFoodKg; }
    public String getEnclosureId() { return enclosureId; }
    public String getCustomSound() { return customSound; }

    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setEnclosureId(String enclosureId) { this.enclosureId = enclosureId; }

    public String toCSV() {
        return getClass().getSimpleName() + "," + id + "," + CsvUtil.clean(name) + "," + CsvUtil.clean(species) + ","
                + age + "," + diet + "," + dailyFoodKg + "," + enclosureId + "," + CsvUtil.clean(customSound);
    }

    @Override
    public String toString() {
        return "[" + id + "] " + name + " (" + species + " / " + getClass().getSimpleName() + ") | Age: " + age
                + " | Diet: " + diet + " (" + dailyFoodKg + "kg/day) | Enclosure: " + enclosureId;
    }
}

class Mammal extends Animal {
    public Mammal(String id, String name, String species, int age, String diet, int dailyFoodKg, String enclosureId, String customSound) {
        super(id, name, species, age, diet, dailyFoodKg, enclosureId, customSound);
    }
    @Override public String defaultSound() { return "Roar / Growl!"; }
}

class Bird extends Animal {
    public Bird(String id, String name, String species, int age, String diet, int dailyFoodKg, String enclosureId, String customSound) {
        super(id, name, species, age, diet, dailyFoodKg, enclosureId, customSound);
    }
    @Override public String defaultSound() { return "Chirp / Squawk!"; }
}

class Reptile extends Animal {
    public Reptile(String id, String name, String species, int age, String diet, int dailyFoodKg, String enclosureId, String customSound) {
        super(id, name, species, age, diet, dailyFoodKg, enclosureId, customSound);
    }
    @Override public String defaultSound() { return "Hiss!"; }
}

abstract class Person {
    private String id;
    private String name;

    public Person(String id, String name) {
        this.id = id;
        this.name = name;
    }
    public String getId() { return id; }
    public String getName() { return name; }
}

class Zookeeper extends Person {
    private String role;
    private String verificationDoc;

    public Zookeeper(String id, String name, String role, String verificationDoc) {
        super(id, name);
        this.role = role;
        this.verificationDoc = verificationDoc;
    }

    public String getRole() { return role; }
    public String getVerificationDoc() { return verificationDoc; }

    public String toCSV() {
        return getId() + "," + CsvUtil.clean(getName()) + "," + role + "," + verificationDoc;
    }

    @Override
    public String toString() {
        return "[" + getId() + "] " + getName() + " (" + role + ") | Verified ID: " + verificationDoc;
    }
}

class Enclosure {
    private String id;
    private String name;
    private int capacity;
    private String assignedStaffId;

    public Enclosure(String id, String name, int capacity) {
        this(id, name, capacity, "None");
    }

    public Enclosure(String id, String name, int capacity, String assignedStaffId) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.assignedStaffId = assignedStaffId;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getCapacity() { return capacity; }
    public String getAssignedStaffId() { return assignedStaffId; }

    public void setName(String name) { this.name = name; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public void assignStaff(String staffId) { this.assignedStaffId = staffId; }

    public String toCSV() {
        return id + "," + CsvUtil.clean(name) + "," + capacity + "," + assignedStaffId;
    }

    public class EnvironmentStatus {
        public String getStatus() { return "Clean & Optimal Temp"; }
    }

    @Override
    public String toString() {
        EnvironmentStatus env = new EnvironmentStatus();
        return "[" + id + "] " + name + " | Capacity: " + capacity + " | Staff: " + assignedStaffId + " | Env: " + env.getStatus();
    }
}

class FeedingSchedule {
    private String date;
    private String time;
    private String animalId;
    private String food;
    private int quantityKg;

    public FeedingSchedule(String date, String time, String animalId, String food, int quantityKg) {
        this.date = date;
        this.time = time;
        this.animalId = animalId;
        this.food = food;
        this.quantityKg = quantityKg;
    }

    public String getAnimalId() { return animalId; }

    public String toCSV() {
        return date + "," + time + "," + animalId + "," + food + "," + quantityKg;
    }

    @Override
    public String toString() {
        return "Date: " + date + " " + time + " | Animal: " + animalId + " | Food: " + food + " (" + quantityKg + "kg)";
    }
}

// ==================== UTIL CLASSES ====================
class InvalidInputException extends Exception {
    public InvalidInputException(String message) { super(message); }
}

class CsvUtil {
    public static String clean(String input) {
        if (input == null) return "";
        return input.replace(",", ";").trim();
    }
}

class PasswordUtil {
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            return password;
        }
    }
}

class Validator {
    // Fixed regex: grouped properly so ^ and $ apply to all alternatives
    private static final Pattern NID_PATTERN = Pattern.compile("^(?:\\d{10}|\\d{13}|\\d{17})$");
    private static final Pattern PASSPORT_PATTERN = Pattern.compile("^[A-Za-z]{1,2}\\d{6,8}$");

    public static void validateString(String input, String fieldName) throws InvalidInputException {
        if (input == null || input.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " cannot be empty!");
        }
    }

    public static void validatePositive(int num, String fieldName) throws InvalidInputException {
        if (num <= 0) {
            throw new InvalidInputException(fieldName + " must be greater than 0!");
        }
    }

    public static void validateNonNegative(int num, String fieldName) throws InvalidInputException {
        if (num < 0) {
            throw new InvalidInputException(fieldName + " cannot be negative!");
        }
    }

    public static String validateRole(String role) throws InvalidInputException {
        if (role.equalsIgnoreCase("Keeper")) return "Keeper";
        if (role.equalsIgnoreCase("Vet")) return "Vet";
        throw new InvalidInputException("Role must be either 'Keeper' or 'Vet'!");
    }

    public static void validateVerificationDoc(String doc) throws InvalidInputException {
        if (!NID_PATTERN.matcher(doc).matches() && !PASSPORT_PATTERN.matcher(doc).matches()) {
            throw new InvalidInputException("Invalid NID (10, 13, or 17 digits) or Passport (e.g. A1234567 / AB123456)!");
        }
    }

    public static String validateDiet(String diet) throws InvalidInputException {
        if (diet.equalsIgnoreCase("Meat")) return "Meat";
        if (diet.equalsIgnoreCase("Fruits")) return "Fruits";
        if (diet.equalsIgnoreCase("Seeds")) return "Seeds";
        if (diet.equalsIgnoreCase("Plants")) return "Plants";
        throw new InvalidInputException("Diet must be 'Meat', 'Fruits', 'Seeds', or 'Plants'!");
    }

    public static LocalDate validateDate(String dateStr) throws InvalidInputException {
        try {
            return LocalDate.parse(dateStr);
        } catch (Exception e) {
            throw new InvalidInputException("Invalid date format! Use YYYY-MM-DD.");
        }
    }
}

class IdGenerator {
    private static final String COUNTER_FILE = "id_counters.csv";
    private static int animalCounter = 100;
    private static int staffCounter = 100;

    static {
        loadCounters();
    }

    private static void loadCounters() {
        for (String line : FileHandler.loadLines(COUNTER_FILE)) {
            try {
                String[] p = line.split(",");
                if (p.length == 2) {
                    if (p[0].equalsIgnoreCase("ANM")) animalCounter = Math.max(animalCounter, Integer.parseInt(p[1].trim()));
                    if (p[0].equalsIgnoreCase("STF")) staffCounter = Math.max(staffCounter, Integer.parseInt(p[1].trim()));
                }
            } catch (Exception ignored) {}
        }
    }

    private static synchronized void saveCounters() {
        ArrayList<String> lines = new ArrayList<>();
        lines.add("ANM," + animalCounter);
        lines.add("STF," + staffCounter);
        FileHandler.saveLines(COUNTER_FILE, lines);
    }

    public static void syncFromId(String id) {
        try {
            String[] parts = id.split("-");
            if (parts.length == 2) {
                int num = Integer.parseInt(parts[1]);
                if (parts[0].equalsIgnoreCase("ANM") && num > animalCounter) animalCounter = num;
                if (parts[0].equalsIgnoreCase("STF") && num > staffCounter) staffCounter = num;
                saveCounters();
            }
        } catch (NumberFormatException ignored) {}
    }

    public static synchronized String generate(String prefix) {
        String id;
        if (prefix.equalsIgnoreCase("ANM")) {
            id = "ANM-" + (++animalCounter);
        } else {
            id = "STF-" + (++staffCounter);
        }
        saveCounters();
        return id;
    }
}

class InputReader {
    private static final Scanner scanner = new Scanner(System.in);

    public static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public static int readInt(String prompt) throws InvalidInputException {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Invalid number format!");
        }
    }
}

class FileHandler {
    public static synchronized void saveLines(String fileName, ArrayList<String> lines) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("File Save Error (" + fileName + "): " + e.getMessage());
        }
    }

    public static synchronized ArrayList<String> loadLines(String fileName) {
        ArrayList<String> lines = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists()) return lines;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) lines.add(line);
            }
        } catch (IOException e) {
            System.out.println("File Load Error (" + fileName + "): " + e.getMessage());
        }
        return lines;
    }

    public static synchronized void createBackupSnapshot(String[] files) {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path backupDir = Paths.get("backup", timestamp);
            Files.createDirectories(backupDir);
            for (String f : files) {
                Path src = Paths.get(f);
                if (Files.exists(src)) {
                    Files.copy(src, backupDir.resolve(f), StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException ignored) {}
    }
}

// ==================== SERVICE CLASSES ====================
class AuthService {
    private static final String USER_FILE = "users.csv";
    // lowercase username -> [hashedPassword, role, staffId]
    private HashMap<String, String[]> users = new HashMap<>();
    private String currentUsername = "";
    private String currentRole = "";

    public AuthService() {
        loadUsers();
        if (users.isEmpty()) {
            
            users.put("admin", new String[]{PasswordUtil.hashPassword("admin123"), "Admin", "ADMIN"});
            saveUsers();
        }
    }

    private void loadUsers() {
        for (String line : FileHandler.loadLines(USER_FILE)) {
            try {
                String[] p = line.split(",");
                if (p.length >= 4) {
                    users.put(p[0].trim().toLowerCase(), new String[]{p[1].trim(), p[2].trim(), p[3].trim()});
                }
            } catch (Exception ignored) {}
        }
    }

    public synchronized void saveUsers() {
        ArrayList<String> lines = new ArrayList<>();
        for (var entry : users.entrySet()) {
            String[] d = entry.getValue();
            lines.add(entry.getKey() + "," + d[0] + "," + d[1] + "," + d[2]);
        }
        FileHandler.saveLines(USER_FILE, lines);
    }

    public boolean registerStaff(String username, String password, String role, String staffId) {
        String key = username.toLowerCase();
        if (users.containsKey(key)) {
            System.out.println("Username already exists!");
            return false;
        }
        users.put(key, new String[]{PasswordUtil.hashPassword(password), role, staffId.toUpperCase()});
        saveUsers();
        System.out.println("Registration successful (" + role + ")! You can now log in.");
        return true;
    }

    public boolean login(String username, String password) {
        String key = username.toLowerCase();
        String hashed = PasswordUtil.hashPassword(password);
        if (users.containsKey(key) && users.get(key)[0].equals(hashed)) {
            currentUsername = key;
            currentRole = users.get(key)[1];
            System.out.println("Login successful! Welcome, " + currentUsername + " [" + currentRole + "].");
            return true;
        }
        System.out.println("Invalid username or password!");
        return false;
    }

    public String getCurrentRole() { return currentRole; }
    public String getCurrentUserDisplay() { return currentUsername + " (" + currentRole + ")"; }
}

class AnimalManager {
    private static final String ANIMAL_FILE = "zoo_animals.csv";
    private ArrayList<Animal> animals = new ArrayList<>();

    public AnimalManager(EnclosureManager encMgr) {
        loadFromFile(encMgr);
    }

    public boolean idExists(String id) {
        for (Animal a : animals) {
            if (a.getId().equalsIgnoreCase(id)) return true;
        }
        return false;
    }

    public Animal findById(String id) {
        for (Animal a : animals) {
            if (a.getId().equalsIgnoreCase(id)) return a;
        }
        return null;
    }

    public void addAnimal(Animal a) {
        if (idExists(a.getId())) {
            System.out.println("Duplicate Animal ID detected! Cannot add.");
            return;
        }
        animals.add(a);
        saveToFile();
        System.out.println("Animal added: " + a.getId());
    }

    public int countAnimalsInEnclosure(String encId) {
        int count = 0;
        for (Animal a : animals) {
            if (a.getEnclosureId().equalsIgnoreCase(encId)) count++;
        }
        return count;
    }

    public int getDailyNeedByDiet(String diet) {
        int total = 0;
        for (Animal a : animals) {
            if (a.getDiet().equalsIgnoreCase(diet)) total += a.getDailyFoodKg();
        }
        return total;
    }

    public void viewAll() {
        if (animals.isEmpty()) System.out.println("No animals available.");
        else animals.forEach(System.out::println);
    }

    public void searchAnimal(String keyword) {
        boolean found = false;
        for (Animal a : animals) {
            if (a.getId().equalsIgnoreCase(keyword) || a.getName().toLowerCase().contains(keyword.toLowerCase())) {
                System.out.println(a);
                found = true;
            }
        }
        if (!found) System.out.println("Animal not found.");
    }

    public void updateAnimal(String id, String newName, int newAge, String newEncId, EnclosureManager encMgr) throws InvalidInputException {
        Animal a = findById(id);
        if (a == null) {
            System.out.println("Animal ID not found.");
            return;
        }
        if (!newEncId.isEmpty() && !newEncId.equalsIgnoreCase(a.getEnclosureId())) {
            if (!encMgr.exists(newEncId)) {
                throw new InvalidInputException("Enclosure ID '" + newEncId + "' does not exist!");
            }
            Enclosure enc = encMgr.getEnclosure(newEncId);
            if (countAnimalsInEnclosure(newEncId) >= enc.getCapacity()) {
                throw new InvalidInputException("Enclosure '" + newEncId + "' is FULL!");
            }
            a.setEnclosureId(newEncId.toUpperCase());
        }
        a.setName(CsvUtil.clean(newName));
        a.setAge(newAge);
        saveToFile();
        System.out.println("Animal updated!");
    }

    public boolean removeAnimal(String id) {
        if (animals.removeIf(a -> a.getId().equalsIgnoreCase(id))) {
            saveToFile();
            System.out.println("Animal removed!");
            return true;
        }
        System.out.println("Animal ID not found.");
        return false;
    }

    public void hearSound(String id) {
        Animal a = findById(id);
        if (a != null) System.out.println(a.getName() + " (" + a.getSpecies() + ") says: " + a.makeSound());
        else System.out.println("Animal ID not found.");
    }

    public ArrayList<Animal> getAnimals() { return animals; }

    public synchronized void saveToFile() {
        ArrayList<String> lines = new ArrayList<>();
        for (Animal a : animals) lines.add(a.toCSV());
        FileHandler.saveLines(ANIMAL_FILE, lines);
    }

    private void loadFromFile(EnclosureManager encMgr) {
        for (String line : FileHandler.loadLines(ANIMAL_FILE)) {
            try {
                String[] p = line.split(",");
                if (p.length >= 9) {
                    String type = p[0].trim(), id = p[1].trim(), name = p[2].trim(), species = p[3].trim();
                    int age = Integer.parseInt(p[4].trim());
                    String diet = p[5].trim();
                    int dailyKg = Integer.parseInt(p[6].trim());
                    String encId = p[7].trim().toUpperCase();
                    String sound = p[8].trim();

                    if (idExists(id)) {
                        System.out.println("Skipped duplicate animal ID: " + id);
                        continue;
                    }
                    if (!encMgr.exists(encId)) {
                        System.out.println("Skipped animal " + id + " (Enclosure " + encId + " not found)");
                        continue;
                    }
                    if (countAnimalsInEnclosure(encId) >= encMgr.getEnclosure(encId).getCapacity()) {
                        System.out.println("Skipped animal " + id + " (Enclosure " + encId + " full)");
                        continue;
                    }

                    IdGenerator.syncFromId(id);
                    if (type.equalsIgnoreCase("Mammal")) animals.add(new Mammal(id, name, species, age, diet, dailyKg, encId, sound));
                    else if (type.equalsIgnoreCase("Bird")) animals.add(new Bird(id, name, species, age, diet, dailyKg, encId, sound));
                    else if (type.equalsIgnoreCase("Reptile")) animals.add(new Reptile(id, name, species, age, diet, dailyKg, encId, sound));
                }
            } catch (Exception e) {
                System.out.println("Skipped corrupted animal row: " + line);
            }
        }
    }
}

class ZookeeperManager {
    private static final String STAFF_FILE = "staff.csv";
    private ArrayList<Zookeeper> staffList = new ArrayList<>();

    public ZookeeperManager() {
        loadFromFile();
    }

    public Zookeeper findById(String id) {
        for (Zookeeper z : staffList) {
            if (z.getId().equalsIgnoreCase(id)) return z;
        }
        return null;
    }

    public void addStaff(Zookeeper z) {
        if (findById(z.getId()) != null) {
            System.out.println("Duplicate Staff ID!");
            return;
        }
        staffList.add(z);
        saveToFile();
        System.out.println("Staff added: " + z.getId());
    }

    public boolean staffExists(String id) {
        return findById(id) != null;
    }

    public void viewStaff() {
        if (staffList.isEmpty()) System.out.println("No staff found.");
        else staffList.forEach(System.out::println);
    }

    public void searchStaff(String query) {
        for (Zookeeper z : staffList) {
            if (z.getId().equalsIgnoreCase(query) || z.getName().toLowerCase().contains(query.toLowerCase())) {
                System.out.println(z);
                return;
            }
        }
        System.out.println("Staff not found.");
    }

    public boolean removeStaff(String id) {
        if (staffList.removeIf(z -> z.getId().equalsIgnoreCase(id))) {
            saveToFile();
            System.out.println("Staff removed!");
            return true;
        }
        System.out.println("Staff ID not found.");
        return false;
    }

    public synchronized void saveToFile() {
        ArrayList<String> lines = new ArrayList<>();
        for (Zookeeper z : staffList) lines.add(z.toCSV());
        FileHandler.saveLines(STAFF_FILE, lines);
    }

    private void loadFromFile() {
        for (String line : FileHandler.loadLines(STAFF_FILE)) {
            try {
                String[] p = line.split(",");
                if (p.length == 4) {
                    String id = p[0].trim();
                    if (findById(id) != null) {
                        System.out.println("Skipped duplicate staff ID: " + id);
                        continue;
                    }
                    IdGenerator.syncFromId(id);
                    staffList.add(new Zookeeper(id, p[1].trim(), p[2].trim(), p[3].trim()));
                }
            } catch (Exception e) {
                System.out.println("Skipped corrupted staff row: " + line);
            }
        }
    }
}

class EnclosureManager {
    private static final String ENC_FILE = "enclosures.csv";
    private HashMap<String, Enclosure> enclosures = new HashMap<>();

    public EnclosureManager() {
        loadFromFile();
    }

    public boolean exists(String id) { return enclosures.containsKey(id.toUpperCase()); }
    public Enclosure getEnclosure(String id) { return enclosures.get(id.toUpperCase()); }

    public void addEnclosure(String id, String name, int capacity) throws InvalidInputException {
        String key = id.toUpperCase();
        if (enclosures.containsKey(key)) {
            throw new InvalidInputException("Enclosure ID '" + key + "' already exists!");
        }
        enclosures.put(key, new Enclosure(key, CsvUtil.clean(name), capacity));
        saveToFile();
        System.out.println("Enclosure added!");
    }

    public void updateCapacity(String id, int newCap, int currentAnimals) throws InvalidInputException {
        Enclosure e = enclosures.get(id.toUpperCase());
        if (e == null) { System.out.println("Enclosure not found."); return; }
        if (newCap < currentAnimals) {
            throw new InvalidInputException("Cannot reduce capacity below current animal count (" + currentAnimals + ")!");
        }
        e.setCapacity(newCap);
        saveToFile();
        System.out.println("Capacity updated!");
    }

    public void removeEnclosure(String id, int currentAnimals) throws InvalidInputException {
        String key = id.toUpperCase();
        if (!enclosures.containsKey(key)) { System.out.println("Enclosure not found."); return; }
        if (currentAnimals > 0) {
            throw new InvalidInputException("Cannot delete enclosure with " + currentAnimals + " animal(s) inside! Move them first.");
        }
        enclosures.remove(key);
        saveToFile();
        System.out.println("Enclosure removed!");
    }

    public void unassignStaffEverywhere(String staffId) {
        boolean changed = false;
        for (Enclosure e : enclosures.values()) {
            if (e.getAssignedStaffId().equalsIgnoreCase(staffId)) {
                e.assignStaff("None");
                changed = true;
            }
        }
        if (changed) saveToFile();
    }

    public void assignStaff(String encId, String staffId) {
        Enclosure e = enclosures.get(encId.toUpperCase());
        if (e != null) {
            e.assignStaff(staffId.toUpperCase());
            saveToFile();
            System.out.println("Staff assigned!");
        } else {
            System.out.println("Enclosure not found.");
        }
    }

    public void renameEnclosure(String id, String newName) {
        Enclosure e = enclosures.get(id.toUpperCase());
        if (e != null) {
            e.setName(CsvUtil.clean(newName));
            saveToFile();
            System.out.println("Enclosure renamed!");
        } else {
            System.out.println("Enclosure not found.");
        }
    }

    public void enclosureOverview(ArrayList<Animal> animals) {
        if (enclosures.isEmpty()) { System.out.println("No enclosures available."); return; }
        for (Enclosure e : enclosures.values()) {
            System.out.println(e);
            System.out.print("  Animals living here: ");
            boolean any = false;
            for (Animal a : animals) {
                if (a.getEnclosureId().equalsIgnoreCase(e.getId())) {
                    System.out.print(a.getName() + " (" + a.getId() + "), ");
                    any = true;
                }
            }
            if (!any) System.out.print("None");
            System.out.println();
        }
    }

    public synchronized void saveToFile() {
        ArrayList<String> lines = new ArrayList<>();
        for (Enclosure e : enclosures.values()) lines.add(e.toCSV());
        FileHandler.saveLines(ENC_FILE, lines);
    }

    private void loadFromFile() {
        for (String line : FileHandler.loadLines(ENC_FILE)) {
            try {
                String[] p = line.split(",");
                if (p.length == 4) {
                    String id = p[0].trim().toUpperCase();
                    if (enclosures.containsKey(id)) {
                        System.out.println("Skipped duplicate enclosure ID: " + id);
                        continue;
                    }
                    int cap = Integer.parseInt(p[2].trim());
                    enclosures.put(id, new Enclosure(id, p[1].trim(), cap, p[3].trim()));
                }
            } catch (Exception e) {
                System.out.println("Skipped corrupted enclosure row: " + line);
            }
        }
    }
}

class FeedingService {
    private static final String STOCK_FILE = "food_stock.csv";
    private static final String HISTORY_FILE = "food_history.csv";
    private static final String FEEDING_FILE = "feeding_records.csv";
    private static final String VET_FILE = "vet_records.csv";
    private static final int LOW_STOCK_THRESHOLD = 10;

    private HashMap<String, Integer> foodStock = new HashMap<>();
    
    private HashMap<String, String> foodExpiryDates = new HashMap<>();
    
    private ArrayList<String> stockHistory = new ArrayList<>();
    private ArrayList<FeedingSchedule> feedingRecords = new ArrayList<>();
    private ArrayList<String> vetRecords = new ArrayList<>();

    public FeedingService() {
        loadAll();
        if (foodStock.isEmpty()) {
            String today = LocalDate.now().toString();
            String exp = LocalDate.now().plusDays(15).toString();
            String[] defaults = {"Meat", "Fruits", "Seeds", "Plants"};
            int[] qty = {20, 15, 10, 25};
            for (int i = 0; i < defaults.length; i++) {
                foodStock.put(defaults[i], qty[i]);
                foodExpiryDates.put(defaults[i], exp);
                stockHistory.add(today + "," + defaults[i] + "," + qty[i] + "," + exp);
            }
            saveAll();
        }
    }

    private String currentTime() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
    }

    public void feedOne(Animal a, int kg) {
        String diet = a.getDiet();
        int stock = foodStock.getOrDefault(diet, 0);
        if (stock >= kg) {
            int remaining = stock - kg;
            foodStock.put(diet, remaining);
            feedingRecords.add(new FeedingSchedule(LocalDate.now().toString(), currentTime(), a.getId(), diet, kg));
            saveAll();
            System.out.println("Fed " + a.getName() + " with " + kg + "kg " + diet + " | Remaining: " + remaining + "kg");
            if (remaining <= LOW_STOCK_THRESHOLD) {
                System.out.println("  [WARNING] Low Stock Alert! " + diet + " is running out (" + remaining + "kg left).");
            }
        } else {
            System.out.println("Insufficient " + diet + " stock! Available: " + stock + "kg");
        }
    }

    public void feedAll(ArrayList<Animal> animals) {
        if (animals.isEmpty()) { System.out.println("No animals to feed."); return; }
        for (Animal a : animals) feedOne(a, a.getDailyFoodKg());
    }

    public void removeRecordsForAnimal(String animalId) {
        feedingRecords.removeIf(r -> r.getAnimalId().equalsIgnoreCase(animalId));
        vetRecords.removeIf(v -> v.contains("Animal " + animalId.toUpperCase() + " ") || v.contains("Animal " + animalId + " "));
        saveAll();
    }

    public void viewFoodStock(AnimalManager animalMgr) {
        System.out.println("--- Current Food Stock, Est. Days & Expiry ---");
        LocalDate today = LocalDate.now();
        for (String food : foodStock.keySet()) {
            int qty = foodStock.get(food);
            int dailyNeed = animalMgr.getDailyNeedByDiet(food);
            String daysLeft = (dailyNeed == 0) ? "N/A (no animals)" : (qty / dailyNeed) + " day(s)";
            String expStr = foodExpiryDates.getOrDefault(food, "N/A");
            String expWarning = "";
            try {
                long expDays = ChronoUnit.DAYS.between(today, LocalDate.parse(expStr));
                if (expDays < 0) expWarning = " [EXPIRED!]";
                else if (expDays <= 5) expWarning = " [EXPIRES IN " + expDays + " DAYS!]";
            } catch (Exception ignored) {}
            String stockStatus = (qty <= LOW_STOCK_THRESHOLD) ? " [LOW STOCK!]" : "";
            System.out.println(food + ": " + qty + "kg | Daily Need: " + dailyNeed + "kg | Est. Days: " + daysLeft
                    + " | Exp: " + expStr + stockStatus + expWarning);
        }
        System.out.println("\n--- Food Stock Entry & Expiry History ---");
        if (stockHistory.isEmpty()) System.out.println("No stock history.");
        else stockHistory.forEach(System.out::println);
    }

    public void addFoodStock(String food, int kg, String expiryDate) {
        String today = LocalDate.now().toString();
        foodStock.put(food, foodStock.getOrDefault(food, 0) + kg);
        foodExpiryDates.put(food, expiryDate);
        stockHistory.add(today + "," + food + "," + kg + "," + expiryDate);
        saveAll();
        System.out.println("Added " + kg + "kg of " + food + " (Entry: " + today + ", Exp: " + expiryDate + ")");
    }

    public void addVetCheckup(String animalId, String diagnosis) {
        vetRecords.add("[" + LocalDate.now() + " " + currentTime() + "] Animal " + animalId.toUpperCase() + " - Note: " + CsvUtil.clean(diagnosis));
        saveAll();
        System.out.println("Vet checkup recorded!");
    }

    public void viewFeedingRecords() {
        if (feedingRecords.isEmpty()) System.out.println("No feeding records.");
        else feedingRecords.forEach(System.out::println);
    }

    public void viewVetRecords() {
        if (vetRecords.isEmpty()) System.out.println("No vet records.");
        else vetRecords.forEach(System.out::println);
    }

    public synchronized void saveAll() {
        ArrayList<String> sLines = new ArrayList<>();
        for (var e : foodStock.entrySet()) {
            String f = e.getKey();
            sLines.add(f + "," + e.getValue() + "," + foodExpiryDates.getOrDefault(f, LocalDate.now().plusDays(15).toString()));
        }
        FileHandler.saveLines(STOCK_FILE, sLines);
        FileHandler.saveLines(HISTORY_FILE, stockHistory);

        ArrayList<String> fLines = new ArrayList<>();
        for (FeedingSchedule fs : feedingRecords) fLines.add(fs.toCSV());
        FileHandler.saveLines(FEEDING_FILE, fLines);

        FileHandler.saveLines(VET_FILE, vetRecords);
    }

    private void loadAll() {
        for (String line : FileHandler.loadLines(STOCK_FILE)) {
            try {
                String[] p = line.split(",");
                if (p.length >= 2) {
                    foodStock.put(p[0].trim(), Integer.parseInt(p[1].trim()));
                    if (p.length >= 3) foodExpiryDates.put(p[0].trim(), p[2].trim());
                }
            } catch (Exception ignored) {}
        }
        stockHistory.addAll(FileHandler.loadLines(HISTORY_FILE));
        for (String line : FileHandler.loadLines(FEEDING_FILE)) {
            try {
                String[] p = line.split(",");
                if (p.length == 5) {
                    feedingRecords.add(new FeedingSchedule(p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim(), Integer.parseInt(p[4].trim())));
                }
            } catch (Exception ignored) {}
        }
        vetRecords.addAll(FileHandler.loadLines(VET_FILE));
    }
}

class ReportService {
    private static final String REVENUE_FILE = "revenue.csv";
    private HashMap<String, Integer> dailyTickets = new HashMap<>();
    private HashMap<String, Double> dailyRevenue = new HashMap<>();

    public ReportService() {
        loadFromFile();
    }

    public void sellTickets(int adultCount, int childCount) {
        String today = LocalDate.now().toString();
        int totalTickets = adultCount + childCount;
        double amount = (adultCount * 200.0) + (childCount * 100.0);

        dailyTickets.put(today, dailyTickets.getOrDefault(today, 0) + totalTickets);
        dailyRevenue.put(today, dailyRevenue.getOrDefault(today, 0.0) + amount);
        saveToFile();
        System.out.println("Sold " + totalTickets + " tickets. Total: " + amount + " Tk (Saved to file)");
    }

    public void viewTodayTicketsAndRevenue() {
        String today = LocalDate.now().toString();
        System.out.println("Today (" + today + ") -> Tickets: " + dailyTickets.getOrDefault(today, 0) + " | Revenue: " + dailyRevenue.getOrDefault(today, 0.0) + " Tk");
    }

    public void viewTotalRevenue() {
        double sum = 0;
        int totalTickets = 0;
        for (String date : dailyRevenue.keySet()) {
            sum += dailyRevenue.get(date);
            totalTickets += dailyTickets.getOrDefault(date, 0);
        }
        System.out.println("All-Time Total Tickets: " + totalTickets + " | Total Revenue: " + sum + " Tk");
    }

    public void viewReportByDate(String date, int totalAnimals) {
        if (!dailyRevenue.containsKey(date) && !dailyTickets.containsKey(date)) {
            System.out.println("No revenue record found for date: " + date);
            return;
        }
        System.out.println("\n--- Report for " + date + " ---");
        System.out.println("Total Animals: " + totalAnimals);
        System.out.println("Tickets Sold : " + dailyTickets.getOrDefault(date, 0));
        System.out.println("Revenue      : " + dailyRevenue.getOrDefault(date, 0.0) + " Tk");
    }

    public synchronized void saveToFile() {
        ArrayList<String> lines = new ArrayList<>();
        for (String date : dailyRevenue.keySet()) {
            lines.add(date + "," + dailyTickets.getOrDefault(date, 0) + "," + dailyRevenue.get(date));
        }
        FileHandler.saveLines(REVENUE_FILE, lines);
    }

    private void loadFromFile() {
        for (String line : FileHandler.loadLines(REVENUE_FILE)) {
            try {
                String[] p = line.split(",");
                if (p.length == 3) {
                    dailyTickets.put(p[0].trim(), Integer.parseInt(p[1].trim()));
                    dailyRevenue.put(p[0].trim(), Double.parseDouble(p[2].trim()));
                }
            } catch (Exception e) {
                System.out.println("Skipped corrupted revenue row: " + line);
            }
        }
    }
}

// ==================== MENU & MAIN ====================
class Menu {
    private AuthService authSrv = new AuthService();
    private ZookeeperManager staffMgr = new ZookeeperManager();
    private EnclosureManager encMgr = new EnclosureManager();
    private AnimalManager animalMgr = new AnimalManager(encMgr);
    private FeedingService feedSrv = new FeedingService();
    private ReportService reportSrv = new ReportService();

    private static final String[] ALL_DATA_FILES = {
        "users.csv", "zoo_animals.csv", "staff.csv", "enclosures.csv",
        "food_stock.csv", "food_history.csv", "feeding_records.csv",
        "vet_records.csv", "revenue.csv", "id_counters.csv"
    };

    public void saveAllData() {
        animalMgr.saveToFile();
        staffMgr.saveToFile();
        encMgr.saveToFile();
        feedSrv.saveAll();
        reportSrv.saveToFile();
        authSrv.saveUsers();
    }

    public void backupAllData() {
        saveAllData();
        FileHandler.createBackupSnapshot(ALL_DATA_FILES);
    }

    public void start() {
        if (!authenticateUser()) {
            System.out.println("Access denied. Exiting...");
            return;
        }

        String role = authSrv.getCurrentRole();
        while (true) {
            System.out.println("\n========== ZOO MANAGEMENT SYSTEM [" + authSrv.getCurrentUserDisplay() + "] ==========");
            if (role.equalsIgnoreCase("Admin")) {
                System.out.println("1. Animal Management");
                System.out.println("2. Staff & Enclosure Management");
                System.out.println("3. Feeding & Health Tracking");
                System.out.println("4. Ticket Sales & Reports");
            } else if (role.equalsIgnoreCase("Keeper")) {
                System.out.println("1. Animal Management (View / Search / Sound)");
                System.out.println("3. Feeding Tracking");
            } else if (role.equalsIgnoreCase("Vet")) {
                System.out.println("1. Animal Management (View / Search)");
                System.out.println("3. Health / Vet Tracking");
            }
            System.out.println("0. Save & Exit");

            try {
                int choice = InputReader.readInt("Choice: ");
                switch (choice) {
                    case 1 -> animalMenu(role);
                    case 2 -> {
                        if (role.equalsIgnoreCase("Admin")) staffAndEnclosureMenu();
                        else System.out.println("Access denied! Admin only.");
                    }
                    case 3 -> feedingAndHealthMenu(role);
                    case 4 -> {
                        if (role.equalsIgnoreCase("Admin")) ticketAndReportMenu();
                        else System.out.println("Access denied! Admin only.");
                    }
                    case 0 -> {
                        backupAllData();
                        System.out.println("All data saved & backed up. Exiting...");
                        return;
                    }
                    default -> System.out.println("Invalid choice!");
                }
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private boolean authenticateUser() {
        while (true) {
            System.out.println("\n========== AUTHENTICATION REQUIRED ==========");
            System.out.println("(Default Admin -> username: admin | password: admin123)");
            System.out.println("1. Login");
            System.out.println("2. Register (Verified Staff Only: Keeper/Vet)");
            System.out.println("0. Exit");
            try {
                int ch = InputReader.readInt("Choice: ");
                if (ch == 0) return false;
                String user = InputReader.readString("Username: ");
                Validator.validateString(user, "Username");
                String pass = InputReader.readString("Password: ");
                Validator.validateString(pass, "Password");

                if (ch == 1) {
                    if (authSrv.login(user, pass)) return true;
                } else if (ch == 2) {
                    String staffId = InputReader.readString("Existing Staff ID (e.g. STF-101): ").toUpperCase();
                    Zookeeper z = staffMgr.findById(staffId);
                    if (z == null) {
                        throw new InvalidInputException("Staff ID '" + staffId + "' not found! Admin must add staff first.");
                    }
                    authSrv.registerStaff(user, pass, z.getRole(), z.getId());
                } else {
                    System.out.println("Invalid choice!");
                }
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void animalMenu(String role) throws InvalidInputException {
        boolean isAdmin = role.equalsIgnoreCase("Admin");
        while (true) {
            System.out.println("\n--- Animal Management ---");
            if (isAdmin) System.out.println("1. Add Animal");
            System.out.println("2. View All Animals");
            System.out.println("3. Search Animal");
            if (isAdmin) {
                System.out.println("4. Update Animal (Name/Age/Enclosure)");
                System.out.println("5. Remove Animal");
            }
            System.out.println("6. Hear Sound");
            System.out.println("0. Back");

            int ch = InputReader.readInt("Choice: ");
            if (ch == 0) return;

            switch (ch) {
                case 1 -> {
                    if (!isAdmin) { System.out.println("Admin only!"); break; }
                    String type = InputReader.readString("Type (1.Mammal, 2.Bird, 3.Reptile): ");
                    if (!type.equals("1") && !type.equals("2") && !type.equals("3")) {
                        throw new InvalidInputException("Invalid animal type!");
                    }
                    String name = InputReader.readString("Name: ");
                    Validator.validateString(name, "Name");
                    String species = InputReader.readString("Species (e.g. Lion, Parrot, Cobra): ");
                    Validator.validateString(species, "Species");
                    String sound = InputReader.readString("Sound (leave empty for default): ");
                    int age = InputReader.readInt("Age: ");
                    Validator.validatePositive(age, "Age");
                    String diet = Validator.validateDiet(InputReader.readString("Diet (Meat/Fruits/Seeds/Plants): "));
                    int dailyKg = InputReader.readInt("Daily Food Needed (kg): ");
                    Validator.validatePositive(dailyKg, "Daily Food");
                    String encId = InputReader.readString("Enclosure ID: ").toUpperCase();
                    if (!encMgr.exists(encId)) throw new InvalidInputException("Enclosure ID does not exist!");
                    if (animalMgr.countAnimalsInEnclosure(encId) >= encMgr.getEnclosure(encId).getCapacity()) {
                        throw new InvalidInputException("Enclosure is FULL!");
                    }
                    String id = IdGenerator.generate("ANM");
                    Animal a = switch (type) {
                        case "1" -> new Mammal(id, name, species, age, diet, dailyKg, encId, sound);
                        case "2" -> new Bird(id, name, species, age, diet, dailyKg, encId, sound);
                        default -> new Reptile(id, name, species, age, diet, dailyKg, encId, sound);
                    };
                    animalMgr.addAnimal(a);
                }
                case 2 -> animalMgr.viewAll();
                case 3 -> animalMgr.searchAnimal(InputReader.readString("Enter ID or Name: "));
                case 4 -> {
                    if (!isAdmin) { System.out.println("Admin only!"); break; }
                    String id = InputReader.readString("Animal ID: ");
                    String name = InputReader.readString("New Name: ");
                    Validator.validateString(name, "Name");
                    int age = InputReader.readInt("New Age: ");
                    Validator.validatePositive(age, "Age");
                    String newEnc = InputReader.readString("New Enclosure ID (leave blank to keep same): ").toUpperCase();
                    animalMgr.updateAnimal(id, name, age, newEnc, encMgr);
                }
                case 5 -> {
                    if (!isAdmin) { System.out.println("Admin only!"); break; }
                    String id = InputReader.readString("Animal ID: ");
                    if (animalMgr.removeAnimal(id)) {
                        feedSrv.removeRecordsForAnimal(id);
                    }
                }
                case 6 -> animalMgr.hearSound(InputReader.readString("Animal ID: "));
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private void staffAndEnclosureMenu() throws InvalidInputException {
        while (true) {
            System.out.println("\n--- Staff & Enclosure Management ---");
            System.out.println("1. Add Staff (NID/Passport Verified)");
            System.out.println("2. View Staff");
            System.out.println("3. Search Staff");
            System.out.println("4. Remove Staff");
            System.out.println("5. Add Enclosure");
            System.out.println("6. Update Enclosure Capacity");
            System.out.println("7. Remove Enclosure");
            System.out.println("8. Assign Keeper to Enclosure");
            System.out.println("9. Enclosure Overview");
            System.out.println("10. Rename Enclosure");
            System.out.println("0. Back");

            int ch = InputReader.readInt("Choice: ");
            if (ch == 0) return;

            switch (ch) {
                case 1 -> {
                    String name = InputReader.readString("Staff Name: ");
                    Validator.validateString(name, "Name");
                    String role = Validator.validateRole(InputReader.readString("Role (Keeper/Vet): "));
                    String doc = InputReader.readString("NID or Passport Number: ");
                    Validator.validateVerificationDoc(doc);
                    staffMgr.addStaff(new Zookeeper(IdGenerator.generate("STF"), name, role, doc));
                }
                case 2 -> staffMgr.viewStaff();
                case 3 -> staffMgr.searchStaff(InputReader.readString("Enter ID or Name: "));
                case 4 -> {
                    String id = InputReader.readString("Staff ID: ");
                    if (staffMgr.removeStaff(id)) {
                        encMgr.unassignStaffEverywhere(id);
                    }
                }
                case 5 -> {
                    String encId = InputReader.readString("Enclosure ID: ");
                    Validator.validateString(encId, "Enclosure ID");
                    String name = InputReader.readString("Name: ");
                    Validator.validateString(name, "Name");
                    int cap = InputReader.readInt("Capacity: ");
                    Validator.validatePositive(cap, "Capacity");
                    encMgr.addEnclosure(encId, name, cap);
                }
                case 6 -> {
                    String id = InputReader.readString("Enclosure ID: ");
                    int cap = InputReader.readInt("New Capacity: ");
                    Validator.validatePositive(cap, "Capacity");
                    encMgr.updateCapacity(id, cap, animalMgr.countAnimalsInEnclosure(id));
                }
                case 7 -> {
                    String id = InputReader.readString("Enclosure ID: ");
                    encMgr.removeEnclosure(id, animalMgr.countAnimalsInEnclosure(id));
                }
                case 8 -> {
                    String encId = InputReader.readString("Enclosure ID: ");
                    String staffId = InputReader.readString("Staff ID: ");
                    Zookeeper z = staffMgr.findById(staffId);
                    if (z == null) throw new InvalidInputException("Staff ID '" + staffId + "' does not exist!");
                    if (!z.getRole().equalsIgnoreCase("Keeper")) {
                        throw new InvalidInputException("Only a 'Keeper' can be assigned to an enclosure! (Found: " + z.getRole() + ")");
                    }
                    encMgr.assignStaff(encId, staffId);
                }
                case 9 -> encMgr.enclosureOverview(animalMgr.getAnimals());
                case 10 -> {
                    String id = InputReader.readString("Enclosure ID: ");
                    String newName = InputReader.readString("New Name: ");
                    Validator.validateString(newName, "New Name");
                    encMgr.renameEnclosure(id, newName);
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private void feedingAndHealthMenu(String role) throws InvalidInputException {
        boolean canFeed = role.equalsIgnoreCase("Admin") || role.equalsIgnoreCase("Keeper");
        boolean canVet = role.equalsIgnoreCase("Admin") || role.equalsIgnoreCase("Vet");

        while (true) {
            System.out.println("\n--- Feeding & Health Tracking ---");
            if (canFeed) {
                System.out.println("1. Feed One Animal");
                System.out.println("2. Feed All Animals");
                System.out.println("3. View Food Stock, Est. Days & Expiry History");
                System.out.println("4. Add Food Stock (with Expiry Date)");
            }
            if (canVet) System.out.println("5. Vet Checkup");
            if (canFeed) System.out.println("6. Feeding Records");
            if (canVet) System.out.println("7. Vet Records");
            System.out.println("0. Back");

            int ch = InputReader.readInt("Choice: ");
            if (ch == 0) return;

            switch (ch) {
                case 1 -> {
                    if (!canFeed) { System.out.println("Access denied!"); break; }
                    String id = InputReader.readString("Animal ID: ");
                    int kg = InputReader.readInt("Quantity (kg): ");
                    Validator.validatePositive(kg, "Quantity");
                    Animal found = animalMgr.findById(id);
                    if (found != null) feedSrv.feedOne(found, kg);
                    else System.out.println("Animal not found.");
                }
                case 2 -> {
                    if (!canFeed) { System.out.println("Access denied!"); break; }
                    feedSrv.feedAll(animalMgr.getAnimals());
                }
                case 3 -> {
                    if (!canFeed) { System.out.println("Access denied!"); break; }
                    feedSrv.viewFoodStock(animalMgr);
                }
                case 4 -> {
                    if (!canFeed) { System.out.println("Access denied!"); break; }
                    String food = Validator.validateDiet(InputReader.readString("Food (Meat/Fruits/Seeds/Plants): "));
                    int kg = InputReader.readInt("Quantity (kg): ");
                    Validator.validatePositive(kg, "Quantity");
                    String exp = InputReader.readString("Expiry Date (YYYY-MM-DD): ");
                    Validator.validateDate(exp);
                    feedSrv.addFoodStock(food, kg, exp);
                }
                case 5 -> {
                    if (!canVet) { System.out.println("Access denied!"); break; }
                    String id = InputReader.readString("Animal ID: ");
                    if (animalMgr.findById(id) == null) throw new InvalidInputException("Animal ID '" + id + "' not found!");
                    String diag = InputReader.readString("Diagnosis/Note: ");
                    Validator.validateString(diag, "Diagnosis/Note");
                    feedSrv.addVetCheckup(id, diag);
                }
                case 6 -> {
                    if (!canFeed) { System.out.println("Access denied!"); break; }
                    feedSrv.viewFeedingRecords();
                }
                case 7 -> {
                    if (!canVet) { System.out.println("Access denied!"); break; }
                    feedSrv.viewVetRecords();
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private void ticketAndReportMenu() throws InvalidInputException {
        while (true) {
            System.out.println("\n--- Ticket Sales & Reports ---");
            System.out.println("Prices: Adult 200 Tk, Child 100 Tk");
            System.out.println("1. Sell Tickets");
            System.out.println("2. Today's Tickets & Revenue");
            System.out.println("3. Total Revenue (All-Time Sum from File)");
            System.out.println("4. Daily Report (Today)");
            System.out.println("5. Search Report by Date");
            System.out.println("0. Back");

            int ch = InputReader.readInt("Choice: ");
            if (ch == 0) return;

            switch (ch) {
                case 1 -> {
                    int adult = InputReader.readInt("Adult Tickets: ");
                    int child = InputReader.readInt("Child Tickets: ");
                    Validator.validateNonNegative(adult, "Adult Tickets");
                    Validator.validateNonNegative(child, "Child Tickets");
                    if (adult == 0 && child == 0) throw new InvalidInputException("At least 1 ticket must be sold!");
                    reportSrv.sellTickets(adult, child);
                }
                case 2 -> reportSrv.viewTodayTicketsAndRevenue();
                case 3 -> reportSrv.viewTotalRevenue();
                case 4 -> reportSrv.viewReportByDate(LocalDate.now().toString(), animalMgr.getAnimals().size());
                case 5 -> {
                    String date = InputReader.readString("Enter Date (YYYY-MM-DD): ");
                    Validator.validateDate(date);
                    reportSrv.viewReportByDate(date, animalMgr.getAnimals().size());
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }
}

public class Main {
    public static void main(String[] args) {
        Menu menu = new Menu();

        
        Thread autoBackupThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(30000);
                    menu.backupAllData();
                } catch (InterruptedException ignored) {
                    break;
                }
            }
        });
        autoBackupThread.setDaemon(true);
        autoBackupThread.start();

        menu.start();
    }
}

