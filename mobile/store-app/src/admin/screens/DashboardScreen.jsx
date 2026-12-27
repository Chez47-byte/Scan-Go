import { useQuery } from '@tanstack/react-query';
import { Text, View } from 'react-native';
import { listProducts } from '../../shared/api/products';
import { getSalesSummary } from '../../shared/api/billing';
import { inr } from '../../shared/utils/formatters';
import { Card, PrimaryButton, Screen, Title, colors } from '../../shared/utils/ui';

export default function DashboardScreen({ navigation }) {
  const lowStock = useQuery({
    queryKey: ['low-stock'],
    queryFn: () => listProducts({ lowStock: true })
  });

  const products = lowStock.data?.content ?? [];
  const sales = useQuery({ queryKey: ['sales-summary'], queryFn: getSalesSummary });

  return (
    <Screen>
      <Title>Store Dashboard</Title>
      <View style={{ flexDirection: 'row', gap: 12, marginBottom: 14 }}>
        <Metric label="Bills" value={sales.data?.bills ?? '--'} />
        <Metric label="Revenue" value={sales.data ? inr(sales.data.revenue) : '--'} />
        <Metric label="Items Sold" value={sales.data?.itemsSold ?? '--'} />
      </View>
      {sales.isError && <Text style={{ color: colors.danger }}>Sales summary could not be loaded.</Text>}
      <Card>
        <Title>Store team</Title>
        <Text style={{ color: colors.muted, marginBottom: 12 }}>Browse staff assignments and status.</Text>
        <PrimaryButton title="Open staff directory" onPress={() => navigation.navigate('StaffDirectory')} />
      </Card>

      <Card>
        <Text style={{ color: colors.text, fontSize: 18, fontWeight: '800', marginBottom: 10 }}>Low Stock Alerts</Text>
        {!products.length && <Text style={{ color: colors.muted }}>No low-stock products right now.</Text>}
        {products.map((product) => (
          <View key={product.id} style={{ borderTopColor: colors.line, borderTopWidth: 1, paddingVertical: 10 }}>
            <Text style={{ color: colors.text, fontWeight: '700' }}>{product.name}</Text>
            <Text style={{ color: colors.warning }}>Only {product.stockQty} left</Text>
          </View>
        ))}
      </Card>
    </Screen>
  );
}

function Metric({ label, value }) {
  return (
    <Card style={{ flex: 1, marginBottom: 0 }}>
      <Text style={{ color: colors.text, fontSize: 22, fontWeight: '800' }}>{value}</Text>
      <Text style={{ color: colors.muted }}>{label}</Text>
    </Card>
  );
}

