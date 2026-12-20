package ui;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.Donor;
import model.ReliefParticipant;
import model.VictimFamily;
import service.Distributable;
import service.ReliefService;

public class ReliefManagementGUI extends JFrame {
    private static final Color HEADER_BG = new Color(15, 23, 42);
    private static final Color APP_BG = new Color(241, 245, 249);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color PRIMARY_BLUE = new Color(37, 99, 235);
    private static final Color SUCCESS_GREEN = new Color(16, 185, 129);
    private static final Color DANGER_RED = new Color(239, 68, 68);
    private static final Color NEUTRAL_GRAY = new Color(100, 116, 139);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color BORDER_COLOR = new Color(203, 213, 225);

    private static final String[] SUPPORTED_UNITS = {
        "kg", "Liter", "Pieces", "Packs", "Boxes", "Bottles", "Bags", "Dozen", "Sets"
    };

    private JComboBox<String> cmbRole;
    private JTextField txtId, txtName, txtPhone, txtDistrict;

    private JPanel dynamicContainer;
    private CardLayout dynamicCardLayout;

    // Donor Inputs
    private JComboBox<String> cmbDonationType;
    private JPanel donorInputSwitchPanel;
    private CardLayout donorSwitchLayout;
    private JTextField txtCashAmount;
    private JTextField txtItemName;
    private JTextField txtItemQty;
    private JComboBox<String> cmbItemUnit;

    // Victim Inputs
    private JTextField txtNid, txtFamilyMembers;

    // Table & Filter Controls
    private JComboBox<String> cmbRoleFilter;
    private JTextField txtSearch;
    private JLabel lblTotalFunds, lblOtherStock, lblLiveRecords;

    private JTable recordTable;
    private DefaultTableModel tableModel;
    private int lastSelectedRow = -1; // Tracks row click for toggle unselect
    private Distributable reliefService;

