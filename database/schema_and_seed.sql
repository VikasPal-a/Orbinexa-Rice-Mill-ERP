-- ORBINEXA Rice Mill ERP - MySQL 8.0+ Schema & Seed Data
CREATE DATABASE IF NOT EXISTS orbinexa_rice_mill_erp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE orbinexa_rice_mill_erp;

CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    permissions VARCHAR(255) NOT NULL
);

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role_id BIGINT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE units (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    INDEX idx_unit_active_name (active, name)
);

CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    INDEX idx_cat_active_name (active, name)
);

CREATE TABLE warehouses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    city VARCHAR(100),
    incharge VARCHAR(100),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE materials (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    unit_name VARCHAR(30),
    hsn_code VARCHAR(20),
    standard_rate DECIMAL(15,2) DEFAULT 0.00,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    INDEX idx_mat_active_name (active, name),
    INDEX idx_mat_category (category)
);

CREATE TABLE parties (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    party_type ENUM('SUPPLIER', 'CUSTOMER') NOT NULL,
    code VARCHAR(30) NOT NULL,
    name VARCHAR(150) NOT NULL,
    contact_person VARCHAR(100),
    phone VARCHAR(25),
    email VARCHAR(100),
    address TEXT,
    city VARCHAR(80),
    state VARCHAR(80),
    gst_number VARCHAR(15),
    pan_number VARCHAR(10),
    payment_terms VARCHAR(30),
    credit_limit DECIMAL(15,2) DEFAULT 0.00,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE KEY uk_party_type_code (party_type, code),
    INDEX idx_party_type_active (party_type, active),
    INDEX idx_party_type_name (party_type, name)
);

CREATE TABLE doc_sequences (
    prefix VARCHAR(20) PRIMARY KEY,
    current_val BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE document_counters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    doc_type VARCHAR(20) NOT NULL,
    financial_year VARCHAR(10) NOT NULL,
    branch_code VARCHAR(20) NOT NULL,
    last_number BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_doc_fy_branch UNIQUE KEY (doc_type, financial_year, branch_code),
    INDEX idx_counter_lookup (doc_type, financial_year, branch_code)
);

CREATE TABLE purchase_requisitions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    req_no VARCHAR(30) NOT NULL UNIQUE,
    req_date DATE NOT NULL,
    material_id BIGINT NOT NULL,
    quantity DECIMAL(15,3) NOT NULL,
    note VARCHAR(255),
    status ENUM('DRAFT', 'APPROVED', 'CONVERTED', 'CANCELLED') NOT NULL DEFAULT 'DRAFT',
    CONSTRAINT fk_pr_mat FOREIGN KEY (material_id) REFERENCES materials(id),
    INDEX idx_pr_status_date (status, req_date),
    INDEX idx_pr_material (material_id)
);

CREATE TABLE purchase_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    po_no VARCHAR(30) NOT NULL UNIQUE,
    supplier_id BIGINT NOT NULL,
    order_date DATE NOT NULL,
    status ENUM('DRAFT', 'APPROVED', 'RECEIVED', 'CANCELLED') NOT NULL DEFAULT 'DRAFT',
    CONSTRAINT fk_po_sup FOREIGN KEY (supplier_id) REFERENCES parties(id),
    INDEX idx_po_status_date (status, order_date),
    INDEX idx_po_supplier_status (supplier_id, status)
);

CREATE TABLE purchase_order_lines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    po_id BIGINT NOT NULL,
    material_id BIGINT NOT NULL,
    quantity DECIMAL(15,3) NOT NULL,
    rate DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_pol_po FOREIGN KEY (po_id) REFERENCES purchase_orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_pol_mat FOREIGN KEY (material_id) REFERENCES materials(id),
    INDEX idx_pol_po (po_id),
    INDEX idx_pol_material (material_id)
);

