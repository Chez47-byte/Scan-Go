import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import DashboardScreen from '../screens/DashboardScreen';
import InventoryScreen from '../screens/InventoryScreen';
import AddProductScreen from '../screens/AddProductScreen';
import ScanExitScreen from '../screens/ScanExitScreen';
import ExitResultScreen from '../screens/ExitResultScreen';
import ProfileScreen from '../screens/ProfileScreen';
import LoginScreen from '../screens/LoginScreen';

const Stack = createNativeStackNavigator();
const Tab = createBottomTabNavigator();
function Tabs() { return <Tab.Navigator><Tab.Screen name="Dashboard" component={DashboardScreen} /><Tab.Screen name="Inventory" component={InventoryScreen} /><Tab.Screen name="ScanExit" component={ScanExitScreen} /><Tab.Screen name="Profile" component={ProfileScreen} /></Tab.Navigator>; }
export default function RootNavigator() { return <Stack.Navigator><Stack.Screen name="Login" component={LoginScreen} /><Stack.Screen name="Tabs" component={Tabs} options={{ headerShown: false }} /><Stack.Screen name="AddProduct" component={AddProductScreen} /><Stack.Screen name="ExitResult" component={ExitResultScreen} /></Stack.Navigator>; }

