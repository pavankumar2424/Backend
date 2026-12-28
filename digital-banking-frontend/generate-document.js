import PDFDocument from 'pdfkit'
import fs from 'fs'

const out = '../NOVA_Bank_Architecture_and_API_Guide.pdf'
const doc = new PDFDocument({ margin: 50 })
doc.pipe(fs.createWriteStream(out))

const h = (text) => { doc.moveDown().font('Helvetica-Bold').fontSize(16).fillColor('#102a56').text(text).moveDown(0.35) }
const sh = (text) => { doc.moveDown(0.5).font('Helvetica-Bold').fontSize(12).fillColor('#11a394').text(text).moveDown(0.25) }
const p = (text) => doc.font('Helvetica').fontSize(9).fillColor('#17233c').text(text, { width: 495 })
const code = (text) => doc.font('Courier').fontSize(8).fillColor('#2a3547').text(text, { width: 495 })

doc.font('Helvetica-Bold').fontSize(24).fillColor('#102a56').text('NOVA Bank Architecture and API Guide')
p('React 19 frontend and Spring Boot microservices integration reference')
p('Generated from the inspected backend controller contracts.')

h('1. Request Flow')
code('React -> Centralized Axios -> API Gateway :8080 -> Eureka -> Microservice -> Controller -> Service -> Repository -> Response')
p('The React application is served on port 5173 and exclusively communicates with http://localhost:8080. Individual microservice ports are never exposed to browser code.')

h('2. Service Responsibilities')
const services = [
['API Gateway','Routes public and protected REST traffic, validates gateway bearer headers, forwards CORS and Idempotency-Key headers.'],
['Auth','User registration/login/refresh, JWTs, active sessions and logout-all.'],
['Customer','Customer profile, addresses, nominees, customer overview and staff operations.'],
['Account','Account opening/listing/details, freezing and status history.'],
['KYC','Application submission/update, review queues, claims, decisions and eligibility.'],
['Beneficiary','Beneficiary creation, ownership listing/deactivation, verification and transfer eligibility.'],
['Transaction','Idempotent transfer workflow, transaction lookup/history and downstream eligibility checks.'],
['Notification','Paginated notifications and read state.'],
]
for (const [name,desc] of services) { sh(name); p(desc) }

h('3. Frontend Architecture')
p('Pages use React Router and protected layout routing. TanStack Query manages server state. React Hook Form and Zod validate forms. Axios is centralized in src/api/axiosClient.js. Sonner provides success/error notifications.')

