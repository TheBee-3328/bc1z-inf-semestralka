package View;

import Model.Trade;
import Model.TradeDirection;
import Model.TradeStatus;
import Model.TradingSession;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.UUID;

/**
 * Modálny dialóg pre pridanie alebo úpravu obchodu s náhľadom PnL
 * Zdroj (AI:W): celá trieda a jej metódy vygenerované pomocou AI (Google Antigravity / Gemini, podrobnosti v AI_USAGE.md)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.2.0
 */
public class TradeDialog extends JDialog
{
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT_MINUTES = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter FMT_SECONDS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final UUID accountId;
    private final Trade existingTrade;
    private final String currency;

    private final JTextField symbolField;
    private final JComboBox<TradeDirection> directionCombo;
    private final JComboBox<TradeStatus> statusCombo;
    private final JComboBox<TradingSession> sessionCombo;
    private final JTextField entryPriceField;
    private final JTextField exitPriceField;
    private final JTextField volumeField;
    private final JTextField commissionField;
    private final JTextField openTimeField;
    private final JTextField closeTimeField;
    private final JTextArea noteArea;
    private final JLabel pnlPreviewLabel;

    private Trade resultTrade;

    public TradeDialog(Frame owner, UUID accountId, Trade existingTrade, String currency)
    {
        super(owner, existingTrade == null ? "Nový obchod" : "Upraviť obchod", true);
        this.accountId = accountId;
        this.existingTrade = existingTrade;
        this.currency = currency != null ? currency : "USD";

        setResizable(true);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = Theme.createSectionLabel(existingTrade == null ? "Pridať nový obchod" : "Upraviť obchod");
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG_SURFACE);
        form.setBorder(Theme.createCardBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        symbolField = Theme.createTextField(16);
        directionCombo = new JComboBox<>(TradeDirection.values());
        Theme.styleComboBox(directionCombo);
        statusCombo = new JComboBox<>(TradeStatus.values());
        Theme.styleComboBox(statusCombo);
        sessionCombo = new JComboBox<>(TradingSession.values());
        Theme.styleComboBox(sessionCombo);

        entryPriceField = Theme.createTextField(16);
        exitPriceField = Theme.createTextField(16);
        volumeField = Theme.createTextField(16);
        commissionField = Theme.createTextField(16);
        openTimeField = Theme.createTextField(16);
        closeTimeField = Theme.createTextField(16);

        noteArea = new JTextArea(4, 20);
        noteArea.setFont(Theme.FONT_BODY);
        noteArea.setBackground(Theme.BG_INPUT);
        noteArea.setForeground(Theme.TEXT_PRIMARY);
        noteArea.setCaretColor(Theme.TEXT_PRIMARY);
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        noteArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane noteScroll = Theme.createStyledScrollPane(noteArea);
        noteScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT, 1));
        noteScroll.setPreferredSize(new Dimension(260, 96));
        noteScroll.setMinimumSize(new Dimension(200, 80));

        pnlPreviewLabel = new JLabel("-");
        pnlPreviewLabel.setFont(Theme.FONT_BODY_BOLD);
        pnlPreviewLabel.setForeground(Theme.TEXT_SECONDARY);

        int row = 0;
        addRow(form, gbc, row++, "Symbol * (napr. EURUSD)", symbolField);
        addRow(form, gbc, row++, "Smer *", directionCombo);
        addRow(form, gbc, row++, "Stav *", statusCombo);
        addRow(form, gbc, row++, "Session", sessionCombo);
        addRow(form, gbc, row++, "Vstupná cena *", entryPriceField);
        addRow(form, gbc, row++, "Výstupná cena", exitPriceField);
        addRow(form, gbc, row++, "Objem (Volume) *", volumeField);
        addRow(form, gbc, row++, "Komisia", commissionField);
        addRow(form, gbc, row++, "Čas otvorenia * (YYYY-MM-DD HH:mm)", openTimeField);
        addRow(form, gbc, row++, "Čas zatvorenia (YYYY-MM-DD HH:mm)", closeTimeField);
        addRow(form, gbc, row++, "Odhadované PnL", pnlPreviewLabel);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel noteLabel = new JLabel("Poznámka");
        noteLabel.setFont(Theme.FONT_BODY);
        noteLabel.setForeground(Theme.TEXT_SECONDARY);
        form.add(noteLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        form.add(noteScroll, gbc);

        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Theme.BG_APP);

        JButton cancelBtn = Theme.createSecondaryButton("Zrušiť");
        cancelBtn.addActionListener(e -> dispose());

        JButton saveBtn = Theme.createPrimaryButton(existingTrade == null ? "Pridať obchod" : "Uložiť zmeny");
        saveBtn.addActionListener(e -> onSave());

        actions.add(cancelBtn);
        actions.add(saveBtn);
        root.add(actions, BorderLayout.SOUTH);

        populateFields();
        wireListeners();
        updateStatusDependentFields();
        updatePnlPreview();

        setContentPane(root);
        getRootPane().setDefaultButton(saveBtn);
        pack();
        Dimension packed = getSize();
        int width = Math.max(packed.width, 560);
        int height = packed.height + 10;
        setSize(width, height);
        setMinimumSize(new Dimension(width, height));
        setLocationRelativeTo(owner);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, Component field)
    {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        gbc.weighty = 0.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_BODY);
        label.setForeground(Theme.TEXT_SECONDARY);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void populateFields()
    {
        if (existingTrade == null)
        {
            directionCombo.setSelectedItem(TradeDirection.LONG);
            statusCombo.setSelectedItem(TradeStatus.CLOSED);
            sessionCombo.setSelectedItem(TradingSession.NEW_YORK);
            commissionField.setText("0");
            String now = FMT_MINUTES.format(LocalDateTime.now());
            openTimeField.setText(now);
            closeTimeField.setText(now);
            return;
        }

        symbolField.setText(existingTrade.getSymbol() != null ? existingTrade.getSymbol() : "");
        if (existingTrade.getDirection() != null)
        {
            directionCombo.setSelectedItem(existingTrade.getDirection());
        }
        if (existingTrade.getStatus() != null)
        {
            statusCombo.setSelectedItem(existingTrade.getStatus());
        }
        if (existingTrade.getSession() != null)
        {
            sessionCombo.setSelectedItem(existingTrade.getSession());
        }
        if (existingTrade.getEntryPrice() != null)
        {
            entryPriceField.setText(existingTrade.getEntryPrice().stripTrailingZeros().toPlainString());
        }
        if (existingTrade.getExitPrice() != null)
        {
            exitPriceField.setText(existingTrade.getExitPrice().stripTrailingZeros().toPlainString());
        }
        if (existingTrade.getVolume() != null)
        {
            volumeField.setText(existingTrade.getVolume().stripTrailingZeros().toPlainString());
        }
        commissionField.setText(existingTrade.getCommission() != null
                ? existingTrade.getCommission().stripTrailingZeros().toPlainString()
                : "0");
        if (existingTrade.getOpenTime() != null)
        {
            openTimeField.setText(FMT_MINUTES.format(existingTrade.getOpenTime()));
        }
        if (existingTrade.getCloseTime() != null)
        {
            closeTimeField.setText(FMT_MINUTES.format(existingTrade.getCloseTime()));
        }
        if (existingTrade.getNote() != null)
        {
            noteArea.setText(existingTrade.getNote());
        }
    }

    private void wireListeners()
    {
        statusCombo.addActionListener(e ->
        {
            updateStatusDependentFields();
            updatePnlPreview();
        });
        directionCombo.addActionListener(e -> updatePnlPreview());

        DocumentListener pnlListener = new DocumentListener()
        {
            @Override
            public void insertUpdate(DocumentEvent e)
            {
                updatePnlPreview();
            }

            @Override
            public void removeUpdate(DocumentEvent e)
            {
                updatePnlPreview();
            }

            @Override
            public void changedUpdate(DocumentEvent e)
            {
                updatePnlPreview();
            }
        };
        entryPriceField.getDocument().addDocumentListener(pnlListener);
        exitPriceField.getDocument().addDocumentListener(pnlListener);
        volumeField.getDocument().addDocumentListener(pnlListener);
        commissionField.getDocument().addDocumentListener(pnlListener);
    }

    private void updateStatusDependentFields()
    {
        boolean closed = statusCombo.getSelectedItem() == TradeStatus.CLOSED;
        exitPriceField.setEnabled(closed);
        closeTimeField.setEnabled(closed);
        if (closed && closeTimeField.getText().trim().isEmpty())
        {
            closeTimeField.setText(FMT_MINUTES.format(LocalDateTime.now()));
        }
    }

    private void updatePnlPreview()
    {
        if (statusCombo.getSelectedItem() != TradeStatus.CLOSED)
        {
            pnlPreviewLabel.setText("Otvorený obchod (PnL po zatvorení)");
            pnlPreviewLabel.setForeground(Theme.TEXT_MUTED);
            return;
        }
        try
        {
            BigDecimal entry = parseDecimal(entryPriceField.getText());
            BigDecimal exit = parseDecimal(exitPriceField.getText());
            BigDecimal volume = parseDecimal(volumeField.getText());
            BigDecimal commission = commissionField.getText().trim().isEmpty()
                    ? BigDecimal.ZERO
                    : parseDecimal(commissionField.getText());

            if (entry == null || exit == null || volume == null)
            {
                pnlPreviewLabel.setText("-");
                pnlPreviewLabel.setForeground(Theme.TEXT_MUTED);
                return;
            }

            Trade preview = new Trade();
            preview.setDirection((TradeDirection) directionCombo.getSelectedItem());
            preview.setEntryPrice(entry);
            preview.setExitPrice(exit);
            preview.setVolume(volume);
            preview.setCommission(commission != null ? commission : BigDecimal.ZERO);

            BigDecimal pnl = preview.calculatePnl();
            pnlPreviewLabel.setText(Theme.formatSignedMoney(pnl, currency));
            int cmp = pnl.compareTo(BigDecimal.ZERO);
            pnlPreviewLabel.setForeground(cmp > 0 ? Theme.PROFIT : (cmp < 0 ? Theme.LOSS : Theme.TEXT_SECONDARY));
        }
        catch (NumberFormatException ex)
        {
            pnlPreviewLabel.setText("-");
            pnlPreviewLabel.setForeground(Theme.TEXT_MUTED);
        }
    }

    private void onSave()
    {
        try
        {
            String symbol = symbolField.getText().trim().toUpperCase();
            if (symbol.isEmpty())
            {
                throw new IllegalArgumentException("Symbol obchodu je povinný.");
            }

            TradeDirection direction = (TradeDirection) directionCombo.getSelectedItem();
            TradeStatus status = (TradeStatus) statusCombo.getSelectedItem();
            TradingSession session = (TradingSession) sessionCombo.getSelectedItem();

            BigDecimal entryPrice = parseRequiredDecimal(entryPriceField.getText(), "Vstupná cena");
            BigDecimal volume = parseRequiredDecimal(volumeField.getText(), "Objem");
            BigDecimal commission = commissionField.getText().trim().isEmpty()
                    ? BigDecimal.ZERO
                    : parseRequiredDecimal(commissionField.getText(), "Komisia");
            LocalDateTime openTime = parseRequiredDateTime(openTimeField.getText(), "Čas otvorenia");

            BigDecimal exitPrice = null;
            LocalDateTime closeTime = null;
            if (status == TradeStatus.CLOSED)
            {
                exitPrice = parseRequiredDecimal(exitPriceField.getText(), "Výstupná cena");
                closeTime = parseRequiredDateTime(closeTimeField.getText(), "Čas zatvorenia");
            }

            Trade trade = existingTrade != null ? existingTrade : new Trade();
            trade.setAccountId(accountId);
            trade.setSymbol(symbol);
            trade.setDirection(direction);
            trade.setStatus(status);
            trade.setSession(session);
            trade.setEntryPrice(entryPrice);
            trade.setExitPrice(exitPrice);
            trade.setVolume(volume);
            trade.setCommission(commission);
            trade.setOpenTime(openTime);
            trade.setCloseTime(closeTime);
            String note = noteArea.getText().trim();
            trade.setNote(note.isEmpty() ? null : note);

            if (status == TradeStatus.CLOSED)
            {
                trade.calculatePnl();
            }
            else
            {
                trade.setPnl(null);
            }

            this.resultTrade = trade;
            dispose();
        }
        catch (IllegalArgumentException ex)
        {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Chyba validácie", JOptionPane.WARNING_MESSAGE);
        }
    }

    private BigDecimal parseDecimal(String raw)
    {
        String text = raw == null ? "" : raw.trim().replace(",", ".");
        if (text.isEmpty())
        {
            return null;
        }
        return new BigDecimal(text);
    }

    private BigDecimal parseRequiredDecimal(String raw, String fieldName)
    {
        try
        {
            BigDecimal val = parseDecimal(raw);
            if (val == null)
            {
                throw new IllegalArgumentException(fieldName + " je povinné pole.");
            }
            return val;
        }
        catch (NumberFormatException ex)
        {
            throw new IllegalArgumentException(fieldName + " musí byť platné číslo.");
        }
    }

    private LocalDateTime parseRequiredDateTime(String raw, String fieldName)
    {
        String text = raw == null ? "" : raw.trim();
        if (text.isEmpty())
        {
            throw new IllegalArgumentException(fieldName + " je povinné pole.");
        }
        DateTimeFormatter[] formatters = {
                FMT_MINUTES,
                FMT_SECONDS,
                DateTimeFormatter.ISO_LOCAL_DATE_TIME
        };
        for (DateTimeFormatter fmt : formatters)
        {
            try
            {
                return LocalDateTime.parse(text, fmt);
            }
            catch (DateTimeParseException ignored)
            {
                // skúsi ďalší formát
            }
        }
        throw new IllegalArgumentException(fieldName + " musí byť vo formáte YYYY-MM-DD HH:mm");
    }

    public Trade getResultTrade()
    {
        return resultTrade;
    }
}
