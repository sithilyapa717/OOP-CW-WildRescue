package wildrescue.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Console input
public class InputHelper {
    private final Scanner scanner = new Scanner(System.in);

    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Input closed.");
        }
        return scanner.nextLine().trim();
    }

    public String readNonEmpty(String prompt) {
        String text = readLine(prompt);
        while (text.isEmpty()) {
            System.out.println("  This cannot be empty. Please try again.");
            text = readLine(prompt);
        }
        return text;
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readLine(prompt);
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("  Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  That is not a whole number. Please try again.");
            }
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            String text = readLine(prompt + " (yes/no): ").toLowerCase();
            if (text.equals("yes") || text.equals("y")) {
                return true;
            }
            if (text.equals("no") || text.equals("n")) {
                return false;
            }
            System.out.println("  Please answer yes or no.");
        }
    }

    public int chooseIndex(String title, Object[] options) {
        System.out.println(title);
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }
        int choice = readInt("Choose 1-" + options.length + ": ", 1, options.length);
        return choice - 1;
    }

    public List<Integer> chooseIndexes(String title, Object[] options) {
        System.out.println(title);
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }
        while (true) {
            String text = readLine("Enter numbers separated by spaces (or press Enter for none): ");
            List<Integer> picked = new ArrayList<Integer>();
            if (text.isEmpty()) {
                return picked;
            }
            String[] parts = text.replace(',', ' ').split("\\s+");
            boolean allGood = true;
            for (int i = 0; i < parts.length; i++) {
                try {
                    int number = Integer.parseInt(parts[i]);
                    if (number < 1 || number > options.length) {
                        allGood = false;
                    } else if (!picked.contains(number - 1)) {
                        picked.add(number - 1);
                    }
                } catch (NumberFormatException e) {
                    allGood = false;
                }
            }
            if (allGood) {
                return picked;
            }
            System.out.println("  Please use only the numbers shown above.");
        }
    }
}
