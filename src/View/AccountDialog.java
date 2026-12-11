package View;

import Model.Account;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;

/**
 * Modálny dialóg pre vytvorenie nového obchodného účtu
 * Zdroj (AI:W): celá trieda a jej metódy vygenerované pomocou AI (Google Antigravity / Gemini, podrobnosti v AI_USAGE.md)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.2.0
 */
public class AccountDialog extends JDialog
{
    private static final long serialVersionUID = 1L;
    private static final String[] CURRENCIES = {"USD", "EUR", "GBP", "CZK", "CHF"};

    private final JTextField nameField;
    private final JTextField brokerField;
    private final JTextField initialBalanceField;
    private final JComboBox<String> currencyCombo;

    private Account resultAccount;

    public AccountDialog(Frame owner)
    {
        super(owner, "Nový obchodný účet", true);
        setSize(440, 330);
        setMinimumSize(new Dimension(400, 300));
        setLocationRelativeTo(owner);
        setResizable(true);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel header = Theme.createSectionLabel("Vytvoriť nový účet");
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG_SURFACE);
        form.setBorder(Theme.createCardBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = Theme.createTextField(18);
        brokerField = Theme.createTextField(18);
        initialBalanceField = Theme.createTextField(18);
        initialBalanceField.setText("10000");
        currencyCombo = new JComboBox<>(CURRENCIES);
        currencyCombo.setEditable(true);
        Theme.styleComboBox(currencyCombo);

        addRow(form, gbc, 0, "Názov účtu *", nameField);
        addRow(form, gbc, 1, "Broker *", brokerField);
        addRow(form, gbc, 2, "Počiatočný zostatok *", initialBalanceField);
        addRow(form, gbc, 3, "Mena *", currencyCombo);

        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Theme.BG_APP);

        JButton cancelBtn = Theme.createSecondaryButton("Zrušiť");
        cancelBtn.addActionListener(e -> dispose());

        JButton saveBtn = Theme.createPrimaryButton("Vytvoriť účet");
        saveBtn.addActionListener(e -> onSave());

        actions.add(cancelBtn);
        actions.add(saveBtn);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(saveBtn);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, java.awt.Component field)
    {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_BODY);
        label.setForeground(Theme.TEXT_SECONDARY);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void onSave()
    {
        String name = nameField.getText().trim();
        String broker = brokerField.getText().trim();
        String balText = initialBalanceField.getText().trim().replace(",", ".");
        Object currObj = currencyCombo.getSelectedItem();
        String currency = currObj != null ? currObj.toString().trim().toUpperCase() : "";

        if (name.isEmpty())
        {
            showError("Názov účtu je povinný.");
            return;
        }
        if (broker.isEmpty())
        {
            showError("Broker je povinný.");
            return;
        }
        BigDecimal balance;
        try
        {
            balance = new BigDecimal(balText);
            if (balance.compareTo(BigDecimal.ZERO) < 0)
            {
                showError("Počiatočný zostatok nesmie byť záporný.");
                return;
            }
        }
        catch (NumberFormatException ex)
        {
            showError("Neplatný formát počiatočného zostatku.");
            return;
        }
        if (currency.isEmpty())
        {
            showError("Mena účtu je povinná.");
            return;
        }

        Account account = new Account();
        account.setName(name);
        account.setBroker(broker);
        account.setInitialBalance(balance);
        account.setCurrency(currency);

        this.resultAccount = account;
        dispose();
    }

    private void showError(String message)
    {
        JOptionPane.showMessageDialog(this, message, "Chyba validácie", JOptionPane.WARNING_MESSAGE);
    }

    public Account getResultAccount()
    {
        return resultAccount;
    }
}
