import entity.*;
import core.LivingEntity;
import mechanics.GameUI;
import Item.*;
import Item.Consumable.Consumable;
import Item.Weapon.Weapon;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        GameUI ui = new GameUI();
        LivingEntity hero = null;

        // --- 1. CHARACTER SELECTION ---
        System.out.println("=== RPG CHARACTER SELECTION ===");
        System.out.println("1. Warrior (Strength & Stamina)\n2. Mage (Intelligence & Mana)");
        int choice = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        if (choice == 1) hero = new Warrior(name, 0, 0, 100, 1, 15);
        else hero = new Mage(name, 0, 0, 80, 1, 10);

        // --- 2. MULTI-ENEMY LIST ---
        List<Enemy> enemies = new ArrayList<>();
        enemies.add(new Enemy("Goblin", 0, 0, 40, 1, 10));
        enemies.add(new Enemy("Slime", 0, 0, 30, 1, 5));

        // --- 3. MAIN BATTLE LOOP ---
        while (hero.isAlive() && !enemies.isEmpty()) {
            Enemy target = enemies.get(0);
            boolean turnEnded = false;

            while (!turnEnded && target.isAlive() && hero.isAlive()) {
                ui.displayBattleStatus(hero, target); // Matches your screenshot
                int action = sc.nextInt();

                switch (action) {
                    case 1: // Attack
                        hero.attack(target);
                        turnEnded = true; // Ends the turn
                        break;
                    case 2: // Backpack (Does NOT end turn)
                        handleBackpack(hero, sc); 
                        break;
                    case 3: // Rest
                        if (hero instanceof Warrior) ((Warrior) hero).rest();
                        else ((Mage) hero).rest();
                        turnEnded = true; // Ends the turn
                        break;
                }
            }

            // Cleanup dead enemies
            if (!target.isAlive()) {
                System.out.println("\nVictory over " + target.getName() + "!");
                
                Item drop = target.dropLoot();
                if (drop != null) {
                    // Explicitly get the inventory based on class type
                    Inventory inv;
                    if (hero instanceof Warrior) {
                        inv = ((Warrior) hero).getBackpack();
                    } else {
                        inv = ((Mage) hero).getBackpack();
                    }
                    
                    // Now call addItem on the confirmed Inventory type
                    inv.addItem(drop);
                }
                enemies.remove(0);
            }

            // Enemy Turn
            if (!enemies.isEmpty() && hero.isAlive() && turnEnded) {
                System.out.println("\n--- Enemy Turn ---");
                enemies.get(0).attack(hero);
            }
        }
        System.out.println(hero.isAlive() ? "YOU WIN!" : "GAME OVER");
    }

    private static void handleBackpack(LivingEntity hero, Scanner sc) {
        // 1. Explicitly declare the variable
        Inventory inv;

        // 2. Use a standard if-else to assign it (Fixes the VerifyError)
        if (hero instanceof Warrior) {
            inv = ((Warrior) hero).getBackpack();
        } else if (hero instanceof Mage) {
            inv = ((Mage) hero).getBackpack();
        } else {
            return; // Should not happen
        }

        // 3. Now perform the backpack logic
        inv.showItems();
        System.out.print("Enter item # to use (0 to exit): ");
        
        if (sc.hasNextInt()) {
            int itemIdx = sc.nextInt();
            if (itemIdx > 0) {
                Item item = inv.getItem(itemIdx - 1);
                if (item != null) {
                    if (item instanceof Consumable) {
                        inv.useConsumable((Consumable) item, hero);
                    } else if (item instanceof Weapon) {
                        inv.equipWeapon((Weapon) item);
                    }
                }
            }
        } else {
            sc.next(); // Clear invalid input
        }
    }
}