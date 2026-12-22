import { Text, TextInput, View } from 'react-native';
import { PrimaryButton, Screen, Title, colors, styles } from '../utils/ui';

export default function LoginScreen({ navigation }) {
  return (
    <Screen style={{ justifyContent: 'center' }}>
      <Title>Welcome back</Title>
      <Text style={{ color: colors.muted, marginBottom: 20 }}>Login to continue shopping.</Text>
      <TextInput placeholder="Email" keyboardType="email-address" style={styles.input} />
      <TextInput placeholder="Password" secureTextEntry style={styles.input} />
      <PrimaryButton title="Login" onPress={() => navigation.replace('Tabs')} />
      <View style={{ height: 12 }} />
      <PrimaryButton title="Create Account" onPress={() => navigation.navigate('Register')} />
    </Screen>
  );
}
