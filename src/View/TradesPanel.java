package View;

import Controller.TradeController;
import Model.Account;
import Model.Trade;
import Model.TradeDirection;
import Model.TradeFilter;
import Model.TradeStatus;
import Model.TradingSession;
import Service.ImportService;
import Service.TradeService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Pohľad správy obchodov s filtrovaním, CRUD operáciami a importom z CSV
 * Zdroj (AI:W): celá trieda a jej metódy vygenerované pomocou AI (Google Antigravity / Gemini, podrobnosti v AI_USAGE.md)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.2.0
 */
public class TradesPanel extends JPanel
{
    private static final long serialVersionUID = 1L;
    private static final String ALL_OPTION = "Všetky";

    private final TradeController tradeController;
    private final TradeService tradeService;
    private final ImportService importService;
    private final Runnable onDataChanged;

    private final JLabel subtitleLabel;
    private final JTextField symbolFilterField;
    private final JComboBox<String> directionFilterCombo;
    private final JComboBox<String> statusFilterCombo;
    private final JComboBox<String> sessionFilterCombo;

    private final JButton addBtn;
    private final JButton editBtn;
    private final JButton deleteBtn;
    private final JButton importBtn;

    private final TradeTableModel tableModel;
    private final JTable table;
    private final JLabel countLabel;

    private Account activeAccount;