h('4. Endpoint Catalogue')
const endpoints = [
['AUTH',[
['POST','/api/auth/register','{"name":"Nova User","email":"user@example.com","password":"Password1"}'],
['POST','/api/auth/login','{"email":"user@example.com","password":"Password1"}'],
['POST','/api/auth/refresh','{"refreshToken":"..."}'],
['POST','/api/auth/logout-all','Bearer token header'],
['GET','/api/auth/sessions','Bearer token header'],
['GET','/api/auth/me','Bearer token header'],
]],
['CUSTOMER',[
['POST','/api/customers','CreateCustomerRequest: firstName, middleName, lastName, dateOfBirth, gender, email, mobileNumber, alternatePhone, nationality, occupation, employmentStatus, annualIncomeBand, addresses[], nominees[]'],
['GET','/api/customers/me','Bearer token header'],
['GET','/api/customers/me/overview','Bearer token header'],
['PUT','/api/customers/me','UpdateCustomerRequest'],
['POST','/api/customers/me/addresses','AddressRequest'],
['DELETE','/api/customers/me/addresses/{id}','Path id'],
['POST','/api/customers/me/nominees','NomineeRequest'],
['DELETE','/api/customers/me/nominees/{id}','Path id'],
['GET','/api/customers?page=0&size=20','Staff only'],
['PATCH','/api/customers/{id}/status','{"status":"ACTIVE"}'],
]],
['ACCOUNT',[
['POST','/api/accounts','{"accountType":"SAVINGS","branchCode":"MAIN","currency":"INR","nominees":[]}'],
['GET','/api/accounts/me?page=0&size=20','Bearer token header'],
['GET','/api/accounts/{id}','Bearer token header'],
['PATCH','/api/accounts/{id}/freeze','{"status":"FROZEN","reason":"Training freeze"}'],
['GET','/api/accounts/{id}/history','Bearer token header'],
]],
['KYC',[
['POST','/api/kyc/applications','{"documentCategory":"Identity","trainingFilename":"training.pdf","attested":true,"submit":true}'],
['PUT','/api/kyc/applications/{id}','Same as create payload'],
['GET','/api/kyc/applications/{id}','Customer or reviewer'],
['GET','/api/kyc/review/queue?page=0&size=20','KYC_REVIEWER'],
['GET','/api/kyc/review/assigned?page=0&size=20','KYC_REVIEWER'],
['POST','/api/kyc/applications/{id}/claim','KYC_REVIEWER'],
['PATCH','/api/kyc/applications/{id}/decision','{"decision":"APPROVED","reason":"Approved after review"}'],
['GET','/api/kyc/applications/me','Customer'],
['GET','/api/kyc/eligibility/me','Customer'],
]],
['BENEFICIARY',[
['POST','/api/beneficiaries','{"beneficiaryName":"Asha Kumar","accountNumber":"123456789","bankName":"NOVA Bank","ifscCode":"NOVA0001234"}'],
['GET','/api/beneficiaries','Owned beneficiaries'],
['DELETE','/api/beneficiaries/{beneficiaryId}','Owned beneficiary'],
['PATCH','/api/beneficiaries/{beneficiaryId}/verify','{"status":"VERIFIED","reason":"Training verification"}'],
['GET','/api/beneficiaries/{beneficiaryId}/eligibility','Eligibility check'],
]],
['TRANSACTION',[
['POST','/api/transactions/transfers','Header Idempotency-Key; {"sourceAccountId":"1","beneficiaryId":"ben-1","amount":2500.00,"currency":"INR","remarks":"Training transfer"}'],
['POST','/api/transactions','Raw TransactionEntity (implemented but not recommended for normal UI use)'],
['GET','/api/transactions/{id}','Transaction details'],
['GET','/api/transactions','All transaction records'],
['GET','/api/transactions/account/{accountId}','Account history'],
]],
['NOTIFICATION',[
['GET','/api/notifications?page=0&size=10','Paginated owner notifications'],
['PATCH','/api/notifications/{notificationId}/read','Mark owned notification read'],
]],
]
for (const [service, rows] of endpoints) {
  sh(service)
  for (const [method,path,payload] of rows) {
    p(`${method} ${path}`)
    code(payload)
  }
}

h('5. Gateway Routing')
code('/api/auth/** -> auth-service\n/api/customers/** -> customer-service\n/api/accounts/** -> account-service\n/api/kyc/** -> kyc-service\n/api/beneficiaries/** -> beneficiary-service\n/api/transactions/** -> transaction-service\n/api/notifications/** -> notification-service')

h('6. Security and Reliability')
p('Gateway and business services validate bearer tokens. Every account, KYC, beneficiary, transaction and notification operation uses ownership or role checks. Transfer mutations require Idempotency-Key and must never be automatically retried by the frontend.')
p('A timeout or uncertain transfer outcome must be reconciled by querying the transaction status or reusing the idempotency key; it must not create a blind second transfer.')

h('7. Frontend Verification')
p('Implemented: login, registration, protected routing, session restoration, logout-all, dashboard, profile, accounts, account details, freezing/history, KYC submission/review, beneficiaries, transfer confirmation/results, transactions, notifications and security.')
p('Verification recorded: npm test passed 1 component test; npm run build passed; npm run lint passed with one Fast Refresh warning; backend integration was not executed because backend availability was not confirmed.')

doc.end()
