import { useQuery } from '@tanstack/react-query';
import { Image, Text, View } from 'react-native';
import { addCartItem } from '../api/cart';
import { getProduct } from '../api/products';
import { inr } from '../utils/formatters';
import { Card, PrimaryButton, Screen, Title, colors } from '../utils/ui';

export default function ProductDetailScreen({ route, navigation }) {
  const { barcodeId } = route.params;
  const product = useQuery({
    queryKey: ['product', barcodeId],
    queryFn: () => getProduct(barcodeId)
  });

  if (product.isLoading) {
    return <Screen><Title>Loading product...</Title></Screen>;
  }

  if (!product.data) {
    return <Screen><Title>Product not found</Title></Screen>;
  }

  const item = product.data;
  const stockColor = item.stockQty < 1 ? colors.danger : item.stockQty < 5 ? colors.warning : colors.success;

  return (
    <Screen>
      <Image source={{ uri: item.imageUrl }} style={{ width: '100%', aspectRatio: 4 / 3, backgroundColor: '#d0d5dd', borderRadius: 8, marginBottom: 14 }} />
      <Card>
        <Title>{item.name}</Title>
        <Text style={{ color: colors.muted }}>{item.brand || 'Brand'} | {item.category || 'Category'}</Text>
        <View style={{ flexDirection: 'row', alignItems: 'baseline', gap: 12, marginTop: 16 }}>
          <Text style={{ color: colors.muted, textDecorationLine: 'line-through' }}>{inr(item.originalPrice)}</Text>
          <Text style={{ color: colors.success, fontSize: 28, fontWeight: '900' }}>{inr(item.finalPrice)}</Text>
        </View>
        <Text style={{ color: colors.danger, fontWeight: '800', marginTop: 4 }}>{item.discountPercent}% OFF</Text>
        <Text style={{ color: stockColor, fontWeight: '800', marginTop: 12 }}>
          {item.stockQty < 1 ? 'Out of Stock' : item.stockQty < 5 ? `Low Stock (${item.stockQty})` : 'In Stock'}
        </Text>
        <Text style={{ color: colors.text, marginTop: 14 }}>{item.description || 'No description available.'}</Text>
      </Card>
      <PrimaryButton title="Add to Cart" onPress={async () => { await addCartItem(barcodeId); navigation.navigate('Cart'); }} />
      <View style={{ height: 10 }} />
      <PrimaryButton title="Scan More" onPress={() => navigation.goBack()} />
    </Screen>
  );
}
