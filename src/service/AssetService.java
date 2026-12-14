//Student ID: 252-35-088

package service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.ConsumablePack;
import model.ElectronicsKit;
import model.LabItem;

public class AssetService {
    private final List<LabItem> items = new ArrayList<>();
    private final File storageFile = new File("lab_assets.csv");

    public AssetService() {
        loadFromDisk();
    }

    public String generateNextUniqueId(boolean isElectronicsKit) {
        String prefix = isElectronicsKit ? "KIT-" : "CON-";
        int maxNum = 100;
        for (LabItem item : items) {
            String tag = item.getAssetTag().toUpperCase();
            if (tag.startsWith(prefix)) {
                try {
                    int num = Integer.parseInt(tag.substring(prefix.length()));
                    if (num > maxNum) {
                        maxNum = num;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        String candidate;
        do {
            maxNum++;
            candidate = String.format("%s%03d", prefix, maxNum);
        } while (findByTag(candidate) != null);
        return candidate;
    }

    public boolean addItem(LabItem item) {
        if (findByTag(item.getAssetTag()) != null) {
            return false;
        }
        items.add(item);
        saveToDisk();
        return true;
    }

    public boolean updateItem(LabItem updated) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getAssetTag().equalsIgnoreCase(updated.getAssetTag())) {
                items.set(i, updated);
                saveToDisk();
                return true;
            }
        }
        return false;
    }

    public boolean deleteByTag(String assetTag) {
        LabItem target = findByTag(assetTag);
        if (target != null) {
            items.remove(target);
            saveToDisk();
            return true;
        }
        return false;
    }

    public LabItem findByTag(String assetTag) {
        for (LabItem item : items) {
            if (item.getAssetTag().equalsIgnoreCase(assetTag)) {
                return item;
            }
        }
        return null;
    }

    public List<LabItem> getAllItems() {
        return new ArrayList<>(items);
    }

    public List<LabItem> searchAndFilter(String keyword, String filterMode) {
        List<LabItem> result = new ArrayList<>();
        String q = keyword == null ? "" : keyword.trim().toLowerCase();

        for (LabItem item : items) {
            boolean matchesQuery = q.isEmpty()
                    || item.getAssetTag().toLowerCase().contains(q)
                    || item.getName().toLowerCase().contains(q)
                    || item.getLocation().toLowerCase().contains(q);

            if (!matchesQuery) continue;

            if ("Electronics Kit".equals(filterMode) && !(item instanceof ElectronicsKit)) continue;
            if ("Consumable Pack".equals(filterMode) && !(item instanceof ConsumablePack)) continue;
            if ("Alerts Only (Loaned / Low Stock)".equals(filterMode) && !item.isAlertState()) continue;

            result.add(item);
        }
        return result;
    }

    public int getTotalCount() {
        return items.size();
    }

    public int getLoanedCount() {
        int count = 0;
        for (LabItem item : items) {
            if (item instanceof ElectronicsKit kit && kit.isLoanedOut()) {
                count++;
            }
        }
        return count;
    }

    public int getLowStockCount() {
        int count = 0;
        for (LabItem item : items) {
            if (item instanceof ConsumablePack pack && pack.isAlertState()) {
                count++;
            }
        }
        return count;
    }

    public void saveToDisk() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(storageFile))) {
            writer.write("KIND,TAG,NAME,LOCATION,FIELD1,FIELD2,FIELD3");
            writer.newLine();
            for (LabItem item : items) {
                writer.write(item.toCsvRow());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Failed to save assets: " + e.getMessage());
        }
    }

    private void loadFromDisk() {
        if (!storageFile.exists()) return;
        items.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(storageFile))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length < 7) continue;
                String kind = parts[0];
                String tag = parts[1];
                String name = parts[2];
                String location = parts[3];
                if ("KIT".equals(kind)) {
                    String serial = parts[4];
                    boolean loaned = Boolean.parseBoolean(parts[5]);
                    String borrower = parts[6];
                    items.add(new ElectronicsKit(tag, name, location, serial, loaned, borrower));
                } else if ("CON".equals(kind)) {
                    int qty = Integer.parseInt(parts[4]);
                    int threshold = Integer.parseInt(parts[5]);
                    items.add(new ConsumablePack(tag, name, location, qty, threshold));
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load assets: " + e.getMessage());
        }
    }
}
