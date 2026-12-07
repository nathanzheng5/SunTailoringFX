package scripts;

import Data.AddressBook;
import Data.CustomerInfo;
import Data.Database;

import java.util.Random;

public class GenerateFakeCustomers {

    private static final String[] FIRST_NAMES = {
            "Olivia", "Liam", "Emma", "Noah", "Sophia", "Ethan", "Ava", "Lucas",
            "Isabella", "Mason", "Mia", "Logan", "Charlotte", "James", "Amelia", "Benjamin",
            "Harper", "Elijah", "Evelyn", "Daniel", "Abigail", "Matthew", "Emily", "Henry",
            "Chloe", "Sebastian", "Grace", "Alexander", "Lily", "Michael", "Hannah", "David",
            "Zoey", "Joseph", "Natalie", "Samuel", "Victoria", "Andrew", "Audrey", "Ryan",
            "Claire", "Kevin", "Sarah", "Jason", "Rachel", "Eric", "Megan", "Brian",
            "Lauren", "Justin"
    };

    private static final String[] LAST_NAMES = {
            "Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis",
            "Rodriguez", "Martinez", "Hernandez", "Lopez", "Gonzalez", "Wilson", "Anderson", "Thomas",
            "Taylor", "Moore", "Jackson", "Martin", "Lee", "Perez", "Thompson", "White",
            "Harris", "Sanchez", "Clark", "Ramirez", "Lewis", "Robinson", "Walker", "Young",
            "Allen", "King", "Wright", "Scott", "Torres", "Nguyen", "Hill", "Flores",
            "Green", "Adams", "Nelson", "Baker", "Hall", "Rivera", "Campbell", "Mitchell",
            "Chen", "Patel"
    };

    private static final String[] AREA_CODES = {"604", "778", "236"};

    private static final String[] EMAIL_DOMAINS = {
            "gmail.com", "outlook.com", "yahoo.com", "hotmail.com", "icloud.com"
    };

    public static void main(String[] args) {
        int numCustomers = 50;
        if (args.length > 0) {
            numCustomers = Integer.parseInt(args[0]);
        }

        AddressBook addressBook = AddressBook.load();
        int initialSize = addressBook.getEntries().size();

        Random random = new Random();
        int added = 0;
        int attempts = 0;
        int maxAttempts = numCustomers * 10;

        while (added < numCustomers && attempts < maxAttempts) {
            attempts++;
            String firstName = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
            String lastName = LAST_NAMES[random.nextInt(LAST_NAMES.length)];
            String name = firstName + " " + lastName;

            String areaCode = AREA_CODES[random.nextInt(AREA_CODES.length)];
            int exchange = 200 + random.nextInt(800);
            int subscriber = random.nextInt(10000);
            String phone = String.format("%s-%03d-%04d", areaCode, exchange, subscriber);

            String domain = EMAIL_DOMAINS[random.nextInt(EMAIL_DOMAINS.length)];
            String emailSuffix = random.nextInt(5) == 0 ? String.valueOf(10 + random.nextInt(90)) : "";
            String email = (firstName + "." + lastName + emailSuffix + "@" + domain).toLowerCase();

            if (addressBook.add(new CustomerInfo(name, phone, email))) {
                added++;
            }
        }

        addressBook.save();
        Database.getInstance().close();

        System.out.println("Added " + added + " fake customers (total in address book: "
                + (initialSize + added) + ")");
    }
}