CREATE TABLE goods_receipts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    grn_no VARCHAR(30) NOT NULL UNIQUE,
    po_id BIGINT NOT NULL,
    receipt_date DATE NOT NULL,
    truck_number VARCHAR(30),
    gross_weight DECIMAL(15,3),
    tare_weight DECIMAL(15,3),
    net_weight DECIMAL(15,3),
    bag_count INT,
    remarks VARCHAR(255),
    status ENUM('QC_PENDING', 'ACCEPTED', 'REJECTED', 'INVOICED') NOT NULL DEFAULT 'QC_PENDING',
    CONSTRAINT fk_grn_po FOREIGN KEY (po_id) REFERENCES purchase_orders(id),
    INDEX idx_grn_status_date (status, receipt_date),
    INDEX idx_grn_po (po_id),
    INDEX idx_grn_truck (truck_number)
);

CREATE TABLE goods_receipt_lines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    grn_id BIGINT NOT NULL,
    material_id BIGINT NOT NULL,
    quantity DECIMAL(15,3) NOT NULL,
    rate DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_grnl_grn FOREIGN KEY (grn_id) REFERENCES goods_receipts(id) ON DELETE CASCADE,
    CONSTRAINT fk_grnl_mat FOREIGN KEY (material_id) REFERENCES materials(id),
    INDEX idx_grnl_grn (grn_id),
    INDEX idx_grnl_material (material_id)
);

CREATE TABLE purchase_invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_no VARCHAR(30) NOT NULL UNIQUE,
    supplier_id BIGINT NOT NULL,
    grn_id BIGINT NOT NULL,
    invoice_date DATE NOT NULL,
    total_amount DECIMAL(15,2) NOT NULL,
    paid_amount DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    payment_status ENUM('UNPAID', 'PARTIALLY_PAID', 'PAID') NOT NULL DEFAULT 'UNPAID',
    payment_date DATE,
    payment_mode VARCHAR(30),
    payment_ref VARCHAR(100),
    status ENUM('PENDING_APPROVAL', 'APPROVED', 'POSTED', 'CANCELLED') NOT NULL DEFAULT 'PENDING_APPROVAL',
    CONSTRAINT fk_pi_sup FOREIGN KEY (supplier_id) REFERENCES parties(id),
    CONSTRAINT fk_pi_grn FOREIGN KEY (grn_id) REFERENCES goods_receipts(id),
    INDEX idx_pi_status_payment (status, payment_status),
    INDEX idx_pi_supplier_payment (supplier_id, payment_status),
    INDEX idx_pi_grn (grn_id),
    INDEX idx_pi_date (invoice_date)
);

CREATE TABLE purchase_returns (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    return_no VARCHAR(30) NOT NULL UNIQUE,
    invoice_id BIGINT NOT NULL,
    material_id BIGINT NOT NULL,
    quantity DECIMAL(15,3) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    return_date DATE NOT NULL,
    reason VARCHAR(255),
    CONSTRAINT fk_prt_pi FOREIGN KEY (invoice_id) REFERENCES purchase_invoices(id),
    CONSTRAINT fk_prt_mat FOREIGN KEY (material_id) REFERENCES materials(id),
    INDEX idx_prt_invoice (invoice_id),
    INDEX idx_prt_material (material_id),
    INDEX idx_prt_date (return_date)
);

CREATE TABLE sales_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    so_no VARCHAR(30) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    order_date DATE NOT NULL,
    customer_po_no VARCHAR(50),
    expected_delivery_date DATE,
    payment_terms VARCHAR(50),
    place_of_supply VARCHAR(80),
    shipping_address VARCHAR(255),
    broker_name VARCHAR(100),
    freight_terms VARCHAR(50),
    remarks VARCHAR(255),
    status ENUM('DRAFT', 'APPROVED', 'DELIVERED', 'CANCELLED') NOT NULL DEFAULT 'DRAFT',
    CONSTRAINT fk_so_cus FOREIGN KEY (customer_id) REFERENCES parties(id),
    INDEX idx_so_status_date (status, order_date),
    INDEX idx_so_customer_status (customer_id, status)
);

