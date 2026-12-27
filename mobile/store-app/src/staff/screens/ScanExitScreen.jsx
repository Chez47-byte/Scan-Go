import { CameraView, useCameraPermissions } from 'expo-camera';
import { Button, StyleSheet, Text, View } from 'react-native';
import { verifyExit } from '../../shared/api/billing';

export default function ScanExitScreen({ navigation }) {
  const [permission, requestPermission] = useCameraPermissions();
  if (!permission?.granted) return <View><Button title="Allow camera" onPress={requestPermission} /></View>;
  return <View style={{ flex: 1 }}><CameraView style={StyleSheet.absoluteFillObject} barcodeScannerSettings={{ barcodeTypes: ['qr'] }} onBarcodeScanned={async ({ data }) => navigation.navigate('ExitResult', { result: await verifyExit(data) })} /><Text style={{ color: '#fff', textAlign: 'center', marginTop: 64 }}>Scan customer EXIT QR</Text></View>;
}


