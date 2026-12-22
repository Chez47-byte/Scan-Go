import { Button, Text, TextInput, View } from 'react-native';
export default function VerifyOtpScreen({ navigation }) { return <View style={{ padding: 16 }}><Text>Enter 6 digit OTP</Text><View style={{ flexDirection: 'row', gap: 8 }}>{Array.from({ length: 6 }).map((_, i) => <TextInput key={i} maxLength={1} keyboardType="number-pad" style={{ borderWidth: 1, width: 40, height: 48, textAlign: 'center' }} />)}</View><Text>Resend in 60s</Text><Button title="Verify" onPress={() => navigation.replace('Tabs')} /></View>; }

