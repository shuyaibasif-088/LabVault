//Student ID: 252-35-088

package ui;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.ConsumablePack;
import model.ElectronicsKit;
import model.LabItem;
import service.AssetService;

public class AssetManagerGUI extends JFrame {
    // Theme State
    private boolean isDarkMode = true;
    private boolean isEditMode = false;

    // Active Palette Colors
    private Color bgPrimary;
    private Color bgCard;
    private Color bgInput;
    private Color bgRowAlt;
    private Color borderSubtle;
    private Color accentPrimary;
    private Color accentGold;
    private Color accentEmerald;
    private Color accentRose;
    private Color textPrimary;
    private Color textMuted;
    private Color selectionBg;

    private final AssetService assetService = new AssetService();
    private final DefaultTableModel tableModel;
    private final JTable assetTable;

    // Layout Containers for Live Theme Updates
    private JPanel rootPanel;
    private JPanel headerWrapper;
    private JPanel titleBox;
    private JPanel kpiStrip;
    private JPanel centerGrid;
    private JPanel formCard;
    private JPanel formFieldsPanel;
    private JPanel tagRowPanel;
    private JPanel btnGrid;
    private JPanel tableCard;
    private JPanel toolbarPanel;
    private JPanel searchPanel;
    private JPanel filterPanel;
    private JScrollPane tableScrollPane;
    private final List<JPanel> kpiCards = new ArrayList<>();
    private final List<JLabel> kpiTitleLabels = new ArrayList<>();
    private final List<JLabel> formLabels = new ArrayList<>();

    // Header & KPI Labels
    private JLabel lblMainTitle;
    private JLabel lblSubtitle;
    private JLabel lblEditorTitle;
    private JLabel lblSearchTitle;
    private JLabel lblFilterTitle;
    private JLabel lblHint;
    private JLabel lblCopyright;
    private final JLabel lblTotalCount = new JLabel("0");
    private final JLabel lblLoanedCount = new JLabel("0");
    private final JLabel lblLowStockCount = new JLabel("0");
    private final JButton btnThemeToggle = new JButton("Light Mode");

    // Form Controls
    private final JComboBox<String> cmbType = new JComboBox<>(new String[]{"Electronics Kit", "Consumable Pack"});
    private final JTextField txtTag = new JTextField();
    private final JButton btnRegenId = new JButton("New ID");
    private final JTextField txtName = new JTextField();
    private final JTextField txtLocation = new JTextField();
    private final JLabel lblDynamicOne = new JLabel("Hardware Serial Number:");
    private final JTextField txtDynamicOne = new JTextField();
    private final JLabel lblDynamicTwo = new JLabel("Borrower / Lab Team Name:");
    private final JTextField txtDynamicTwo = new JTextField();
    private final JCheckBox chkLoaned = new JCheckBox("Currently Loaned Out");

    // Action Buttons
    private final JButton btnAdd = new JButton("+ Add Asset");
    private final JButton btnUpdate = new JButton("Update Selected");
    private final JButton btnDelete = new JButton("Delete Asset");
    private final JButton btnClear = new JButton("Clear Form");

