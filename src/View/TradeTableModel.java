package View;

import Model.Trade;
import Model.TradeDirection;
import Model.TradeStatus;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import java.awt.Color;
import java.awt.Component;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Tabuľkový model pre zobrazenie zoznamu obchodov vrátane farebných rendererov
 * Zdroj (AI:W): celá trieda a jej metódy vygenerované pomocou AI (Google Antigravity / Gemini, podrobnosti v AI_USAGE.md)
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.2.0
 */
public class TradeTableModel extends AbstractTableModel
{
    private static final long serialVersionUID = 1L;

    public static final int COL_SYMBOL = 0;
    public static final int COL_DIRECTION = 1;
    public static final int COL_STATUS = 2;
    public static final int COL_SESSION = 3;
    public static final int COL_ENTRY = 4;
    public static final int COL_EXIT = 5;
    public static final int COL_VOLUME = 6;
    public static final int COL_COMMISSION = 7;
    public static final int COL_PNL = 8;
    public static final int COL_OPEN_TIME = 9;
    public static final int COL_CLOSE_TIME = 10;
    public static final int COL_NOTE = 11;

    private static final String[] COLUMNS = {
            "Symbol", "Smer", "Stav", "Session",
            "Vstup", "Výstup", "Objem", "Komisia",
            "PnL", "Otvorené", "Zatvorené", "Poznámka"
    };

    private List<Trade> trades = new ArrayList<>();
    private String currency = "USD";

    public void setTrades(List<Trade> trades, String currency)
    {
        this.trades = trades != null ? new ArrayList<>(trades) : new ArrayList<>();
        this.currency = currency != null ? currency : "USD";
        fireTableDataChanged();
    }

    public Trade getTradeAt(int rowIndex)
    {
        if (rowIndex < 0 || rowIndex >= trades.size())
        {
            return null;
        }
        return trades.get(rowIndex);
    }

    public List<Trade> getTrades()
    {
        return new ArrayList<>(trades);
    }

    @Override
    public int getRowCount()
    {
        return trades.size();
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
        Trade t = trades.get(rowIndex);
        switch (columnIndex)
        {
            case COL_SYMBOL:
                return t.getSymbol() != null ? t.getSymbol() : "-";
            case COL_DIRECTION:
                return t.getDirection() != null ? t.getDirection().name() : "-";
            case COL_STATUS:
                return t.getStatus() != null ? t.getStatus().name() : "-";
            case COL_SESSION:
                return t.getSession() != null ? t.getSession().name() : "-";
            case COL_ENTRY:
                return Theme.formatNumber(t.getEntryPrice());
            case COL_EXIT:
                return Theme.formatNumber(t.getExitPrice());
            case COL_VOLUME:
                return Theme.formatNumber(t.getVolume());
            case COL_COMMISSION:
                return Theme.formatNumber(t.getCommission());
            case COL_PNL:
                return t.getStatus() == TradeStatus.CLOSED && t.getPnl() != null
                        ? Theme.formatSignedMoney(t.getPnl(), currency)
                        : "-";
            case COL_OPEN_TIME:
                return Theme.formatDateTime(t.getOpenTime());
            case COL_CLOSE_TIME:
                return Theme.formatDateTime(t.getCloseTime());
            case COL_NOTE:
                return t.getNote() != null ? t.getNote() : "";
            default:
                return "";
        }
    }

    /**
     * Nastaví šírky stĺpcov a farebné renderery pre smer, stav a PnL
     */
    public static void configureTable(JTable table, TradeTableModel model)
    {
        Theme.styleTable(table);
        table.getColumnModel().getColumn(COL_SYMBOL).setPreferredWidth(85);
        table.getColumnModel().getColumn(COL_DIRECTION).setPreferredWidth(68);
        table.getColumnModel().getColumn(COL_STATUS).setPreferredWidth(72);
        table.getColumnModel().getColumn(COL_SESSION).setPreferredWidth(85);
        table.getColumnModel().getColumn(COL_ENTRY).setPreferredWidth(80);
        table.getColumnModel().getColumn(COL_EXIT).setPreferredWidth(80);
        table.getColumnModel().getColumn(COL_VOLUME).setPreferredWidth(65);
        table.getColumnModel().getColumn(COL_COMMISSION).setPreferredWidth(70);
        table.getColumnModel().getColumn(COL_PNL).setPreferredWidth(105);
        table.getColumnModel().getColumn(COL_OPEN_TIME).setPreferredWidth(125);
        table.getColumnModel().getColumn(COL_CLOSE_TIME).setPreferredWidth(125);
        table.getColumnModel().getColumn(COL_NOTE).setPreferredWidth(160);

        table.getColumnModel().getColumn(COL_DIRECTION).setCellRenderer(new DirectionCellRenderer(model));
        table.getColumnModel().getColumn(COL_STATUS).setCellRenderer(new StatusCellRenderer(model));
        table.getColumnModel().getColumn(COL_PNL).setCellRenderer(new PnlCellRenderer(model));

        RightAlignedCellRenderer rightRenderer = new RightAlignedCellRenderer();
        table.getColumnModel().getColumn(COL_ENTRY).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(COL_EXIT).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(COL_VOLUME).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(COL_COMMISSION).setCellRenderer(rightRenderer);
    }

    private static class RightAlignedCellRenderer extends Theme.StripedCellRenderer
    {
        private static final long serialVersionUID = 1L;

        public RightAlignedCellRenderer()
        {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }
    }

    private static class DirectionCellRenderer extends Theme.StripedCellRenderer
    {
        private static final long serialVersionUID = 1L;
        private final TradeTableModel model;

        public DirectionCellRenderer(TradeTableModel model)
        {
            this.model = model;
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column)
        {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            int modelRow = table.convertRowIndexToModel(row);
            Trade trade = model.getTradeAt(modelRow);
            setFont(Theme.FONT_BODY_BOLD);
            if (!isSelected && trade != null && trade.getDirection() != null)
            {
                c.setForeground(trade.getDirection() == TradeDirection.LONG ? Theme.PROFIT : Theme.LOSS);
            }
            return c;
        }
    }

    private static class StatusCellRenderer extends Theme.StripedCellRenderer
    {
        private static final long serialVersionUID = 1L;
        private final TradeTableModel model;

        public StatusCellRenderer(TradeTableModel model)
        {
            this.model = model;
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column)
        {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            int modelRow = table.convertRowIndexToModel(row);
            Trade trade = model.getTradeAt(modelRow);
            if (!isSelected && trade != null && trade.getStatus() != null)
            {
                c.setForeground(trade.getStatus() == TradeStatus.OPEN ? Theme.INFO : Theme.TEXT_SECONDARY);
            }
            return c;
        }
    }

    private static class PnlCellRenderer extends Theme.StripedCellRenderer
    {
        private static final long serialVersionUID = 1L;
        private final TradeTableModel model;

        public PnlCellRenderer(TradeTableModel model)
        {
            this.model = model;
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column)
        {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setFont(Theme.FONT_BODY_BOLD);
            int modelRow = table.convertRowIndexToModel(row);
            Trade trade = model.getTradeAt(modelRow);
            if (!isSelected && trade != null && trade.getStatus() == TradeStatus.CLOSED && trade.getPnl() != null)
            {
                int cmp = trade.getPnl().compareTo(BigDecimal.ZERO);
                Color color = cmp > 0 ? Theme.PROFIT : (cmp < 0 ? Theme.LOSS : Theme.TEXT_SECONDARY);
                c.setForeground(color);
            }
            return c;
        }
    }
}
