import { Text, View } from 'react-native';
import { inr } from '../../shared/utils/formatters';
import { Card, PrimaryButton, Screen, colors } from '../../shared/utils/ui';

export default function ExitResultScreen({ route, navigation }) {
  const result = route.params.result;
  const bannerColor = result.allowed ? colors.success : colors.danger;

  return (
    <Screen>
      <Text style={{ backgroundColor: bannerColor, color: '#fff', padding: 16, borderRadius: 8, fontSize: 20, fontWeight: '900', marginBottom: 14 }}>
        {result.allowed ? 'EXIT APPROVED' : 'DO NOT ALLOW EXIT'}
      </Text>
      <Card>
        <Text style={{ color: colors.text, fontWeight: '800' }}>Customer: {result.customerName}</Text>
        <Text style={{ color: colors.muted }}>Order: {result.shortOrderId}</Text>
      </Card>
      <Card>
        {result.bill?.items?.map((item) => (
          <View key={item.productId} style={{ paddingVertical: 8, borderBottomColor: colors.line, borderBottomWidth: 1 }}>
            <Text style={{ color: colors.text, fontWeight: '700' }}>{item.productName}</Text>
            <Text style={{ color: colors.muted }}>{inr(item.finalPrice)}</Text>
          </View>
        ))}
        <Text style={{ color: colors.text, fontSize: 20, fontWeight: '900', marginTop: 12 }}>
          Grand Total: {inr(result.grandFinalTotal)}
        </Text>
      </Card>
      <PrimaryButton title={result.allowed ? 'Scan Next Customer' : 'Scan Again'} onPress={() => navigation.navigate('StaffTabs', { screen: 'ScanExit' })} />
    </Screen>
  );
}

