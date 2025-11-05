/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.projectnetnet; // Pastikan package Anda sesuai

// --- IMPORT BARU UNTUK FUNGSIONALITAS ---
import java.io.BufferedReader;
import java.io.File; // Untuk JFileChooser
import java.io.FileReader;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JFileChooser; // Untuk Import Menu
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter; // Untuk Import Menu
import javax.swing.table.DefaultTableModel;
// --- END IMPORT BARU ---

/**
 *
 * @author ThinkPad
 */
public class Display extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Display.class.getName());

    // --- VARIABEL BARU UNTUK DATA MODEL ---
    
    /**
     * Daftar semua produk yang tersedia, dimuat dari CSV.
     */
    private List<Product> productList;
    
    /**
     * Daftar item yang ada di keranjang belanja (cart).
     */
    private List<CartItem> cart;
    
    /**
     * Formatter untuk menampilkan mata uang (Rp).
     */
    private NumberFormat currencyFormatter;
    
    // --- END VARIABEL BARU ---

    /**
     * Creates new form Display
     */
    public Display() {
        initComponents();
        
        // Set receipt text area to be non-editable by default
        jTextAreaReceipt.setEditable(false);
        
        // --- NEW CODE TO FORCE SCROLL BARS TO BE VISIBLE ---
        // (Kode asli Anda, dipertahankan)
        jScrollPane1.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        jScrollPaneReceipt.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        // -----------------------------------------------------
        
        // --- PANGGIL FUNGSI INISIALISASI BARU ---
        initializeDataAndModels();
        registerActionListeners();
        
        // Pemanggilan ini dinonaktifkan agar pengguna bisa memuat via menu Import
        // loadProductsFromCSV("products.csv"); 
        // populateProductTable();
        // --- END PANGGIL FUNGSI ---
    }
    
    // --- METODE BARU UNTUK INISIALISASI ---
    
    /**
     * Menginisialisasi variabel data model, formatter, dan pengaturan awal komponen.
     */
    private void initializeDataAndModels() {
        this.productList = new ArrayList<>();
        this.cart = new ArrayList<>();
        
        // Setup formatter mata uang Indonesia (Rupiah)
        this.currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        
        // Atur jSpinner1 agar dimulai dari 1 dan punya batas minimum 1
        jSpinner1.setModel(new javax.swing.SpinnerNumberModel(1, 1, 999, 1));
        
        // Kosongkan tabel keranjang (jTable2) saat awal
        DefaultTableModel cartModel = (DefaultTableModel) jTable2.getModel();
        cartModel.setRowCount(0);
    }
    
    /**
     * Mendaftarkan action listener untuk tombol yang belum terdaftar di initComponents.
     * Dalam kasus ini, jButton5 (Add To Cart).
     */
    private void registerActionListeners() {
        // Tambahkan listener untuk tombol "Add To Cart"
        jButton5.addActionListener(this::jButton5ActionPerformed);
    }

    /**
     * Memuat data produk dari file CSV.
     * Format CSV: ID,Nama Produk,Harga,Stok
     * @param filePath Path ke file CSV.
     */
    private void loadProductsFromCSV(String filePath) {
        String line;
        // Kita gunakan try-with-resources agar BufferedReader otomatis tertutup
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            
            // Baca header (jika ada) dan buang
            // br.readLine(); // Uncomment jika file CSV Anda memiliki baris header
            
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                if (values.length >= 4) {
                    try {
                        int id = Integer.parseInt(values[0].trim());
                        String name = values[1].trim();
                        double price = Double.parseDouble(values[2].trim());
                        int stock = Integer.parseInt(values[3].trim());
                        
                        productList.add(new Product(id, name, price, stock));
                        
                    } catch (NumberFormatException e) {
                        logger.log(java.util.logging.Level.WARNING, "Format angka salah di baris: " + line, e);
                    }
                }
            }
        } catch (IOException e) {
            logger.log(java.util.logging.Level.SEVERE, "Gagal memuat file CSV: " + filePath, e);
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat file: " + filePath + "\nError: " + e.getMessage(),
                    "Error File", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Mengisi jTable1 (tabel produk) dengan data dari productList.
     */
    private void populateProductTable() {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0); // Kosongkan tabel terlebih dahulu
        
        for (Product p : productList) {
            // Hanya tampilkan ID, Nama, dan Harga sesuai desain GUI
            model.addRow(new Object[]{p.getId(), p.getName(), p.getPrice()});
        }
    }
    
    /**
     * Memperbarui jTable2 (tabel keranjang) berdasarkan data di list 'cart'.
     */
    private void updateCartTable() {
        DefaultTableModel model = (DefaultTableModel) jTable2.getModel();
        model.setRowCount(0); // Kosongkan tabel keranjang

        for (CartItem item : cart) {
            Product p = item.getProduct();
            model.addRow(new Object[]{
                p.getId(),
                p.getName(),
                item.getQuantity(),
                p.getPrice(),
                item.getSubtotal() // Subtotal (Harga * Qty)
            });
        }
    }
    
    /**
     * Mencari produk di 'productList' berdasarkan ID.
     * @param id ID produk yang dicari.
     * @return Objek Product jika ditemukan, null jika tidak.
     */
    private Product findProductById(int id) {
        for (Product p : productList) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    // --- END METODE BARU ---

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jSpinner1 = new javax.swing.JSpinner();
        jButton5 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jScrollPaneReceipt = new javax.swing.JScrollPane();
        jTextAreaReceipt = new javax.swing.JTextArea();
        jButton8 = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        jLabelTotalValue = new javax.swing.JLabel();
        jLabelPointValue = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenuItemImportCSV = new javax.swing.JMenuItem(); // Variabel ditambahkan di deklarasi bawah
        jMenuItemExit = new javax.swing.JMenuItem();
        jMenu2 = new javax.swing.JMenu();
        jMenuItemAbout = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "ID", "Nama Produk", "Harga (RP)"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.Float.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 332, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 473, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Nama Produk", "Qty", "Harga", "Subtotal"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.Integer.class, java.lang.Float.class, java.lang.Float.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(jTable2);

        jLabel1.setText("Produk");

        jLabel2.setText("Keranjang");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setText("Total :");

        jLabel4.setText("Point :");

        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton3.setText("CHECKOUT");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setText("Pilih Produk dari Tabel Sebelah Kiri");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setText("QTY :");

        jButton5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton5.setText("Add To Cart");

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jTextAreaReceipt.setColumns(20);
        jTextAreaReceipt.setRows(5);
        
        // --- PERBAIKAN BUG DISINI ---
        // Kode asli: jScrollPaneReceipt.setViewportView(jScrollPaneReceipt);
        // Kode benar:
        jScrollPaneReceipt.setViewportView(jTextAreaReceipt);
        // --- AKHIR PERBAIKAN BUG ---

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPaneReceipt)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPaneReceipt, javax.swing.GroupLayout.DEFAULT_SIZE, 159, Short.MAX_VALUE)
        );

        jButton8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton8.setText("CETAK");
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setText("Struk");

        jLabelTotalValue.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabelTotalValue.setText("Rp 0");

        jLabelPointValue.setText("0");

        jMenu1.setText("File");

        // --- TAMBAHAN MENU ITEM "IMPORT" ---
        jMenuItemImportCSV.setText("Import File CSV");
        jMenuItemImportCSV.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemImportCSVActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItemImportCSV);
        // --- AKHIR TAMBAHAN ---

        jMenuItemExit.setText("Exit");
        jMenuItemExit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemExitActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItemExit);

        jMenuBar1.add(jMenu1);

        jMenu2.setText("Help");

        jMenuItemAbout.setText("About");
        jMenuItemAbout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemAboutActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuItemAbout);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton5)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addContainerGap())
                    .addGroup(layout.createSequentialGroup()
                        .addGap(38, 38, 38)
                        .addComponent(jButton3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton8)
                        .addGap(39, 39, 39))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(133, 133, 133)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel4)
                            .addComponent(jLabel3))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabelTotalValue, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabelPointValue, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2))
                .addGap(3, 3, 3)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 28, Short.MAX_VALUE)
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton5)))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 231, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(jLabelTotalValue))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4)
                            .addComponent(jLabelPointValue))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton3)
                            .addComponent(jButton8))
                        .addGap(7, 7, 7)
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );

        pack();
    }// </editor-fold>                        

    // --- HANDLER BARU UNTUK "Add To Cart" (jButton5) ---
    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {
        // 1. Dapatkan baris yang dipilih dari tabel produk
        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Silakan pilih produk terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 2. Dapatkan ID produk dan kuantitas
        int productId = (int) jTable1.getValueAt(selectedRow, 0);
        int quantity = (int) jSpinner1.getValue();
        
        // 3. Cari produk di daftar produk
        Product selectedProduct = findProductById(productId);
        if (selectedProduct == null) {
            JOptionPane.showMessageDialog(this, "Produk tidak ditemukan.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 4. Cek stok
        if (quantity > selectedProduct.getStock()) {
            JOptionPane.showMessageDialog(this,
                    "Stok tidak mencukupi. Sisa stok: " + selectedProduct.getStock(),
                    "Stok Habis", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 5. Cek apakah produk sudah ada di keranjang
        boolean itemExistsInCart = false;
        for (CartItem item : cart) {
            if (item.getProduct().getId() == productId) {
                // Jika sudah ada, update kuantitasnya
                int newQuantity = item.getQuantity() + quantity;
                if (newQuantity > selectedProduct.getStock()) {
                    JOptionPane.showMessageDialog(this,
                        "Stok tidak mencukupi. Sisa stok: " + selectedProduct.getStock() +
                        "\nAnda sudah punya " + item.getQuantity() + " di keranjang.",
                        "Stok Habis", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                item.setQuantity(newQuantity);
                itemExistsInCart = true;
                break;
            }
        }
        
        // 6. Jika produk belum ada, tambahkan sebagai item baru
        if (!itemExistsInCart) {
            cart.add(new CartItem(selectedProduct, quantity));
        }
        
        // 7. Perbarui tabel keranjang
        updateCartTable();
        
        // 8. Reset spinner dan selection
        jSpinner1.setValue(1);
        jTable1.clearSelection();
    }
    
    
    // --- FUNGSI DIUBAH: jButton3 (CHECKOUT) ---
    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {                                         
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 1. Hitung total belanja
        double total = 0;
        for (CartItem item : cart) {
            total += item.getSubtotal();
        }
        
        // 2. Hitung poin (misal: 1 poin per Rp 10.000)
        int points = (int) (total / 10000);
        
        // 3. Tampilkan total dan poin di GUI
        jLabelTotalValue.setText(currencyFormatter.format(total));
        jLabelPointValue.setText(String.valueOf(points));
        
        // 4. Generate struk
        StringBuilder receipt = new StringBuilder();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        
        receipt.append("      *** TOKO SEDERHANA ***\n");
        receipt.append("====================================\n");
        receipt.append("Tanggal: ").append(dtf.format(LocalDateTime.now())).append("\n\n");
        receipt.append(String.format("%-15s %3s %10s %10s\n", "Nama Barang", "Qty", "Harga", "Subtotal"));
        receipt.append("------------------------------------\n");
        
        for (CartItem item : cart) {
            receipt.append(String.format("%-15s %3d %10.0f %10.0f\n",
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getProduct().getPrice(),
                    item.getSubtotal()));
            
            // 5. Kurangi stok produk
            Product p = item.getProduct();
            p.setStock(p.getStock() - item.getQuantity());
        }
        
        receipt.append("====================================\n");
        receipt.append(String.format("TOTAL   : %28s\n", currencyFormatter.format(total)));
        receipt.append(String.format("POIN    : %28d\n", points));
        receipt.append("\n    Terima kasih telah berbelanja!\n");
        
        // 6. Tampilkan struk di jTextArea
        jTextAreaReceipt.setText(receipt.toString());
        
        // 7. Kosongkan keranjang dan perbarui tabel
        cart.clear();
        updateCartTable();
        
        // 8. Perbarui tabel produk (karena stok berkurang)
        populateProductTable(); 
    }                                        

    // --- FUNGSI DIUBAH: jButton8 (CETAK) ---
    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {                                         
        String receiptText = jTextAreaReceipt.getText();
        
        if (receiptText.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada struk untuk dicetak. Silakan CHECKOUT terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Opsi 1: Tampilkan di console (untuk debugging)
        System.out.println("--- CETAK STRUK ---");
        System.out.println(receiptText);
        System.out.println("-------------------");
        
        // Opsi 2: Tampilkan di dialog box
        JOptionPane.showMessageDialog(this, receiptText, "Struk Belanja", JOptionPane.PLAIN_MESSAGE);
    }                                        

    private void jMenuItemExitActionPerformed(java.awt.event.ActionEvent evt) {                                              
        // This will close the application
        System.exit(0);
    }                                             

    private void jMenuItemAboutActionPerformed(java.awt.event.ActionEvent evt) {                                               
        // This will show a simple "About" dialog box
        JOptionPane.showMessageDialog(this, "Aplikasi Kasir Sederhana\nDibuat oleh ThinkPad\nFungsionalitas oleh Gemini", "About", JOptionPane.INFORMATION_MESSAGE);
    }                                              

    // --- METODE BARU UNTUK IMPORT CSV ---
    
    /**
     * Menangani aksi klik pada menu "Import File CSV".
     * Membuka JFileChooser untuk memilih file CSV baru.
     */
    private void jMenuItemImportCSVActionPerformed(java.awt.event.ActionEvent evt) {
        // 1. Buat File Chooser
        JFileChooser fileChooser = new JFileChooser();
        
        // 2. Set filter agar hanya menampilkan file .csv
        FileNameExtensionFilter filter = new FileNameExtensionFilter("CSV Files (*.csv)", "csv");
        fileChooser.setFileFilter(filter);
        
        // 3. Tampilkan dialog "Open"
        int result = fileChooser.showOpenDialog(this);
        
        // 4. Jika pengguna memilih file dan mengklik "Open"
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            String filePath = selectedFile.getAbsolutePath();
            
            // 5. Kosongkan daftar produk lama
            this.productList.clear();
            
            // 6. Muat produk dari file CSV yang baru dipilih
            loadProductsFromCSV(filePath);
            
            // 7. Perbarui tabel produk di GUI
            populateProductTable();
            
            JOptionPane.showMessageDialog(this, "Data produk berhasil dimuat dari:\n" + filePath, "Import Berhasil", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    // --- AKHIR METODE BARU ---

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Display().setVisible(true));
    }

    // Variables declaration - do not modify                     
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton8;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabelPointValue;
    private javax.swing.JLabel jLabelTotalValue;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItemAbout;
    private javax.swing.JMenuItem jMenuItemExit;
    private javax.swing.JMenuItem jMenuItemImportCSV; // Deklarasi untuk menu import
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPaneReceipt;
    private javax.swing.JSpinner jSpinner1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTextArea jTextAreaReceipt;
    // End of variables declaration                   
}

// --- KELAS DATA MODEL BARU ---
// (Dapat ditempatkan di file terpisah atau di bawah kelas Display)

/**
 * Kelas untuk merepresentasikan data Produk.
 */
class Product {
    private int id;
    private String name;
    private double price;
    private int stock;

    public Product(int id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    // Getter
    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    
    // Setter
    public void setStock(int stock) { this.stock = stock; }
}

/**
 * Kelas untuk merepresentasikan item di dalam keranjang.
 */
class CartItem {
    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }
    
    // Getter
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    
    // Setter
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    /**
     * Menghitung subtotal untuk item ini.
     * @return harga * kuantitas
     */
    public double getSubtotal() {
        return product.getPrice() * quantity;
    }
}