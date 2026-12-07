package Data;

import GUI.CustomerAutoCompletePopup;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class AddressBookSearchTest {

    private AddressBook addressBook;

    @Before
    public void setUp() {
        addressBook = new AddressBook(Arrays.asList(
                new CustomerInfo("Alice Anderson", "604-123-4567", "alice@gmail.com"),
                new CustomerInfo("Bob Brown", "778-555-4567", "bob@example.com"),
                new CustomerInfo("Charlie Chen", "(604) 987-6543", "charlie.chen@yahoo.com"),
                new CustomerInfo("David Davis", "604-111-2222", ""),
                new CustomerInfo("Emma Evans", "", "emma@gmail.com"),
                new CustomerInfo("Frank Foster", "604-333-4567", "frank@gmail.com"),
                new CustomerInfo("Grace Green", "604-444-4567", "grace@gmail.com"),
                new CustomerInfo("Hannah Hill", "604-555-4567", "hannah@gmail.com"),
                new CustomerInfo("Ian Irwin", "604-666-4567", "ian@gmail.com")
        ));
    }

    @Test
    public void testSearchByNameSubstringCaseInsensitive() {
        List<CustomerInfo> results = addressBook.search(AddressBook.SearchField.NAME, "ER", 5);
        assertEquals(2, results.size());
        assertEquals("Alice Anderson", results.get(0).getName());
        assertEquals("Frank Foster", results.get(1).getName());
    }

    @Test
    public void testSearchByNameSingleCharacterRespectsLimit() {
        List<CustomerInfo> results = addressBook.search(AddressBook.SearchField.NAME, "a", 5);
        assertEquals(5, results.size());
    }

    @Test
    public void testSearchByNameDoesNotMatchPhoneOrEmail() {
        assertTrue(addressBook.search(AddressBook.SearchField.NAME, "4567", 5).isEmpty());
        assertTrue(addressBook.search(AddressBook.SearchField.NAME, "gmail", 5).isEmpty());
    }

    @Test
    public void testSearchByPhoneLastFourDigits() {
        List<CustomerInfo> results = addressBook.search(AddressBook.SearchField.PHONE, "4567", 5);
        assertEquals(5, results.size());
        assertEquals("Alice Anderson", results.get(0).getName());
        assertEquals("Bob Brown", results.get(1).getName());
        assertEquals("Frank Foster", results.get(2).getName());
        assertEquals("Grace Green", results.get(3).getName());
        assertEquals("Hannah Hill", results.get(4).getName());
    }

    @Test
    public void testSearchByPhoneIgnoresFormatting() {
        List<CustomerInfo> results = addressBook.search(AddressBook.SearchField.PHONE, "1234567", 5);
        assertEquals(1, results.size());
        assertEquals("Alice Anderson", results.get(0).getName());

        List<CustomerInfo> formattedResults = addressBook.search(AddressBook.SearchField.PHONE, "604 987", 5);
        assertEquals(1, formattedResults.size());
        assertEquals("Charlie Chen", formattedResults.get(0).getName());
    }

    @Test
    public void testSearchByPhoneDoesNotMatchNameOrEmail() {
        assertTrue(addressBook.search(AddressBook.SearchField.PHONE, "Alice", 5).isEmpty());
        assertTrue(addressBook.search(AddressBook.SearchField.PHONE, "gmail", 5).isEmpty());
    }

    @Test
    public void testSearchByEmailSubstring() {
        List<CustomerInfo> results = addressBook.search(AddressBook.SearchField.EMAIL, "GMAIL", 5);
        assertEquals(5, results.size());
        assertEquals("Alice Anderson", results.get(0).getName());
        assertEquals("Emma Evans", results.get(1).getName());

        List<CustomerInfo> yahooResults = addressBook.search(AddressBook.SearchField.EMAIL, "yahoo", 5);
        assertEquals(1, yahooResults.size());
        assertEquals("Charlie Chen", yahooResults.get(0).getName());
    }

    @Test
    public void testSearchByEmailDoesNotMatchNameOrPhone() {
        assertTrue(addressBook.search(AddressBook.SearchField.EMAIL, "Davis", 5).isEmpty());
        assertTrue(addressBook.search(AddressBook.SearchField.EMAIL, "4567", 5).isEmpty());
    }

    @Test
    public void testEmptyAndBlankQueriesReturnEmpty() {
        assertTrue(addressBook.search(AddressBook.SearchField.NAME, "", 5).isEmpty());
        assertTrue(addressBook.search(AddressBook.SearchField.NAME, "   ", 5).isEmpty());
        assertTrue(addressBook.search(AddressBook.SearchField.NAME, null, 5).isEmpty());
        assertTrue(addressBook.search(AddressBook.SearchField.NAME, "a", 0).isEmpty());
    }

    @Test
    public void testFormatSuggestionSingleLine() {
        assertEquals("FirstName LastName  \u2022  604-123-4567  \u2022  first.last@gmail.com",
                CustomerAutoCompletePopup.formatSuggestion(CustomerInfo.getSAMPLE()));
        assertEquals("David Davis  \u2022  604-111-2222",
                CustomerAutoCompletePopup.formatSuggestion(new CustomerInfo("David Davis", "604-111-2222", "")));
        assertEquals("Emma Evans  \u2022  emma@gmail.com",
                CustomerAutoCompletePopup.formatSuggestion(new CustomerInfo("Emma Evans", "", "emma@gmail.com")));
        assertEquals("Only Name",
                CustomerAutoCompletePopup.formatSuggestion(new CustomerInfo("Only Name", "", "")));
        assertEquals("", CustomerAutoCompletePopup.formatSuggestion(null));
    }
}
