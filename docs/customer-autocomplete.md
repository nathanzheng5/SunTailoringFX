# Customer Auto-Complete (Type-and-Prompt)

Live address book suggestions appear in a floating dropdown below the **Name**, **Phone**, or **Email** field as you type, letting you quickly fill customer details on an invoice without opening the Address Book dialog.

## Architecture

```
TextField (Name / Phone / Email)
   │  textProperty, focusedProperty, KEY_PRESSED filter
   ▼
CustomerAutoCompletePopup
   ├── queries ──▶ AddressBook.search(SearchField, query, 5)
   ├── renders ──▶ Popup + ListView<CustomerInfo> (single-line: Name • Phone • Email)
   └── selects ──▶ SunTailoringGUIController.applyCustomerSuggestion(...)
```

## How It Works

### 1. Field-Specific Search (`AddressBook`)
- `AddressBook.search(SearchField, query, maxResults)` filters the in-memory `entries` list (already sorted by name) and stops once `maxResults` (`5`) matches are found.
- Each field searches only its own attribute using case-insensitive substring matching:
  - `NAME` → `customer.getName()`
  - `EMAIL` → `customer.getEmail()`
  - `PHONE` → checks both the raw `customer.getPhone()` string and a digit-only normalized form (`stripNonDigits`), so typing `4567` or `604123` matches `(604) 123-4567`.

### 2. Popup & Focus Handling (`CustomerAutoCompletePopup`)
- Uses a JavaFX `Popup` hosting a `ListView<CustomerInfo>` with `focusTraversable = false`, keeping cursor and typing focus in the `TextField`.
- **Triggering:** Listens to `textProperty()` and queries from the 1st non-whitespace character, only when the field is focused and suppression is off.
- **Display & Sizing:** Each cell renders `Name  •  Phone  •  Email` (omitting blank fields). Width expands to fit the longest row (clamped between field width and `750px`), and height fits the number of rows (`1–5`).
- **Keyboard Navigation:** A `KeyEvent.KEY_PRESSED` filter on the `TextField` handles `Up`/`Down` to cycle selection, `Enter` to commit a highlighted item (or dismiss if none is selected), and `Esc`/`Tab` to hide.
- **Mouse Selection:** Cells commit on `MOUSE_PRESSED` rather than `MOUSE_CLICKED` so selection fires before focus-loss hides the popup.

### 3. Suppression & State Integrity (`SunTailoringGUIController`)
- `CustomerInfo` properties are bidirectionally bound to all three text fields. When a suggestion is applied (`applyCustomerSuggestion`), `suspendCustomerAutoComplete` is enabled and all popups are hidden before calling `CustomerInfo.setFrom(...)`, preventing the phone/email/name updates from re-triggering search.
- `setActiveInvoice` (opening an existing invoice or clicking **New Invoice**) and Address Book dialog selection also hide/suppress the popups so programmatic updates never open suggestions.

### 4. Theme Integration
- Before `popup.show(...)`, the popup scene copies the owner `Scene`'s active stylesheets so toggling between `LightTheme.css` and `DarkTheme.css` applies automatically via the `.customer-autocomplete-list` rules.
