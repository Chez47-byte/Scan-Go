import { Text, View } from 'react-native';
import { Card, PrimaryButton, Screen, Title, colors } from '../../shared/utils/ui';

export default function StaffWorkspaceScreen({ navigation }) {
  return (
    <Screen>
      <Title>Staff workspace</Title>
      <Text style={{ color: colors.muted, marginBottom: 16 }}>Store inventory and exit tools</Text>
      <Card>
        <Title>Receive inventory</Title>
        <Text style={{ marginBottom: 12 }}>Scan a barcode and enter the product details.</Text>
        <PrimaryButton title="Add inventory" onPress={() => navigation.navigate('AddProduct')} />
      </Card>
      <Card>
        <Title>Browse inventory</Title>
        <Text style={{ marginBottom: 12 }}>Find products by brand or name.</Text>
        <PrimaryButton title="Show inventory" onPress={() => navigation.navigate('Inventory')} />
      </Card>
      <View>
        <PrimaryButton title="Scan exit QR" onPress={() => navigation.navigate('ScanExit')} />
      </View>
    </Screen>
  );
}

