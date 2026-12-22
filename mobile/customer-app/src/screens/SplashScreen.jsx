import { useEffect } from 'react';
import { Text, View } from 'react-native';
import { getToken } from '../utils/tokenStore';

export default function SplashScreen({ navigation }) {
  useEffect(() => {
    getToken('accessToken').then((token) => navigation.replace(token ? 'Tabs' : 'Login'));
  }, [navigation]);
  return <View style={{ flex: 1, justifyContent: 'center', alignItems: 'center' }}><Text>Scan & Go</Text></View>;
}

