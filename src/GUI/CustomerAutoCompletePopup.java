package GUI;

import Data.AddressBook;
import Data.CustomerInfo;
import javafx.geometry.Bounds;
import javafx.scene.Scene;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.text.Text;
import javafx.stage.Popup;
import javafx.stage.Window;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class CustomerAutoCompletePopup {

    public static final int DEFAULT_MAX_SUGGESTIONS = 5;
    private static final double CELL_HEIGHT = 36.0;
    private static final double MAX_POPUP_WIDTH = 750.0;
    private static final double CONTENT_HORIZONTAL_PADDING = 36.0;
    private static final String SEPARATOR = "  \u2022  ";

    private final TextField textField;
    private final AddressBook addressBook;
    private final AddressBook.SearchField searchField;
    private final int maxSuggestions;
    private final BooleanSupplier isSuppressed;
    private final Consumer<CustomerInfo> onSelect;

    private final Popup popup;
    private final ListView<CustomerInfo> listView;

    public CustomerAutoCompletePopup(TextField textField,
                                     AddressBook addressBook,
                                     AddressBook.SearchField searchField,
                                     BooleanSupplier isSuppressed,
                                     Consumer<CustomerInfo> onSelect) {
        this(textField, addressBook, searchField, DEFAULT_MAX_SUGGESTIONS, isSuppressed, onSelect);
    }

    public CustomerAutoCompletePopup(TextField textField,
                                     AddressBook addressBook,
                                     AddressBook.SearchField searchField,
                                     int maxSuggestions,
                                     BooleanSupplier isSuppressed,
                                     Consumer<CustomerInfo> onSelect) {
        this.textField = textField;
        this.addressBook = addressBook;
        this.searchField = searchField;
        this.maxSuggestions = maxSuggestions;
        this.isSuppressed = isSuppressed;
        this.onSelect = onSelect;

        this.listView = createListView();
        this.popup = new Popup();
        this.popup.setAutoFix(true);
        this.popup.setAutoHide(true);
        this.popup.setHideOnEscape(true);
        this.popup.getContent().add(listView);

        attachListeners();
    }

    private ListView<CustomerInfo> createListView() {
        ListView<CustomerInfo> view = new ListView<>();
        view.getStyleClass().add("customer-autocomplete-list");
        view.setFocusTraversable(false);
        view.setFixedCellSize(CELL_HEIGHT);
        view.setCellFactory(lv -> {
            ListCell<CustomerInfo> cell = new ListCell<>() {
                @Override
                protected void updateItem(CustomerInfo item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : formatSuggestion(item));
                }
            };
            cell.setPrefWidth(0);
            cell.setMaxWidth(Double.MAX_VALUE);
            cell.setOnMousePressed(event -> {
                if (event.getButton() == MouseButton.PRIMARY && !cell.isEmpty() && cell.getItem() != null) {
                    selectCustomer(cell.getItem());
                    event.consume();
                }
            });
            return cell;
        });
        return view;
    }

    private void attachListeners() {
        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (isSuppressed.getAsBoolean() || !textField.isFocused()) {
                hide();
                return;
            }
            updateSuggestions(newValue);
        });

        textField.focusedProperty().addListener((observable, oldFocused, newFocused) -> {
            if (!newFocused) {
                hide();
            }
        });

        textField.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
    }

    private void handleKeyPressed(KeyEvent event) {
        if (!popup.isShowing()) {
            return;
        }
        int itemCount = listView.getItems().size();
        KeyCode code = event.getCode();
        if (code == KeyCode.DOWN) {
            if (itemCount > 0) {
                int current = listView.getSelectionModel().getSelectedIndex();
                int next = (current < 0 || current >= itemCount - 1) ? 0 : current + 1;
                listView.getSelectionModel().select(next);
                listView.scrollTo(next);
                event.consume();
            }
        } else if (code == KeyCode.UP) {
            if (itemCount > 0) {
                int current = listView.getSelectionModel().getSelectedIndex();
                int prev = (current <= 0) ? itemCount - 1 : current - 1;
                listView.getSelectionModel().select(prev);
                listView.scrollTo(prev);
                event.consume();
            }
        } else if (code == KeyCode.ENTER) {
            CustomerInfo selected = listView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                selectCustomer(selected);
                event.consume();
            } else {
                hide();
            }
        } else if (code == KeyCode.ESCAPE) {
            hide();
            event.consume();
        } else if (code == KeyCode.TAB) {
            hide();
        }
    }

    private void updateSuggestions(String query) {
        List<CustomerInfo> matches = addressBook.search(searchField, query, maxSuggestions);
        if (matches.isEmpty()) {
            hide();
            return;
        }
        showSuggestions(matches);
    }

    private void showSuggestions(List<CustomerInfo> matches) {
        Scene ownerScene = textField.getScene();
        Window ownerWindow = ownerScene != null ? ownerScene.getWindow() : null;
        if (ownerWindow == null || !ownerWindow.isShowing()) {
            hide();
            return;
        }

        Bounds bounds = textField.localToScreen(textField.getBoundsInLocal());
        if (bounds == null) {
            hide();
            return;
        }

        popup.getScene().getStylesheets().setAll(ownerScene.getStylesheets());

        listView.getItems().setAll(matches);
        listView.getSelectionModel().clearSelection();

        double minWidth = Math.max(textField.getWidth(), 250.0);
        double popupWidth = calculatePopupWidth(matches, minWidth);
        double popupHeight = matches.size() * CELL_HEIGHT + 4.0;

        listView.setMinWidth(minWidth);
        listView.setPrefWidth(popupWidth);
        listView.setMaxWidth(MAX_POPUP_WIDTH);
        listView.setMinHeight(popupHeight);
        listView.setPrefHeight(popupHeight);
        listView.setMaxHeight(popupHeight);

        popup.show(textField, bounds.getMinX(), bounds.getMaxY());
        popup.sizeToScene();
    }

    private double calculatePopupWidth(List<CustomerInfo> matches, double minWidth) {
        double maxContentWidth = minWidth;
        Text measureText = new Text();
        if (textField.getFont() != null) {
            measureText.setFont(textField.getFont());
        }
        for (CustomerInfo match : matches) {
            measureText.setText(formatSuggestion(match));
            double width = measureText.getLayoutBounds().getWidth() + CONTENT_HORIZONTAL_PADDING;
            if (width > maxContentWidth) {
                maxContentWidth = width;
            }
        }
        return Math.min(maxContentWidth, MAX_POPUP_WIDTH);
    }

    private void selectCustomer(CustomerInfo selected) {
        hide();
        onSelect.accept(selected);
        String text = textField.getText();
        textField.positionCaret(text != null ? text.length() : 0);
    }

    public void hide() {
        if (popup.isShowing()) {
            popup.hide();
        }
    }

    public static String formatSuggestion(CustomerInfo customer) {
        if (customer == null) {
            return "";
        }
        List<String> parts = new ArrayList<>(3);
        addIfNotBlank(parts, customer.getName());
        addIfNotBlank(parts, customer.getPhone());
        addIfNotBlank(parts, customer.getEmail());
        return String.join(SEPARATOR, parts);
    }

    private static void addIfNotBlank(List<String> parts, String value) {
        if (value != null) {
            String trimmed = value.trim();
            if (!trimmed.isEmpty()) {
                parts.add(trimmed);
            }
        }
    }
}