CREATE TABLE sales_order_lines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    so_id BIGINT NOT NULL,
    material_id BIGINT NOT NULL,
    quantity DECIMAL(15,3) NOT NULL,
    rate DECIMAL(15,2) NOT NULL,
    bag_count INT,
    packaging_type VARCHAR(50),
    discount_percent DECIMAL(5,2) DEFAULT 0.00,
    gst_rate DECIMAL(5,2) DEFAULT 0.00,
    CONSTRAINT fk_sol_so FOREIGN KEY (so_id) REFERENCES sales_orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_sol_mat FOREIGN KEY (material_id) REFERENCES materials(id),
    INDEX idx_sol_so (so_id),
    INDEX idx_sol_material (material_id)
);

CREATE TABLE delivery_challans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dc_no VARCHAR(30) NOT NULL UNIQUE,
    so_id BIGINT NOT NULL,
    delivery_date DATE NOT NULL,
    vehicle_number VARCHAR(30),
    driver_name VARCHAR(100),
    driver_phone VARCHAR(25),
    transporter_name VARCHAR(100),
    lr_number VARCHAR(50),
    eway_bill_no VARCHAR(30),
    gross_weight DECIMAL(15,3),
    tare_weight DECIMAL(15,3),
    net_weight DECIMAL(15,3),
    bag_count INT,
    warehouse_name VARCHAR(100),
    remarks VARCHAR(255),
    status ENUM('DELIVERED', 'INVOICED') NOT NULL DEFAULT 'DELIVERED',
    CONSTRAINT fk_dc_so FOREIGN KEY (so_id) REFERENCES sales_orders(id),
    INDEX idx_dc_status_date (status, delivery_date),
    INDEX idx_dc_so (so_id),
    INDEX idx_dc_vehicle (vehicle_number)
);

CREATE TABLE delivery_challan_lines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dc_id BIGINT NOT NULL,
    material_id BIGINT NOT NULL,
    quantity DECIMAL(15,3) NOT NULL,
    rate DECIMAL(15,2) NOT NULL,
    bag_count INT,
    packaging_type VARCHAR(50),
    discount_percent DECIMAL(5,2) DEFAULT 0.00,
    gst_rate DECIMAL(5,2) DEFAULT 0.00,
    CONSTRAINT fk_dcl_dc FOREIGN KEY (dc_id) REFERENCES delivery_challans(id) ON DELETE CASCADE,
    CONSTRAINT fk_dcl_mat FOREIGN KEY (material_id) REFERENCES materials(id),
    INDEX idx_dcl_dc (dc_id),
    INDEX idx_dcl_material (material_id)
);

CREATE TABLE sales_invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_no VARCHAR(30) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    dc_id BIGINT NOT NULL,
    invoice_date DATE NOT NULL,
    due_date DATE,
    customer_gstin VARCHAR(20),
    place_of_supply VARCHAR(80),
    supply_type VARCHAR(20),
    eway_bill_no VARCHAR(30),
    vehicle_number VARCHAR(30),
    taxable_amount DECIMAL(15,2) DEFAULT 0.00,
    discount_amount DECIMAL(15,2) DEFAULT 0.00,
    cgst_amount DECIMAL(15,2) DEFAULT 0.00,
    sgst_amount DECIMAL(15,2) DEFAULT 0.00,
    igst_amount DECIMAL(15,2) DEFAULT 0.00,
    total_gst_amount DECIMAL(15,2) DEFAULT 0.00,
    freight_charges DECIMAL(15,2) DEFAULT 0.00,
    round_off DECIMAL(15,2) DEFAULT 0.00,
    total_amount DECIMAL(15,2) NOT NULL,
    paid_amount DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    payment_status ENUM('UNPAID', 'PARTIALLY_PAID', 'PAID') NOT NULL DEFAULT 'UNPAID',
    payment_date DATE,
    payment_mode VARCHAR(30),
    payment_ref VARCHAR(100),
    status ENUM('POSTED', 'CANCELLED') NOT NULL DEFAULT 'POSTED',
    CONSTRAINT fk_si_cus FOREIGN KEY (customer_id) REFERENCES parties(id),
    CONSTRAINT fk_si_dc FOREIGN KEY (dc_id) REFERENCES delivery_challans(id),
    INDEX idx_si_status_payment (status, payment_status),
    INDEX idx_si_customer_payment (customer_id, payment_status),
    INDEX idx_si_dc (dc_id),
    INDEX idx_si_date (invoice_date)
);

