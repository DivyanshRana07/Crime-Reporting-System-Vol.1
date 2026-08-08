package Citizens; // Or appropriate package

public class Suspect {
    private String name;
    private String contactNumber;
    private String address;

    public Suspect(String name, String contactNumber, String address) {
        this.name = name;
        this.contactNumber = contactNumber;
        this.address = address;
    }

    public String getName() { return name; }
    public String getContactNumber() { return contactNumber; }
    public String getAddress() { return address; }

    @Override
    public String toString() {
        return "Suspect [name=" + name + ", contactNumber=" + contactNumber + ", address=" + address + "]";
    }

    // New static method to parse from String format
    public static Suspect parseFromString(String s) {
        // Example format: "Suspect [name=John Doe, contactNumber=1234567890, address=123 Main St]"
        String content = s.substring(s.indexOf("[") + 1, s.lastIndexOf("]"));
        String[] parts = content.split(", ");
        String name = "NA", contactNumber = "NA", address = "NA";
        for (String part : parts) {
            if (part.startsWith("name=")) name = part.substring("name=".length());
            else if (part.startsWith("contactNumber=")) contactNumber = part.substring("contactNumber=".length());
            else if (part.startsWith("address=")) address = part.substring("address=".length());
        }
        return new Suspect(name, contactNumber, address);
    }
}