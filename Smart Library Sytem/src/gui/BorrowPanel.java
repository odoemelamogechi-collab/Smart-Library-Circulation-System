package gui;

import controller.BorrowController;
import controller.LibraryManager;
import model.UserAccount;
import utils.IDGenerator;

import javax.swing.*;
import java.awt.*;

/**
 * "Borrow/Return" tab. Uses GridBagLayout for a clean form, and demonstrates
 * event-driven programming (button clicks) plus input validation via dialogs.
 */
public class BorrowPanel extends JPanel {

    private final LibraryManager manager;
    private final BorrowController borrowController;
    private final ViewItemsPanel viewItemsPanel; // so we can refresh the table after borrow/return

    private final JTextField itemIdField = new JTextField(12);
    private final JComboBox<UserAccount> userCombo = new JComboBox<>();
    private final JTextField newUserNameField = new JTextField(12);
    private final JLabel resultLabel = new JLabel(" ");

    public BorrowPanel(LibraryManager manager, BorrowController borrowController, ViewItemsPanel viewItemsPanel) {
        this.manager = manager;
        this.borrowController = borrowController;
        this.viewItemsPanel = viewItemsPanel;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; form.add(new JLabel("Item ID:"), gc);
        gc.gridx = 1; form.add(itemIdField, gc);
        itemIdField.setToolTipText("e.g. ITM-0001 - see the ID column in View Items");

        gc.gridx = 0; gc.gridy = 1; form.add(new JLabel("User:"), gc);
        gc.gridx = 1; form.add(userCombo, gc);

        gc.gridx = 0; gc.gridy = 2; form.add(new JLabel("New user name:"), gc);
        gc.gridx = 1; form.add(newUserNameField, gc);

        JButton registerButton = new JButton("Register User");
        registerButton.setMnemonic('R');
        registerButton.setToolTipText("Create a new patron account");
        registerButton.addActionListener(e -> registerUser());
        gc.gridx = 1; gc.gridy = 3; form.add(registerButton, gc);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton borrowButton = new JButton("Borrow");
        borrowButton.setMnemonic('B');
        borrowButton.setToolTipText("Borrow the item for the selected user");
        borrowButton.addActionListener(e -> doBorrow());

        JButton returnButton = new JButton("Return");
        returnButton.setMnemonic('T');
        returnButton.setToolTipText("Return the item; next reservation holder gets it automatically");
        returnButton.addActionListener(e -> doReturn());

        buttonRow.add(borrowButton);
        buttonRow.add(returnButton);

        add(form, BorderLayout.NORTH);
        add(buttonRow, BorderLayout.CENTER);
        add(resultLabel, BorderLayout.SOUTH);
    }

    private void registerUser() {
        String name = newUserNameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a name for the new user.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        UserAccount user = manager.registerUser(name);
        userCombo.addItem(user);
        userCombo.setSelectedItem(user);
        newUserNameField.setText("");
        resultLabel.setText("Registered new user: " + user);
    }

    private void doBorrow() {
        String itemId = itemIdField.getText().trim();
        UserAccount user = (UserAccount) userCombo.getSelectedItem();
        if (itemId.isEmpty() || user == null) {
            JOptionPane.showMessageDialog(this, "Please provide an item ID and select a user.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BorrowController.Result result = borrowController.borrow(itemId, user.getUserId());
        handleResult(result, "borrowed");
    }

    private void doReturn() {
        String itemId = itemIdField.getText().trim();
        UserAccount user = (UserAccount) userCombo.getSelectedItem();
        if (itemId.isEmpty() || user == null) {
            JOptionPane.showMessageDialog(this, "Please provide an item ID and select a user.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BorrowController.Result result = borrowController.returnItem(itemId, user.getUserId());
        handleResult(result, "returned");
    }

    private void handleResult(BorrowController.Result result, String verb) {
        switch (result) {
            case SUCCESS:
                resultLabel.setText("Item successfully " + verb + ".");
                break;
            case RESERVED:
                resultLabel.setText("Item currently borrowed - user added to reservation queue.");
                break;
            case NOT_FOUND:
                JOptionPane.showMessageDialog(this, "No item found with that ID.", "Error", JOptionPane.ERROR_MESSAGE);
                break;
            case USER_NOT_FOUND:
                JOptionPane.showMessageDialog(this, "Selected user was not found.", "Error", JOptionPane.ERROR_MESSAGE);
                break;
            case NOT_BORROWABLE:
                JOptionPane.showMessageDialog(this, "This item type cannot be borrowed.", "Error", JOptionPane.ERROR_MESSAGE);
                break;
            case NOT_BORROWED:
                JOptionPane.showMessageDialog(this, "That item is not currently borrowed.", "Error", JOptionPane.ERROR_MESSAGE);
                break;
        }
        viewItemsPanel.refresh();
    }
}
