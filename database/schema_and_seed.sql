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
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE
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
    active BOOLEAN NOT NULL DEFAULT TRUE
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
    UNIQUE KEY uk_party_type_code (party_type, code)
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
    CONSTRAINT fk_pr_mat FOREIGN KEY (material_id) REFERENCES materials(id)
);

CREATE TABLE purchase_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    po_no VARCHAR(30) NOT NULL UNIQUE,
    supplier_id BIGINT NOT NULL,
    order_date DATE NOT NULL,
    status ENUM('DRAFT', 'APPROVED', 'RECEIVED', 'CANCELLED') NOT NULL DEFAULT 'DRAFT',
    CONSTRAINT fk_po_sup FOREIGN KEY (supplier_id) REFERENCES parties(id)
);

CREATE TABLE purchase_order_lines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    po_id BIGINT NOT NULL,
    material_id BIGINT NOT NULL,
    quantity DECIMAL(15,3) NOT NULL,
    rate DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_pol_po FOREIGN KEY (po_id) REFERENCES purchase_orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_pol_mat FOREIGN KEY (material_id) REFERENCES materials(id)
);

CREATE TABLE goods_receipts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    grn_no VARCHAR(30) NOT NULL UNIQUE,
    po_id BIGINT NOT NULL,
    receipt_date DATE NOT NULL,
    status ENUM('QC_PENDING', 'ACCEPTED', 'REJECTED', 'INVOICED') NOT NULL DEFAULT 'QC_PENDING',
    CONSTRAINT fk_grn_po FOREIGN KEY (po_id) REFERENCES purchase_orders(id)
);

CREATE TABLE goods_receipt_lines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    grn_id BIGINT NOT NULL,
    material_id BIGINT NOT NULL,
    quantity DECIMAL(15,3) NOT NULL,
    rate DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_grnl_grn FOREIGN KEY (grn_id) REFERENCES goods_receipts(id) ON DELETE CASCADE,
    CONSTRAINT fk_grnl_mat FOREIGN KEY (material_id) REFERENCES materials(id)
);

CREATE TABLE purchase_invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_no VARCHAR(30) NOT NULL UNIQUE,
    supplier_id BIGINT NOT NULL,
    grn_id BIGINT NOT NULL,
    invoice_date DATE NOT NULL,
    total_amount DECIMAL(15,2) NOT NULL,
    status ENUM('POSTED', 'CANCELLED') NOT NULL DEFAULT 'POSTED',
    CONSTRAINT fk_pi_sup FOREIGN KEY (supplier_id) REFERENCES parties(id),
    CONSTRAINT fk_pi_grn FOREIGN KEY (grn_id) REFERENCES goods_receipts(id)
);

CREATE TABLE purchase_returns (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    return_no VARCHAR(30) NOT NULL UNIQUE,
    invoice_id BIGINT NOT NULL,
    material_id BIGINT NOT NULL,
    quantity DECIMAL(15,3) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    return_date DATE NOT NULL,
    CONSTRAINT fk_prt_pi FOREIGN KEY (invoice_id) REFERENCES purchase_invoices(id),
    CONSTRAINT fk_prt_mat FOREIGN KEY (material_id) REFERENCES materials(id)
);

CREATE TABLE sales_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    so_no VARCHAR(30) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    order_date DATE NOT NULL,
    status ENUM('DRAFT', 'APPROVED', 'DELIVERED', 'CANCELLED') NOT NULL DEFAULT 'DRAFT',
    CONSTRAINT fk_so_cus FOREIGN KEY (customer_id) REFERENCES parties(id)
);

CREATE TABLE sales_order_lines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    so_id BIGINT NOT NULL,
    material_id BIGINT NOT NULL,
    quantity DECIMAL(15,3) NOT NULL,
    rate DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_sol_so FOREIGN KEY (so_id) REFERENCES sales_orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_sol_mat FOREIGN KEY (material_id) REFERENCES materials(id)
);

CREATE TABLE delivery_challans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dc_no VARCHAR(30) NOT NULL UNIQUE,
    so_id BIGINT NOT NULL,
    delivery_date DATE NOT NULL,
    status ENUM('DELIVERED', 'INVOICED') NOT NULL DEFAULT 'DELIVERED',
    CONSTRAINT fk_dc_so FOREIGN KEY (so_id) REFERENCES sales_orders(id)
);

CREATE TABLE delivery_challan_lines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dc_id BIGINT NOT NULL,
    material_id BIGINT NOT NULL,
    quantity DECIMAL(15,3) NOT NULL,
    rate DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_dcl_dc FOREIGN KEY (dc_id) REFERENCES delivery_challans(id) ON DELETE CASCADE,
    CONSTRAINT fk_dcl_mat FOREIGN KEY (material_id) REFERENCES materials(id)
);

CREATE TABLE sales_invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_no VARCHAR(30) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    dc_id BIGINT NOT NULL,
    invoice_date DATE NOT NULL,
    total_amount DECIMAL(15,2) NOT NULL,
    status ENUM('POSTED', 'CANCELLED') NOT NULL DEFAULT 'POSTED',
    CONSTRAINT fk_si_cus FOREIGN KEY (customer_id) REFERENCES parties(id),
    CONSTRAINT fk_si_dc FOREIGN KEY (dc_id) REFERENCES delivery_challans(id)
);

CREATE TABLE sales_returns (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    return_no VARCHAR(30) NOT NULL UNIQUE,
    invoice_id BIGINT NOT NULL,
    material_id BIGINT NOT NULL,
    quantity DECIMAL(15,3) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    return_date DATE NOT NULL,
    CONSTRAINT fk_srt_si FOREIGN KEY (invoice_id) REFERENCES sales_invoices(id),
    CONSTRAINT fk_srt_mat FOREIGN KEY (material_id) REFERENCES materials(id)
);

CREATE TABLE stock_ledger (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    material_id BIGINT NOT NULL,
    quantity_delta DECIMAL(15,3) NOT NULL,
    reference_no VARCHAR(40) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_stk_mat FOREIGN KEY (material_id) REFERENCES materials(id)
);

CREATE TABLE production_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    prod_no VARCHAR(30) NOT NULL UNIQUE,
    prod_date DATE NOT NULL,
    paddy_qty DECIMAL(15,3) NOT NULL,
    rice_qty DECIMAL(15,3) NOT NULL DEFAULT 0,
    bran_qty DECIMAL(15,3) NOT NULL DEFAULT 0,
    husk_qty DECIMAL(15,3) NOT NULL DEFAULT 0,
    status ENUM('DONE', 'CANCELLED') NOT NULL DEFAULT 'DONE'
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
    payment_mode ENUM('CASH', 'BANK') NOT NULL,
    voucher_date DATE NOT NULL,
    status ENUM('POSTED', 'CANCELLED') NOT NULL DEFAULT 'POSTED',
    CONSTRAINT fk_vch_party FOREIGN KEY (party_id) REFERENCES parties(id)
);

CREATE TABLE journal_entries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    jv_no VARCHAR(30) NOT NULL UNIQUE,
    source_type VARCHAR(20) NOT NULL,
    source_id BIGINT NOT NULL,
    status ENUM('POSTED', 'REVERSED', 'REVERSAL') NOT NULL DEFAULT 'POSTED',
    entry_date DATE NOT NULL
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
    CONSTRAINT fk_jel_acc FOREIGN KEY (account_code) REFERENCES chart_of_accounts(code)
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
    action_desc VARCHAR(255) NOT NULL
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
