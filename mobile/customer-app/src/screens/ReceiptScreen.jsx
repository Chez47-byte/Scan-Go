import QRCode from 'react-native-qrcode-svg';
import { ScrollView, Text, View } from 'react-native';
import { useCartStore } from '../store/cartStore';
import { inr } from '../utils/formatters';
import { Card, PrimaryButton, colors } from '../utils/ui';

export default function ReceiptScreen({ route, navigation }) {
  const { receipt } = route.params;
  const clear = useCartStore((state) => state.clear);

  return (
    <ScrollView contentContainerStyle={{ backgroundColor: colors.bg, padding: 20 }}>
      <Text style={{ color: colors.success, fontSize: 26, fontWeight: '900', textAlign: 'center', marginBottom: 14 }}>
        Payment Successful
      </Text>
      <Card>
        <Text style={{ color: colors.text, fontSize: 20, fontWeight: '900', textAlign: 'center' }}>TRENDS / ZUDIO BILL</Text>
        <Text style={{ color: colors.muted, marginTop: 10 }}>Order ID: {receipt.shortOrderId}</Text>
        <Text style={{ color: colors.muted }}>Customer: {receipt.shortCustomerId}</Text>
      </Card>

      <Card>
        {receipt.bill.items.map((item) => (
          <View key={item.productId} style={{ borderBottomColor: colors.line, borderBottomWidth: 1, paddingVertical: 10 }}>
            <Text style={{ color: colors.text, fontWeight: '800' }}>{item.productName}</Text>
            <Text style={{ color: colors.muted }}>
              {inr(item.originalPrice)} | {item.discountPercent}% off | {inr(item.finalPrice)}
            </Text>
          </View>
        ))}
        <Text style={{ color: colors.success, fontSize: 20, fontWeight: '900', marginTop: 14 }}>
          Grand Total: {inr(receipt.bill.grandFinalTotal)}
        </Text>
      </Card>

      <Card style={{ alignItems: 'center' }}>
        <QRCode value={receipt.sessionId} size={240} />
        <Text style={{ color: colors.muted, marginTop: 12 }}>Show this QR at the exit gate</Text>
      </Card>

      <PrimaryButton
        title="Done"
        onPress={() => {
          clear();
          navigation.reset({ index: 0, routes: [{ name: 'Tabs' }] });
        }}
      />
    </ScrollView>
  );
}
