import { useQuery } from '@tanstack/react-query';
import { Text, View } from 'react-native';
import { listProducts } from '../api/products';
import { Card, Screen, Title, colors } from '../utils/ui';

export default function DashboardScreen() {
  const lowStock = useQuery({
    queryKey: ['low-stock'],
    queryFn: () => listProducts({ lowStock: true })
  });

  const products = lowStock.data?.content ?? [];

  return (
    <Screen>
      <Title>Store Dashboard</Title>
      <View style={{ flexDirection: 'row', gap: 12, marginBottom: 14 }}>
        <Metric label="Sessions" value="--" />
        <Metric label="Revenue" value="--" />
        <Metric label="Items Sold" value="--" />
      </View>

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