    public ReliefManagementGUI() {
        reliefService = new ReliefService();

        setTitle("Disaster Relief & Donation Hub");
        setSize(1280, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(APP_BG);
        setLayout(new BorderLayout(0, 0));

        add(createHeaderPanel(), BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout(20, 20));
        contentPanel.setBackground(APP_BG);
        contentPanel.setBorder(new EmptyBorder(18, 22, 20, 22));

        JPanel leftCard = createFormCard();
        leftCard.setPreferredSize(new Dimension(395, 0));

        JPanel rightCard = createTableCard();

        contentPanel.add(leftCard, BorderLayout.WEST);
        contentPanel.add(rightCard, BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);

        applyFiltersAndRefresh();
        setVisible(true);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_BG);
        header.setBorder(new EmptyBorder(15, 24, 15, 24));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBox.setOpaque(false);

        JLabel title = new JLabel("Disaster Relief & Donation Hub");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Emergency Fund Collection & Aid Distribution Management");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(148, 163, 184));

        titleBox.add(title);
        titleBox.add(subtitle);

        JPanel badgePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        badgePanel.setOpaque(false);

        lblTotalFunds = createBadge("Cash Fund: 0.0 BDT", new Color(6, 95, 70), new Color(167, 243, 208));
        lblOtherStock = createBadge("Other Stock: 0 Types (View)", new Color(120, 53, 15), new Color(253, 230, 138));
        lblOtherStock.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblOtherStock.setToolTipText("Click to view itemized stock with units");
        lblOtherStock.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showOtherStockBreakdown();
            }
        });

        lblLiveRecords = createBadge("Records: 0", new Color(30, 58, 138), new Color(191, 219, 254));

        badgePanel.add(lblTotalFunds);
        badgePanel.add(lblOtherStock);
        badgePanel.add(lblLiveRecords);

        header.add(titleBox, BorderLayout.WEST);
        header.add(badgePanel, BorderLayout.EAST);
        return header;
    }

    private JLabel createBadge(String text, Color bg, Color fg) {
        JLabel badge = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        badge.setForeground(fg);
        badge.setBorder(new EmptyBorder(6, 14, 6, 14));
        return badge;
    }

    private JPanel createFormCard() {
        RoundedPanel card = new RoundedPanel(18, CARD_BG);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel cardTitle = new JLabel("Participant Registration (Enter to Save)");
        cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        cardTitle.setForeground(TEXT_DARK);
        card.add(cardTitle, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));
        fieldsPanel.setBackground(CARD_BG);

        cmbRole = new JComboBox<>(new String[]{"Donor", "Victim Family"});
        cmbRole.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cmbRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbRole.addActionListener(e -> switchRolePanel());

        txtId = createStyledTextField();
        txtName = createStyledTextField();
        txtPhone = createStyledTextField();
        txtDistrict = createStyledTextField();

        fieldsPanel.add(createFieldLabel("Participant Type"));
        fieldsPanel.add(Box.createVerticalStrut(3));
        fieldsPanel.add(cmbRole);
        fieldsPanel.add(Box.createVerticalStrut(7));

        addStackedField(fieldsPanel, "Record ID", txtId);
        addStackedField(fieldsPanel, "Full Name", txtName);
        addStackedField(fieldsPanel, "Phone Number", txtPhone);
        addStackedField(fieldsPanel, "District / Area", txtDistrict);

        dynamicCardLayout = new CardLayout();
        dynamicContainer = new JPanel(dynamicCardLayout);
        dynamicContainer.setBackground(CARD_BG);
        dynamicContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        dynamicContainer.add(buildDonorDynamicPanel(), "DONOR_PANEL");
        dynamicContainer.add(buildVictimDynamicPanel(), "VICTIM_PANEL");

        fieldsPanel.add(dynamicContainer);

        JScrollPane formScroll = new JScrollPane(fieldsPanel);
        formScroll.setBorder(null);
        formScroll.getViewport().setBackground(CARD_BG);
        formScroll.getVerticalScrollBar().setUnitIncrement(12);
        card.add(formScroll, BorderLayout.CENTER);

        JPanel btnContainer = new JPanel(new BorderLayout(0, 8));
        btnContainer.setOpaque(false);

        JButton btnAdd = createModernButton("+ Add Record", PRIMARY_BLUE);
        btnAdd.setPreferredSize(new Dimension(0, 36));
        btnAdd.addActionListener(e -> addRecord());

        JPanel subButtons = new JPanel(new GridLayout(2, 2, 8, 8));
        subButtons.setOpaque(false);

        JButton btnUpdate = createModernButton("Update", new Color(14, 165, 233));
        JButton btnDeliver = createModernButton("Deliver / Edit Aid", SUCCESS_GREEN);
        JButton btnDelete = createModernButton("Delete", DANGER_RED);
        JButton btnClear = createModernButton("Clear / Unselect", NEUTRAL_GRAY);

        btnUpdate.addActionListener(e -> updateRecord());
        btnDeliver.addActionListener(e -> openDeliverAidDialog());
        btnDelete.addActionListener(e -> deleteRecord());
        btnClear.addActionListener(e -> clearFields());

        subButtons.add(btnUpdate);
        subButtons.add(btnDeliver);
        subButtons.add(btnDelete);
        subButtons.add(btnClear);

        btnContainer.add(btnAdd, BorderLayout.NORTH);
        btnContainer.add(subButtons, BorderLayout.CENTER);
        card.add(btnContainer, BorderLayout.SOUTH);

        Action submitOnEnter = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (txtId.isEditable()) {
                    addRecord();
                } else {
                    updateRecord();
                }
            }
        };

        JTextField[] formFields = {
            txtId, txtName, txtPhone, txtDistrict,
            txtCashAmount, txtItemName, txtItemQty,
            txtNid, txtFamilyMembers
        };
        for (JTextField field : formFields) {
            field.addActionListener(submitOnEnter);
        }

        Component unitEditor = cmbItemUnit.getEditor().getEditorComponent();
        if (unitEditor instanceof JTextField) {
            ((JTextField) unitEditor).addActionListener(submitOnEnter);
        }

        return card;
    }

    private JPanel buildDonorDynamicPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_BG);

        panel.add(createFieldLabel("Donation Type"));
        panel.add(Box.createVerticalStrut(3));

        cmbDonationType = new JComboBox<>(new String[]{"Cash (BDT)", "Others"});
        cmbDonationType.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbDonationType.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cmbDonationType.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbDonationType.addActionListener(e -> switchDonorInputMode());

        panel.add(cmbDonationType);
        panel.add(Box.createVerticalStrut(7));

        donorSwitchLayout = new CardLayout();
        donorInputSwitchPanel = new JPanel(donorSwitchLayout);
        donorInputSwitchPanel.setBackground(CARD_BG);
        donorInputSwitchPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel cashPanel = new JPanel();
        cashPanel.setLayout(new BoxLayout(cashPanel, BoxLayout.Y_AXIS));
        cashPanel.setBackground(CARD_BG);
        txtCashAmount = createStyledTextField();
        addStackedField(cashPanel, "Donation Amount (BDT)", txtCashAmount);

        JPanel othersPanel = new JPanel();
        othersPanel.setLayout(new BoxLayout(othersPanel, BoxLayout.Y_AXIS));
        othersPanel.setBackground(CARD_BG);

        txtItemName = createStyledTextField();
        addStackedField(othersPanel, "Item Name / Description (e.g., Rice, Oil, Medicine)", txtItemName);

        JPanel qtyUnitLabelRow = new JPanel(new GridLayout(1, 2, 8, 0));
        qtyUnitLabelRow.setBackground(CARD_BG);
        qtyUnitLabelRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        qtyUnitLabelRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        qtyUnitLabelRow.add(createFieldLabel("Quantity (e.g., 10.5)"));
        qtyUnitLabelRow.add(createFieldLabel("Select Unit"));

        JPanel qtyUnitInputRow = new JPanel(new GridLayout(1, 2, 8, 0));
        qtyUnitInputRow.setBackground(CARD_BG);
        qtyUnitInputRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        qtyUnitInputRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtItemQty = createStyledTextField();
        cmbItemUnit = new JComboBox<>(SUPPORTED_UNITS);
        cmbItemUnit.setEditable(true);
        cmbItemUnit.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        qtyUnitInputRow.add(txtItemQty);
        qtyUnitInputRow.add(cmbItemUnit);

        othersPanel.add(qtyUnitLabelRow);
        othersPanel.add(Box.createVerticalStrut(3));
        othersPanel.add(qtyUnitInputRow);
        othersPanel.add(Box.createVerticalStrut(7));

        donorInputSwitchPanel.add(cashPanel, "CASH_MODE");
        donorInputSwitchPanel.add(othersPanel, "OTHERS_MODE");

        panel.add(donorInputSwitchPanel);
        return panel;
    }

    private JPanel buildVictimDynamicPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_BG);

        txtNid = createStyledTextField();
        txtFamilyMembers = createStyledTextField();

        addStackedField(panel, "National ID (NID)", txtNid);
        addStackedField(panel, "Family Member Count", txtFamilyMembers);
        return panel;
    }

    private JPanel createTableCard() {
        RoundedPanel card = new RoundedPanel(18, CARD_BG);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);

        JLabel tableTitle = new JLabel("Relief & Donation Records");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tableTitle.setForeground(TEXT_DARK);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controlPanel.setOpaque(false);

        // Direct Role Filter Dropdown (No extra button needed)
        JLabel lblFilter = new JLabel("Role:");
        lblFilter.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblFilter.setForeground(TEXT_DARK);

        cmbRoleFilter = new JComboBox<>(new String[]{"All Records", "Donor List", "Victim List"});
        cmbRoleFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbRoleFilter.setPreferredSize(new Dimension(125, 34));
        cmbRoleFilter.addActionListener(e -> applyFiltersAndRefresh());

        // Integrated Search Box with Attached Close (✕) Button
        JPanel searchInputWrapper = new JPanel(new BorderLayout(0, 0));
        searchInputWrapper.setBackground(Color.WHITE);
        searchInputWrapper.setPreferredSize(new Dimension(225, 34));
        searchInputWrapper.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        txtSearch = new JTextField();
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBorder(new EmptyBorder(4, 10, 4, 4));
        txtSearch.setToolTipText("Search by ID, Name, or District");

        // Live search as you type
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFiltersAndRefresh(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFiltersAndRefresh(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFiltersAndRefresh(); }
        });

        JButton btnClearSearch = new JButton("✕");
        btnClearSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnClearSearch.setForeground(NEUTRAL_GRAY);
        btnClearSearch.setBackground(Color.WHITE);
        btnClearSearch.setBorder(new EmptyBorder(0, 8, 0, 8));
        btnClearSearch.setFocusPainted(false);
        btnClearSearch.setContentAreaFilled(false);
        btnClearSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClearSearch.setToolTipText("Clear search box");
        btnClearSearch.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btnClearSearch.setForeground(DANGER_RED); }
            @Override public void mouseExited(MouseEvent e) { btnClearSearch.setForeground(NEUTRAL_GRAY); }
        });
        btnClearSearch.addActionListener(e -> {
            txtSearch.setText("");
            txtSearch.requestFocusInWindow();
        });

        searchInputWrapper.add(txtSearch, BorderLayout.CENTER);
        searchInputWrapper.add(btnClearSearch, BorderLayout.EAST);

        JButton btnSearch = createModernButton("Search", PRIMARY_BLUE);
        btnSearch.setPreferredSize(new Dimension(80, 34));
        btnSearch.addActionListener(e -> applyFiltersAndRefresh());

        controlPanel.add(lblFilter);
        controlPanel.add(cmbRoleFilter);
        controlPanel.add(searchInputWrapper);
        controlPanel.add(btnSearch);

        topBar.add(tableTitle, BorderLayout.WEST);
        topBar.add(controlPanel, BorderLayout.EAST);
        card.add(topBar, BorderLayout.NORTH);

        String[] columns = {"ID", "Role", "Name", "Phone", "District", "Details & Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        recordTable = new JTable(tableModel);
        recordTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        recordTable.setRowHeight(34);
        recordTable.setShowHorizontalLines(true);
        recordTable.setShowVerticalLines(false);
        recordTable.setGridColor(new Color(226, 232, 240));
        recordTable.setSelectionBackground(new Color(219, 234, 254));
        recordTable.setSelectionForeground(TEXT_DARK);
        recordTable.getColumnModel().getColumn(5).setPreferredWidth(270);

        JTableHeader header = recordTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(new Color(71, 85, 105));
        header.setPreferredSize(new Dimension(0, 38));

        recordTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                return c;
            }
        });

        // Click once to select & load; click the same selected row again to UNSELECT!
        recordTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int clickedRow = recordTable.rowAtPoint(e.getPoint());
                if (clickedRow >= 0 && clickedRow == lastSelectedRow) {
                    clearFields(); // Unselects row & resets form to Add mode
                } else if (clickedRow >= 0) {
                    lastSelectedRow = clickedRow;
                    loadSelectedRecord();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(recordTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(71, 85, 105));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField createStyledTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            new EmptyBorder(4, 10, 4, 10)
        ));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tf;
    }

    private void addStackedField(JPanel panel, String labelText, JTextField field) {
        panel.add(createFieldLabel(labelText));
        panel.add(Box.createVerticalStrut(3));
        panel.add(field);
        panel.add(Box.createVerticalStrut(7));
    }

    private JButton createModernButton(String text, Color bgColor) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btn.setBackground(bgColor.darker()); }
            @Override
            public void mouseExited(MouseEvent e) { btn.setBackground(bgColor); }
        });
        return btn;
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bgColor;

        public RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(new Color(226, 232, 240));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private void switchRolePanel() {
        String role = (String) cmbRole.getSelectedItem();
        if ("Donor".equals(role)) {
            dynamicCardLayout.show(dynamicContainer, "DONOR_PANEL");
            switchDonorInputMode();
        } else {
            dynamicCardLayout.show(dynamicContainer, "VICTIM_PANEL");
        }
    }

    private void switchDonorInputMode() {
        String donationType = (String) cmbDonationType.getSelectedItem();
        if ("Cash (BDT)".equals(donationType)) {
            donorSwitchLayout.show(donorInputSwitchPanel, "CASH_MODE");
        } else {
            donorSwitchLayout.show(donorInputSwitchPanel, "OTHERS_MODE");
        }
    }

    private void loadSelectedRecord() {
        int row = recordTable.getSelectedRow();
        if (row < 0) return;

        String id = tableModel.getValueAt(row, 0).toString();
        ReliefParticipant p = reliefService.searchById(id);
        if (p == null) return;

        txtId.setText(p.getId());
        txtName.setText(p.getName());
        txtPhone.setText(p.getPhone());
        txtDistrict.setText(p.getDistrict());

        if (p instanceof Donor) {
            Donor d = (Donor) p;
            cmbRole.setSelectedItem("Donor");
            cmbDonationType.setSelectedItem(d.getDonationType());
            if ("Cash (BDT)".equalsIgnoreCase(d.getDonationType())) {
                txtCashAmount.setText(String.valueOf(d.getCashAmount()));
                txtItemName.setText("");
                txtItemQty.setText("");
            } else {
                txtItemName.setText(d.getItemName());
                txtItemQty.setText(String.valueOf(d.getItemQuantity()));
                cmbItemUnit.setSelectedItem(d.getItemUnit());
                txtCashAmount.setText("");
            }
        } else if (p instanceof VictimFamily) {
            VictimFamily vf = (VictimFamily) p;
            cmbRole.setSelectedItem("Victim Family");
            txtNid.setText(vf.getNidNumber());
            txtFamilyMembers.setText(String.valueOf(vf.getFamilyMembers()));
        }

        txtId.setEditable(false);
        cmbRole.setEnabled(false);
    }

    private void addRecord() {
        if (!txtId.isEditable()) {
            JOptionPane.showMessageDialog(this, "You are in Edit Mode. Click the selected row again or 'Clear / Unselect' to add a new record.");
            return;
        }
        ReliefParticipant p = buildParticipantFromForm();
        if (p == null) return;

        if (reliefService.addParticipant(p)) {
            applyFiltersAndRefresh();
            clearFields();
            txtId.requestFocusInWindow();
            JOptionPane.showMessageDialog(this, "Record added successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Duplicate Record ID or Duplicate Victim NID detected!");
        }
    }

    private void updateRecord() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Click a row in the table to select a record for editing.");
            return;
        }
        ReliefParticipant updated = buildParticipantFromForm();
        if (updated == null) return;

        if (reliefService.updateParticipant(updated)) {
            applyFiltersAndRefresh();
            clearFields();
            JOptionPane.showMessageDialog(this, "Record updated successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Update failed! Check ID or duplicate NID.");
        }
    }

    private ReliefParticipant buildParticipantFromForm() {
        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String district = txtDistrict.getText().trim();

        if (id.isEmpty() || name.isEmpty() || phone.isEmpty() || district.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all basic fields (ID, Name, Phone, District).");
            return null;
        }

        if ("Donor".equals(cmbRole.getSelectedItem())) {
            String donationType = (String) cmbDonationType.getSelectedItem();
            if ("Cash (BDT)".equals(donationType)) {
                String amountText = txtCashAmount.getText().trim();
                if (amountText.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter the Cash Donation Amount.");
                    return null;
                }
                try {
                    double amount = Double.parseDouble(amountText);
                    if (amount <= 0) throw new NumberFormatException();
                    return new Donor(id, name, phone, district, "Cash (BDT)", amount, "N/A", 0.0, "N/A");
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid positive number for Cash Amount.");
                    return null;
                }
            } else {
                String item = txtItemName.getText().trim();
                String qtyText = txtItemQty.getText().trim();
                Object unitObj = cmbItemUnit.getSelectedItem();
                String unit = (unitObj != null) ? unitObj.toString().trim() : "";

                if (item.isEmpty() || qtyText.isEmpty() || unit.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter Item Name, Quantity, and Unit.");
                    return null;
                }
                try {
                    double qty = Double.parseDouble(qtyText);
                    if (qty <= 0) throw new NumberFormatException();
                    return new Donor(id, name, phone, district, "Others", 0.0, item, qty, unit);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid positive number (e.g., 5 or 12.5) for Quantity.");
                    return null;
                }
            }
        } else {
            String nid = txtNid.getText().trim();
            String memberText = txtFamilyMembers.getText().trim();
            if (nid.isEmpty() || memberText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter NID and Family Member Count.");
                return null;
            }
            try {
                int members = Integer.parseInt(memberText);
                if (members <= 0) throw new NumberFormatException();
                return new VictimFamily(id, name, phone, district, nid, members, false, "None", 0.0, "N/A", 0.0, "N/A");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid positive integer for Family Members.");
                return null;
            }
        }
    }

    // Supports New Delivery, Editing an Existing Delivery, and Resetting/Refunding a Mistaken Delivery
    private void openDeliverAidDialog() {
        String id = txtId.getText().trim();
        if (id.isEmpty() && recordTable.getSelectedRow() >= 0) {
            id = tableModel.getValueAt(recordTable.getSelectedRow(), 0).toString();
        }
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a Victim Family row first.");
            return;
        }

        ReliefParticipant p = reliefService.searchById(id);
        if (!(p instanceof VictimFamily)) {
            JOptionPane.showMessageDialog(this, "Selected record is a Donor. Please select a Victim Family.");
            return;
        }
        VictimFamily vf = (VictimFamily) p;

        // If already delivered, ask whether to Edit or Reset (Refund) the delivery
        if (vf.isReliefAllocated()) {
            String currentDelivery = "Cash (BDT)".equalsIgnoreCase(vf.getReceivedAidType())
                    ? vf.getReceivedCashAmount() + " BDT"
                    : vf.getReceivedItemName() + " (" + vf.getReceivedItemQty() + " " + vf.getReceivedItemUnit() + ")";

            Object[] options = {"Edit Delivered Aid", "Reset / Cancel Delivery", "Close"};
            int choice = JOptionPane.showOptionDialog(
                this,
                "Relief already delivered to " + vf.getName() + ":\nCurrent Aid: " + currentDelivery +
                "\n\nDo you want to edit this delivery or reset it back to Pending (refunding fund/stock)?",
                "Manage Delivered Aid",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
            );

            if (choice == 1) { // Reset / Cancel Delivery
                if (reliefService.resetVictimDelivery(vf.getId())) {
                    applyFiltersAndRefresh();
                    clearFields();
                    JOptionPane.showMessageDialog(this, "Delivery reset! Fund/Stock has been restored.");
                }
                return;
            } else if (choice != 0) { // Closed
                return;
            }
        }

        // Build Delivery / Edit Delivery Form
        JPanel dialogPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        JComboBox<String> cmbAidType = new JComboBox<>(new String[]{"Cash (BDT)", "Others"});

        Map<String, Double> availableStock = reliefService.getAvailableOtherItems();
        // Include victim's currently held item in dropdown if editing
        if (vf.isReliefAllocated() && "Others".equalsIgnoreCase(vf.getReceivedAidType())) {
            String heldKey = vf.getReceivedItemName().trim() + " (" + vf.getReceivedItemUnit().trim() + ")";
            availableStock.put(heldKey, availableStock.getOrDefault(heldKey, 0.0));
        }

        JComboBox<String> cmbAvailableItems = new JComboBox<>();
        for (Map.Entry<String, Double> entry : availableStock.entrySet()) {
            String heldKey = vf.isReliefAllocated()
                    ? vf.getReceivedItemName().trim() + " (" + vf.getReceivedItemUnit().trim() + ")" : "";
            if (entry.getValue() > 0 || entry.getKey().equalsIgnoreCase(heldKey)) {
                cmbAvailableItems.addItem(entry.getKey());
            }
        }
        cmbAvailableItems.setEnabled(false);

        JTextField txtDeliverQtyOrAmount = new JTextField();
        double refundableCash = (vf.isReliefAllocated() && "Cash (BDT)".equalsIgnoreCase(vf.getReceivedAidType()))
                ? vf.getReceivedCashAmount() : 0.0;
        JLabel lblAvailableHint = new JLabel("Available: " + (reliefService.getAvailableCashFunds() + refundableCash) + " BDT");
        lblAvailableHint.setForeground(new Color(0, 128, 0));

        // Pre-fill values if editing an existing delivery
        if (vf.isReliefAllocated()) {
            if ("Cash (BDT)".equalsIgnoreCase(vf.getReceivedAidType())) {
                cmbAidType.setSelectedItem("Cash (BDT)");
                txtDeliverQtyOrAmount.setText(String.valueOf(vf.getReceivedCashAmount()));
            } else {
                cmbAidType.setSelectedItem("Others");
                cmbAvailableItems.setEnabled(true);
                String heldKey = vf.getReceivedItemName().trim() + " (" + vf.getReceivedItemUnit().trim() + ")";
                cmbAvailableItems.setSelectedItem(heldKey);
                txtDeliverQtyOrAmount.setText(String.valueOf(vf.getReceivedItemQty()));
                double effectiveQty = availableStock.getOrDefault(heldKey, 0.0) + vf.getReceivedItemQty();
                lblAvailableHint.setText("Available: " + effectiveQty + " [" + heldKey + "]");
            }
        }

        cmbAidType.addActionListener(e -> {
            if ("Cash (BDT)".equals(cmbAidType.getSelectedItem())) {
                cmbAvailableItems.setEnabled(false);
                lblAvailableHint.setText("Available: " + (reliefService.getAvailableCashFunds() + refundableCash) + " BDT");
            } else {
                cmbAvailableItems.setEnabled(true);
                String selectedItem = (String) cmbAvailableItems.getSelectedItem();
                double qty = (selectedItem != null) ? availableStock.getOrDefault(selectedItem, 0.0) : 0.0;
                if (vf.isReliefAllocated() && "Others".equalsIgnoreCase(vf.getReceivedAidType())) {
                    String heldKey = vf.getReceivedItemName().trim() + " (" + vf.getReceivedItemUnit().trim() + ")";
                    if (heldKey.equalsIgnoreCase(selectedItem)) qty += vf.getReceivedItemQty();
                }
                lblAvailableHint.setText("Available: " + qty + (selectedItem != null ? " [" + selectedItem + "]" : ""));
            }
        });

        cmbAvailableItems.addActionListener(e -> {
            String selectedItem = (String) cmbAvailableItems.getSelectedItem();
            double qty = (selectedItem != null) ? availableStock.getOrDefault(selectedItem, 0.0) : 0.0;
            if (vf.isReliefAllocated() && "Others".equalsIgnoreCase(vf.getReceivedAidType())) {
                String heldKey = vf.getReceivedItemName().trim() + " (" + vf.getReceivedItemUnit().trim() + ")";
                if (heldKey.equalsIgnoreCase(selectedItem)) qty += vf.getReceivedItemQty();
            }
            lblAvailableHint.setText("Available: " + qty + (selectedItem != null ? " [" + selectedItem + "]" : ""));
        });

        dialogPanel.add(new JLabel("Select Aid Type:"));
        dialogPanel.add(cmbAidType);
        dialogPanel.add(new JLabel("Select Stock Item & Unit:"));
        dialogPanel.add(cmbAvailableItems);
        dialogPanel.add(new JLabel("Amount / Quantity (e.g., 5.5):"));
        dialogPanel.add(txtDeliverQtyOrAmount);
        dialogPanel.add(new JLabel("Effective Available Balance:"));
        dialogPanel.add(lblAvailableHint);

        String dialogTitle = (vf.isReliefAllocated() ? "Edit Delivered Aid for " : "Deliver Aid to ")
                + vf.getName() + " (ID: " + vf.getId() + ")";

        int result = JOptionPane.showConfirmDialog(
            this, dialogPanel, dialogTitle,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String valText = txtDeliverQtyOrAmount.getText().trim();
            if (valText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter an amount or quantity.");
                return;
            }
            try {
                double val = Double.parseDouble(valText);
                String status;
                if ("Cash (BDT)".equals(cmbAidType.getSelectedItem())) {
                    status = reliefService.allocateCashRelief(vf.getId(), val);
                } else {
                    String selectedItemKey = (String) cmbAvailableItems.getSelectedItem();
                    if (selectedItemKey == null) {
                        JOptionPane.showMessageDialog(this, "No 'Others' items available in stock!");
                        return;
                    }
                    status = reliefService.allocateItemRelief(vf.getId(), selectedItemKey, val);
                }

                if ("SUCCESS".equals(status)) {
                    applyFiltersAndRefresh();
                    clearFields();
                    JOptionPane.showMessageDialog(this, "Aid delivery saved and fund/stock updated!");
                } else {
                    JOptionPane.showMessageDialog(this, status);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid positive number (e.g., 10 or 2.5).");
            }
        }
    }

    private void showOtherStockBreakdown() {
        Map<String, Double> stock = reliefService.getAvailableOtherItems();
        if (stock.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No 'Others' relief items have been donated yet.");
            return;
        }
        StringBuilder sb = new StringBuilder("Current Available 'Others' Relief Stock:\n\n");
        for (Map.Entry<String, Double> entry : stock.entrySet()) {
            String key = entry.getKey();
            String itemName = key;
            String unit = "";
            int openParen = key.lastIndexOf(" (");
            if (openParen > 0 && key.endsWith(")")) {
                itemName = key.substring(0, openParen);
                unit = key.substring(openParen + 2, key.length() - 1);
            }
            sb.append("• ").append(itemName).append(" : ")
              .append(entry.getValue()).append(" ").append(unit).append(" remaining\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Other Relief Stock Inventory", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteRecord() {
        String id = txtId.getText().trim();
        if (id.isEmpty() && recordTable.getSelectedRow() >= 0) {
            id = tableModel.getValueAt(recordTable.getSelectedRow(), 0).toString();
        }
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a record to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete record " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && reliefService.deleteParticipant(id)) {
            applyFiltersAndRefresh();
            clearFields();
        }
    }

    private void clearFields() {
        lastSelectedRow = -1;
        txtId.setEditable(true);
        cmbRole.setEnabled(true);
        txtId.setText("");
        txtName.setText("");
        txtPhone.setText("");
        txtDistrict.setText("");
        txtCashAmount.setText("");
        txtItemName.setText("");
        txtItemQty.setText("");
        cmbItemUnit.setSelectedIndex(0);
        txtNid.setText("");
        txtFamilyMembers.setText("");
        cmbDonationType.setSelectedIndex(0);
        switchRolePanel();
        recordTable.clearSelection();
    }

    private void applyFiltersAndRefresh() {
        lastSelectedRow = -1;
        String roleFilter = (String) cmbRoleFilter.getSelectedItem();
        String query = txtSearch.getText().trim().toLowerCase();

        ArrayList<ReliefParticipant> filtered = new ArrayList<>();
        for (ReliefParticipant p : reliefService.getAllParticipants()) {
            boolean matchesRole = "All Records".equals(roleFilter)
                    || ("Donor List".equals(roleFilter) && p instanceof Donor)
                    || ("Victim List".equals(roleFilter) && p instanceof VictimFamily);

            boolean matchesSearch = query.isEmpty()
                    || p.getId().toLowerCase().contains(query)
                    || p.getName().toLowerCase().contains(query)
                    || p.getDistrict().toLowerCase().contains(query);

            if (matchesRole && matchesSearch) {
                filtered.add(p);
            }
        }

        tableModel.setRowCount(0);
        for (ReliefParticipant p : filtered) {
            tableModel.addRow(new Object[]{
                p.getId(),
                p.getRoleType(),
                p.getName(),
                p.getPhone(),
                p.getDistrict(),
                p.getSummary()
            });
        }

        lblTotalFunds.setText("Cash Fund: " + reliefService.getAvailableCashFunds() + " BDT");
        lblOtherStock.setText("Other Stock: " + reliefService.getAvailableOtherItemTypeCount() + " Types (View)");
        lblLiveRecords.setText("Records: " + reliefService.getAllParticipants().size());
    }
}