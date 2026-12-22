import { CameraView } from 'expo-camera';
import { useState } from 'react';
import { ScrollView, Text, TextInput, View } from 'react-native';
import { saveProduct } from '../api/products';
import { PrimaryButton, Title, colors, styles } from '../utils/ui';

export default function AddProductScreen({ navigation }) {
  const [scan, setScan] = useState(false);
  const [form, setForm] = useState({
    stockQty: 1,
    discountPercent: 0,
    variant: {}
  });

  const update = (key, value) => {
    setForm((current) => ({ ...current, [key]: value }));
  };

  const submit = async () => {
    await saveProduct({
      ...form,
      originalPrice: Number(form.originalPrice || 0),
      discountPercent: Number(form.discountPercent || 0),
      stockQty: Number(form.stockQty || 1)
    });
    navigation.goBack();
  };

  if (scan) {
    return (
      <CameraView
        style={{ flex: 1 }}
        barcodeScannerSettings={{ barcodeTypes: ['ean13', 'ean8', 'code128', 'code39'] }}
        onBarcodeScanned={({ data }) => {
          update('productId', data);
          setScan(false);
        }}
      />
    );
  }

  return (
    <ScrollView contentContainerStyle={{ backgroundColor: colors.bg, padding: 20 }}>
      <Title>Add Product</Title>
      <Text style={{ color: colors.muted, marginBottom: 16 }}>
        Product ID is the barcode value printed on the physical price tag.
      </Text>

      <TextInput placeholder="Product ID barcode" value={form.productId} onChangeText={(value) => update('productId', value)} style={styles.input} />
      <PrimaryButton title="Scan Barcode" onPress={() => setScan(true)} />
      <View style={{ height: 12 }} />

      <TextInput placeholder="Name" onChangeText={(value) => update('name', value)} style={styles.input} />
      <TextInput placeholder="Brand" onChangeText={(value) => update('brand', value)} style={styles.input} />
      <TextInput placeholder="Category" onChangeText={(value) => update('category', value)} style={styles.input} />
      <TextInput placeholder="Description" onChangeText={(value) => update('description', value)} style={styles.input} />
      <TextInput placeholder="Original Price" keyboardType="decimal-pad" onChangeText={(value) => update('originalPrice', value)} style={styles.input} />
      <TextInput placeholder="Discount %" keyboardType="decimal-pad" onChangeText={(value) => update('discountPercent', value)} style={styles.input} />
      <TextInput placeholder="Stock Qty" keyboardType="number-pad" onChangeText={(value) => update('stockQty', value)} style={styles.input} />

      <PrimaryButton title="Save Product" onPress={submit} />
    </ScrollView>
  );
}
