package com.recharge.ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

import com.recharge.api.ApiClient;
import com.recharge.model.BillDto;
import com.recharge.model.PlanDto;
import com.recharge.util.Validator;

/** Screen 1: enter customer details, choose operator + plan, recharge, see the bill. */
public class RechargePanel extends BasePanel {

    private final ApiClient api;

    private final JTextField nameField = new JTextField();
    private final JTextField mobileField = new JTextField();
    private final JTextField couponField = new JTextField();
    private final JComboBox<String> operatorBox = new JComboBox<>();
    private final JButton rechargeButton = new JButton("Recharge Now");
    private final JTextArea billArea = new JTextArea(9, 30);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Plan ID", "Type", "Price (Rs)", "Validity (days)", "Benefits"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // user cannot edit the table
        }
    };
    private final JTable planTable = new JTable(tableModel);

    private List<PlanDto> currentPlans = new ArrayList<>();   // COLLECTIONS: List of plans shown in the table

    public RechargePanel(ApiClient api) {
        this.api = api;
        buildUI();
        loadOperators();
    }

    @Override
    protected void buildUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- top: customer form ---
        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Customer Name:"));
        form.add(nameField);
        form.add(new JLabel("Mobile Number:"));
        form.add(mobileField);
        form.add(new JLabel("Operator:"));
        form.add(operatorBox);
        form.add(new JLabel("Coupon (optional, try SAVE10):"));
        form.add(couponField);
        add(form, BorderLayout.NORTH);

        // --- centre: plans table ---
        planTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        planTable.setRowHeight(24);
        JScrollPane tableScroll = new JScrollPane(planTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Select a Plan"));
        add(tableScroll, BorderLayout.CENTER);

        // --- bottom: button + bill ---
        billArea.setEditable(false);
        billArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane billScroll = new JScrollPane(billArea);
        billScroll.setBorder(BorderFactory.createTitledBorder("Bill"));

        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.add(rechargeButton, BorderLayout.NORTH);
        bottom.add(billScroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        rechargeButton.addActionListener(e -> doRecharge());
    }

    // Every backend call runs in a SwingWorker so the window never freezes.

    private void loadOperators() {
        new SwingWorker<List<String>, Void>() {
            @Override
            protected List<String> doInBackground() throws Exception {
                return api.getOperators();
            }

            @Override
            protected void done() {
                try {
                    for (String op : get()) {
                        operatorBox.addItem(op);
                    }
                    operatorBox.addActionListener(e -> loadPlans());   // reload plans when operator changes
                    loadPlans();
                } catch (Exception e) {
                    showError(messageOf(e));
                }
            }
        }.execute();
    }

    private void loadPlans() {
        String operator = (String) operatorBox.getSelectedItem();
        if (operator == null) {
            return;
        }
        new SwingWorker<List<PlanDto>, Void>() {
            @Override
            protected List<PlanDto> doInBackground() throws Exception {
                return api.getPlans(operator);
            }

            @Override
            protected void done() {
                try {
                    currentPlans = get();
                    tableModel.setRowCount(0);
                    for (PlanDto p : currentPlans) {
                        tableModel.addRow(new Object[] {p.id(), p.planType(), p.price(), p.validityDays(), p.benefits()});
                    }
                } catch (Exception e) {
                    showError(messageOf(e));
                }
            }
        }.execute();
    }

    private void doRecharge() {
        String name = nameField.getText().trim();
        String mobile = mobileField.getText().trim();
        String coupon = couponField.getText().trim();
        int row = planTable.getSelectedRow();
        PlanDto plan = (row >= 0) ? currentPlans.get(row) : null;

        String error = Validator.validate(name, mobile, plan);   // validate on the frontend first
        if (error != null) {
            showError(error);
            return;
        }

        rechargeButton.setEnabled(false);
        new SwingWorker<BillDto, Void>() {
            @Override
            protected BillDto doInBackground() throws Exception {
                return api.recharge(name, mobile, plan.id(), coupon);
            }

            @Override
            protected void done() {
                try {
                    BillDto bill = get();
                    billArea.setText(formatBill(bill));
                    showInfo("Recharge successful!\nTransaction ID: " + bill.txnId());
                } catch (Exception e) {
                    showError(messageOf(e));   // backend validation errors appear here
                } finally {
                    rechargeButton.setEnabled(true);
                }
            }
        }.execute();
    }

    private String formatBill(BillDto b) {
        return String.format(
                "Txn ID    : %s%nDate      : %s%nCustomer  : %s%nMobile    : %s%nOperator  : %s (%s)%n"
              + "------------------------------%nAmount    : Rs. %.2f%nGST (18%%) : Rs. %.2f%n"
              + "Discount  : Rs. %.2f%nTOTAL     : Rs. %.2f",
                b.txnId(), b.createdAt(), b.customerName(), b.mobile(), b.operator(), b.planType(),
                b.amount(), b.gst(), b.discount(), b.total());
    }
}