    // Filter Controls
    private final JTextField txtSearch = new JTextField();
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[]{
            "All Assets",
            "Electronics Kit",
            "Consumable Pack",
            "Alerts Only (Loaned / Low Stock)"
    });

    public AssetManagerGUI() {
        setTitle("LabVault — Lab Equipment & Loaner Asset Manager");
        setSize(1320, 790);
        setMinimumSize(new Dimension(1160, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        rootPanel = new JPanel(new BorderLayout(16, 16));
        rootPanel.setBorder(new EmptyBorder(18, 22, 18, 22));

        rootPanel.add(buildHeaderSection(), BorderLayout.NORTH);

        centerGrid = new JPanel(new BorderLayout(18, 0));
        centerGrid.add(buildFormCard(), BorderLayout.WEST);

        String[] columns = {"Asset Tag", "Item Name", "Category", "Location", "Spec / Threshold", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        assetTable = new JTable(tableModel);
        setupTableRenderers();

        centerGrid.add(buildTableCard(), BorderLayout.CENTER);
        rootPanel.add(centerGrid, BorderLayout.CENTER);

        add(rootPanel);

        wireEvents();
        updateDynamicFields();
        assignAutoGeneratedId();
        applyTheme();
        refreshView();
        setVisible(true);
    }

    private void loadPalette() {
        if (isDarkMode) {
            bgPrimary = new Color(11, 17, 32);       // #0B1120
            bgCard = new Color(30, 41, 59);          // #1E293B
            bgInput = new Color(15, 23, 42);         // #0F172A
            bgRowAlt = new Color(20, 30, 50);        // #141E32
            borderSubtle = new Color(51, 65, 85);    // #334155
            accentPrimary = new Color(56, 189, 248); // #38BDF8
            accentGold = new Color(250, 204, 21);    // #FACC15
            accentEmerald = new Color(52, 211, 153); // #34D399
            accentRose = new Color(251, 113, 133);   // #FB7185
            textPrimary = new Color(248, 250, 252);  // #F8FAFC
            textMuted = new Color(148, 163, 184);    // #94A3B8
            selectionBg = new Color(14, 116, 144);
        } else {
            bgPrimary = new Color(241, 245, 249);    // #F1F5F9
            bgCard = new Color(255, 255, 255);       // #FFFFFF
            bgInput = new Color(248, 250, 252);      // #F8FAFC
            bgRowAlt = new Color(241, 245, 249);     // #F1F5F9
            borderSubtle = new Color(203, 213, 225); // #CBD5E1
            accentPrimary = new Color(2, 132, 199);  // #0284C7
            accentGold = new Color(180, 83, 9);      // #B45309
            accentEmerald = new Color(5, 150, 105);  // #059669
            accentRose = new Color(225, 29, 72);     // #E11D48
            textPrimary = new Color(15, 23, 42);     // #0F172A
            textMuted = new Color(71, 85, 105);      // #475569
            selectionBg = new Color(186, 230, 253);
        }
    }

    private void applyTheme() {
        loadPalette();

        getContentPane().setBackground(bgPrimary);
        rootPanel.setBackground(bgPrimary);
        headerWrapper.setBackground(bgPrimary);
        titleBox.setBackground(bgPrimary);
        kpiStrip.setBackground(bgPrimary);
        centerGrid.setBackground(bgPrimary);

        lblMainTitle.setForeground(textPrimary);
        lblSubtitle.setForeground(accentPrimary);

        btnThemeToggle.setText(isDarkMode ? "☀ Light Mode" : "🌙 Dark Mode");
        btnThemeToggle.setBackground(bgCard);
        btnThemeToggle.setForeground(textPrimary);
        btnThemeToggle.setBorder(new CompoundBorder(
                new LineBorder(borderSubtle, 1, true),
                new EmptyBorder(8, 14, 8, 14)
        ));

        for (JPanel card : kpiCards) {
            card.setBackground(bgCard);
            card.setBorder(new CompoundBorder(
                    new LineBorder(borderSubtle, 1, true),
                    new EmptyBorder(10, 16, 10, 18)
            ));
        }
        for (JLabel lbl : kpiTitleLabels) {
            lbl.setForeground(textMuted);
        }
        lblTotalCount.setForeground(accentPrimary);
        lblLoanedCount.setForeground(accentGold);
        lblLowStockCount.setForeground(accentRose);

        // Form Card
        formCard.setBackground(bgCard);
        formCard.setBorder(new CompoundBorder(
                new LineBorder(borderSubtle, 1, true),
                new EmptyBorder(18, 18, 18, 18)
        ));
        formFieldsPanel.setBackground(bgCard);
        tagRowPanel.setBackground(bgCard);
        btnGrid.setBackground(bgCard);
        lblEditorTitle.setForeground(accentPrimary);

        for (JLabel lbl : formLabels) {
            lbl.setForeground(textMuted);
        }
        lblDynamicOne.setForeground(textMuted);
        lblDynamicTwo.setForeground(textMuted);

        chkLoaned.setBackground(bgCard);
        chkLoaned.setForeground(textPrimary);

        styleTextField(txtTag);
        styleTextField(txtName);
        styleTextField(txtLocation);
        styleTextField(txtDynamicOne);
        styleTextField(txtDynamicTwo);
        styleTextField(txtSearch);

        styleComboBox(cmbType);
        styleComboBox(cmbFilter);

        styleButton(btnRegenId, borderSubtle, textPrimary);
        Color actionText = isDarkMode ? bgPrimary : Color.WHITE;
        styleButton(btnAdd, accentPrimary, actionText);
        styleButton(btnUpdate, accentEmerald, actionText);
        styleButton(btnDelete, accentRose, actionText);
        styleButton(btnClear, borderSubtle, textPrimary);

        // Table Card
        tableCard.setBackground(bgCard);
        tableCard.setBorder(new CompoundBorder(
                new LineBorder(borderSubtle, 1, true),
                new EmptyBorder(18, 18, 18, 18)
        ));
        toolbarPanel.setBackground(bgCard);
        searchPanel.setBackground(bgCard);
        filterPanel.setBackground(bgCard);
        lblSearchTitle.setForeground(textMuted);
        lblFilterTitle.setForeground(textMuted);
        lblHint.setForeground(textMuted);
        if (lblCopyright != null) lblCopyright.setForeground(textMuted);

        tableScrollPane.getViewport().setBackground(bgInput);
        tableScrollPane.setBorder(new LineBorder(borderSubtle, 1));

        assetTable.setBackground(bgInput);
        assetTable.setForeground(textPrimary);
        assetTable.setGridColor(borderSubtle);
        assetTable.setSelectionBackground(selectionBg);
        assetTable.setSelectionForeground(textPrimary);

        JTableHeader header = assetTable.getTableHeader();
        header.setBackground(bgPrimary);
        header.setForeground(accentPrimary);
        header.setBorder(new LineBorder(borderSubtle, 1));

        repaint();
        assetTable.repaint();
    }

    private JPanel buildHeaderSection() {
        headerWrapper = new JPanel(new BorderLayout(16, 12));

        titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        lblMainTitle = new JLabel("LabVault");
        lblMainTitle.setFont(new Font("SansSerif", Font.BOLD, 24));

        lblSubtitle = new JLabel("Lab Equipment & Loaner Asset Manager");
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));

        titleBox.add(lblMainTitle);
        titleBox.add(lblSubtitle);
        headerWrapper.add(titleBox, BorderLayout.WEST);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightControls.setOpaque(false);

        kpiStrip = new JPanel(new GridLayout(1, 3, 12, 0));
        kpiStrip.add(createKpiCard("TOTAL ASSETS", lblTotalCount));
        kpiStrip.add(createKpiCard("LOANED OUT", lblLoanedCount));
        kpiStrip.add(createKpiCard("LOW STOCK ALERTS", lblLowStockCount));

        btnThemeToggle.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnThemeToggle.setFocusPainted(false);
        btnThemeToggle.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnThemeToggle.setPreferredSize(new Dimension(125, 62));

        rightControls.add(kpiStrip);
        rightControls.add(btnThemeToggle);
        headerWrapper.add(rightControls, BorderLayout.EAST);
        return headerWrapper;
    }

    private JPanel createKpiCard(String label, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(4, 2));
        card.setPreferredSize(new Dimension(160, 62));

        JLabel lblTitle = new JLabel(label);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 10));

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        kpiCards.add(card);
        kpiTitleLabels.add(lblTitle);
        return card;
    }

    private JPanel buildFormCard() {
        formCard = new JPanel(new BorderLayout(0, 14));
        formCard.setPreferredSize(new Dimension(435, 0));

        lblEditorTitle = new JLabel("ASSET EDITOR");
        lblEditorTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        formCard.add(lblEditorTitle, BorderLayout.NORTH);

        formFieldsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        chkLoaned.setFont(new Font("SansSerif", Font.BOLD, 13));
        chkLoaned.setFocusPainted(false);

        txtTag.setEditable(false);
        txtTag.setFont(new Font("Monospaced", Font.BOLD, 14));
        txtTag.setPreferredSize(new Dimension(220, 38));
        btnRegenId.setPreferredSize(new Dimension(86, 38));

        tagRowPanel = new JPanel(new BorderLayout(8, 0));
        tagRowPanel.add(txtTag, BorderLayout.CENTER);
        tagRowPanel.add(btnRegenId, BorderLayout.EAST);

        JLabel lCat = createFormLabel("Asset Category:");
        JLabel lTag = createFormLabel("Auto-Generated Asset Tag:");
        JLabel lName = createFormLabel("Equipment / Item Name:");
        JLabel lLoc = createFormLabel("Lab Room / Shelf Location:");

        lblDynamicOne.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblDynamicTwo.setFont(new Font("SansSerif", Font.BOLD, 12));

        Component[] rows = {
                lCat, cmbType,
                lTag, tagRowPanel,
                lName, txtName,
                lLoc, txtLocation,
                lblDynamicOne, txtDynamicOne,
                lblDynamicTwo, txtDynamicTwo,
                chkLoaned
        };

        int rowIdx = 0;
        for (int i = 0; i < rows.length; i++) {
            Component comp = rows[i];
            boolean isLabel = (comp instanceof JLabel);
            boolean isCheckbox = (comp == chkLoaned);

            gbc.gridy = rowIdx++;
            gbc.insets = new Insets(
                    isLabel ? (i == 0 ? 2 : 8) : (isCheckbox ? 10 : 2),
                    0,
                    isLabel ? 2 : 4,
                    0
            );
            formFieldsPanel.add(comp, gbc);
        }

        formCard.add(formFieldsPanel, BorderLayout.CENTER);

        btnGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        btnGrid.add(btnAdd);
        btnGrid.add(btnUpdate);
        btnGrid.add(btnDelete);
        btnGrid.add(btnClear);

        formCard.add(btnGrid, BorderLayout.SOUTH);
        return formCard;
    }

    private JPanel buildTableCard() {
        tableCard = new JPanel(new BorderLayout(0, 12));

        toolbarPanel = new JPanel(new BorderLayout(12, 0));

        searchPanel = new JPanel(new BorderLayout(8, 0));
        lblSearchTitle = new JLabel("Search:");
        lblSearchTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        txtSearch.setToolTipText("Search by Asset Tag, Name, or Location...");
        searchPanel.add(lblSearchTitle, BorderLayout.WEST);
        searchPanel.add(txtSearch, BorderLayout.CENTER);

        filterPanel = new JPanel(new BorderLayout(8, 0));
        lblFilterTitle = new JLabel("Filter:");
        lblFilterTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        filterPanel.add(lblFilterTitle, BorderLayout.WEST);
        filterPanel.add(cmbFilter, BorderLayout.CENTER);

        toolbarPanel.add(searchPanel, BorderLayout.CENTER);
        toolbarPanel.add(filterPanel, BorderLayout.EAST);

        tableCard.add(toolbarPanel, BorderLayout.NORTH);

        tableScrollPane = new JScrollPane(assetTable);
        tableCard.add(tableScrollPane, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        footerPanel.setOpaque(false);

        lblHint = new JLabel("Tip: IDs are generated automatically. Click any table row to edit or update loan/stock status.");
        lblHint.setFont(new Font("SansSerif", Font.ITALIC, 11));

        lblCopyright = new JLabel("© 2026 Shuyaib Al-Hasan Asif, Dept of SWE, DIU", SwingConstants.CENTER);
        lblCopyright.setFont(new Font("SansSerif", Font.PLAIN, 12));

        footerPanel.add(lblHint);
        footerPanel.add(lblCopyright);
        tableCard.add(footerPanel, BorderLayout.SOUTH);

        return tableCard;
    }

    private void setupTableRenderers() {
        assetTable.setRowHeight(32);
        assetTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        assetTable.setShowVerticalLines(false);

        JTableHeader header = assetTable.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(0, 36));

        assetTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                String text = val == null ? "" : val.toString();
                cell.setFont(new Font("SansSerif", Font.BOLD, 12));
                cell.setBorder(new EmptyBorder(0, 8, 0, 8));
                if (!isSelected) {
                    cell.setBackground(row % 2 == 0 ? bgInput : bgRowAlt);
                }
                if (text.startsWith("Low Stock")) {
                    cell.setForeground(accentRose);
                } else if (text.startsWith("Loaned Out")) {
                    cell.setForeground(accentGold);
                } else {
                    cell.setForeground(accentEmerald);
                }
                return cell;
            }
        });

        DefaultTableCellRenderer rowRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                cell.setBorder(new EmptyBorder(0, 8, 0, 8));
                if (!isSelected) {
                    cell.setBackground(row % 2 == 0 ? bgInput : bgRowAlt);
                    cell.setForeground(col == 0 ? accentPrimary : textPrimary);
                }
                if (col == 0) {
                    cell.setFont(new Font("Monospaced", Font.BOLD, 13));
                }
                return cell;
            }
        };

        for (int i = 0; i < 5; i++) {
            assetTable.getColumnModel().getColumn(i).setCellRenderer(rowRenderer);
        }
    }

    private void wireEvents() {
        btnThemeToggle.addActionListener(e -> {
            isDarkMode = !isDarkMode;
            applyTheme();
        });

        cmbType.addActionListener(e -> {
            updateDynamicFields();
            if (!isEditMode) {
                assignAutoGeneratedId();
            }
        });

        btnRegenId.addActionListener(e -> {
            if (!isEditMode) {
                assignAutoGeneratedId();
            }
        });

        chkLoaned.addActionListener(e -> {
            if ("Electronics Kit".equals(cmbType.getSelectedItem())) {
                txtDynamicTwo.setEnabled(chkLoaned.isSelected());
                if (!chkLoaned.isSelected()) {
                    txtDynamicTwo.setText("");
                }
            }
        });

        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                refreshTableOnly();
            }
        });

        cmbFilter.addActionListener(e -> refreshTableOnly());

        assetTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRowIntoForm();
            }
        });

        btnAdd.addActionListener(e -> handleAdd());
        btnUpdate.addActionListener(e -> handleUpdate());
        btnDelete.addActionListener(e -> handleDelete());
        btnClear.addActionListener(e -> clearForm());
    }

    private void assignAutoGeneratedId() {
        boolean isKit = "Electronics Kit".equals(cmbType.getSelectedItem());
        txtTag.setText(assetService.generateNextUniqueId(isKit));
    }

    private void updateDynamicFields() {
        boolean isKit = "Electronics Kit".equals(cmbType.getSelectedItem());
        if (isKit) {
            lblDynamicOne.setText("Hardware Serial Number:");
            lblDynamicTwo.setText("Borrower / Lab Team Name:");
            chkLoaned.setVisible(true);
            txtDynamicTwo.setEnabled(chkLoaned.isSelected());
        } else {
            lblDynamicOne.setText("Current Stock Quantity:");
            lblDynamicTwo.setText("Low-Stock Reorder Threshold:");
            chkLoaned.setVisible(false);
            chkLoaned.setSelected(false);
            txtDynamicTwo.setEnabled(true);
        }
    }

    private LabItem buildItemFromForm() {
        String tag = txtTag.getText().trim().toUpperCase();
        String name = txtName.getText().trim();
        String location = txtLocation.getText().trim();
        String d1 = txtDynamicOne.getText().trim();
        String d2 = txtDynamicTwo.getText().trim();

        if (tag.isEmpty() || name.isEmpty() || location.isEmpty() || d1.isEmpty()) {
            showAlert("Please complete all required fields.", "Validation Warning", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        if ("Electronics Kit".equals(cmbType.getSelectedItem())) {
            if (chkLoaned.isSelected() && d2.isEmpty()) {
                showAlert("Please enter the borrower or team name when marking a kit as Loaned Out.",
                        "Borrower Required", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            return new ElectronicsKit(tag, name, location, d1, chkLoaned.isSelected(), d2);
        } else {
            if (d2.isEmpty()) {
                showAlert("Please enter a reorder threshold value.", "Validation Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            try {
                int qty = Integer.parseInt(d1);
                int threshold = Integer.parseInt(d2);
                if (qty < 0 || threshold < 0) {
                    showAlert("Quantity and threshold must be 0 or greater.", "Invalid Range", JOptionPane.WARNING_MESSAGE);
                    return null;
                }
                return new ConsumablePack(tag, name, location, qty, threshold);
            } catch (NumberFormatException ex) {
                showAlert("Quantity and Reorder Threshold must be valid whole numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
    }

    private void handleAdd() {
        if (isEditMode) {
            showAlert("You are currently editing an existing asset. Click 'Clear Form' first to create a new asset.",
                    "Edit Mode Active", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        LabItem item = buildItemFromForm();
        if (item == null) return;

        if (!assetService.addItem(item)) {
            assignAutoGeneratedId();
            showAlert("Asset Tag collided. A fresh ID was generated — please click Add again.",
                    "ID Refreshed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        refreshView();
        clearForm();
        showAlert("Asset '" + item.getAssetTag() + "' added and saved.", "Asset Created", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleUpdate() {
        if (!isEditMode) {
            showAlert("Select an asset row from the table first to update it.",
                    "No Asset Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LabItem item = buildItemFromForm();
        if (item == null) return;

        if (!assetService.updateItem(item)) {
            showAlert("No existing asset found with Tag '" + item.getAssetTag() + "'.",
                    "Not Found", JOptionPane.ERROR_MESSAGE);
            return;
        }

        refreshView();
        clearForm();
        showAlert("Asset '" + item.getAssetTag() + "' updated successfully.", "Asset Updated", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleDelete() {
        if (!isEditMode) {
            showAlert("Select an asset row from the table to delete.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String tag = txtTag.getText().trim().toUpperCase();
        LabItem existing = assetService.findByTag(tag);
        if (existing == null) {
            showAlert("Asset Tag '" + tag + "' was not found.", "Not Found", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Permanently delete '" + existing.getName() + "' (" + tag + ")?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            assetService.deleteByTag(tag);
            refreshView();
            clearForm();
            showAlert("Asset deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void loadSelectedRowIntoForm() {
        int row = assetTable.getSelectedRow();
        if (row < 0) return;

        String tag = tableModel.getValueAt(row, 0).toString();
        LabItem item = assetService.findByTag(tag);
        if (item == null) return;

        isEditMode = true;
        btnRegenId.setEnabled(false);
        txtTag.setText(item.getAssetTag());
        txtName.setText(item.getName());
        txtLocation.setText(item.getLocation());

        if (item instanceof ElectronicsKit kit) {
            cmbType.setSelectedItem("Electronics Kit");
            updateDynamicFields();
            txtDynamicOne.setText(kit.getSerialNumber());
            chkLoaned.setSelected(kit.isLoanedOut());
            txtDynamicTwo.setEnabled(kit.isLoanedOut());
            txtDynamicTwo.setText(kit.getBorrowerName());
        } else if (item instanceof ConsumablePack pack) {
            cmbType.setSelectedItem("Consumable Pack");
            updateDynamicFields();
            txtDynamicOne.setText(String.valueOf(pack.getQuantity()));
            txtDynamicTwo.setText(String.valueOf(pack.getReorderThreshold()));
        }
    }

    private void clearForm() {
        isEditMode = false;
        btnRegenId.setEnabled(true);
        txtName.setText("");
        txtLocation.setText("");
        txtDynamicOne.setText("");
        txtDynamicTwo.setText("");
        chkLoaned.setSelected(false);
        updateDynamicFields();
        assignAutoGeneratedId();
        assetTable.clearSelection();
    }

    private void refreshView() {
        lblTotalCount.setText(String.valueOf(assetService.getTotalCount()));
        lblLoanedCount.setText(String.valueOf(assetService.getLoanedCount()));
        lblLowStockCount.setText(String.valueOf(assetService.getLowStockCount()));
        refreshTableOnly();
    }

    private void refreshTableOnly() {
        tableModel.setRowCount(0);
        String query = txtSearch.getText();
        String filter = (String) cmbFilter.getSelectedItem();
        List<LabItem> filtered = assetService.searchAndFilter(query, filter);

        for (LabItem item : filtered) {
            tableModel.addRow(new Object[]{
                    item.getAssetTag(),
                    item.getName(),
                    item.getItemType(),
                    item.getLocation(),
                    item.getSpecification(),
                    item.getStatusSummary()
            });
        }
    }

    private void showAlert(String msg, String title, int type) {
        JOptionPane.showMessageDialog(this, msg, title, type);
    }

    private JLabel createFormLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        formLabels.add(lbl);
        return lbl;
    }

    private void styleTextField(JTextField tf) {
        tf.setBackground(bgInput);
        tf.setForeground(textPrimary);
        tf.setCaretColor(accentPrimary);
        tf.setFont(tf == txtTag ? new Font("Monospaced", Font.BOLD, 14) : new Font("SansSerif", Font.PLAIN, 14));
        tf.setPreferredSize(new Dimension(240, 38));
        tf.setBorder(new CompoundBorder(
                new LineBorder(borderSubtle, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
    }

    private void styleComboBox(JComboBox<String> box) {
        box.setBackground(bgInput);
        box.setForeground(textPrimary);
        box.setFont(new Font("SansSerif", Font.PLAIN, 14));
        box.setPreferredSize(new Dimension(240, 38));
        box.setBorder(new LineBorder(borderSubtle, 1, true));
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(9, 12, 9, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