CREATE TABLE sales_returns (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    return_no VARCHAR(30) NOT NULL UNIQUE,
    invoice_id BIGINT NOT NULL,
    material_id BIGINT NOT NULL,
    quantity DECIMAL(15,3) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    return_date DATE NOT NULL,
    reason VARCHAR(255),
    CONSTRAINT fk_srt_si FOREIGN KEY (invoice_id) REFERENCES sales_invoices(id),
    CONSTRAINT fk_srt_mat FOREIGN KEY (material_id) REFERENCES materials(id),
    INDEX idx_srt_invoice (invoice_id),
    INDEX idx_srt_material (material_id),
    INDEX idx_srt_date (return_date)
);

CREATE TABLE stock_ledger (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    material_id BIGINT NOT NULL,
    quantity_delta DECIMAL(15,3) NOT NULL,
    reference_no VARCHAR(40) NOT NULL,
    transaction_type VARCHAR(30),
    party_name VARCHAR(150),
    warehouse_name VARCHAR(100),
    vehicle_number VARCHAR(30),
    remarks VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_stk_mat FOREIGN KEY (material_id) REFERENCES materials(id),
    INDEX idx_stk_material_qty (material_id, quantity_delta),
    INDEX idx_stk_ref (reference_no),
    INDEX idx_stk_type_date (transaction_type, created_at)
);

CREATE TABLE production_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    prod_no VARCHAR(30) NOT NULL UNIQUE,
    prod_date DATE NOT NULL,
    paddy_qty DECIMAL(15,3) NOT NULL,
    rice_qty DECIMAL(15,3) NOT NULL DEFAULT 0,
    bran_qty DECIMAL(15,3) NOT NULL DEFAULT 0,
    husk_qty DECIMAL(15,3) NOT NULL DEFAULT 0,
    status ENUM('DONE', 'CANCELLED') NOT NULL DEFAULT 'DONE',
    INDEX idx_prd_status_date (status, prod_date)
);

CREATE TABLE chart_of_accounts (
    code INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    account_type ENUM('ASSET', 'LIABILITY', 'EQUITY', 'INCOME', 'EXPENSE') NOT NULL
);

CREATE TABLE vouchers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    voucher_no VARCHAR(30) NOT NULL UNIQUE,
    voucher_type ENUM('PAYMENT', 'RECEIPT') NOT NULL,
    party_id BIGINT NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    payment_mode ENUM('CASH', 'BANK', 'CHEQUE', 'UPI') NOT NULL,
    voucher_date DATE NOT NULL,
    status ENUM('POSTED', 'CANCELLED') NOT NULL DEFAULT 'POSTED',
    CONSTRAINT fk_vch_party FOREIGN KEY (party_id) REFERENCES parties(id),
    INDEX idx_vch_party_status (party_id, status),
    INDEX idx_vch_type_status_date (voucher_type, status, voucher_date),
    INDEX idx_vch_date (voucher_date)
);

CREATE TABLE journal_entries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    jv_no VARCHAR(30) NOT NULL UNIQUE,
    source_type VARCHAR(20) NOT NULL,
    source_id BIGINT NOT NULL,
    status ENUM('POSTED', 'REVERSED', 'REVERSAL') NOT NULL DEFAULT 'POSTED',
    entry_date DATE NOT NULL,
    INDEX idx_je_source_status (source_type, source_id, status),
    INDEX idx_je_status_date (status, entry_date),
    INDEX idx_je_date (entry_date)
);

CREATE TABLE journal_entry_lines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    journal_id BIGINT NOT NULL,
    account_code INT NOT NULL,
    debit DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    credit DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    party_type VARCHAR(10),
    party_id BIGINT,
    CONSTRAINT fk_jel_je FOREIGN KEY (journal_id) REFERENCES journal_entries(id) ON DELETE CASCADE,
    CONSTRAINT fk_jel_acc FOREIGN KEY (account_code) REFERENCES chart_of_accounts(code),
    INDEX idx_jel_account (account_code),
    INDEX idx_jel_party (party_type, party_id)
);