    public TradesPanel(TradeController tradeController,
                       TradeService tradeService,
                       ImportService importService,
                       Runnable onDataChanged)
    {
        this.tradeController = tradeController;
        this.tradeService = tradeService;
        this.importService = importService;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Hlavička + akčné tlačidlá
        JPanel topArea = new JPanel(new BorderLayout(0, 12));
        topArea.setBackground(Theme.BG_APP);

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setBackground(Theme.BG_APP);

        JPanel titleBox = new JPanel(new BorderLayout(0, 4));
        titleBox.setBackground(Theme.BG_APP);
        titleBox.add(Theme.createTitleLabel("Obchody"), BorderLayout.NORTH);
        subtitleLabel = Theme.createMutedLabel("Prehľad, filtrovanie a správa obchodov");
        titleBox.add(subtitleLabel, BorderLayout.SOUTH);
        headerRow.add(titleBox, BorderLayout.WEST);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBar.setBackground(Theme.BG_APP);

        addBtn = Theme.createPrimaryButton("+ Nový obchod");
        addBtn.addActionListener(e -> onAddTrade());

        editBtn = Theme.createSecondaryButton("Upraviť");
        editBtn.addActionListener(e -> onEditTrade());

        deleteBtn = Theme.createDangerButton("Zmazať");
        deleteBtn.addActionListener(e -> onDeleteTrade());

        importBtn = Theme.createSecondaryButton("Import CSV");
        importBtn.addActionListener(e -> onImportCsv());

        actionBar.add(importBtn);
        actionBar.add(editBtn);
        actionBar.add(deleteBtn);
        actionBar.add(addBtn);
        headerRow.add(actionBar, BorderLayout.EAST);

        topArea.add(headerRow, BorderLayout.NORTH);

        // Filter lišta
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterBar.setBackground(Theme.BG_SURFACE);
        filterBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        symbolFilterField = Theme.createTextField(10);

        directionFilterCombo = new JComboBox<>(new String[]{
                ALL_OPTION, TradeDirection.LONG.name(), TradeDirection.SHORT.name()
        });
        Theme.styleComboBox(directionFilterCombo);

        statusFilterCombo = new JComboBox<>(new String[]{
                ALL_OPTION, TradeStatus.OPEN.name(), TradeStatus.CLOSED.name()
        });
        Theme.styleComboBox(statusFilterCombo);

        sessionFilterCombo = new JComboBox<>(new String[]{
                ALL_OPTION,
                TradingSession.ASIAN.name(),
                TradingSession.LONDON.name(),
                TradingSession.NEW_YORK.name(),
                TradingSession.OTHER.name()
        });
        Theme.styleComboBox(sessionFilterCombo);

        JButton applyFilterBtn = Theme.createSecondaryButton("Filtrovať");
        applyFilterBtn.addActionListener(e -> applyFilters());

        JButton resetFilterBtn = Theme.createSecondaryButton("Zrušiť filter");
        resetFilterBtn.addActionListener(e -> resetFilters());

        filterBar.add(createFilterLabel("Symbol:"));
        filterBar.add(symbolFilterField);
        filterBar.add(createFilterLabel("Smer:"));
        filterBar.add(directionFilterCombo);
        filterBar.add(createFilterLabel("Stav:"));
        filterBar.add(statusFilterCombo);
        filterBar.add(createFilterLabel("Session:"));
        filterBar.add(sessionFilterCombo);
        filterBar.add(applyFilterBtn);
        filterBar.add(resetFilterBtn);

        topArea.add(filterBar, BorderLayout.SOUTH);
        add(topArea, BorderLayout.NORTH);

        // Tabuľka obchodov
        tableModel = new TradeTableModel();
        table = new JTable(tableModel);
        TradeTableModel.configureTable(table, tableModel);
        table.setAutoCreateRowSorter(true);

        table.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                if (e.getClickCount() == 2 && table.getSelectedRow() != -1)
                {
                    onEditTrade();
                }
            }
        });

        JScrollPane scroll = Theme.createStyledScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        // Spodný stavový riadok
        countLabel = Theme.createMutedLabel("Zobrazených obchodov: 0");
        add(countLabel, BorderLayout.SOUTH);
    }

    private JLabel createFilterLabel(String text)
    {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_SMALL);
        label.setForeground(Theme.TEXT_SECONDARY);
        return label;
    }

    public void updateView(Account activeAccount)
    {
        this.activeAccount = activeAccount;
        boolean hasAccount = activeAccount != null;
        addBtn.setEnabled(hasAccount);
        editBtn.setEnabled(hasAccount);
        deleteBtn.setEnabled(hasAccount);
        importBtn.setEnabled(hasAccount);

        if (!hasAccount)
        {
            subtitleLabel.setText("Nie je vybraný žiadny účet — najprv vytvorte účet v sekcii Účty.");
            tableModel.setTrades(new ArrayList<>(), "USD");
            countLabel.setText("Zobrazených obchodov: 0");
            return;
        }

        subtitleLabel.setText("Účet: " + activeAccount.getName() + " (" + activeAccount.getCurrency() + ")");
        applyFilters();
    }

    private void applyFilters()
    {
        if (activeAccount == null)
        {
            return;
        }

        String symbol = symbolFilterField.getText().trim();
        String dir = (String) directionFilterCombo.getSelectedItem();
        String status = (String) statusFilterCombo.getSelectedItem();
        String session = (String) sessionFilterCombo.getSelectedItem();

        boolean hasFilter = !symbol.isEmpty()
                || (dir != null && !ALL_OPTION.equals(dir))
                || (status != null && !ALL_OPTION.equals(status))
                || (session != null && !ALL_OPTION.equals(session));

        List<Trade> displayed;
        if (!hasFilter)
        {
            tradeController.setSelectedAccountId(activeAccount.getId());
            tradeController.refreshTrades();
            displayed = tradeController.getTrades();
        }
        else
        {
            TradeFilter filter = new TradeFilter();
            filter.setAccountId(activeAccount.getId());
            if (!symbol.isEmpty())
            {
                filter.setSymbol(symbol);
            }
            if (dir != null && !ALL_OPTION.equals(dir))
            {
                filter.setDirection(TradeDirection.valueOf(dir));
            }
            if (status != null && !ALL_OPTION.equals(status))
            {
                filter.setStatus(TradeStatus.valueOf(status));
            }
            if (session != null && !ALL_OPTION.equals(session))
            {
                filter.setSession(TradingSession.valueOf(session));
            }
            displayed = tradeService.filterTrades(filter);
        }

        tableModel.setTrades(displayed, activeAccount.getCurrency());
        countLabel.setText("Zobrazených obchodov: " + displayed.size());
    }

    private void resetFilters()
    {
        symbolFilterField.setText("");
        directionFilterCombo.setSelectedIndex(0);
        statusFilterCombo.setSelectedIndex(0);
        sessionFilterCombo.setSelectedIndex(0);
        applyFilters();
    }

    private Trade getSelectedTrade()
    {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0)
        {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        return tableModel.getTradeAt(modelRow);
    }

    private Frame getOwnerFrame()
    {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }

    private void onAddTrade()
    {
        if (activeAccount == null)
        {
            return;
        }
        TradeDialog dialog = new TradeDialog(getOwnerFrame(), activeAccount.getId(), null, activeAccount.getCurrency());
        dialog.setVisible(true);

        Trade draft = dialog.getResultTrade();
        if (draft == null)
        {
            return;
        }

        try
        {
            tradeController.setSelectedAccountId(activeAccount.getId());
            tradeController.setDraftTrade(draft);
            tradeController.addTrade();
            onDataChanged.run();
        }
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(this, "Nepodarilo sa pridať obchod: " + ex.getMessage(),
                    "Chyba", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onEditTrade()
    {
        if (activeAccount == null)
        {
            return;
        }
        Trade selected = getSelectedTrade();
        if (selected == null)
        {
            JOptionPane.showMessageDialog(this, "Vyberte obchod v tabuľke, ktorý chcete upraviť.",
                    "Upozornenie", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        TradeDialog dialog = new TradeDialog(getOwnerFrame(), activeAccount.getId(), selected, activeAccount.getCurrency());
        dialog.setVisible(true);

        Trade updated = dialog.getResultTrade();
        if (updated == null)
        {
            return;
        }

        try
        {
            tradeController.setSelectedAccountId(activeAccount.getId());
            tradeController.setSelectedTrade(updated);
            tradeController.editTrade();
            onDataChanged.run();
        }
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(this, "Nepodarilo sa upraviť obchod: " + ex.getMessage(),
                    "Chyba", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onDeleteTrade()
    {
        if (activeAccount == null)
        {
            return;
        }
        Trade selected = getSelectedTrade();
        if (selected == null)
        {
            JOptionPane.showMessageDialog(this, "Vyberte obchod v tabuľke, ktorý chcete zmazať.",
                    "Upozornenie", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Naozaj chcete zmazať obchod " + selected.getSymbol() + " (" + selected.getDirection() + ")?",
                "Potvrdenie zmazania",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION)
        {
            return;
        }

        try
        {
            tradeController.setSelectedAccountId(activeAccount.getId());
            tradeController.setSelectedTrade(selected);
            tradeController.deleteTrade();
            onDataChanged.run();
        }
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(this, "Nepodarilo sa zmazať obchod: " + ex.getMessage(),
                    "Chyba", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onImportCsv()
    {
        if (activeAccount == null)
        {
            return;
        }
        ImportCsvDialog dialog = new ImportCsvDialog(
                getOwnerFrame(), importService, activeAccount.getId(), activeAccount.getCurrency()
        );
        dialog.setVisible(true);
        if (dialog.isImported())
        {
            onDataChanged.run();
        }
    }
}
