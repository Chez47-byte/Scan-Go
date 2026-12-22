import { CameraView, useCameraPermissions } from 'expo-camera';
import * as Haptics from 'expo-haptics';
import { useState } from 'react';
import { Button, StyleSheet, Text, TextInput, View } from 'react-native';

export default function ScanScreen({ navigation }) {
  const [permission, requestPermission] = useCameraPermissions();
  const [scanned, setScanned] = useState(false);
  const [manual, setManual] = useState('');
  if (!permission?.granted) return <View style={styles.center}><Button title="Allow camera" onPress={requestPermission} /></View>;
  const openProduct = async (barcodeId) => {
    if (!barcodeId || scanned) return;
    setScanned(true);
    await Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Medium);
    navigation.navigate('ProductDetail', { barcodeId });
    setTimeout(() => setScanned(false), 2000);
  };
  return (
    <View style={styles.root}>
      <CameraView
        style={StyleSheet.absoluteFillObject}
        barcodeScannerSettings={{ barcodeTypes: ['ean13', 'ean8', 'code128', 'code39', 'upc_a', 'upc_e'] }}
        onBarcodeScanned={({ data }) => openProduct(data)}
      />
      <View style={styles.window}><View style={styles.line} /></View>
      <Text style={styles.help}>Point at the price tag barcode</Text>
      <View style={styles.manual}><TextInput value={manual} onChangeText={setManual} keyboardType="numeric" placeholder="Enter barcode number" /><Button title="Search" onPress={() => openProduct(manual)} /></View>
    </View>
  );
}
const styles = StyleSheet.create({ root: { flex: 1, justifyContent: 'center' }, center: { flex: 1, justifyContent: 'center' }, window: { alignSelf: 'center', width: '80%', height: '25%', borderWidth: 3, borderColor: '#fff' }, line: { height: 2, backgroundColor: '#e11d48', marginTop: '45%' }, help: { color: '#fff', textAlign: 'center', marginTop: 24, fontSize: 16 }, manual: { position: 'absolute', bottom: 32, left: 16, right: 16, backgroundColor: '#fff', padding: 12, borderRadius: 8 } });

