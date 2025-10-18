# Payroll Notification System - Postman Testing

This directory contains Postman collection and environment files for testing the Payroll Notification System API.

## Files

- `Payroll_Notification_System.postman_collection.json` - Main API collection
- `Payroll_Environment.postman_environment.json` - Environment variables
- `sample_payroll.csv` - Sample CSV file for testing
- `README.md` - This file

## Setup Instructions

### 1. Import Collection and Environment

1. Open Postman
2. Click "Import" button
3. Import both JSON files:
   - `Payroll_Notification_System.postman_collection.json`
   - `Payroll_Environment.postman_environment.json`

### 2. Set Environment

1. In Postman, select "Payroll Environment" from the environment dropdown (top right)
2. Verify the environment variables are set correctly:
   - `base_url`: http://localhost:3000
   - `auth_username`: admin
   - `auth_password`: secret
   - `company_name`: Test Company Inc
   - `country`: do (or USA)

### 3. Start the Application

Before testing, make sure your Spring Boot application is running:

```bash
./gradlew bootRun
```

The application will start on port 3000 (as configured in application.yml).

## Available Endpoints

### 1. Process Payroll
- **Method**: POST
- **URL**: `/api/payroll/process`
- **Auth**: Basic Auth (admin/secret)
- **Body**: Form-data with:
  - `csvFile`: CSV file upload
  - `companyName`: Company name (string)
  - `country`: "do" or "USA"

### 2. Get Processing Status
- **Method**: GET
- **URL**: `/api/payroll/status/{processId}`
- **Auth**: Basic Auth (admin/secret)
- **Path Variable**: processId (returned from process endpoint)

## Test Scenarios Included

### Happy Path Tests
1. **Process Payroll** - Upload valid CSV and get process ID
2. **Get Processing Status** - Check status using process ID

### Error Handling Tests
1. **Invalid File Type** - Upload non-CSV file
2. **Missing File** - Submit without file
3. **Invalid Country** - Use unsupported country code
4. **Process Not Found** - Check status for non-existent process ID
5. **Unauthorized Access** - Access without authentication

## How to Test

### Basic Workflow

1. **Start with "Process Payroll"**:
   - Select the `sample_payroll.csv` file for the `csvFile` field
   - The collection will automatically store the returned `processId`

2. **Check Status**:
   - Run "Get Processing Status" 
   - It will use the stored `processId` from the previous request

### Testing Error Scenarios

Run the error test cases to verify proper error handling:
- Invalid file types return 400 status
- Missing authentication returns 401 status
- Non-existent process IDs return 404 status

## Sample CSV Format

The included `sample_payroll.csv` has the following structure with **required headers**:

```csv
full_name,email,position,health_discount_amount,social_discount_amount,taxes_discount_amount,other_discount_amount,gross_salary,gross_payment,net_payment,period
John Doe,john.doe@example.com,Software Engineer,150.00,200.00,500.00,50.00,5000.00,4800.00,4100.00,2024-01-15
Jane Smith,jane.smith@example.com,Marketing Manager,150.00,180.00,450.00,30.00,4500.00,4320.00,3690.00,2024-01-15
...
```

### Required CSV Headers:
- `full_name` - Employee's full name
- `email` - Employee's email address  
- `position` - Job position/title
- `health_discount_amount` - Health insurance deduction (decimal, non-negative)
- `social_discount_amount` - Social security deduction (decimal, non-negative)
- `taxes_discount_amount` - Tax deduction (decimal, non-negative)
- `other_discount_amount` - Other deductions (decimal, non-negative)
- `gross_salary` - Gross salary amount (decimal, > 0)
- `gross_payment` - Gross payment (decimal, > 0)
- `net_payment` - Final net payment amount (decimal, > 0)
- `period` - Pay period in **YYYY-MM-DD** format (e.g., 2024-01-15)

## Expected Responses

### Successful Process Response
```json
{
  "processId": "uuid-string",
  "status": "in_progress",
  "message": "Processing started successfully"
}
```

### Status Response
```json
{
  "processId": "uuid-string",
  "status": "completed",
  "totalRecords": 5,
  "successfulEmails": 5,
  "failedEmails": 0,
  "emailResults": [...],
  "createdAt": "2024-01-01T10:00:00",
  "completedAt": "2024-01-01T10:01:00",
  "errorMessage": null
}
```

### Error Response
```json
{
  "error": "CSV_VALIDATION_ERROR",
  "message": "File must be a CSV file",
  "timestamp": "2024-01-01T10:00:00"
}
```

## Environment Variables

You can modify these in the Postman environment:

- `base_url`: Change if running on different port/host
- `auth_username`/`auth_password`: Update if credentials change
- `company_name`: Modify for different test scenarios
- `country`: Switch between "do" and "USA"

## Troubleshooting

1. **Connection Refused**: Ensure Spring Boot app is running on port 3000
2. **401 Unauthorized**: Check username/password in environment
3. **File Upload Issues**: Ensure you're selecting the CSV file correctly
4. **Process ID Not Found**: Make sure to run "Process Payroll" first to generate a valid process ID
5. **"Missing required CSV headers" Error**: 
   - Ensure your CSV file has ALL required headers exactly as specified
   - Headers are case-sensitive and must match exactly
   - Use the provided `sample_payroll.csv` as a template
   - Required headers: `full_name`, `email`, `position`, `health_discount_amount`, `social_discount_amount`, `taxes_discount_amount`, `other_discount_amount`, `gross_salary`, `gross_payment`, `net_payment`, `period`
6. **"CSV validation failed" Error**:
   - Check that all decimal amounts are valid numbers with at most 2 decimal places
   - Ensure all discount amounts are non-negative (≥ 0)
   - Ensure salary and payment amounts are greater than zero (> 0)
   - Verify the `period` field is in **YYYY-MM-DD** format (e.g., 2024-01-15)
   - Check that email addresses are valid
   - Ensure no required fields are empty

## Automated Testing

The collection includes test scripts that will:
- Verify response status codes
- Check response structure
- Store process IDs for subsequent requests
- Validate error messages

Run the entire collection using Postman's Collection Runner for automated testing.