import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { FlatList, Text, TextInput, View } from 'react-native';
import { listProducts } from '../api/products';
import { Card, PrimaryButton, Screen, Title, colors, styles } from '../utils/ui';
import { inr } from '../utils/formatters';

export default function InventoryScreen({ navigation, canAdd = false }) {
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const products = useQuery({
    queryKey: ['products', search, page],
    queryFn: () => listProducts({ search: search.trim(), page, size: 20 })
  });

  return (
    <Screen>
      <View style={{ flexDirection: 'row', justifyContent: 'space-between', gap: 12, alignItems: 'center' }}>
        <Title>Inventory</Title>
        {canAdd && <PrimaryButton title="+ Add" onPress={() => navigation.navigate('AddProduct')} />}
      </View>

      <TextInput placeholder="Search product name or brand" value={search}
        onChangeText={(value) => { setSearch(value); setPage(0); }} style={styles.input} />

      <FlatList
        data={products.data?.content ?? []}
        keyExtractor={(item) => item.id}
        refreshing={products.isFetching} onRefresh={products.refetch}
        ListEmptyComponent={<Card><Text style={{ color: colors.muted }}>{products.isError ? 'Unable to load inventory.' : products.isLoading ? 'Loading inventory…' : 'No products found.'}</Text></Card>}
        renderItem={({ item }) => (
          <Card>
            <View style={{ flexDirection: 'row', justifyContent: 'space-between', gap: 12 }}>
              <View style={{ flex: 1 }}>
                <Text style={{ color: colors.text, fontSize: 16, fontWeight: '800' }}>{item.name}</Text>
                <Text style={{ color: colors.muted }}>{item.id} | {item.brand || 'No brand'}</Text>
                <Text style={{ color: colors.muted }}>Size {item.variant?.size || '—'} · Discount {item.discountPercent ?? 0}%</Text>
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
        ListFooterComponent={
          <View style={{ gap: 8, paddingBottom: 16 }}>
            {page > 0 && <PrimaryButton title="Previous page" onPress={() => setPage((p) => p - 1)} />}
            {products.data && !products.data.last && <PrimaryButton title="Next page" onPress={() => setPage((p) => p + 1)} />}
          </View>
        }
      />
    </Screen>
  );
}
