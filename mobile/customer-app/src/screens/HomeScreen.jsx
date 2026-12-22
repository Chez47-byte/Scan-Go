import { Text, View } from 'react-native';
import { Card, PrimaryButton, Screen, Title, colors } from '../utils/ui';

export default function HomeScreen({ navigation }) {
  return (
    <Screen>
      <Title>Scan & Go</Title>
      <Text style={{ color: colors.muted, fontSize: 16, marginBottom: 20 }}>
        Pick an item, scan the price tag barcode, pay in the app, and show your exit QR at the gate.
      </Text>

      <Card style={{ padding: 22 }}>
        <Text style={{ color: colors.text, fontSize: 20, fontWeight: '800', marginBottom: 8 }}>
          Ready to shop?
        </Text>
        <Text style={{ color: colors.muted, marginBottom: 18 }}>
          Use the barcode scanner for product tags only. Your receipt QR appears after payment.
        </Text>
        <PrimaryButton title="Scan & Buy" onPress={() => navigation.navigate('Scan')} />
      </Card>

      <View style={{ flexDirection: 'row', gap: 12 }}>
        <Card style={{ flex: 1 }}>
          <Text style={{ color: colors.primary, fontSize: 22, fontWeight: '800' }}>1</Text>
          <Text style={{ color: colors.muted }}>Scan barcode</Text>
        </Card>
        <Card style={{ flex: 1 }}>
          <Text style={{ color: colors.primary, fontSize: 22, fontWeight: '800' }}>2</Text>
          <Text style={{ color: colors.muted }}>Pay securely</Text>
        </Card>
        <Card style={{ flex: 1 }}>
          <Text style={{ color: colors.primary, fontSize: 22, fontWeight: '800' }}>3</Text>
          <Text style={{ color: colors.muted }}>Show exit QR</Text>
        </Card>
      </View>
    </Screen>
  );
}
