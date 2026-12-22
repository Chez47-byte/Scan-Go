import { useQuery } from '@tanstack/react-query';
import { FlatList, Text, TextInput, View } from 'react-native';
import { listProducts } from '../api/products';
import { Card, PrimaryButton, Screen, Title, colors, styles } from '../utils/ui';
import { inr } from '../utils/formatters';

export default function InventoryScreen({ navigation }) {
  const products = useQuery({ queryKey: ['products'], queryFn: () => listProducts() });

  return (
    <Screen>
      <View style={{ flexDirection: 'row', justifyContent: 'space-between', gap: 12, alignItems: 'center' }}>
        <Title>Inventory</Title>
        <PrimaryButton title="+ Add" onPress={() => navigation.navigate('AddProduct')} />
      </View>

      <TextInput placeholder="Search product or barcode" style={styles.input} />

      <FlatList
        data={products.data?.content ?? []}
        keyExtractor={(item) => item.id}
        ListEmptyComponent={<Card><Text style={{ color: colors.muted }}>No products found.</Text></Card>}
        renderItem={({ item }) => (
          <Card>
            <View style={{ flexDirection: 'row', justifyContent: 'space-between', gap: 12 }}>
              <View style={{ flex: 1 }}>
                <Text style={{ color: colors.text, fontSize: 16, fontWeight: '800' }}>{item.name}</Text>
                <Text style={{ color: colors.muted }}>{item.id} | {item.brand || 'No brand'}</Text>
              </View>
              <View style={{ alignItems: 'flex-end' }}>
                <Text style={{ color: colors.text, fontWeight: '800' }}>{inr(item.finalPrice)}</Text>
                <Text style={{ color: item.stockQty < 5 ? colors.warning : colors.success }}>
                  Stock {item.stockQty}
                </Text>
              </View>
            </View>
          </Card>
        )}
      />
    </Screen>
  );
}
