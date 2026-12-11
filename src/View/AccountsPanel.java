package View;

import Controller.AccountController;
import Model.Account;
import Service.AccountService;
import Service.TradeService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Pohľad správy obchodných účtov (vytváranie, výber aktívneho účtu, mazanie)
 * Zdroj (AI:W): celá trieda a jej metódy vygenerované pomocou AI (Google Antigravity / Gemini, podrobnosti v AI_USAGE.md)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.2.0
 */
public class AccountsPanel extends JPanel
{
    private static final long serialVersionUID = 1L;

    private final AccountController accountController;
    private final AccountService accountService;
    private final TradeService tradeService;
    private final Consumer<UUID> onSelectActiveAccount;
    private final Runnable onDataChanged;

    private final AccountTableModel tableModel;
    private final JTable table;
    private final JLabel summaryLabel;

    public AccountsPanel(AccountController accountController,
                         AccountService accountService,
                         TradeService tradeService,
                         Consumer<UUID> onSelectActiveAccount,
                         Runnable onDataChanged)
    {
        this.accountController = accountController;
        this.accountService = accountService;
        this.tradeService = tradeService;
        this.onSelectActiveAccount = onSelectActiveAccount;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Hlavička + akčná lišta na vlastnom riadku (aby sa tlačidlá nikdy neořezali)
        JPanel headerArea = new JPanel(new BorderLayout(0, 12));
        headerArea.setBackground(Theme.BG_APP);

        JPanel titleBox = new JPanel(new BorderLayout(0, 4));
        titleBox.setBackground(Theme.BG_APP);
        titleBox.add(Theme.createTitleLabel("Obchodné účty"), BorderLayout.NORTH);
        titleBox.add(Theme.createMutedLabel("Správa účtov, zostatkov a prepínanie aktívneho účtu"), BorderLayout.SOUTH);
        headerArea.add(titleBox, BorderLayout.NORTH);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        actionBar.setBackground(Theme.BG_SURFACE);
        actionBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        JButton addBtn = Theme.createPrimaryButton("+ Nový účet");
        addBtn.addActionListener(e -> openCreateAccountDialog());

        JButton activateBtn = Theme.createSecondaryButton("Vybrať ako aktívny");
        activateBtn.addActionListener(e -> onActivateSelected());

        JButton deleteBtn = Theme.createDangerButton("Zmazať účet");
        deleteBtn.addActionListener(e -> onDeleteSelected());

        actionBar.add(addBtn);
        actionBar.add(activateBtn);
        actionBar.add(deleteBtn);
        headerArea.add(actionBar, BorderLayout.SOUTH);

        add(headerArea, BorderLayout.NORTH);

        // Tabuľka účtov
        tableModel = new AccountTableModel();
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(6).setCellRenderer(new ActiveStatusRenderer());

        table.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                if (e.getClickCount() == 2 && table.getSelectedRow() != -1)
                {
                    onActivateSelected();
                }
            }
        });

        JScrollPane scroll = Theme.createStyledScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        summaryLabel = Theme.createMutedLabel("Počet účtov: 0");
        add(summaryLabel, BorderLayout.SOUTH);
    }

    public void updateView(Account activeAccount)
    {
        accountController.refreshAccounts();
        List<Account> accounts = accountController.getAccounts();
        UUID activeId = activeAccount != null ? activeAccount.getId() : null;

        List<AccountRow> rows = new ArrayList<>();
        for (Account acc : accounts)
        {
            BigDecimal currentBal = accountService.calculateBalance(acc.getId());
            int tradeCount = tradeService.getTrades(acc.getId()).size();
            boolean isActive = activeId != null && activeId.equals(acc.getId());
            rows.add(new AccountRow(acc, currentBal, tradeCount, isActive));
        }

        tableModel.setRows(rows);
        summaryLabel.setText("Počet účtov: " + rows.size()
                + "  •  Dvojklikom na riadok nastavíte účet ako aktívny.");
    }

    private Account getSelectedAccount()
    {
        int row = table.getSelectedRow();
        if (row < 0)
        {
            return null;
        }
        return tableModel.getAccountAt(row);
    }

    private Frame getOwnerFrame()
    {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }

    public void openCreateAccountDialog()
    {
        AccountDialog dialog = new AccountDialog(getOwnerFrame());
        dialog.setVisible(true);

        Account draft = dialog.getResultAccount();
        if (draft == null)
        {
            return;
        }

        try
        {
            accountController.setDraftAccount(draft);
            accountController.createAccount();
            onSelectActiveAccount.accept(draft.getId());
            onDataChanged.run();
        }
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(this, "Nepodarilo sa vytvoriť účet: " + ex.getMessage(),
                    "Chyba", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onActivateSelected()
    {
        Account selected = getSelectedAccount();
        if (selected == null)
        {
            JOptionPane.showMessageDialog(this, "Vyberte účet v tabuľke.",
                    "Upozornenie", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        onSelectActiveAccount.accept(selected.getId());
        onDataChanged.run();
    }

    private void onDeleteSelected()
    {
        Account selected = getSelectedAccount();
        if (selected == null)
        {
            JOptionPane.showMessageDialog(this, "Vyberte účet v tabuľke, ktorý chcete zmazať.",
                    "Upozornenie", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Naozaj chcete zmazať účet \"" + selected.getName()
                        + "\"?\nVšetky obchody patriace k tomuto účtu budú taktiež natrvalo zmazané!",
                "Potvrdenie zmazania účtu",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION)
        {
            return;
        }

        try
        {
            accountController.selectAccount(selected.getId());
            accountController.deleteAccount();
            onDataChanged.run();
        }
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(this, "Nepodarilo sa zmazať účet: " + ex.getMessage(),
                    "Chyba", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class AccountRow
    {
        final Account account;
        final BigDecimal currentBalance;
        final int tradeCount;
        final boolean active;

        AccountRow(Account account, BigDecimal currentBalance, int tradeCount, boolean active)
        {
            this.account = account;
            this.currentBalance = currentBalance;
            this.tradeCount = tradeCount;
            this.active = active;
        }
    }

    private static class AccountTableModel extends AbstractTableModel
    {
        private static final long serialVersionUID = 1L;
        private static final String[] COLUMNS = {
                "Názov účtu", "Broker", "Mena", "Počiatočný zostatok",
                "Aktuálny zostatok", "Počet obchodov", "Stav"
        };

        private List<AccountRow> rows = new ArrayList<>();

        public void setRows(List<AccountRow> rows)
        {
            this.rows = rows != null ? rows : new ArrayList<>();
            fireTableDataChanged();
        }

        public Account getAccountAt(int rowIndex)
        {
            if (rowIndex < 0 || rowIndex >= rows.size())
            {
                return null;
            }
            return rows.get(rowIndex).account;
        }

        @Override
        public int getRowCount()
        {
            return rows.size();
        }

        @Override
        public int getColumnCount()
        {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column)
        {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex)
        {
            AccountRow row = rows.get(rowIndex);
            Account acc = row.account;
            String curr = acc.getCurrency();
            switch (columnIndex)
            {
                case 0:
                    return acc.getName();
                case 1:
                    return acc.getBroker();
                case 2:
                    return curr;
                case 3:
                    return Theme.formatMoney(acc.getInitialBalance(), curr);
                case 4:
                    return Theme.formatMoney(row.currentBalance, curr);
                case 5:
                    return row.tradeCount;
                case 6:
                    return row.active ? "AKTÍVNY" : "-";
                default:
                    return "";
            }
        }
    }

    private static class ActiveStatusRenderer extends Theme.StripedCellRenderer
    {
        private static final long serialVersionUID = 1L;

        public ActiveStatusRenderer()
        {
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column)
        {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(Theme.FONT_BODY_BOLD);
            if (!isSelected)
            {
                c.setForeground("AKTÍVNY".equals(value) ? Theme.ACCENT : Theme.TEXT_MUTED);
            }
            return c;
        }
    }
}
