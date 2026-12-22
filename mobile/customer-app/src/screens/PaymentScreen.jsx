import { Button, Platform, Text, View } from 'react-native';
import { createOrder, pay } from '../api/billing';
import { inr } from '../utils/formatters';

export default function PaymentScreen({ route, navigation }) {
  const { cart } = route.params;

  const startPayment = async () => {
    const order = await createOrder(cart.sessionId);
    if (Platform.OS === 'web') {
      return startWebPayment(order);
    }

    const RazorpayCheckout = require('react-native-razorpay').default;
    const result = await RazorpayCheckout.open({
      key: process.env.EXPO_PUBLIC_RAZORPAY_KEY_ID,
      amount: Math.round(Number(order.amount) * 100),
      currency: order.currency,
      order_id: order.orderId,
      name: 'TRENDS / ZUDIO',
      description: 'Scan & Go checkout',
      prefill: {}
    });
    const receipt = await pay({
      sessionId: cart.sessionId,
      razorpayOrderId: result.razorpay_order_id,
      razorpayPaymentId: result.razorpay_payment_id,
      razorpaySignature: result.razorpay_signature,
      paymentMethod: 'UPI'
    });
    navigation.navigate('Receipt', { receipt });
  };

  const startWebPayment = async (order) => {
    await loadRazorpayScript();
    const checkout = new window.Razorpay({
      key: process.env.EXPO_PUBLIC_RAZORPAY_KEY_ID,
      amount: Math.round(Number(order.amount) * 100),
      currency: order.currency,
      order_id: order.orderId,
      name: 'TRENDS / ZUDIO',
      description: 'Scan & Go checkout',
      handler: async (result) => {
        const receipt = await pay({
          sessionId: cart.sessionId,
          razorpayOrderId: result.razorpay_order_id,
          razorpayPaymentId: result.razorpay_payment_id,
          razorpaySignature: result.razorpay_signature,
          paymentMethod: 'UPI'
        });
        navigation.navigate('Receipt', { receipt });
      }
    });
    checkout.open();
  };

  return (
    <View style={{ flex: 1, padding: 16 }}>
      <Text style={{ fontSize: 22, fontWeight: '700' }}>Bill</Text>
      {cart.items.map((i) => (
        <Text key={i.id}>
          {i.product.name} | {inr(i.product.originalPrice)} | {i.product.discountPercent}% | {inr(i.product.finalPrice)}
        </Text>
      ))}
      <Text>Payment: UPI / Card / Net Banking / Cash</Text>
      <Button title={`Pay ${inr(cart.grandTotal)}`} onPress={startPayment} />
    </View>
  );
}

function loadRazorpayScript() {
  if (window.Razorpay) {
    return Promise.resolve();
  }

  return new Promise((resolve, reject) => {
    const script = document.createElement('script');
    script.src = 'https://checkout.razorpay.com/v1/checkout.js';
    script.onload = resolve;
    script.onerror = reject;
    document.body.appendChild(script);
  });
}