CREATE TABLE report_definitions (
    code VARCHAR(30) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    dataset_key VARCHAR(30) NOT NULL
);

CREATE TABLE report_runs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    run_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    username VARCHAR(50) NOT NULL,
    report_code VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL,
    error_message TEXT
);

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    username VARCHAR(50) NOT NULL,
    action_desc VARCHAR(255) NOT NULL,
    INDEX idx_audit_user_time (username, event_time),
    INDEX idx_audit_time (event_time)
);

INSERT INTO roles (name, permissions) VALUES
('Admin', '*'),
('Purchase Manager', 'MAS PO PI RPT'),
('Store Manager', 'MAS GRN QC PRD RPT'),
('Sales Manager', 'MAS SO DC SI RPT'),
('Accountant', 'VCH GL PI SI RPT');

INSERT INTO users (username, password, role_id, active) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, TRUE),
('purchase', '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQ1.gX16kG.uR.3F/xG/d5yC/Q0yC2', 2, TRUE),
('store', '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQ1.gX16kG.uR.3F/xG/d5yC/Q0yC2', 3, TRUE),
('sales', '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQ1.gX16kG.uR.3F/xG/d5yC/Q0yC2', 4, TRUE),
('accounts', '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQ1.gX16kG.uR.3F/xG/d5yC/Q0yC2', 5, TRUE);

INSERT INTO units (code, name) VALUES ('KG', 'Kg'), ('QTL', 'Quintal'), ('TON', 'Ton'), ('BAG', 'Bag'), ('PCS', 'Pieces');

INSERT INTO categories (code, name, description) VALUES
('RAW_MAT', 'Raw Material (Paddy)', 'Paddy varieties sourced from farmers and mandis'),
('FIN_GOODS', 'Finished Goods (Rice)', 'Processed, sorted, and packed rice products'),
('BY_PROD', 'By-Products', 'Milling by-products such as Rice Bran, Husk, and Broken Rice'),
('PACK_MAT', 'Packing Material', 'Gunny bags, HDPE woven sacks, pouches, and packaging supplies'),
('SPARES', 'Consumables & Spares', 'Milling machinery spares, rubber rolls, and maintenance items');
INSERT INTO warehouses (code, name, city, incharge) VALUES ('WH1', 'Main Warehouse', 'Moradabad', 'Store Manager');

INSERT INTO materials (code, name, category, unit_name, standard_rate) VALUES
('MAT-01', 'Paddy', 'Raw material', 'Kg', 20.00),
('MAT-02', 'Rice', 'Finished goods', 'Kg', 38.00),
('MAT-03', 'Bran', 'By-product', 'Kg', 14.00),
('MAT-04', 'Husk', 'By-product', 'Kg', 5.00);

INSERT INTO parties (party_type, code, name, city, payment_terms) VALUES
('SUPPLIER', 'SUP-01', 'Shree Paddy Traders', 'Rampur', '15 days'),
('CUSTOMER', 'CUS-01', 'Annapurna Wholesale', 'Moradabad', '30 days');

INSERT INTO chart_of_accounts (code, name, account_type) VALUES
(1000, 'Cash', 'ASSET'),
(1100, 'Bank', 'ASSET'),
(1200, 'Accounts Receivable', 'ASSET'),
(1300, 'Inventory', 'ASSET'),
(2000, 'Accounts Payable', 'LIABILITY'),
(2100, 'Output GST Payable', 'LIABILITY'),
(3000, 'Owner Equity', 'EQUITY'),
(4000, 'Sales', 'INCOME'),
(5000, 'Cost of Goods Sold', 'EXPENSE'),
(5100, 'Operating Expenses', 'EXPENSE');

INSERT INTO report_definitions (code, name, dataset_key) VALUES
('PUR_REG', 'Purchase Register', 'pur'),
('SAL_REG', 'Sales Register', 'sal'),
('STK_SUM', 'Stock Summary', 'stk'),
('OUT_BAL', 'Outstanding Payable and Receivable', 'out'),
('PRD_YLD', 'Production Yield', 'prd');
