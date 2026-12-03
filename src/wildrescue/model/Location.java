package wildrescue.model;

import wildrescue.exception.MissingLocationException;
import wildrescue.util.CsvText;

// Incident location
public class Location {
    private final String description;
    private final LocationType type;

    public Location(String description, LocationType type) throws MissingLocationException {
        String cleaned = CsvText.clean(description);
        if (cleaned.isEmpty()) {
            throw new MissingLocationException("The location description is missing.");
        }
        if (type == null) {
            throw new MissingLocationException("The location type is missing.");
        }
        this.description = cleaned;
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public LocationType getType() {
        return type;
    }

    @Override
    public String toString() {
        return description + " [" + type.getDisplayName() + "]";
    }
}
