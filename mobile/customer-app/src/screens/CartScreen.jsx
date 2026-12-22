import { useQuery } from '@tanstack/react-query';
import { FlatList, Pressable, Text, View } from 'react-native';
import { getCart, updateCartItem } from '../api/cart';
import { inr } from '../utils/formatters';
import { Card, PrimaryButton, Screen, Title, colors } from '../utils/ui';

export default function CartScreen({ navigation }) {
  const cartQuery = useQuery({ queryKey: ['cart'], queryFn: getCart });
  const cart = cartQuery.data;
  const items = cart?.items ?? [];

  return (
    <Screen>
      <Title>Your Cart</Title>
      <FlatList
        data={items}
        keyExtractor={(item) => item.id}
        onRefresh={cartQuery.refetch}
        refreshing={cartQuery.isFetching}
        ListEmptyComponent={<EmptyCart />}
        renderItem={({ item }) => <CartRow item={item} refresh={cartQuery.refetch} />}
      />

      <Card>
        <SummaryRow label="Gross Total" value={inr(cart?.subtotal)} />
        <SummaryRow label="Promo Savings" value={`- ${inr(cart?.totalDiscount)}`} danger />
        <SummaryRow label="GST" value={inr(cart?.tax)} />
        <View style={{ borderTopColor: colors.line, borderTopWidth: 1, marginVertical: 10 }} />
        <SummaryRow label="Grand Total" value={inr(cart?.grandTotal)} strong />
        <PrimaryButton
          disabled={!items.length}
          title="Proceed to Payment"
          onPress={() => navigation.navigate('Payment', { cart })}
        />
      </Card>
    </Screen>
  );
}

function CartRow({ item, refresh }) {
  return (
    <Card>
      <View style={{ flexDirection: 'row', justifyContent: 'space-between', gap: 12 }}>
        <View style={{ flex: 1 }}>
          <Text style={{ color: colors.text, fontSize: 16, fontWeight: '700' }}>{item.product.name}</Text>
          <Text style={{ color: colors.muted }}>{item.quantity} x {inr(item.product.finalPrice)}</Text>
        </View>
        <Text style={{ color: colors.text, fontWeight: '800' }}>{inr(item.lineTotal)}</Text>
      </View>
      <View style={{ flexDirection: 'row', gap: 10, marginTop: 12 }}>
        <QtyButton title="-" onPress={() => updateCartItem(item.id, item.quantity - 1).then(refresh)} />
        <Text style={{ alignSelf: 'center', color: colors.text, fontWeight: '700' }}>{item.quantity}</Text>
        <QtyButton title="+" onPress={() => updateCartItem(item.id, item.quantity + 1).then(refresh)} />
      </View>
    </Card>
  );
}

function QtyButton({ title, onPress }) {
  return (
    <Pressable onPress={onPress} style={{ borderColor: colors.line, borderRadius: 8, borderWidth: 1, paddingHorizontal: 16, paddingVertical: 8 }}>
      <Text style={{ color: colors.text, fontWeight: '800' }}>{title}</Text>
    </Pressable>
  );
}

function SummaryRow({ label, value, danger, strong }) {
  return (
    <View style={{ flexDirection: 'row', justifyContent: 'space-between', marginBottom: 8 }}>
      <Text style={{ color: strong ? colors.text : colors.muted, fontWeight: strong ? '800' : '500' }}>{label}</Text>
      <Text style={{ color: danger ? colors.danger : colors.text, fontWeight: strong ? '800' : '700' }}>{value}</Text>
    </View>
  );
}

function EmptyCart() {
  return (
    <Card>
      <Text style={{ color: colors.text, fontWeight: '700' }}>Cart is empty</Text>
      <Text style={{ color: colors.muted, marginTop: 4 }}>Scan product barcodes to add items.</Text>
    </Card>
  );
}
