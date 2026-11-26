const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_sawa_01";
const BOB_UID = "bob_sawa_02";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProductPayload(uid, ts) {
  return {
    createdBy: uid,
    sku: "SW-LAP-001",
    nameAr: "لابتوب ديل XPS 15 احترافي",
    nameEn: "Dell XPS 15 Pro Laptop",
    descriptionAr: "لابتوب للأعمال والتصميم بمعالج Intel Core i7 وذاكرة 16GB وقرص SSD بسعة 1TB.",
    descriptionEn: "Pro business and creator laptop with Intel Core i7, 16GB RAM, and 1TB NVMe SSD.",
    brand: "Dell",
    category: "computers",
    subcategoryAr: "لابتوبات جديدة",
    subcategoryEn: "New Laptops",
    price: 1290.0,
    originalPrice: 1450.0,
    wholesalePrice: 1120.0,
    stockQuantity: 18,
    stockStatus: true,
    warrantyMonths: 24,
    rating: 4.9,
    reviewCount: 84,
    imageKey: "laptop_pro",
    imageUrl: "https://cdn.sawaspace.app/products/dell-xps-15.jpg",
    specsAr: { "المعالج": "Core i7-13700H", "الذاكرة": "16GB DDR5" },
    specsEn: { "CPU": "Core i7-13700H", "RAM": "16GB DDR5" },
    tags: ["laptop", "dell", "لابتوب"],
    offerActive: true,
    featured: true,
    active: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validCartPayload(uid, ts) {
  return {
    userId: uid,
    productId: "prod_dell_xps_15",
    productNameAr: "لابتوب ديل XPS 15 احترافي",
    productNameEn: "Dell XPS 15 Pro Laptop",
    brand: "Dell",
    category: "computers",
    imageKey: "laptop_pro",
    unitPrice: 1290.0,
    wholesalePrice: 1120.0,
    quantity: 2,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validTicketPayload(uid, ts) {
  return {
    userId: uid,
    ticketNumber: "SW-1001",
    customerName: "أحمد المنصور",
    phone: "0912345678",
    deviceType: "Dell Latitude 7430",
    serialNumber: "SN-DL-9921",
    issue: "الجهاز لا يشحن عند توصيل الشاحن",
    stage: "RECEIVED",
    technicianName: "م. طارق الخطيب",
    technicianNotes: "تم استلام الجهاز وفحص منفذ الطاقة.",
    estimatedCost: 45.0,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validQuotePayload(uid, ts) {
  return {
    userId: uid,
    referenceCode: "RFQ-2026-01",
    companyName: "شركة النور التجارية",
    contactName: "خالد العلي",
    phone: "0944112233",
    serviceType: "تجهيز نقاط البيع والباركود",
    details: "تجهيز 4 فروع بأجهزة POS وطابعات فواتير وبرنامج الميزان المحاسبي.",
    status: "PENDING",
    quotedAmount: 0.0,
    createdAt: ts,
    updatedAt: ts,
  };
}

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any SAWA Space collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("products").where("active", "==", true).get());
  await assertFails(unauthDb.collection("products").doc("prod_1").set(validProductPayload(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("maintenance_tickets").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("quote_requests").get());
});

test("Products: bilingual Product create, filtered query, and creator-only update work", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("products").doc("prod_dell_xps_15").set(validProductPayload(ALICE_UID, ts))
  );
  await assertSucceeds(bobDb.collection("products").where("active", "==", true).get());
  await assertFails(bobDb.collection("products").get());

  // Creator can update price & stock; non-creator cannot
  await assertSucceeds(
    aliceDb.collection("products").doc("prod_dell_xps_15").update({
      stockQuantity: 12,
      price: 1250.0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("products").doc("prod_dell_xps_15").update({
      price: 1.0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid category or @DocumentId `id` field injection
  await assertFails(
    aliceDb.collection("products").doc("prod_invalid_cat").set({
      ...validProductPayload(ALICE_UID, ts),
      category: "invalid_dept",
    })
  );
  await assertFails(
    aliceDb.collection("products").doc("prod_with_id").set({
      ...validProductPayload(ALICE_UID, ts),
      id: "prod_with_id",
    })
  );
});

test("Cart, Maintenance Tickets & Quote Requests enforce strict owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Cart
  const cartRef = aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("item_1");
  await assertSucceeds(cartRef.set(validCartPayload(ALICE_UID, created)));
  await assertSucceeds(cartRef.update({ quantity: 5, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cart").get());

  // Maintenance ticket
  const ticketRef = aliceDb.collection("users").doc(ALICE_UID).collection("maintenance_tickets").doc("sw_1001");
  await assertSucceeds(ticketRef.set(validTicketPayload(ALICE_UID, created)));
  await assertSucceeds(
    ticketRef.update({
      stage: "INSPECTING",
      technicianNotes: "جاري فحص دائرة الشحن",
      estimatedCost: 60.0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("maintenance_tickets").get());
  await assertFails(ticketRef.delete());

  // Quote Request
  const quoteRef = aliceDb.collection("users").doc(ALICE_UID).collection("quote_requests").doc("rfq_1");
  await assertSucceeds(quoteRef.set(validQuotePayload(ALICE_UID, created)));
  await assertSucceeds(
    quoteRef.update({
      status: "QUOTED",
      quotedAmount: 4200.0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("quote_requests").get());
});
