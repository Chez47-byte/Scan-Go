import { ScrollView, Text, View } from 'react-native';
import { Card, PrimaryButton, Title, colors } from '../shared/utils/ui';

export default function StoreHomeScreen({ navigation }) {
  return (
    <ScrollView style={{ flex: 1, backgroundColor: colors.bg }}
      contentContainerStyle={{ flexGrow: 1, justifyContent: 'center', padding: 24 }}>
      <View style={{ marginBottom: 20 }}>
        <Text style={{ color: colors.primary, fontWeight: '800', letterSpacing: 2 }}>SCAN & GO</Text>
        <Text style={{ color: colors.text, fontSize: 38, fontWeight: '900' }}>Store</Text>
        <Text style={{ color: colors.muted, fontSize: 16 }}>Choose your store workspace to continue.</Text>
      </View>
      <Card>
        <Title>Admin</Title>
        <Text style={{ color: colors.muted, marginBottom: 14 }}>
          Store overview, staff directory, inventory and sales reports.
        </Text>
        <PrimaryButton title="Sign in as admin" onPress={() => navigation.navigate('AdminWorkspace')} />
      </Card>
      <Card>
        <Title>Staff</Title>
        <Text style={{ color: colors.muted, marginBottom: 14 }}>
          Receive inventory, browse products and scan exit receipts.
        </Text>
        <PrimaryButton title="Sign in as staff" onPress={() => navigation.navigate('StaffWorkspace')} />
      </Card>
      <Text style={{ color: colors.muted, fontSize: 12 }}>Frontend preview · Workspace selection only</Text>
    </ScrollView>
  );
}

