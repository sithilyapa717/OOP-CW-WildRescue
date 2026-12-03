package wildrescue.model;

import wildrescue.exception.InvalidReporterException;
import wildrescue.util.CsvText;

// Incident reporter
public class Reporter {
    private final String name;
    private final String phone;

    public Reporter(String name, String phone) throws InvalidReporterException {
        String cleanName = CsvText.clean(name);
        String cleanPhone = CsvText.clean(phone);
        if (cleanName.isEmpty()) {
            throw new InvalidReporterException("The reporter's name is missing.");
        }
        if (!isValidPhone(cleanPhone)) {
            throw new InvalidReporterException("Invalid phone number: '" + cleanPhone
                    + "'. Use 7 to 15 digits (a leading + is allowed).");
        }
        this.name = cleanName;
        this.phone = cleanPhone;
    }

    private static boolean isValidPhone(String text) {
        String digits = text;
        if (digits.startsWith("+")) {
            digits = digits.substring(1);
        }
        if (digits.length() < 7 || digits.length() > 15) {
            return false;
        }
        for (int i = 0; i < digits.length(); i++) {
            if (!Character.isDigit(digits.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    @Override
    public String toString() {
        return name + " (" + phone + ")";
    }
}
