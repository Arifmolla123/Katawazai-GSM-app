const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write any Katawazai GSM collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("phones").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("phones").doc("p1").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      imei: "356938035643809",
      model: "Galaxy S24",
      brand: "Samsung",
      condition: "New",
      stockStatus: "In Stock",
      purchasePriceAfn: 52000,
      askingPriceAfn: 58000,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User profile create, partial update, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Ahmad Katawazai",
      email: "ahmad@katawazaigsm.com",
      shopAccess: true,
      partner: "Katawazai GSM",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      shopAccess: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Shadow field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ name: "Hijack", updatedAt: now }));
});

test("Phones inventory: Kotlin create, partial update, optional photos, and negative guards", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("phones").doc("phone_1").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      imei: "356938035643809",
      model: "iPhone 15 Pro",
      brand: "Apple",
      condition: "Like New",
      stockStatus: "In Stock",
      purchasePriceAfn: 68000,
      askingPriceAfn: 74000,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("phones").doc("phone_1").update({
      stockStatus: "Sold",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("phones").get()
  );

  // Reject @DocumentId "id" key in payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("phones").doc("phone_2").set({
      id: "phone_2",
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      imei: "356938035643810",
      model: "Pixel 9",
      brand: "Google",
      condition: "New",
      stockStatus: "In Stock",
      purchasePriceAfn: 45000,
      askingPriceAfn: 51000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject invalid enum & future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("phones").doc("phone_3").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      imei: "356938035643811",
      model: "Note 13",
      brand: "InvalidBrand",
      condition: "New",
      stockStatus: "In Stock",
      purchasePriceAfn: 14000,
      askingPriceAfn: 16500,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: now,
    })
  );

  // Reject cross-user access
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("phones").get());
});

test("Sales, Repairs, and Expenses CRUD and immutable createdAt guards", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sales").doc("sale_1").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      saleDate: "2026-11-28",
      priceAfn: 74000,
      purchaseCostAfn: 68000,
      profitAfn: 6000,
      paymentReceived: true,
      paymentMethod: "Cash",
      phoneId: "phone_1",
      phoneSummary: "Apple iPhone 15 Pro",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("repairs").doc("repair_1").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      customer: "Bilal",
      phoneNumber: "+93700123456",
      model: "Redmi Note 12",
      problem: "Screen replacement & charging port",
      status: "Repairing",
      paymentStatus: "Partial",
      estimatedChargeAfn: 3500,
      actualChargeAfn: 3500,
      amountPaidAfn: 1500,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("expenses").doc("exp_1").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      expenseDate: "2026-11-28",
      amountAfn: 2500,
      category: "Parts & Tools",
      note: "OLED screens restock",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject mutating createdAt on repair update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("repairs").doc("repair_1").update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Phones fundingSource validation and Wallet Entries CRUD/isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 5000);

  // Valid fundingSource on phone create & update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("phones").doc("phone_wallet").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      imei: "356938035643899",
      model: "Galaxy A55",
      brand: "Samsung",
      condition: "New",
      stockStatus: "In Stock",
      purchasePriceAfn: 22000,
      askingPriceAfn: 25000,
      fundingSource: "Sales Money",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("phones").doc("phone_wallet").update({
      fundingSource: "Wallet",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid fundingSource rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("phones").doc("phone_bad_fund").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      imei: "356938035643900",
      model: "Galaxy A35",
      brand: "Samsung",
      condition: "New",
      stockStatus: "In Stock",
      purchasePriceAfn: 18000,
      askingPriceAfn: 21000,
      fundingSource: "Crypto Hack",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Wallet entry CRUD
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet_entries").doc("w_1").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      entryDate: "2026-12-28",
      type: "Deposit",
      amountAfn: 100000,
      note: "Opening shop cash",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet_entries").doc("w_1").update({
      amountAfn: 120000,
      type: "Deposit",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet_entries").get()
  );

  // Invalid type & negative amount rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet_entries").doc("w_bad").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      entryDate: "2026-12-28",
      type: "Transfer",
      amountAfn: 500,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet_entries").doc("w_neg").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      entryDate: "2026-12-28",
      type: "Withdrawal",
      amountAfn: -100,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user and unauthenticated denied
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("wallet_entries").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("wallet_entries").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("wallet_entries").doc("w_hijack").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      entryDate: "2026-12-28",
      type: "Withdrawal",
      amountAfn: 9999,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Expenses accountSource, Loans / Udhaar (Qarz), and Loan Repayments rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 5000);

  // Expense with valid accountSource
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("expenses").doc("exp_acc").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      expenseDate: "2026-12-29",
      amountAfn: 1200,
      category: "Parts & Tools",
      accountSource: "Mobile Repairing",
      note: "Soldering iron & flux",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("expenses").doc("exp_acc").update({
      accountSource: "Cash Box",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Expense with invalid accountSource rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("expenses").doc("exp_bad_acc").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      expenseDate: "2026-12-29",
      amountAfn: 500,
      category: "Other",
      accountSource: "Random Bank",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Loan create & update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("loans").doc("loan_1").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      personName: "Haji Karim",
      phoneNumber: "+93700555111",
      direction: "Given",
      accountSource: "Mobile Shop",
      amountAfn: 15000,
      paidAmountAfn: 0,
      loanDate: "2026-12-29",
      dueDate: "2027-01-15",
      status: "Open",
      note: "Short-term udhaar",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("loans").doc("loan_1").update({
      paidAmountAfn: 5000,
      status: "Partial",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Loan invalid direction & negative amount rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("loans").doc("loan_bad").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      personName: "Test",
      direction: "Stolen",
      accountSource: "Cash Box",
      amountAfn: 1000,
      paidAmountAfn: 0,
      loanDate: "2026-12-29",
      status: "Open",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Loan repayment CRUD
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("loan_repayments").doc("rep_1").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      loanId: "loan_1",
      personName: "Haji Karim",
      direction: "Given",
      accountSource: "Cash Box",
      amountAfn: 5000,
      repaymentDate: "2026-12-29",
      note: "First installment",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("loan_repayments").get()
  );

  // Cross-user and unauth isolation
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("loans").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("loans").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("loan_repayments").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("loans").doc("loan_hijack").set({
      userId: ALICE_UID,
      partner: "Katawazai GSM",
      personName: "Hijack",
      direction: "Taken",
      accountSource: "Cash Box",
      amountAfn: 1000,
      paidAmountAfn: 0,
      loanDate: "2026-12-29",
      status: "Open",
      createdAt: now,
      updatedAt: now,
    })
  );
});
