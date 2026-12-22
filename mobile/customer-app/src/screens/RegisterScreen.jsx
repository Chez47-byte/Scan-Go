import { Text, TextInput } from 'react-native';
import { PrimaryButton, Screen, Title, colors, styles } from '../utils/ui';

export default function RegisterScreen({ navigation }) {
  return (
    <Screen>
      <Title>Create Account</Title>
      <Text style={{ color: colors.muted, marginBottom: 20 }}>Use your Indian mobile number for OTP verification.</Text>
      <TextInput placeholder="Full name" style={styles.input} />
      <TextInput placeholder="Email" keyboardType="email-address" style={styles.input} />
      <TextInput placeholder="Indian phone" keyboardType="phone-pad" style={styles.input} />
      <TextInput placeholder="Password" secureTextEntry style={styles.input} />
      <PrimaryButton title="Send OTP" onPress={() => navigation.navigate('VerifyOtp')} />
    </Screen>
  );
}
