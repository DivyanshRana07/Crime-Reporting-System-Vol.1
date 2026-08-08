package Citizens; // Or appropriate package

public class Witness {
    private String name;
    private String contactNumber;
    private String address;

    public Witness(String name, String contactNumber, String address) {
        this.name = name;
        this.contactNumber = contactNumber;
        this.address = address;
    }

    public String getName() { return name; }
    public String getContactNumber() { return contactNumber; }
    public String getAddress() { return address; }

    @Override
    public String toString() {
        return "Witness [name=" + name + ", contactNumber=" + contactNumber + ", address=" + address + "]";
    }

    public static Witness parseFromString(String s) {
        String content = s.substring(s.indexOf("[") + 1, s.lastIndexOf("]"));
        String[] parts = content.split(", ");
        String name = "NA", contactNumber = "NA", address = "NA";
        for (String part : parts) {
            if (part.startsWith("name=")) name = part.substring("name=".length());
            else if (part.startsWith("contactNumber=")) contactNumber = part.substring("contactNumber=".length());
            else if (part.startsWith("address=")) address = part.substring("address=".length());
        }
        return new Witness(name, contactNumber, address);
    }
}