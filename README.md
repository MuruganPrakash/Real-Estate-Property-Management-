Project Title: Real Estate Property Management and 
Tenant Portal System 
1. Overview 
The Real Estate Property Management and Tenant Portal System centralizes property 
listings, lease lifecycle management, tenant onboarding, maintenance and work-order 
tracking, rent collection and accounting, and compliance reporting. Built on an MVC 
architecture, it supports both Java (Spring MVC) and .NET (ASP.NET Core MVC) 
implementations. 
The system is organized into five major modules:  
1. Property Master & Listings 
2. Lease & Tenant Management 
3. Maintenance & Work Orders 
4. Rent Collection & Accounting 
5. Reporting & Compliance 
2. Assumptions 
• Database: MySQL or SQL Server. 
• User roles: Property Manager, Leasing Agent, Tenant, Maintenance Technician, 
Accountant, Admin. 
• ORM frameworks: Hibernate (Java) / Entity Framework Core (.NET). 
• Integrations: Payment gateway for rent payments (tokenized); email/SMS for 
notifications; no third-party MLS sync. 
• Payments: Supports one-time and recurring payments; refunds and partial payments 
supported. 
• Maintenance: Work orders created via tenant portal or manager UI; no IoT sensor 
integration. 
3. Module Level Design 
3.1 Property Master & Listings Module 
Purpose: Maintains property portfolio, unit details, availability, amenities, and 
public-facing listings. 
Controller: 
• PropertyController 
o addProperty() 
o updateProperty() 
o getPropertyDetails() 
o listAvailableUnits() 
Service: 
• PropertyService 
Model: 
• Property Entity 
o propertyId (PK) 
o name 
o address 
o city 
o state 
o zipCode 
o ownerId (FK) 
o status ENUM('ACTIVE','INACTIVE') 
• Unit Entity 
• unitId (PK) 
• propertyId (FK) 
• unitNumber 
• bedrooms INT 
• bathrooms DECIMAL(3,1) 
• squareFeet INT 
• monthlyRent DECIMAL(15,2) 
• availabilityStatus ENUM('AVAILABLE','OCCUPIED','MAINTENANCE') 
3.2 Lease & Tenant Management Module 
Purpose: Handles tenant profiles, lease creation, renewals, security deposits, 
and move-in/move-out workflows. 
Controller: 
• LeaseController 
o createLease() 
o renewLease() 
o terminateLease() 
o getLeaseDetails() 
• TenantController 
o addTenant() 
o updateTenant() 
o getTenantProfile() 
Service: 
• LeaseService 
• TenantService 
Model: 
• Tenant Entity 
o tenantId (PK) 
o firstName 
o lastName 
o email 
o phone 
o currentUnitId (FK) NULL 
o status ENUM('ACTIVE','INACTIVE') 
• Lease Entity 
• leaseId (PK) 
• unitId (FK) 
• tenantId (FK) 
• startDate DATE 
• endDate DATE 
• monthlyRent DECIMAL(15,2) 
• securityDeposit DECIMAL(15,2) 
• leaseStatus ENUM('DRAFT','ACTIVE','EXPIRED','TERMINATED') 
3.3 Maintenance & Work Orders Module 
Purpose: Manages tenant maintenance requests, technician assignments, parts 
tracking, and SLA status. 
Controller: 
• MaintenanceController 
o submitRequest() 
o assignTechnician() 
o updateWorkOrderStatus() 
o getWorkOrderHistory() 
Service: 
• MaintenanceService 
Model: 
• WorkOrder Entity 
• workOrderId (PK) 
• unitId (FK) 
• tenantId (FK) NULL 
• reportedOn DATETIME 
• description TEXT 
• priority ENUM('LOW','MEDIUM','HIGH') 
• assignedTechnicianId (FK) NULL 
• status ENUM('OPEN','IN_PROGRESS','COMPLETED','CANCELLED') 
• resolutionNotes TEXT 
3.4 Rent Collection & Accounting Module 
Purpose: Generates rent invoices, processes payments, posts receipts, 
manages late fees, and produces owner statements. 
Controller: 
• BillingController 
o generateRentInvoice() 
o recordPayment() 
o issueRefund() 
o getAccountStatement() 
Service: 
• BillingService 
Model: 
• Invoice Entity 
o invoiceId (PK) 
o leaseId (FK) 
o invoiceDate DATE 
o dueDate DATE 
o amountDue DECIMAL(15,2) 
o status ENUM('UNPAID','PARTIALLY_PAID','PAID','OVERDUE') 
• Payment Entity 
o paymentId (PK) 
o invoiceId (FK) NULL 
o tenantId (FK) 
o paymentDate DATETIME 
o amount DECIMAL(15,2) 
o paymentMethod ENUM('CARD','ACH','CASH','CHECK') 
o transactionRef VARCHAR(200) 
• OwnerStatement Entity 
• statementId (PK) 
• ownerId (FK) 
• periodStart DATE 
• periodEnd DATE 
• grossRent DECIMAL(18,2) 
• expenses DECIMAL(18,2) 
• netPayout DECIMAL(18,2) 
3.5 Reporting & Compliance Module 
Purpose: Produces occupancy reports, delinquency aging, maintenance KPIs, 
tax reports, and exportable CSV/PDF summaries. 
Controller: 
• ReportController 
o getOccupancyReport() 
o getDelinquencyAging() 
o exportReport() 
o getMaintenanceKpi() 
Service: 
• ReportService 
Model: 
• ReportSnapshot Entity 
• reportId (PK) 
• reportType VARCHAR(100) 
• generatedOn DATETIME 
• payloadUrl VARCHAR(500) 
• generatedBy (FK user) 
4. Database Schema 
Property Table 
CREATE TABLE Property ( propertyId INT AUTO_INCREMENT PRIMARY 
KEY, name VARCHAR(200), address VARCHAR(500), city VARCHAR(100), 
state VARCHAR(100), zipCode VARCHAR(20), ownerId INT, status 
ENUM('ACTIVE','INACTIVE') );  
Unit Table 
CREATE TABLE Unit ( unitId INT AUTO_INCREMENT PRIMARY KEY, 
propertyId INT, unitNumber VARCHAR(50), bedrooms INT, bathrooms 
DECIMAL(3,1), squareFeet INT, monthlyRent DECIMAL(15,2), 
availabilityStatus ENUM('AVAILABLE','OCCUPIED','MAINTENANCE'), 
FOREIGN KEY (propertyId) REFERENCES Property(propertyId) );  
Tenant Table 
CREATE TABLE Tenant ( tenantId INT AUTO_INCREMENT PRIMARY KEY, 
firstName VARCHAR(100), lastName VARCHAR(100), email 
VARCHAR(150), phone VARCHAR(50), currentUnitId INT, status 
ENUM('ACTIVE','INACTIVE'), FOREIGN KEY (currentUnitId) REFERENCES 
Unit(unitId) );  
Lease Table 
CREATE TABLE Lease ( leaseId INT AUTO_INCREMENT PRIMARY KEY, 
unitId INT, tenantId INT, startDate DATE, endDate DATE, monthlyRent 
DECIMAL(15,2), securityDeposit DECIMAL(15,2), leaseStatus 
ENUM('DRAFT','ACTIVE','EXPIRED','TERMINATED'), FOREIGN KEY 
(unitId) REFERENCES Unit(unitId), FOREIGN KEY (tenantId) REFERENCES 
Tenant(tenantId) );  
WorkOrder Table 
CREATE TABLE WorkOrder ( workOrderId INT AUTO_INCREMENT 
PRIMARY KEY, unitId INT, tenantId INT, reportedOn DATETIME, description 
TEXT, priority ENUM('LOW','MEDIUM','HIGH'), assignedTechnicianId INT, 
status ENUM('OPEN','IN_PROGRESS','COMPLETED','CANCELLED'), 
resolutionNotes TEXT, FOREIGN KEY (unitId) REFERENCES Unit(unitId), 
FOREIGN KEY (tenantId) REFERENCES Tenant(tenantId) );  
Invoice Table 
CREATE TABLE Invoice ( invoiceId INT AUTO_INCREMENT PRIMARY KEY, 
leaseId INT, invoiceDate DATE, dueDate DATE, amountDue DECIMAL(15,2), 
status ENUM('UNPAID','PARTIALLY_PAID','PAID','OVERDUE'), FOREIGN 
KEY (leaseId) REFERENCES Lease(leaseId) );  
Payment Table 
CREATE TABLE Payment ( paymentId INT AUTO_INCREMENT PRIMARY 
KEY, invoiceId INT, tenantId INT, paymentDate DATETIME, amount 
DECIMAL(15,2), paymentMethod ENUM('CARD','ACH','CASH','CHECK'), 
transactionRef VARCHAR(200), FOREIGN KEY (invoiceId) REFERENCES 
Invoice(invoiceId), FOREIGN KEY (tenantId) REFERENCES Tenant(tenantId) 
);  
OwnerStatement Table 
CREATE TABLE OwnerStatement ( statementId INT AUTO_INCREMENT 
PRIMARY KEY, ownerId INT, periodStart DATE, periodEnd DATE, grossRent 
DECIMAL(18,2), expenses DECIMAL(18,2), netPayout DECIMAL(18,2) );  
ReportSnapshot Table 
CREATE TABLE ReportSnapshot ( reportId INT AUTO_INCREMENT 
PRIMARY KEY, reportType VARCHAR(100), generatedOn DATETIME, 
payloadUrl VARCHAR(500), generatedBy INT );  
5. Local Deployment Details 
• Prerequisites: Install MySQL or SQL Server + JDK 17/21/24 or .NET SDK 8. 
• Runtime: Deploy using Tomcat for Java or Kestrel for .NET. 
Steps: 
1. Clone the code repository. 
2. Run SQL schema files to create database objects. 
3. Configure application.properties or appsettings.json with DB connection strings, 
payment gateway credentials, and SMTP/SMS settings. 
4. Build and run the application. 
5. Seed master data for properties, units, sample tenants, and a test lease. 
6. Test end-to-end flows: listing a unit, creating a lease, tenant portal payment, 
submitting a maintenance request, and generating owner statements. 
6. Conclusion 
The Real Estate Property Management and Tenant Portal System delivers a full MVC
based solution for property portfolios, lease lifecycle, tenant self-service, maintenance 
workflows, and financial reconciliation. It supports role-based access, modular payment 
integration, and is suitable for property management firms, landlords, and pilot deployments. 
