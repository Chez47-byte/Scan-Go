import { CameraView, useCameraPermissions } from 'expo-camera';
import { useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { ScrollView, Text, TextInput, View } from 'react-native';
import { saveProduct } from '../../shared/api/products';
import { inr } from '../../shared/utils/formatters';
import { PrimaryButton, Title, colors, styles } from '../../shared/utils/ui';

export default function AddProductScreen({ navigation }) {
  const [permission, requestPermission] = useCameraPermissions();
  const [scan, setScan] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    productId: '', name: '', brand: '', size: '', category: '', description: '',
    originalPrice: '', discountPercent: '0', stockQty: '1'
  });
  const queryClient = useQueryClient();
  const update = (key, value) => setForm((current) => ({ ...current, [key]: value }));
  const price = Number(form.originalPrice);
  const discount = Number(form.discountPercent);
  const quantity = Number(form.stockQty);
  const estimate = Math.round((price - Math.round(price * discount) / 100) * 100) / 100;

  const openScanner = async () => {
    const result = permission?.granted ? permission : await requestPermission();
    if (result.granted) setScan(true);
    else setError('Camera permission is needed to scan. You can enter the barcode manually.');
  };

  const submit = async () => {
    if (busy) return;
    if (!form.productId.trim() || !form.name.trim() || !form.brand.trim() || !form.size.trim()
      || !Number.isFinite(price) || price <= 0 || !Number.isFinite(discount) || discount < 0 || discount > 100
      || !Number.isInteger(quantity) || quantity < 1) {
      setError('Enter a barcode, name, brand, size, positive price and quantity, and a discount from 0 to 100.');
      return;
    }
    setBusy(true);
    setError('');
    try {
      const { size, ...product } = form;
      await saveProduct({
        ...product, productId: product.productId.trim(), name: product.name.trim(),
        brand: product.brand.trim(), originalPrice: price, discountPercent: discount,
        stockQty: quantity, variant: { size: size.trim() }
      });
      await queryClient.invalidateQueries({ queryKey: ['products'] });
      await queryClient.invalidateQueries({ queryKey: ['low-stock'] });
      navigation.goBack();
    } catch (ex) {
      setError(ex.response?.data?.message || 'Could not save the product. Check the barcode and try again.');
    } finally {
      setBusy(false);
    }
  };

  if (scan) return (
    <View style={{ flex: 1 }}>
      <CameraView style={{ flex: 1 }}
        barcodeScannerSettings={{ barcodeTypes: ['ean13', 'ean8', 'code128', 'code39', 'upc_a', 'upc_e'] }}
        onBarcodeScanned={({ data }) => { update('productId', data); setScan(false); }} />
      <PrimaryButton title="Cancel scan" onPress={() => setScan(false)} />
    </View>
  );

  const fields = [
    ['productId', 'Barcode'], ['name', 'Product name'], ['brand', 'Brand name'], ['size', 'Size'],
    ['category', 'Category'], ['description', 'Description'], ['originalPrice', 'Original price'],
    ['discountPercent', 'Discount (%)'], ['stockQty', 'Stock quantity']
  ];
  return (
    <ScrollView contentContainerStyle={{ backgroundColor: colors.bg, padding: 20 }}>
      <Title>Add inventory</Title>
      <Text style={{ color: colors.muted, marginBottom: 12 }}>Scan the barcode, then enter the product details.</Text>
      <PrimaryButton title="Scan barcode" onPress={openScanner} />
      <View style={{ height: 12 }} />
      {fields.map(([key, label]) => (
        <View key={key}>
          <Text style={{ color: colors.muted, marginBottom: 4 }}>{label}</Text>
          <TextInput value={form[key]} onChangeText={(value) => update(key, value)}
            keyboardType={['originalPrice', 'discountPercent'].includes(key) ? 'decimal-pad' : key === 'stockQty' ? 'number-pad' : 'default'}
            style={styles.input} />
        </View>
      ))}
      <Text style={{ color: colors.success, fontSize: 20, fontWeight: '800', marginBottom: 14 }}>
        Estimated price: {inr(Number.isFinite(estimate) && discount >= 0 && discount <= 100 ? estimate : 0)}
      </Text>
      {!!error && <Text style={{ color: colors.danger, marginBottom: 12 }}>{error}</Text>}
      <PrimaryButton title={busy ? 'Saving…' : 'Save inventory'} onPress={submit} disabled={busy} />
    </ScrollView>
  );
}

