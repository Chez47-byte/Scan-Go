# Frontend Structure

## Customer App

Path:

```text
mobile/customer-app
```

Entry file:

```text
App.js
```

Structure:

```text
src/
  api/
    client.js       Axios + token refresh
    products.js     Product barcode lookup
    cart.js         Cart read/add/update
    billing.js      Razorpay order, pay, history
  store/
    authStore.js
    cartStore.js
  navigation/
    index.jsx       Stack + bottom tabs
  screens/
    SplashScreen.jsx
    LoginScreen.jsx
    RegisterScreen.jsx
    VerifyOtpScreen.jsx
    HomeScreen.jsx
    ScanScreen.jsx
    ProductDetailScreen.jsx
    CartScreen.jsx
    PaymentScreen.jsx
    ReceiptScreen.jsx
    HistoryScreen.jsx
    ProfileScreen.jsx
  utils/
    formatters.js
    tokenStore.js
```

Customer scanner rule:

```ts
barcodeTypes: ['ean13', 'ean8', 'code128', 'code39', 'upc_a', 'upc_e']
```

There is no QR scanner in the customer product scan screen.

## Admin App

Path:

```text
mobile/admin-app
```

Entry file:

```text
App.js
```

Structure:

```text
src/
  api/
    client.js       Axios + auth header
    products.js     Product list/create
    billing.js      Exit QR verify
  navigation/
    index.jsx       Stack + bottom tabs
  screens/
    LoginScreen.jsx
    DashboardScreen.jsx
    InventoryScreen.jsx
    AddProductScreen.jsx
    ScanExitScreen.jsx
    ExitResultScreen.jsx
    ProfileScreen.jsx
  utils/
    formatters.js
    tokenStore.js
```

Admin product registration scanner rule:

```ts
barcodeTypes: ['ean13', 'ean8', 'code128', 'code39']
```

Admin exit scanner rule:

```ts
barcodeTypes: ['qr']
```

The admin exit screen never scans product barcodes.

## Run Mobile Apps

Customer app:

```powershell
cd mobile\customer-app
pnpm install
pnpm start
```

Customer web:

```powershell
cd mobile\customer-app
pnpm web
```

Admin app:

```powershell
cd mobile\admin-app
pnpm install
pnpm start
```

Admin web:

```powershell
cd mobile\admin-app
pnpm web
```

Set API URL:

```powershell
$env:EXPO_PUBLIC_API_URL="http://localhost:8080"
```

For a physical phone, replace `localhost` with your computer LAN IP.

Both apps are plain JavaScript Expo apps. The same codebase runs on Android, iOS, and web.
Customer payments use Razorpay React Native SDK on mobile and Razorpay Checkout JS on web.
