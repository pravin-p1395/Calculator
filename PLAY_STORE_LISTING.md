# Google Play Store Listing Kit — Zyndx Calculator

## App Identity
- **App Name:** Zyndx Calculator
- **Package Name (`applicationId`):** `com.aistudio.zyndxcalculator.qkpwzm`
- **Category:** Tools / Productivity
- **Developer Credit:** App Development by Pravin P
- **Contact Email:** gk536549@gmail.com
- **Telegram:** https://t.me/zyndx
- **Monetization:** Free, No Ads, No In-App Purchases, No Subscriptions

---

## Short Description (80 chars max)
All-in-one offline smart calculator, Indian note counter, finance & unit tools.

---

## Full Store Description
Zyndx Calculator is a fast, modern, 100% offline-first Smart Tools Calculator designed with a clean blue, purple, and white interface. Perform daily math, scientific equations, Indian currency note counting, financial planning, and unit conversions without ads, logins, or internet access.

**Key Features:**
• **Main & Scientific Calculator:** BODMAS support, brackets, percentages, decimals, trigonometry (DEG/RAD), logarithms, factorials, live preview, local history, and one-tap copy/share.
• **Indian Currency Note Calculator:** Dedicated counter for ₹2, ₹5, ₹10, ₹20, ₹50, ₹100, ₹200, and ₹500 notes with instant denomination totals, total note count, grand total in Indian format, amount in words, Clear All, Reset, and Copy Result.
• **Business & Finance Tools:** Percentage, Discount, GST (Inclusive/Exclusive with CGST/SGST split), Profit & Loss, EMI, Loan Prepayment & Fee Calculator, SIP Calculator with Step-Up, and Offline Fixed-Rate Currency Converter.
• **Date & Health Tools:** Exact Age Calculator with next birthday countdown, Date Difference & Date Offset Calculator, and BMI Calculator (Metric & Imperial).
• **Unit & Tech Converters:** Area (units & geometry shapes), Length, Mass, Temperature, Speed, Time Arithmetic & Units, Volume, Data Storage (SI & Binary), and Number System Converter (Binary, Octal, Decimal, Hexadecimal).
• **Privacy & Customization:** Light/Dark/System themes, haptic feedback toggle, configurable decimal precision, and offline Room calculation history.

---

## Privacy Policy Draft
**Effective Date:** December 2026  
**Developer:** Pravin P (`gk536549@gmail.com`)

Zyndx Calculator operates 100% offline and does not collect, store on external servers, sell, or share any personal information.
1. **No Data Collection:** No analytics, tracking SDKs, or advertising identifiers are used.
2. **Local-Only Storage:** Calculation history and app preferences remain strictly on your device and can be cleared anytime from History or Settings.
3. **Zero Unnecessary Permissions:** The app requests no camera, location, contacts, or storage permissions.
4. **External Links:** Tapping contact links (Telegram `t.me/zyndx` or email `gk536549@gmail.com`) opens your external app only upon user action.

---

## Screenshot Capture Checklist
1. Home Dashboard (Smart Tools grid + Hero banner + Note Calculator banner)
2. Main Calculator (Standard & Scientific mode)
3. Indian Currency Note Calculator (with sample counts & Grand Total)
4. Financial Tools (GST / EMI / SIP breakdown)
5. Unit Converters (Currency / Length / Number System)
6. History, Settings & About (showing Light/Dark themes & Pravin P credit)

---

## Signed Release AAB Build Command
Set your upload keystore environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) and run:
```bash
./gradlew :app:bundleRelease
```
Output AAB path: `app/build/outputs/bundle/release/app-release.aab`
