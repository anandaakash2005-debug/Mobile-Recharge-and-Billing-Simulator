package com.recharge.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

import com.recharge.api.ApiClient;
import com.recharge.model.BillDto;
import com.recharge.util.Validator;

/** Screen 2: transaction history with search by mobile number. */
public class HistoryPanel extends BasePanel {

    private final ApiClient api;
    private final JTextField searchField = new JTextField(12);
    private final JLabel totalLabel = new JLabel(" ");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Txn ID", "Date", "Customer", "Mobile", "Operator", "Type", "Amount", "GST", "Discount", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public HistoryPanel(ApiClient api) {
        this.api = api;
        buildUI();
    }

    @Override
    protected void buildUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        top.add(new JLabel("Mobile:"));
        top.add(searchField);
        top.add(searchButton);
        top.add(showAllButton);
        add(top, BorderLayout.NORTH);

        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(totalLabel, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> refresh());
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            refresh();
        });
    }

    /** Reloads the table from the backend (called when this tab is opened). */
    public void refresh() {
        String mobile = searchField.getText().trim();
        if (!mobile.isEmpty() && !Validator.isValidMobile(mobile)) {
            showError("Mobile number must be 10 digits and start with 6, 7, 8 or 9.");
            return;
        }
        new SwingWorker<List<BillDto>, Void>() {
            @Override
            protected List<BillDto> doInBackground() throws Exception {
                return api.getHistory(mobile);
            }

            @Override
            protected void done() {
                try {
                    List<BillDto> list = get();
                    tableModel.setRowCount(0);
                    double sum = 0;
                    for (BillDto b : list) {
                        tableModel.addRow(new Object[] {b.txnId(), b.createdAt(), b.customerName(), b.mobile(),
                                b.operator(), b.planType(), b.amount(), b.gst(), b.discount(), b.total()});
                        sum += b.total();
                    }
                    totalLabel.setText(String.format("Transactions: %d    Total paid: Rs. %.2f", list.size(), sum));
                } catch (Exception e) {
                    showError(messageOf(e));
                }
            }
        }.execute();
    }
}
