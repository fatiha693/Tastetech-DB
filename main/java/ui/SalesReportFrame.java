package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import dao.OrderDAO;

/**
 * Simple sales report frame - student-friendly modular design.
 * Shows basic order statistics.
 */
public class SalesReportFrame extends JFrame {
    private OrderDAO orderDAO;
    private JTable reportTable;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;
    
    /**
     * Constructor - simple setup.
     */
    public SalesReportFrame() {
        orderDAO = new OrderDAO();
        setupFrame();
        createComponents();
        loadAllOrders();
    }

    /**
     * Basic frame setup.
     */
    private void setupFrame() {
        setTitle("Sales Reports");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    /**
     * Create simple components.
     */
    private void createComponents() {
        // Top panel with refresh button
        JPanel topPanel = new JPanel();
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadAllOrders();
            }
        });
        topPanel.add(refreshButton);
        add(topPanel, BorderLayout.NORTH);

        // Center table
        createTable();
        
        // Bottom total
        totalLabel = new JLabel("Total Sales: $0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        add(totalLabel, BorderLayout.SOUTH);
    }

    /**
     * Create simple table.
     */
    private void createTable() {
        String[] columns = {"Order ID", "Customer", "Total", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        reportTable = new JTable(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(reportTable);
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Load and display orders.
     */
    private void loadAllOrders() {
        try {
            tableModel.setRowCount(0); // Clear table
            double totalSales = 0.0;
            
            java.util.List<OrderDAO.Order> orders = orderDAO.getAllOrders();
            
            for (OrderDAO.Order order : orders) {
                if ("Completed".equals(order.status)) {
                    totalSales += order.totalAmount;
                }
                
                Object[] row = {
                    order.orderId,
                    order.customerName,
                    "$" + String.format("%.2f", order.totalAmount),
                    order.status
                };
                tableModel.addRow(row);
            }
            
            totalLabel.setText("Total Sales: $" + String.format("%.2f", totalSales));
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading orders: " + e.getMessage());
        }
    }
}
