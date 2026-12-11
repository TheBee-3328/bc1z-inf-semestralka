package View;

import Model.Trade;
import Service.ImportService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Modálny dialóg pre import obchodov z CSV súboru s náhľadom a validáciou
 * Zdroj (AI:W): celá trieda a jej metódy vygenerované pomocou AI (Google Antigravity / Gemini, podrobnosti v AI_USAGE.md)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.2.0
 */
public class ImportCsvDialog extends JDialog
{
    private static final long serialVersionUID = 1L;

    private final ImportService importService;
    private final UUID accountId;
    private final String currency;

    private final JTextField filePathField;
    private final JLabel statusLabel;
    private final TradeTableModel previewModel;
    private final JButton importBtn;

    private File selectedFile;
    private boolean imported;

    public ImportCsvDialog(Frame owner, ImportService importService, UUID accountId, String currency)
    {
        super(owner, "Import obchodov z CSV", true);
        this.importService = importService;
        this.accountId = accountId;
        this.currency = currency != null ? currency : "USD";

        setSize(860, 520);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // Horná lišta pre výber súboru
        JPanel topPanel = new JPanel(new BorderLayout(10, 8));
        topPanel.setBackground(Theme.BG_APP);

        JLabel title = Theme.createSectionLabel("Import obchodov z CSV súboru");
        topPanel.add(title, BorderLayout.NORTH);

        JPanel fileBar = new JPanel(new BorderLayout(10, 0));
        fileBar.setBackground(Theme.BG_SURFACE);
        fileBar.setBorder(Theme.createCardBorder());

        filePathField = Theme.createTextField(30);
        filePathField.setEditable(false);

        JButton browseBtn = Theme.createSecondaryButton("Vybrať CSV súbor...");
        browseBtn.addActionListener(e -> onBrowse());

        fileBar.add(filePathField, BorderLayout.CENTER);
        fileBar.add(browseBtn, BorderLayout.EAST);
        topPanel.add(fileBar, BorderLayout.CENTER);

        statusLabel = Theme.createMutedLabel("Vyberte CSV súbor s obchodmi (oddeľovač , ; alebo TAB) pre náhľad pred uložením.");
        topPanel.add(statusLabel, BorderLayout.SOUTH);

        root.add(topPanel, BorderLayout.NORTH);

        // Náhľadová tabuľka
        previewModel = new TradeTableModel();
        JTable previewTable = new JTable(previewModel);
        TradeTableModel.configureTable(previewTable, previewModel);
        JScrollPane scroll = Theme.createStyledScrollPane(previewTable);
        root.add(scroll, BorderLayout.CENTER);

        // Spodné tlačidlá
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Theme.BG_APP);

        JButton cancelBtn = Theme.createSecondaryButton("Zrušiť");
        cancelBtn.addActionListener(e -> dispose());

        importBtn = Theme.createPrimaryButton("Importovať obchody");
        importBtn.setEnabled(false);
        importBtn.addActionListener(e -> onImport());

        actions.add(cancelBtn);
        actions.add(importBtn);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void onBrowse()
    {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Vybrať CSV súbor s obchodmi");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV súbory (*.csv, *.txt)", "csv", "txt"));

        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION)
        {
            return;
        }

        selectedFile = chooser.getSelectedFile();
        filePathField.setText(selectedFile.getAbsolutePath());
        loadPreview();
    }

    private void loadPreview()
    {
        importBtn.setEnabled(false);
        previewModel.setTrades(new ArrayList<>(), currency);

        if (selectedFile == null)
        {
            return;
        }

        try
        {
            List<Trade> preview = importService.previewImport(selectedFile);
            if (preview.isEmpty())
            {
                statusLabel.setText("CSV súbor neobsahuje žiadne obchody.");
                statusLabel.setForeground(Theme.WARNING);
                return;
            }

            for (Trade trade : preview)
            {
                if (trade != null && trade.getAccountId() == null)
                {
                    trade.setAccountId(accountId);
                }
            }

            previewModel.setTrades(preview, currency);
            importService.validateImportData(preview);

            statusLabel.setText("Načítaných " + preview.size() + " obchodov. Validácia úspešná — pripravené na import.");
            statusLabel.setForeground(Theme.PROFIT);
            importBtn.setEnabled(true);
        }
        catch (Exception ex)
        {
            statusLabel.setText("Chyba pri načítaní alebo validácii CSV: " + ex.getMessage());
            statusLabel.setForeground(Theme.LOSS);
        }
    }

    private void onImport()
    {
        if (selectedFile == null)
        {
            return;
        }
        try
        {
            importService.importTrades(selectedFile, accountId);
            imported = true;
            JOptionPane.showMessageDialog(
                    this,
                    "Obchody boli úspešne naimportované (" + previewModel.getRowCount() + ").",
                    "Import dokončený",
                    JOptionPane.INFORMATION_MESSAGE
            );
            dispose();
        }
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(
                    this,
                    "Import zlyhal: " + ex.getMessage(),
                    "Chyba importu",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public boolean isImported()
    {
        return imported;
    }
}
