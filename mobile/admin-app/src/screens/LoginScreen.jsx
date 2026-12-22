import { Text, TextInput } from 'react-native';
import { PrimaryButton, Screen, Title, colors, styles } from '../utils/ui';

export default function LoginScreen({ navigation }) {
  return (
    <Screen style={{ justifyContent: 'center' }}>
      <Title>Staff Login</Title>
      <Text style={{ color: colors.muted, marginBottom: 20 }}>Only STAFF and ADMIN users can use this app.</Text>
      <TextInput placeholder="Email" keyboardType="email-address" style={styles.input} />
      <TextInput placeholder="Password" secureTextEntry style={styles.input} />
      <PrimaryButton title="Login" onPress={() => navigation.replace('Tabs')} />
    </Screen>
  );
}
